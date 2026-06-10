package org.codirex.typealiasx.checker

import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import org.codirex.typealiasx.model.DiagnosticMessages
import org.codirex.typealiasx.model.getTypeAliasInfo
import org.codirex.typealiasx.model.isTypealiasMismatch
import org.jetbrains.kotlin.analysis.api.KaSession
import org.jetbrains.kotlin.psi.*

class DelegationChecker(private val property: KtProperty) : TypealiasChecker {

    override fun KaSession.check(holder: ProblemsHolder) {
        val delegateExpression = property.delegateExpression ?: return
        val declaredType = property.typeReference?.type ?: return

        val declaredInfo = getTypeAliasInfo(declaredType) ?: return
        if (!declaredInfo.isAlias) return

        // Handle 'by lazy { ... }' pattern
        if (delegateExpression is KtCallExpression) {
            val lambdaArg = delegateExpression.lambdaArguments.firstOrNull()
                ?: delegateExpression.valueArguments.firstNotNullOfOrNull { it.getArgumentExpression() as? KtLambdaExpression }
                    ?.let { return@check checkLazyLambda(holder, declaredInfo, it) }

            if (lambdaArg != null) {
                val lambdaExpr = lambdaArg.getLambdaExpression() ?: return
                checkLazyLambda(holder, declaredInfo, lambdaExpr)
            }
        }
    }

    private fun KaSession.checkLazyLambda(
        holder: ProblemsHolder,
        declaredInfo: org.codirex.typealiasx.model.AliasInfo,
        lambda: KtLambdaExpression
    ) {
        val bodyExpression = lambda.bodyExpression ?: return
        val lastStatement = bodyExpression.statements.lastOrNull() ?: return

        if (lastStatement is KtReturnExpression) {
            val returnedExpr = lastStatement.returnedExpression ?: return
            verifyDelegateReturn(holder, declaredInfo, returnedExpr)
        } else {
            verifyDelegateReturn(holder, declaredInfo, lastStatement)
        }
    }

    private fun KaSession.verifyDelegateReturn(
        holder: ProblemsHolder,
        declaredInfo: org.codirex.typealiasx.model.AliasInfo,
        expr: KtExpression
    ) {
        val exprType = expr.expressionType ?: return
        val exprInfo = getTypeAliasInfo(exprType) ?: return

        if (isTypealiasMismatch(declaredInfo, exprInfo)) {
            holder.registerProblem(
                expr,
                DiagnosticMessages.delegationMismatch(declaredInfo, exprInfo),
                ProblemHighlightType.GENERIC_ERROR_OR_WARNING
            )
        }
    }
}
