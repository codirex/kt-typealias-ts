package org.codirex.typealiasx.annotations

/**
 * Marks a typealias as type-safe, enabling strict mismatch detection.
 *
 * When the plugin is configured in "opt-in" mode, only typealiases annotated
 * with @TypeSafe will be checked for mismatch violations. In "all aliases" mode
 * (default), this annotation is not required.
 *
 * Usage:
 * ```kotlin
 * @TypeSafe
 * typealias UserId = String
 *
 * @TypeSafe
 * typealias ProductId = String
 * ```
 */
@Target(AnnotationTarget.TYPEALIAS)
@Retention(AnnotationRetention.SOURCE)
annotation class TypeSafe
