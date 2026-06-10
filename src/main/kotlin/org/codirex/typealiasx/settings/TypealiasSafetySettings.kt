package org.codirex.typealiasx.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@State(
    name = "TypealiasSafetySettings",
    storages = [Storage("typealias-safety.xml")]
)
class TypealiasSafetySettings : PersistentStateComponent<TypealiasSafetySettings.State> {

    data class State(
        var mode: InspectionMode = InspectionMode.ALL_ALIASES,
        var enableAssignmentChecker: Boolean = true,
        var enableCallChecker: Boolean = true,
        var enableReturnChecker: Boolean = true,
        var enableEqualityChecker: Boolean = true,
        var enableLambdaChecker: Boolean = true,
        var enableBranchChecker: Boolean = true,
        var enableDelegationChecker: Boolean = true
    )

    enum class InspectionMode {
        ALL_ALIASES,
        ONLY_ANNOTATED
    }

    private var state = State()

    override fun getState(): State = state

    override fun loadState(state: State) {
        this.state = state
    }

    companion object {
        fun getInstance(): TypealiasSafetySettings {
            return ApplicationManager.getApplication().getService(TypealiasSafetySettings::class.java)
        }
    }
}
