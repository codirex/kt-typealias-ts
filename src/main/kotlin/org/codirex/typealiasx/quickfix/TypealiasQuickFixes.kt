package org.codirex.typealiasx.quickfix

import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.openapi.project.Project
import com.intellij.psi.util.PsiTreeUtil
import org.jetbrains.kotlin.psi.*

/**
 * Quick-fix that suggests changing the variable's declared type to match the assigned value.
 * Example: `val x: UserId = productId` → `val x: ProductId = productId`
 */
class ChangeVariableTypeFix(
    private val targetTypeName: String
) : LocalQuickFix {

    override fun getName(): String = "Change variable type to '$targetTypeName'"

    override fun getFamilyName(): String = "Typealias safety fixes"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val element = descriptor.psiElement
        val property = PsiTreeUtil.getParentOfType(element, KtProperty::class.java) ?: return
        val typeReference = property.typeReference ?: return

        val factory = KtPsiFactory(project)
        val newTypeRef = factory.createType(targetTypeName)
        typeReference.replace(newTypeRef)
    }
}

/**
 * Quick-fix that adds @Suppress("TypealiasSafety") to the containing statement.
 */
class SuppressTypealiasCheckFix : LocalQuickFix {

    override fun getName(): String = "Suppress 'TypealiasSafety' for this statement"

    override fun getFamilyName(): String = "Typealias safety fixes"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val element = descriptor.psiElement
        val containingStatement = PsiTreeUtil.getParentOfType(
            element,
            KtProperty::class.java,
            KtNamedFunction::class.java,
            KtExpression::class.java
        ) ?: return

        val factory = KtPsiFactory(project)

        when (containingStatement) {
            is KtProperty -> {
                val annotation = factory.createAnnotationEntry("@Suppress(\"TypealiasSafety\")")
                containingStatement.addAnnotationEntry(annotation)
            }
            is KtNamedFunction -> {
                val annotation = factory.createAnnotationEntry("@Suppress(\"TypealiasSafety\")")
                containingStatement.addAnnotationEntry(annotation)
            }
            else -> {
                // For expressions, wrap in a suppression comment
                val comment = factory.createComment("// @Suppress(\"TypealiasSafety\")")
                containingStatement.parent.addBefore(comment, containingStatement)
                containingStatement.parent.addBefore(factory.createNewLine(), containingStatement)
            }
        }
    }
}

/**
 * Quick-fix that wraps a raw expression with an explicit type constructor-style cast.
 * Example: `productId` → `UserId(productId)` — informational only, may not always compile.
 */
class WrapWithTypeAliasFix(
    private val targetTypeName: String
) : LocalQuickFix {

    override fun getName(): String = "Wrap with '$targetTypeName(...)' (unsafe conversion)"

    override fun getFamilyName(): String = "Typealias safety fixes"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val element = descriptor.psiElement as? KtExpression ?: return
        val factory = KtPsiFactory(project)
        val wrapped = factory.createExpression("$targetTypeName(${element.text})")
        element.replace(wrapped)
    }
}
