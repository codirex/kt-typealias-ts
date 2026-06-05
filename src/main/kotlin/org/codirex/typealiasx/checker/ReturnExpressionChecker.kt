package org.codirex.typealiasx.checker

import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import org.jetbrains.kotlin.analysis.api.KaSession
import org.jetbrains.kotlin.psi.*
import org.jetbrains.kotlin.psi.psiUtil.getParentOfType
import org.codirex.typealiasx.model.getTypeAliasInfo
import org.codirex.typealiasx.model.isTypealiasMismatch

class ReturnExpressionChecker(private val element: KtElement) : TypealiasChecker {

    override fun KaSession.check(holder: ProblemsHolder) {
        when (element) {
            is KtReturnExpression -> {
                val returnedExpr = element.returnedExpression ?: return
                val containingFunction = element.getParentOfType<KtNamedFunction>(true)
                    ?: element.getParentOfType<KtFunctionLiteral>(true) ?: return

                val declaredType = containingFunction.typeReference?.type ?: return
                verify(holder, declaredType, returnedExpr)
            }

            is KtNamedFunction -> {
                if (!element.hasBlockBody() && element.hasDeclaredReturnType()) {
                    val bodyExpression = element.bodyExpression ?: return
                    val declaredType = element.typeReference?.type ?: return
                    verify(holder, declaredType, bodyExpression)
                }
            }
        }
    }

    private fun KaSession.verify(
        holder: ProblemsHolder,
        declaredType: org.jetbrains.kotlin.analysis.api.types.KaType,
        expr: KtExpression
    ) {
        val returnType = expr.expressionType ?: return
        val declaredAlias = getTypeAliasInfo(declaredType) ?: return
        val returnAlias = getTypeAliasInfo(returnType) ?: return

        if (isTypealiasMismatch(declaredAlias, returnAlias)) {
            holder.registerProblem(
                expr,
                "Typealias return mismatch: function expects '${declaredAlias.name}' but returns '${returnAlias.name}'.",
                ProblemHighlightType.GENERIC_ERROR_OR_WARNING
            )
        }
    }
}