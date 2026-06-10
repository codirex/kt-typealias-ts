# Kt-typealias-ts (Kotlin Typealias Safety)

[![Version](https://img.shields.io/badge/version-2.0.0-green)](https://github.com/codirex/kt-typealias-ts/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x%20(K2)-blue.svg?logo=kotlin)](https://kotlinlang.org)
![Platform](https://img.shields.io/badge/IntelliJ%20Platform-2025.3+-blue.svg)

**Kt-typealias-ts** is an advanced static analysis IntelliJ Platform plugin designed to enforce strict domain-driven type safety when working with Kotlin `typealias` definitions.

By default, the Kotlin compiler treats typealiases with identical underlying types as fully interchangeable (Type Interchangeability). This plugin intervenes to prevent accidental cross-assignment and context mixing between distinct domain concepts that share the same base type (e.g., passing a `ProductId` into a parameter expecting a `UserId`, where both expand to `String`).

---

## Core Features

The plugin runs K2 background code analysis and inspects your codebase across these scopes:

| Checker | Description |
|---------|-------------|
| **AssignmentChecker** | Prevents assigning a value of one `typealias` to a variable of another distinct `typealias` |
| **CallExpressionChecker** | Enforces that function arguments strictly match declared parameter aliases |
| **ReturnExpressionChecker** | Validates return expressions against declared return type aliases |
| **EqualityChecker** | Warns when comparing values of different typealiases (`userId == productId`) |
| **LambdaReturnChecker** | Validates lambda body return types against expected type context |
| **BranchExpressionChecker** | Ensures all `when`/`if` branches yield consistent typealiases |
| **DelegationChecker** | Checks `by lazy { ... }` and delegate providers for type consistency |

### Additional Capabilities

- **Nullable Alias Handling** — Properly detects `UserId?` vs `ProductId?` mismatches
- **Generic Type Alias Support** — Recursive type argument checking (`List<UserId>` vs `List<ProductId>`)
- **Quick-Fix Actions** — IDE suggestions to fix mismatches (change type, suppress, wrap)
- **Opt-in `@TypeSafe` Mode** — Only inspect annotated aliases when configured
- **Configurable Settings** — Enable/disable individual checkers from IDE settings

---

## Code Examples

### Assignment Safety

```kotlin
typealias UserId = String
typealias ProductId = String

val productId: ProductId = "PROD-1002"
val userId: UserId = productId // ERROR: cannot assign 'ProductId' to 'UserId'

val rawId: String = "USER-7789"
val userId2: UserId = rawId // OK: raw primitive transparency
```

### Function Call Validation

```kotlin
fun fetchDetails(userId: UserId) { /*...*/ }

val productId: ProductId = "PROD-1002"
fetchDetails(productId) // ERROR: expected 'UserId' but got 'ProductId'
fetchDetails("raw-id")  // OK: raw primitive allowed
```

### Equality/Comparison Warnings

```kotlin
val userId: UserId = "USER-1"
val productId: ProductId = "PROD-1"

if (userId == productId) { } // WARNING: comparing 'UserId' with 'ProductId'
```

### When/If Branch Checking

```kotlin
val id: UserId = when(condition) {
    true -> userId       // OK
    false -> productId   // ERROR: expected 'UserId' but branch yields 'ProductId'
}
```

### Lambda Return Checking

```kotlin
fun process(provider: () -> UserId) { /*...*/ }

process { productId } // ERROR: expected 'UserId' but lambda returns 'ProductId'
```

### Property Delegation

```kotlin
val userId: UserId by lazy { productId } // ERROR: property expects 'UserId' but delegate provides 'ProductId'
```

### Generic/Collection Aliases

```kotlin
typealias UserIds = List<UserId>
typealias ProductIds = List<ProductId>

val productIds: ProductIds = listOf("PROD-1")
val userIds: UserIds = productIds // ERROR: element type mismatch
```

### Nullable Aliases

```kotlin
val productId: ProductId? = "PROD-1"
val userId: UserId? = productId // ERROR: cannot assign 'ProductId' to 'UserId'
```

---

## Opt-in Mode with `@TypeSafe`

By default, the plugin checks **all** typealiases. You can switch to opt-in mode where only annotated aliases are enforced:

```kotlin
import org.codirex.typealiasx.annotations.TypeSafe

@TypeSafe
typealias UserId = String

@TypeSafe
typealias ProductId = String

// Non-annotated aliases are ignored in opt-in mode
typealias Label = String
```

Configure the mode in **Settings > Tools > Typealias Safety**.

---

## Quick-Fix Actions

When a mismatch is detected, the IDE offers these quick-fixes:

| Quick-Fix | Action |
|-----------|--------|
| **Change variable type** | Changes the target variable's declared type to match the source |
| **Suppress for statement** | Adds `@Suppress("TypealiasSafety")` to the containing declaration |
| **Wrap with type alias** | Wraps the expression in a constructor-style call (unsafe conversion) |

---

## Settings

Navigate to **Settings > Tools > Typealias Safety** to configure:

- **Inspection Mode**: "All aliases" (default) or "Only @TypeSafe annotated"
- **Checker Toggles**: Enable/disable each checker independently

---

## Requirements & K2 Mode Activation

This plugin requires **K2 Mode** to be enabled:

1. Open **Settings** (`Ctrl + Alt + S`).
2. Navigate to **Languages & Frameworks** > **Kotlin**.
3. Toggle **Enable K2 Kotlin Mode**.
4. Restart your IDE.

---

## Local Development & Execution

```bash
# Launch a clean Sandbox IDE
./gradlew clean runIde

# Verify plugin compatibility
./gradlew verifyPlugin
```

---

## Suppression

Use standard Kotlin suppression to silence specific warnings:

```kotlin
@Suppress("TypealiasSafety")
val userId: UserId = productId // suppressed
```

Works at statement, function, and class level.

---

## License

This project is maintained by the **Codirex** organization and is distributed under the MIT License.
