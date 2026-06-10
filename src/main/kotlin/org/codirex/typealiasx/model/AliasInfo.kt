package org.codirex.typealiasx.model

import org.jetbrains.kotlin.analysis.api.KaSession
import org.jetbrains.kotlin.analysis.api.types.KaClassType
import org.jetbrains.kotlin.analysis.api.types.KaType

data class AliasInfo(
    val name: String,
    val type: String,
    val isAlias: Boolean,
    val isNullable: Boolean = false,
    val typeArguments: List<AliasInfo> = emptyList()
)

fun KaSession.getTypeAliasInfo(type: KaType): AliasInfo? {
    val isNullable = type.isMarkedNullable
    val abbreviation = type.abbreviation
    val rawFullyExpanded = type.fullyExpandedType.toString()
    val cleanedFullyExpanded = rawFullyExpanded.replace(Regex("\\{.*?\\}\\s*"), "").trim()

    val typeArgs = resolveTypeArguments(type)

    return if (abbreviation != null) {
        AliasInfo(
            name = abbreviation.symbol.name?.asString() ?: "",
            type = cleanedFullyExpanded,
            isAlias = true,
            isNullable = isNullable,
            typeArguments = typeArgs
        )
    } else {
        AliasInfo(
            name = cleanedFullyExpanded,
            type = cleanedFullyExpanded,
            isAlias = false,
            isNullable = isNullable,
            typeArguments = typeArgs
        )
    }
}

private fun KaSession.resolveTypeArguments(type: KaType): List<AliasInfo> {
    val expandedType = type.fullyExpandedType
    val classType = expandedType as? KaClassType ?: return emptyList()
    val projections = classType.typeArguments
    if (projections.isEmpty()) return emptyList()

    return projections.mapNotNull { projection: org.jetbrains.kotlin.analysis.api.types.KaTypeProjection ->
        projection.type?.let { argType -> getTypeAliasInfo(argType) }
    }
}

fun KaSession.isTypealiasMismatch(expected: AliasInfo, actual: AliasInfo): Boolean {
    if (expected.type != actual.type) return false

    if (expected.isAlias && actual.isAlias) {
        if (expected.name != actual.name) return true
    }

    // Check type argument mismatches recursively (e.g., List<UserId> vs List<ProductId>)
    if (expected.typeArguments.size == actual.typeArguments.size) {
        for (i in expected.typeArguments.indices) {
            if (isTypealiasMismatch(expected.typeArguments[i], actual.typeArguments[i])) {
                return true
            }
        }
    }

    return false
}
