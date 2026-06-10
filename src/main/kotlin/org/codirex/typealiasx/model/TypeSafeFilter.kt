package org.codirex.typealiasx.model

import org.jetbrains.kotlin.analysis.api.KaSession
import org.jetbrains.kotlin.analysis.api.types.KaType
import org.codirex.typealiasx.settings.TypealiasSafetySettings

private const val TYPE_SAFE_ANNOTATION_FQN = "org.codirex.typealiasx.annotations.TypeSafe"

/**
 * Determines whether the given type's alias should be inspected based on the current settings.
 *
 * In ALL_ALIASES mode, always returns true.
 * In ONLY_ANNOTATED mode, returns true only if the typealias declaration is annotated with @TypeSafe.
 */
fun KaSession.shouldInspectAlias(type: KaType): Boolean {
    val settings = TypealiasSafetySettings.getInstance()
    if (settings.state.mode == TypealiasSafetySettings.InspectionMode.ALL_ALIASES) return true

    val abbreviation = type.abbreviation ?: return false
    val typeAliasSymbol = abbreviation.symbol

    return typeAliasSymbol.annotations.any { annotation ->
        annotation.classId?.asFqNameString() == TYPE_SAFE_ANNOTATION_FQN
    }
}
