---
name: jetpack-compose-antislop
description: Build or audit Android Jetpack Compose UI with Material 3 Expressive. Use for Compose screens, themes, type scales, expressive shapes, navigation motion, scrollable bottom sheets, or reviews of generated Kotlin UI.
license: MIT
metadata:
  author: KamehamehaCoder
  repository: https://github.com/KamehamehaCoder/jetpack-compose-antislop
  version: "2.1.0"
---

# Jetpack Compose Anti-Slop

Build cohesive Android UI from the app's shared theme, spacing, shapes, and components. Use the bundled auditor to catch common problems in generated Kotlin.

## Pre-flight workflow

1. Inspect the destination module and version catalog for its resolved Material 3 version. The expressive kit targets Material 3 `1.5.0` and Compose BOM `2026.11.01` or compatible newer versions. For Material 3 `1.4.x`, use the [baseline theme and sheet](references/material3-14-fallback.md). If the version is unclear, check the resolved Gradle dependency before choosing APIs.
2. Start with the app's existing design system. Extend its tokens and shared components before introducing new ones.
3. Load the reference relevant to the change.

   | Task | Reference |
   | --- | --- |
   | Theme, dynamic color, typography, or palette swatches | [Typography and color](references/typography-and-color.md) |
   | Shape selection, concentric corners, or tonal surfaces | [Shapes and surfaces](references/shapes-and-surfaces.md) |
   | Bottom sheets, scroll, IME, or insets | [Sheets and scrolling](references/sheets-and-scrolling.md) |
   | Transitions, springs, or interaction feedback | [Motion and transitions](references/motion-and-transitions.md) |
   | Material components and icons | [Components and icons](references/components-and-icons.md) |
   | Shared spacing, lists, empty or error states | [Design system consistency](references/design-system-consistency.md) |
   | Route/Screen split, ViewModels, or state | [Clean architecture](references/clean-architecture.md) |
   | UI acceptance checks, accessibility, screenshots, or performance evidence | [Android UI review checklist](references/quality-and-verification.md) |

4. When adding the starter kit, read the module's namespace and use `python3 scripts/install_kit.py --dest <source-root> --package <namespace>.core.designsystem --material3 <resolved-version> --dry-run` from the skill directory. Review the file list, then remove `--dry-run`. Add `--with-pattern library-filters` to include the Expressive library example. When copying individual starter files, rewrite their package declarations and kit imports to match the destination.
5. Run `python3 scripts/audit_compose.py <src-dir> --fail-on-warning` using the script in this skill directory. Add `--material3 1.4.0` when auditing the baseline. Review findings in context.

## UI guardrails

- Use Material 3 components, semantic theme colors, and shared spacing. Allow content to grow with font scale, and test controls with TalkBack and touch.
- Prefer Material Symbols for interface icons. Describe standalone icon actions and mark decorative icons appropriately. Keep emoji out of UI controls and states.
- Use tonal surface roles to group content and guide focus. Give one focal element the most expressive shape and keep recurring text-bearing containers predictable.
- Put scrollable sheets behind `AppModalBottomSheet` with explicit anchors and one owner for navigation bar and IME padding. Verify overscroll and dismissal on a device.
- Read `MaterialTheme.motionScheme` in composition. Use spatial specs for geometry and effects specs for alpha and color.
- Collect Android `StateFlow` with `collectAsStateWithLifecycle()`. Keep ViewModels at the route, pass state and events to screens, and provide lazy items with stable keys and content types.

## Verification

- State the expected behavior and the evidence needed before editing an interaction. Use the [review checklist](references/quality-and-verification.md) to choose checks for the affected screen.
- Run the auditor against the changed Kotlin and review any findings.
- Build the destination app and exercise light and dark themes, font scaling, keyboard insets, and the updated interactions.
- For a new screen, include representative previews and states without depending on a live ViewModel.
- Report the checks actually run and any scenarios still awaiting device or test evidence.
