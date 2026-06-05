package org.codirex.typealiasx.inspection


import com.intellij.codeInspection.ProblemsHolder
import com.intellij.psi.PsiElementVisitor
import org.jetbrains.kotlin.analysis.api.analyze
import org.jetbrains.kotlin.idea.codeinsight.api.classic.inspections.AbstractKotlinInspection
import org.jetbrains.kotlin.psi.*
import org.codirex.typealiasx.checker.AssignmentChecker
import org.codirex.typealiasx.checker.CallExpressionChecker
import org.codirex.typealiasx.checker.ReturnExpressionChecker
import org.codirex.typealiasx.checker.TypealiasChecker

class TypealiasSafetyInspection : AbstractKotlinInspection() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : KtVisitorVoid() {

            private fun runChecker(element: KtElement, checker: TypealiasChecker) {
                analyze(element) {
                    with(checker) { check(holder) }
                }
            }

            override fun visitProperty(property: KtProperty) {
                super.visitProperty(property)
                runChecker(property, AssignmentChecker(property))
            }

            override fun visitParameter(parameter: KtParameter) {
                super.visitParameter(parameter)
                runChecker(parameter, AssignmentChecker(parameter))
            }

            override fun visitBinaryExpression(expression: KtBinaryExpression) {
                super.visitBinaryExpression(expression)
                runChecker(expression, AssignmentChecker(expression))
            }

            override fun visitCallExpression(expression: KtCallExpression) {
                super.visitCallExpression(expression)
                runChecker(expression, CallExpressionChecker(expression))
            }

            override fun visitReturnExpression(expression: KtReturnExpression) {
                super.visitReturnExpression(expression)
                runChecker(expression, ReturnExpressionChecker(expression))
            }

            override fun visitNamedFunction(function: KtNamedFunction) {
                super.visitNamedFunction(function)
                if (!function.hasBlockBody() && function.hasDeclaredReturnType()) {
                    val body = function.bodyExpression ?: return
                    runChecker(body, ReturnExpressionChecker(body))
                }
            }
        }
    }

    override fun getDisplayName(): String = "Typealias safety check"
    override fun getShortName(): String = "TypealiasSafety"
    override fun getGroupDisplayName(): String = "Kotlin"
}