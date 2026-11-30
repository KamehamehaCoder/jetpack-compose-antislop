<picture>
  <source media="(prefers-color-scheme: dark)" srcset="./docs/banner-dark.svg">
  <source media="(prefers-color-scheme: light)" srcset="./docs/banner-light.svg">
  <img alt="" src="./docs/banner-light.svg" width="1280">
</picture>

# Jetpack Compose Anti-Slop

**Give your coding agent a design system for Jetpack Compose.** Get a Material 3 Expressive starter kit, practical Android UI guidance, and a zero-dependency Python auditor for reviewing the code it generates.

[Quick start](#quick-start) · [Compose Studio](#try-compose-studio) · [Android catalog](#run-the-android-catalog) · [Auditor](#see-the-auditor-work) · [Design kit](#design-kit)

## Quick start

From your Android project, install the skill with the Skills CLI. The CLI requires Node.js 22.20 or later and supports agents including Codex, Claude Code, Cursor, Antigravity, and Gemini CLI. [Skills CLI documentation](https://github.com/vercel-labs/skills#install-a-skill)

```sh
npx skills add KamehamehaCoder/jetpack-compose-antislop --skill jetpack-compose-antislop
```

You can also copy [`skills/jetpack-compose-antislop/`](skills/jetpack-compose-antislop) into your agent's project skill directory, such as `.agents/skills/` for Codex or `.claude/skills/` for Claude Code.

Try this prompt in your Android project.

> Build a Compose settings screen with grouped rows, a theme picker, and a filter sheet. Use the shared design kit and audit the changed Kotlin files before handing it back.

## Try Compose Studio

Play music in **Vesper**, write and search notes in **Daybook**, or scale a recipe and run a timer in **Mise**. The standalone browser playground lets you change the palette, appearance, typography, shape, and text size, then copy a Kotlin theme preset.

**[Open Compose Studio](https://kamehamehacoder.github.io/jetpack-compose-antislop/compose-studio.html)** · [Browse the standalone HTML](docs/compose-studio.html)

## Run the Android catalog

Open [`android/`](android) in Android Studio or build it with JDK 17 and Android SDK 37.1. The catalog uses the shipped Kotlin sources directly. Try a palette, switch appearances, and open the library filter sheet.

```sh
cd android
./gradlew :catalog:assembleExpressiveDebug :catalog:assembleBaselineDebug
```

On Windows, use `gradlew.bat`. Choose `expressiveDebug` to run the nine-file kit or `baselineDebug` to run the Material 3 1.4 theme and sheet. The [Android CI workflow](.github/workflows/android-catalog.yml) exercises applying and dismissing filters in light and dark appearances at standard and 200% font scale.

## See the auditor work

Compare the same library filter flow [before](examples/audit/Before.kt) and [after](examples/audit/After.kt). The auditor finds a Material 2 import, a fixed-height button, and a sheet that bypasses the shared inset and scroll handling. The revised screen uses Material 3 typography, a control that can grow, and the shared sheet.

```sh
python3 skills/jetpack-compose-antislop/scripts/audit_compose.py examples/audit/Before.kt
python3 skills/jetpack-compose-antislop/scripts/audit_compose.py examples/audit/After.kt --fail-on-warning
```

The first command exits with two errors and one warning. The second passes with zero findings.

Run it on your own Kotlin source. The auditor requires Python 3.8 or newer.

```sh
python3 skills/jetpack-compose-antislop/scripts/audit_compose.py app/src/main/java
python3 skills/jetpack-compose-antislop/scripts/audit_compose.py app/src/main/java --json --fail-on-warning
```

The auditor checks Material API migrations, sheet insets and nested scroll, ViewModels in `*Screen.kt`, data-layer imports in composables, fixed-height text controls, and excessive expressive shape use. By default, errors return exit code `1`. `--fail-on-warning` makes warnings fail CI as well.

### Add it to a GitHub Actions workflow

Run this step after checking out your Android repository. Pin a reviewed commit SHA for production workflows.

```yaml
- uses: KamehamehaCoder/jetpack-compose-antislop@main
  with:
    path: app/src/main
    fail-on-warning: 'true'
```

The action reports file and line annotations. Set `material3: '1.4.0'` for the baseline. When a finding has a deliberate exception, put `// antislop-ignore: RULE_ID -- reason` on its line or directly above it. Malformed suppressions are errors, and unused suppressions are warnings.

## Design kit

The [nine starter files](skills/jetpack-compose-antislop/assets/designsystem) target [Material 3 1.5.0](https://developer.android.com/jetpack/androidx/releases/compose-material3#1.5.0) or [Compose BOM 2026.11.01](https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler), or newer compatible versions. Copy what you need into `core/designsystem/` in your app. Replace `package core.designsystem` with `<namespace>.core.designsystem` using the namespace from the destination module's `build.gradle.kts`.

| Starter file | Use it for |
| --- | --- |
| `AppPalette.kt` | Five light/dark editorial palettes, tonal surfaces, and optional Android Dynamic Color |
| `AppThemeSwatchPicker.kt` | Three-tone palette swatches with radio selection semantics |
| `AppTypographyPresets.kt` | Editorial Serif, Google Flex, and Neo-Geometric scales with font hooks and tabular numerals |
| `AppExpressiveHero.kt` | Concentric hero cards, focal shapes, and a spring-driven toggle |
| `AppSpacing.kt` | Shared spacing tokens from 2 to 32 dp |
| `AppModalBottomSheet.kt` | A shared sheet with explicit anchors, system insets, and an upward overscroll guard |
| `AppGroupedList.kt` | Tonal, segmented list sections with scalable rows |
| `AppStateViews.kt` | Shared empty and error views with Material Symbols |
| `AppNavigationTransitions.kt` | Shared-axis and fade-through transitions built from the theme's motion scheme |

Start with `AppExpressiveTheme` for a new app, or use the components with your existing expressive theme. The typography presets use system fallbacks until you provide your own licensed font resources.

For existing apps on Material 3 1.4, use the [baseline theme and sheet](skills/jetpack-compose-antislop/references/material3-14-fallback.md).

For the design rationale behind the palette, typography, and shape choices, see the [design notes](docs/design-notes.md). Integration guidance for individual tasks lives in the [skill references](skills/jetpack-compose-antislop/references).

## Review a screen

Use the [Android UI review checklist](skills/jetpack-compose-antislop/references/quality-and-verification.md) to turn visual intent into evidence you can review. It links to Android's guidance for state, adaptive layouts, accessibility, screenshot tests, and measuring performance.

<details>
<summary>Show a sample acceptance check</summary>

The filter sheet keeps its selected filter after recreation, dismisses with Back, and keeps both actions reachable at 200% font scale with the keyboard open. Run the strict audit, build the app, verify the filter behavior, and attach light and dark captures from the same device configuration.

</details>

## Contributing

Run the unit tests and strict audit before submitting a change. The Python tests exercise the CLI, its exit codes, and the Kotlin fixtures. Use your app's Android build and previews to verify runtime behavior.

```sh
python3 -m unittest discover -s tests -v
python3 skills/jetpack-compose-antislop/scripts/audit_compose.py skills/jetpack-compose-antislop/assets/designsystem --fail-on-warning
```

Licensed under [MIT](LICENSE).
