# Kt-typealias-ts Changelog

## [1.0.0-beta] - 2026-06-05

### Added
- Initial beta release for strict Kotlin `typealias` safety inspection supported by **K2 Kotlin Mode** (`KaSession`).
- Added `AssignmentChecker` to detect typealias mismatches during property initializations, default parameters, and binary assignments (`=`).
- Added `CallExpressionChecker` to enforce typealias safety during function calls, ensuring arguments strictly match declared parameter aliases.
- Added `ReturnExpressionChecker` to validate function return values against declared typealias return types for both block-body and single-expression functions.
- Implemented primitive-to-alias transparency, allowing standard raw primitives (like `kotlin.String`) to be assigned safely without triggering false mismatch diagnostics.

### Fixed
- Fixed an evaluation bug where `fullyExpandedType` contextual representation (`{Alias=} type`) caused identical base types to misalign during inspection checks.