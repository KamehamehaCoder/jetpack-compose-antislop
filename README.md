<picture>
  <source media="(prefers-color-scheme: dark)" srcset="./docs/banner-dark.svg">
  <source media="(prefers-color-scheme: light)" srcset="./docs/banner-light.svg">
  <img alt="" src="./docs/banner-light.svg" width="1280">
</picture>

# Jetpack Compose Anti-Slop

**Give your coding agent a design system for Jetpack Compose.** Get a Material 3 Expressive starter kit, practical Android UI guidance, and a zero-dependency Python auditor for reviewing the code it generates.

[Quick start](#quick-start) · [Compose Studio](#try-compose-studio) · [Auditor](#see-the-auditor-work) · [Design kit](#design-kit) · [Review checklist](skills/jetpack-compose-antislop/references/quality-and-verification.md)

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

Use **Download raw file** on the [playground file](docs/compose-studio.html) to run it offline. The CSS frame uses the [Pixel 9 display proportions](https://support.google.com/pixelphone/answer/7158570).

To run it on GitHub, create a codespace and open the forwarded **Compose Studio** port. Codespaces usage applies. [Open in GitHub Codespaces](https://codespaces.new/KamehamehaCoder/jetpack-compose-antislop/tree/main)

## See the auditor work

The same screen's [before](examples/audit/Before.kt) and [after](examples/audit/After.kt) source demonstrate a Material 2 import and an emoji in UI text. The animation records output from the included CLI against those two files.

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="./docs/audit-demo.png">
  <img alt="Auditor output. Before.kt triggers M2_IMPORT and UI_EMOJI_BANNED. After.kt passes with zero findings." src="./docs/audit-demo.gif" width="960">
</picture>

Run it on your own Kotlin source. The auditor requires Python 3.8 or newer.

```sh
python3 skills/jetpack-compose-antislop/scripts/audit_compose.py app/src/main/java
python3 skills/jetpack-compose-antislop/scripts/audit_compose.py app/src/main/java --json --fail-on-warning
```

The auditor checks Material API migrations, sheet insets and nested scroll, ViewModels in `*Screen.kt`, data-layer imports in composables, fixed-height text controls, and excessive expressive shape use. By default, errors return exit code `1`. `--fail-on-warning` makes warnings fail CI as well.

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
