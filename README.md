<picture>
  <source media="(prefers-color-scheme: dark)" srcset="./docs/banner-dark.svg">
  <source media="(prefers-color-scheme: light)" srcset="./docs/banner-light.svg">
  <img alt="" src="./docs/banner-light.svg" width="1280">
</picture>

# Jetpack Compose Anti-Slop

**Give your coding agent a design system for Jetpack Compose.** Get a Material 3 Expressive starter kit, practical Android UI guidance, and a zero-dependency Python auditor for reviewing the code it generates.

[Try the playground](#try-compose-studio) · [Quick start](#quick-start) · [See the auditor work](#see-the-auditor-work) · [Design kit](#design-kit) · [Review checklist](skills/jetpack-compose-antislop/references/quality-and-verification.md)

## Try Compose Studio

Play built-in tracks or files from your device in **Vesper**. Use the waveform to seek, edit Up next, and try shuffle, repeat, volume, or favorites. Write and search saved notes in **Daybook**, or scale ingredients, check off steps, and run a cooking timer in **Mise**.

The three browser apps use code-drawn visuals. Switch palettes, appearance, typography, shapes, and text size up to 200%, or use the **Motion** setting to preview animations. Copy a Kotlin theme preset when you find a combination you want to use in Compose.

[Open a private live preview in GitHub Codespaces](https://codespaces.new/KamehamehaCoder/jetpack-compose-antislop-next/tree/main). Create a codespace on this branch and open the forwarded **Compose Studio** port. Codespaces usage applies.

To run it offline, use **Download raw file** on the [playground file](docs/compose-studio.html) and open the HTML in a browser. The frame uses the [Pixel 9 display proportions](https://support.google.com/pixelphone/answer/7158570) and the screens simulate UI behavior in the browser.

## Quick start

From your Android project, install the skill with the [Skills CLI](https://github.com/vercel-labs/skills). It works with agents including Codex, Claude Code, Cursor, Antigravity, and Gemini CLI.

```sh
npx skills add https://github.com/KamehamehaCoder/jetpack-compose-antislop-next/tree/main/skills/jetpack-compose-antislop
```

For private repositories, the CLI uses your configured GitHub credentials. You can also copy [`skills/jetpack-compose-antislop/`](skills/jetpack-compose-antislop) into your agent's project skill directory, such as `.agents/skills/` for Codex or `.claude/skills/` for Claude Code.

Try it on a screen with a concrete task:

> Build a Compose settings screen with grouped rows, a theme picker, and a filter sheet. Use the shared design kit and audit the changed Kotlin files before handing it back.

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
