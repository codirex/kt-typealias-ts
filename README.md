# Kt-typealias-ts (Kotlin Typealias Safety) 🚀

[![Version](https://img.shields.io/badge/version-1.0.0--beta-orange)](https://github.com/codirex/kt-typealias-ts/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x%20(K2)-blue.svg?logo=kotlin)](https://kotlinlang.org)
![Platform](https://img.shields.io/badge/IntelliJ%20Platform-2025.3+-blue.svg)

**Kt-typealias-ts** is an advanced static analysis IntelliJ Platform plugin designed to enforce strict domain-driven type safety when working with Kotlin `typealias` definitions.

By default, the Kotlin compiler treats typealiases with identical underlying types as fully interchangeable (Type Interchangeability). This plugin intervenes to prevent accidental cross-assignment and context mixing between distinct domain concepts that share the same base type (e.g., passing a `ProductId` into a parameter expecting a `UserId`, where both expand to `String`).

---

## ✨ Core Features

The plugin running K2 background code analysis inspects your codebase across three essential scopes:

* **Assignment Safety (`AssignmentChecker`):** Prevents assigning a value of one specific `typealias` to a variable of another distinct `typealias`. It seamlessly allows raw primitive assignments without throwing false positives.
* **Function Call Validation (`CallExpressionChecker`):** Enforces that arguments passed into a function strictly match the precise `typealias` declared within the target function's parameters.
* **Return Type Enforcement (`ReturnExpressionChecker`):** Validates return expressions from both block-body and single-expression functions, ensuring that no mismatched typealias leaks out unexpectedly.

---

## 🛑 Code Examples

### ❌ Invalid Code (Caught by the Plugin):
```kotlin
typealias UserId = String
typealias ProductId = String

fun fetchDetails(userId: UserId) { /*...*/ }

fun main() {
    val productId: ProductId = "PROD-1002"
    
    // ❌ ERROR: Highlighted because the function strictly expects 'UserId'
    fetchDetails(productId) 
}

```

### ✅ Valid Code (Passes Inspection):

```kotlin
typealias UserId = String

fun fetchDetails(userId: UserId) { /*...*/ }

fun main() {
    val rawId: String = "USER-7789"
    val userId: UserId = "USER-1122"
    
    fetchDetails(userId) // ✅ OK: Exact typealias match
    fetchDetails(rawId)  // ✅ OK: Raw primitive transparency is fully allowed
}

```

---

## 🛠️ Requirements & K2 Mode Activation

This plugin is built on top of the modern JetBrains **Analysis API**, meaning it requires the **K2 Mode** to be enabled inside your IDE:

1. Open **Settings** (`Ctrl + Alt + S`).
2. Navigate to **Languages & Frameworks** -> **Kotlin**.
3. Toggle the checkmark to **Enable K2 Kotlin Mode**.
4. Restart your IDE.

---

## 🚀 Local Development & Execution

The project comes pre-configured with helpful run configurations for localized testing:

* **To launch a clean Sandbox IDE environment with pristine caches:**

```bash
  ./gradlew clean runIde

```

* **To verify plugin compatibility against target JetBrains platform versions:**

```bash
  ./gradlew verifyPlugin

```

---

## 📄 License

This project is maintained by the **Codirex** organization and is distributed under the MIT License.

```