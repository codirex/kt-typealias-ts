package org.codirex.typealiasx.inspection

import com.intellij.codeInspection.ProblemsHolder
import com.intellij.psi.PsiElementVisitor
import org.jetbrains.kotlin.analysis.api.analyze
import org.jetbrains.kotlin.idea.codeinsight.api.classic.inspections.AbstractKotlinInspection
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.*
import org.codirex.typealiasx.checker.*
import org.codirex.typealiasx.settings.TypealiasSafetySettings

class TypealiasSafetyInspection : AbstractKotlinInspection() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        val settings = TypealiasSafetySettings.getInstance().state

        return object : KtVisitorVoid() {

            private fun runChecker(element: KtElement, checker: TypealiasChecker) {
                analyze(element) {
                    with(checker) { check(holder) }
                }
            }

            override fun visitProperty(property: KtProperty) {
                super.visitProperty(property)

                // Standard assignment check
                if (settings.enableAssignmentChecker) {
                    runChecker(property, AssignmentChecker(property))
                }

                // Delegation check (by lazy, by map, etc.)
                if (settings.enableDelegationChecker && property.delegateExpression != null) {
                    runChecker(property, DelegationChecker(property))
                }
            }

            override fun visitParameter(parameter: KtParameter) {
                super.visitParameter(parameter)
                if (settings.enableAssignmentChecker) {
                    runChecker(parameter, AssignmentChecker(parameter))
                }
            }

            override fun visitBinaryExpression(expression: KtBinaryExpression) {
                super.visitBinaryExpression(expression)

                val token = expression.operationToken
                when {
                    // Assignment: =
                    token == KtTokens.EQ && settings.enableAssignmentChecker -> {
                        runChecker(expression, AssignmentChecker(expression))
                    }
                    // Equality: ==, !=, ===, !==
                    EqualityChecker.isEqualityExpression(expression) && settings.enableEqualityChecker -> {
                        runChecker(expression, EqualityChecker(expression))
                    }
                }
            }

            override fun visitCallExpression(expression: KtCallExpression) {
                super.visitCallExpression(expression)
                if (settings.enableCallChecker) {
                    runChecker(expression, CallExpressionChecker(expression))
                }
            }

            override fun visitReturnExpression(expression: KtReturnExpression) {
                super.visitReturnExpression(expression)
                if (settings.enableReturnChecker) {
                    runChecker(expression, ReturnExpressionChecker(expression))
                }
            }

            override fun visitNamedFunction(function: KtNamedFunction) {
                super.visitNamedFunction(function)
                // Single-expression functions
                if (!function.hasBlockBody() && function.hasDeclaredReturnType() && settings.enableReturnChecker) {
                    val body = function.bodyExpression ?: return
                    runChecker(body, ReturnExpressionChecker(body))
                }
            }

            override fun visitLambdaExpression(lambdaExpression: KtLambdaExpression) {
                super.visitLambdaExpression(lambdaExpression)
                if (settings.enableLambdaChecker) {
                    runChecker(lambdaExpression, LambdaReturnChecker(lambdaExpression))
                }
            }

            override fun visitWhenExpression(expression: KtWhenExpression) {
                super.visitWhenExpression(expression)
                if (settings.enableBranchChecker) {
                    runChecker(expression, BranchExpressionChecker(expression))
                }
            }

            override fun visitIfExpression(expression: KtIfExpression) {
                super.visitIfExpression(expression)
                if (settings.enableBranchChecker) {
                    runChecker(expression, BranchExpressionChecker(expression))
                }
            }
        }
    }

    override fun getDisplayName(): String = "Typealias safety check"
    override fun getShortName(): String = "TypealiasSafety"
    override fun getGroupDisplayName(): String = "Kotlin"
}
