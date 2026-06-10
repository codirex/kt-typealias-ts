package org.codirex.typealiasx.checker

import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import org.jetbrains.kotlin.analysis.api.KaSession
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtBinaryExpression
import org.codirex.typealiasx.model.DiagnosticMessages
import org.codirex.typealiasx.model.getTypeAliasInfo
import org.codirex.typealiasx.model.isTypealiasMismatch

class EqualityChecker(private val expression: KtBinaryExpression) : TypealiasChecker {

    companion object {
        private val EQUALITY_OPERATORS = setOf(
            KtTokens.EQEQ, KtTokens.EXCLEQ,
            KtTokens.EQEQEQ, KtTokens.EXCLEQEQEQ
        )

        fun isEqualityExpression(expression: KtBinaryExpression): Boolean {
            return expression.operationToken in EQUALITY_OPERATORS
        }
    }

    override fun KaSession.check(holder: ProblemsHolder) {
        if (!isEqualityExpression(expression)) return

        val left = expression.left ?: return
        val right = expression.right ?: return

        val leftType = left.expressionType ?: return
        val rightType = right.expressionType ?: return

        val leftInfo = getTypeAliasInfo(leftType) ?: return
        val rightInfo = getTypeAliasInfo(rightType) ?: return

        if (isTypealiasMismatch(leftInfo, rightInfo)) {
            holder.registerProblem(
                expression.operationReference,
                DiagnosticMessages.equalityMismatch(leftInfo, rightInfo),
                ProblemHighlightType.WARNING
            )
        }
    }
}
