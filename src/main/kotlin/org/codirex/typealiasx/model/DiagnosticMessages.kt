package org.codirex.typealiasx.model

object DiagnosticMessages {

    fun assignmentMismatch(expected: AliasInfo, actual: AliasInfo): String {
        return buildString {
            append("Typealias mismatch: cannot assign '${actual.name}' to '${expected.name}'.")
            appendExpandedHint(expected, actual)
        }
    }

    fun argumentMismatch(expected: AliasInfo, actual: AliasInfo): String {
        return buildString {
            append("Typealias argument mismatch: expected '${expected.name}' but got '${actual.name}'.")
            appendExpandedHint(expected, actual)
        }
    }

    fun returnMismatch(expected: AliasInfo, actual: AliasInfo): String {
        return buildString {
            append("Typealias return mismatch: function expects '${expected.name}' but returns '${actual.name}'.")
            appendExpandedHint(expected, actual)
        }
    }

    fun equalityMismatch(left: AliasInfo, right: AliasInfo): String {
        return buildString {
            append("Typealias comparison mismatch: comparing '${left.name}' with '${right.name}'.")
            appendExpandedHint(left, right)
        }
    }

    fun branchMismatch(expected: AliasInfo, actual: AliasInfo): String {
        return buildString {
            append("Typealias branch mismatch: expected '${expected.name}' but branch yields '${actual.name}'.")
            appendExpandedHint(expected, actual)
        }
    }

    fun delegationMismatch(expected: AliasInfo, actual: AliasInfo): String {
        return buildString {
            append("Typealias delegation mismatch: property expects '${expected.name}' but delegate provides '${actual.name}'.")
            appendExpandedHint(expected, actual)
        }
    }

    fun lambdaReturnMismatch(expected: AliasInfo, actual: AliasInfo): String {
        return buildString {
            append("Typealias lambda return mismatch: expected '${expected.name}' but lambda returns '${actual.name}'.")
            appendExpandedHint(expected, actual)
        }
    }

    private fun StringBuilder.appendExpandedHint(expected: AliasInfo, actual: AliasInfo) {
        if (expected.typeArguments.isNotEmpty() || actual.typeArguments.isNotEmpty()) {
            append(" (element type mismatch)")
        } else {
            append(" Both expand to '${expected.type}'.")
        }
    }
}
