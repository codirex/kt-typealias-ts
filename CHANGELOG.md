# Kt-typealias-ts Changelog

## Unreleased

## 2.0.0

### Added

- **EqualityChecker**: Warns when comparing values of different typealiases (`==`, `!=`, `===`, `!==`).
- **LambdaReturnChecker**: Validates lambda body implicit and explicit return types against expected type context.
- **BranchExpressionChecker**: Ensures all `when`/`if` branches yield consistent typealiases when used as value expressions.
- **DelegationChecker**: Checks `by lazy { ... }` and delegate providers for typealias consistency.
- **Nullable alias handling**: Properly unwraps nullability so `UserId?` vs `ProductId?` is still detected as a mismatch.
- **Generic/collection alias support**: Recursive type argument checking (e.g., `List<UserId>` vs `List<ProductId>`).
- **Quick-fix actions**: IDE suggestions including "Change variable type", "Suppress for statement", and "Wrap with type alias".
- **`@TypeSafe` annotation**: Opt-in mode where only annotated typealiases are inspected.
- **Settings panel**: Configurable inspection mode and per-checker enable/disable toggles (Settings > Tools > Typealias Safety).
- **DiagnosticMessages utility**: Enhanced error messages that include expanded type information.
- **Opt-in filter**: `shouldInspectAlias()` respects settings mode and annotation presence.

### Changed

- `AliasInfo` model now includes `isNullable` and `typeArguments` fields for richer type representation.
- `isTypealiasMismatch()` now recursively checks type arguments for generic alias mismatches.
- All checkers now produce enhanced diagnostic messages via `DiagnosticMessages` utility.
- All checkers respect the opt-in annotation filter via `shouldInspectAlias()`.
- `TypealiasSafetyInspection` now routes to all new checkers with settings-based enable/disable support.
- Plugin description updated to reflect all new capabilities.
- `plugin.xml` registers `applicationService` and `applicationConfigurable` for settings.

## 1.0.0-beta - 2026-06-05

### Added

- Initial beta release for strict Kotlin `typealias` safety inspection supported by **K2 Kotlin Mode** (`KaSession`).
- Added `AssignmentChecker` to detect typealias mismatches during property initializations, default parameters, and binary assignments (`=`).
- Added `CallExpressionChecker` to enforce typealias safety during function calls, ensuring arguments strictly match declared parameter aliases.
- Added `ReturnExpressionChecker` to validate function return values against declared typealias return types for both block-body and single-expression functions.
- Implemented primitive-to-alias transparency, allowing standard raw primitives (like `kotlin.String`) to be assigned safely without triggering false mismatch diagnostics.

### Fixed

- Fixed an evaluation bug where `fullyExpandedType` contextual representation (`{Alias=} type`) caused identical base types to misalign during inspection checks.
