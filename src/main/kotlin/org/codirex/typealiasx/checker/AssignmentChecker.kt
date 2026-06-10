package org.codirex.typealiasx.checker

import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import org.jetbrains.kotlin.analysis.api.KaSession
import org.jetbrains.kotlin.analysis.api.types.KaType
import org.jetbrains.kotlin.psi.KtBinaryExpression
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtParameter
import org.jetbrains.kotlin.psi.KtProperty
import org.codirex.typealiasx.model.DiagnosticMessages
import org.codirex.typealiasx.model.getTypeAliasInfo
import org.codirex.typealiasx.model.isTypealiasMismatch
import org.codirex.typealiasx.model.shouldInspectAlias
import org.codirex.typealiasx.quickfix.ChangeVariableTypeFix
import org.codirex.typealiasx.quickfix.SuppressTypealiasCheckFix

class AssignmentChecker(private val element: Any) : TypealiasChecker {

    override fun KaSession.check(holder: ProblemsHolder) {
        when (element) {
            is KtProperty -> checkAssignment(holder, element.typeReference?.type, element.initializer)
            is KtParameter -> checkAssignment(holder, element.typeReference?.type, element.defaultValue)
            is KtBinaryExpression -> {
                if (element.operationToken == org.jetbrains.kotlin.lexer.KtTokens.EQ) {
                    checkAssignment(holder, element.left?.expressionType, element.right)
                }
            }
        }
    }

    private fun KaSession.checkAssignment(holder: ProblemsHolder, expectedType: KaType?, sourceExpr: KtExpression?) {
        if (expectedType == null || sourceExpr == null) return
        if (!shouldInspectAlias(expectedType)) return

        val sourceType = sourceExpr.expressionType ?: return

        val expectedInfo = getTypeAliasInfo(expectedType) ?: return
        val sourceInfo = getTypeAliasInfo(sourceType) ?: return

        if (isTypealiasMismatch(expectedInfo, sourceInfo)) {
            holder.registerProblem(
                sourceExpr,
                DiagnosticMessages.assignmentMismatch(expectedInfo, sourceInfo),
                ProblemHighlightType.GENERIC_ERROR_OR_WARNING,
                ChangeVariableTypeFix(sourceInfo.name),
                SuppressTypealiasCheckFix()
            )
        }
    }
}
