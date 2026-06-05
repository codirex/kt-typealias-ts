package org.codirex.typealiasx.checker

import com.intellij.codeInspection.ProblemsHolder
import org.jetbrains.kotlin.analysis.api.KaSession

interface TypealiasChecker {
    fun KaSession.check(holder: ProblemsHolder)
}