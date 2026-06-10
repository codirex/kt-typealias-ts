package org.codirex.typealiasx.checker

import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import org.jetbrains.kotlin.analysis.api.KaSession
import org.jetbrains.kotlin.analysis.api.types.KaFunctionType
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtLambdaExpression
import org.jetbrains.kotlin.psi.KtReturnExpression
import org.codirex.typealiasx.model.DiagnosticMessages
import org.codirex.typealiasx.model.getTypeAliasInfo
import org.codirex.typealiasx.model.isTypealiasMismatch

class LambdaReturnChecker(private val lambdaExpression: KtLambdaExpression) : TypealiasChecker {

    override fun KaSession.check(holder: ProblemsHolder) {
        val expectedType = lambdaExpression.expectedType ?: return

        // Only applies when expected type is a function type with a return typealias
        val functionType = expectedType as? KaFunctionType ?: return
        val expectedReturnType = functionType.returnType

        val expectedInfo = getTypeAliasInfo(expectedReturnType) ?: return
        if (!expectedInfo.isAlias) return

        // Check the last statement in the lambda body (implicit return)
        val bodyExpression = lambdaExpression.bodyExpression ?: return
        val lastStatement = bodyExpression.statements.lastOrNull() ?: return

        checkExpression(holder, expectedInfo, lastStatement)

        // Also check explicit return@label expressions within the lambda
        bodyExpression.statements.forEach { statement ->
            if (statement is KtReturnExpression && statement.returnedExpression != null) {
                checkExpression(holder, expectedInfo, statement.returnedExpression!!)
            }
        }
    }

    private fun KaSession.checkExpression(
        holder: ProblemsHolder,
        expectedInfo: org.codirex.typealiasx.model.AliasInfo,
        expr: KtExpression
    ) {
        if (expr is KtReturnExpression) return // handled separately

        val returnType = expr.expressionType ?: return
        val returnInfo = getTypeAliasInfo(returnType) ?: return

        if (isTypealiasMismatch(expectedInfo, returnInfo)) {
            holder.registerProblem(
                expr,
                DiagnosticMessages.lambdaReturnMismatch(expectedInfo, returnInfo),
                ProblemHighlightType.GENERIC_ERROR_OR_WARNING
            )
        }
    }
}
