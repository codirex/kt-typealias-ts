package org.codirex.typealiasx.checker

import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import org.jetbrains.kotlin.analysis.api.KaSession
import org.jetbrains.kotlin.analysis.api.types.KaType
import org.jetbrains.kotlin.psi.*
import org.codirex.typealiasx.model.AliasInfo
import org.codirex.typealiasx.model.DiagnosticMessages
import org.codirex.typealiasx.model.getTypeAliasInfo
import org.codirex.typealiasx.model.isTypealiasMismatch

class BranchExpressionChecker(private val element: KtExpression) : TypealiasChecker {

    override fun KaSession.check(holder: ProblemsHolder) {
        when (element) {
            is KtWhenExpression -> checkWhen(holder, element)
            is KtIfExpression -> checkIf(holder, element)
        }
    }

    private fun KaSession.checkWhen(holder: ProblemsHolder, whenExpr: KtWhenExpression) {
        // Only check when used as a value expression (assigned or returned)
        val expectedType = getExpectedType(whenExpr) ?: return
        val expectedInfo = getTypeAliasInfo(expectedType) ?: return
        if (!expectedInfo.isAlias) return

        for (entry in whenExpr.entries) {
            val branchExpr = entry.expression ?: continue
            checkBranch(holder, expectedInfo, branchExpr)
        }
    }

    private fun KaSession.checkIf(holder: ProblemsHolder, ifExpr: KtIfExpression) {
        val expectedType = getExpectedType(ifExpr) ?: return
        val expectedInfo = getTypeAliasInfo(expectedType) ?: return
        if (!expectedInfo.isAlias) return

        ifExpr.then?.let { checkBranch(holder, expectedInfo, it) }
        ifExpr.`else`?.let { checkBranch(holder, expectedInfo, it) }
    }

    private fun KaSession.checkBranch(
        holder: ProblemsHolder,
        expectedInfo: AliasInfo,
        branchExpr: KtExpression
    ) {
        val branchType = branchExpr.expressionType ?: return
        val branchInfo = getTypeAliasInfo(branchType) ?: return

        if (isTypealiasMismatch(expectedInfo, branchInfo)) {
            holder.registerProblem(
                branchExpr,
                DiagnosticMessages.branchMismatch(expectedInfo, branchInfo),
                ProblemHighlightType.GENERIC_ERROR_OR_WARNING
            )
        }
    }

    private fun KaSession.getExpectedType(expr: KtExpression): KaType? {
        return when (// val x: UserId = when/if { ... }
            val parent = expr.parent) {
            is KtProperty if parent.typeReference != null -> parent.typeReference?.type
            // assignment: x = when/if { ... }
            is KtBinaryExpression if parent.right == expr -> parent.left?.expressionType
            // return when/if { ... }
            is KtReturnExpression -> {
                val function = parent.parent?.parent
                if (function is KtNamedFunction) function.typeReference?.type else null
            }

            else -> null
        }
    }
}
