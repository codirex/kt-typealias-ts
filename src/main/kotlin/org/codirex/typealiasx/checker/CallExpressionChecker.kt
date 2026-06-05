package org.codirex.typealiasx.checker

import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import org.jetbrains.kotlin.analysis.api.KaSession
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.analysis.api.resolution.singleFunctionCallOrNull
import org.codirex.typealiasx.model.getTypeAliasInfo
import org.codirex.typealiasx.model.isTypealiasMismatch

class CallExpressionChecker(private val callExpression: KtCallExpression) : TypealiasChecker {

    override fun KaSession.check(holder: ProblemsHolder) {
        val functionCall = callExpression.resolveToCall()?.singleFunctionCallOrNull() ?: return

        //val hasAnyAlias = functionCall.partiallyAppliedSymbol.signature.valueParameters.any { it.returnType.abbreviation != null }
        //if (!hasAnyAlias) return

        val argumentMapping = functionCall.argumentMapping

        for ((expression, variableSignature) in argumentMapping) {
            val paramType = variableSignature.returnType
            val argType = expression.expressionType ?: continue

            val paramAlias = getTypeAliasInfo(paramType) ?: continue
            val argAlias = getTypeAliasInfo(argType) ?: continue

            if (isTypealiasMismatch(paramAlias, argAlias)) {
                val targetToHighlight = callExpression.valueArguments.find { it.getArgumentExpression() == expression } ?: expression

                holder.registerProblem(
                    targetToHighlight,
                    "Typealias argument mismatch: expected '${paramAlias.name}' but got '${argAlias.name}'.",
                    ProblemHighlightType.GENERIC_ERROR_OR_WARNING
                )
            }
        }
    }
}