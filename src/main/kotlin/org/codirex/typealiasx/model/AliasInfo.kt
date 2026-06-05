package org.codirex.typealiasx.model

import org.jetbrains.kotlin.analysis.api.KaSession
import org.jetbrains.kotlin.analysis.api.types.KaType

data class AliasInfo(
    val name: String,
    val type: String,
    val isAlias: Boolean
)

fun KaSession.getTypeAliasInfo(type: KaType): AliasInfo? {
    val abbreviation = type.abbreviation
    val rawFullyExpanded = type.fullyExpandedType.toString()
    val cleanedFullyExpanded = rawFullyExpanded.replace(Regex("\\{.*?\\}\\s*"), "").trim()

    return if (abbreviation != null) {
        AliasInfo(
            name = abbreviation.symbol.name?.asString() ?: "",
            type = cleanedFullyExpanded,
            isAlias = true
        )
    } else {
        AliasInfo(
            name = cleanedFullyExpanded,
            type = cleanedFullyExpanded,
            isAlias = false
        )
    }
}

fun KaSession.isTypealiasMismatch(expected: AliasInfo, actual: AliasInfo): Boolean {
    if (expected.type != actual.type) return false

    if (expected.isAlias && actual.isAlias) {
        return expected.name != actual.name
    }

    return false
}