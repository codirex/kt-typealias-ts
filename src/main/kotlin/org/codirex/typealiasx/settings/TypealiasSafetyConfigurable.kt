package org.codirex.typealiasx.settings

import com.intellij.openapi.options.Configurable
import javax.swing.*

class TypealiasSafetyConfigurable : Configurable {

    private var panel: JPanel? = null
    private var modeComboBox: JComboBox<TypealiasSafetySettings.InspectionMode>? = null
    private var assignmentCheckBox: JCheckBox? = null
    private var callCheckBox: JCheckBox? = null
    private var returnCheckBox: JCheckBox? = null
    private var equalityCheckBox: JCheckBox? = null
    private var lambdaCheckBox: JCheckBox? = null
    private var branchCheckBox: JCheckBox? = null
    private var delegationCheckBox: JCheckBox? = null

    override fun getDisplayName(): String = "Typealias Safety"

    override fun createComponent(): JComponent {
        panel = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)

            // Mode selection
            val modePanel = JPanel().apply {
                layout = BoxLayout(this, BoxLayout.X_AXIS)
                add(JLabel("Inspection mode: "))
                modeComboBox = JComboBox(TypealiasSafetySettings.InspectionMode.entries.toTypedArray()).also { add(it) }
                add(Box.createHorizontalGlue())
            }
            add(modePanel)
            add(Box.createVerticalStrut(12))

            // Checker toggles
            add(JLabel("Enabled checkers:"))
            add(Box.createVerticalStrut(4))

            assignmentCheckBox = JCheckBox("Assignment checker").also { add(it) }
            callCheckBox = JCheckBox("Function call argument checker").also { add(it) }
            returnCheckBox = JCheckBox("Return expression checker").also { add(it) }
            equalityCheckBox = JCheckBox("Equality/comparison checker").also { add(it) }
            lambdaCheckBox = JCheckBox("Lambda return checker").also { add(it) }
            branchCheckBox = JCheckBox("When/if branch checker").also { add(it) }
            delegationCheckBox = JCheckBox("Property delegation checker").also { add(it) }

            add(Box.createVerticalGlue())
        }

        reset()
        return panel!!
    }

    override fun isModified(): Boolean {
        val settings = TypealiasSafetySettings.getInstance().state
        return modeComboBox?.selectedItem != settings.mode ||
                assignmentCheckBox?.isSelected != settings.enableAssignmentChecker ||
                callCheckBox?.isSelected != settings.enableCallChecker ||
                returnCheckBox?.isSelected != settings.enableReturnChecker ||
                equalityCheckBox?.isSelected != settings.enableEqualityChecker ||
                lambdaCheckBox?.isSelected != settings.enableLambdaChecker ||
                branchCheckBox?.isSelected != settings.enableBranchChecker ||
                delegationCheckBox?.isSelected != settings.enableDelegationChecker
    }

    override fun apply() {
        val settings = TypealiasSafetySettings.getInstance()
        settings.loadState(
            TypealiasSafetySettings.State(
                mode = modeComboBox?.selectedItem as? TypealiasSafetySettings.InspectionMode
                    ?: TypealiasSafetySettings.InspectionMode.ALL_ALIASES,
                enableAssignmentChecker = assignmentCheckBox?.isSelected ?: true,
                enableCallChecker = callCheckBox?.isSelected ?: true,
                enableReturnChecker = returnCheckBox?.isSelected ?: true,
                enableEqualityChecker = equalityCheckBox?.isSelected ?: true,
                enableLambdaChecker = lambdaCheckBox?.isSelected ?: true,
                enableBranchChecker = branchCheckBox?.isSelected ?: true,
                enableDelegationChecker = delegationCheckBox?.isSelected ?: true
            )
        )
    }

    override fun reset() {
        val settings = TypealiasSafetySettings.getInstance().state
        modeComboBox?.selectedItem = settings.mode
        assignmentCheckBox?.isSelected = settings.enableAssignmentChecker
        callCheckBox?.isSelected = settings.enableCallChecker
        returnCheckBox?.isSelected = settings.enableReturnChecker
        equalityCheckBox?.isSelected = settings.enableEqualityChecker
        lambdaCheckBox?.isSelected = settings.enableLambdaChecker
        branchCheckBox?.isSelected = settings.enableBranchChecker
        delegationCheckBox?.isSelected = settings.enableDelegationChecker
    }
}
