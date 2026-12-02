<picture>
  <source media="(prefers-color-scheme: dark)" srcset="./docs/banner-dark.svg">
  <source media="(prefers-color-scheme: light)" srcset="./docs/banner-light.svg">
  <img alt="" src="./docs/banner-light.svg" width="1280">
</picture>

# Jetpack Compose Anti-Slop

**Catch Jetpack Compose UI problems before review.** Audit Kotlin in your browser or CI, then build with a Material 3 Expressive starter kit and coding-agent skill.

Try the library example. [Before.kt](https://kamehamehacoder.github.io/jetpack-compose-antislop/audit.html?example=before) flags a Material 2 import, a fixed-height button, and a scrollable bottom sheet that needs review. [After.kt](https://kamehamehacoder.github.io/jetpack-compose-antislop/audit.html?example=after) clears all three. Each finding opens its exact source line.

[Try Compose Studio](https://kamehamehacoder.github.io/jetpack-compose-antislop/compose-studio.html) · [Quick start](#quick-start) · [Install the Kotlin kit](#install-the-kotlin-kit) · [Release notes](CHANGELOG.md)

## Quick start

From the root of your Android project, install the skill with Node.js 22.20 or later.

```sh
npx skills add KamehamehaCoder/jetpack-compose-antislop --skill jetpack-compose-antislop
```

Ask your agent to build and audit a screen.

> Build a Compose settings screen with grouped rows, a theme picker, and a filter sheet. Use the shared design kit and audit the changed Kotlin files before handing it back.

The [before-and-after example](#see-the-auditor-work) shows what the auditor reports. Use the [pinned workflow](#add-it-to-a-github-actions-workflow) to run the same audit on pull requests.

You can also copy [`skills/jetpack-compose-antislop/`](skills/jetpack-compose-antislop) into your agent's project skill directory, such as `.agents/skills/` for Codex or `.claude/skills/`. [Skills CLI documentation](https://github.com/vercel-labs/skills#install-a-skill)

## Install the Kotlin kit

Use the [installer](skills/jetpack-compose-antislop/scripts/install_kit.py) with Python 3.8 or newer in an existing Compose-enabled Android app. Check the app module's resolved Material 3 dependency with Gradle. Replace `:app` if your module has a different name.

```sh
./gradlew :app:dependencyInsight --dependency androidx.compose.material3:material3 --configuration debugCompileClasspath
```

From your Android project, use the installer from the installed skill or a clone of this repo. This command assumes the clone is beside your Android project, uses the module's namespace for the package, and previews the files it would add.

```sh
python3 ../jetpack-compose-antislop/skills/jetpack-compose-antislop/scripts/install_kit.py \
  --dest app/src/main/java --package dev.composeantislop.catalog.core.designsystem \
  --material3 1.5.0 --with-pattern library-filters --dry-run
```

Set `--dest` to your module's Kotlin source root and replace `dev.composeantislop.catalog` with your module's namespace. Remove `--dry-run` to install. The installer rewrites package declarations and kit imports, keeps identical files, and lists any conflicting files before it writes. For Material 3 1.4, pass the resolved 1.4 version and omit `--with-pattern`.

The Expressive kit includes [an example using the theme and Library Filters](android/kit-smoke/src/expressive/kotlin/dev/composeantislop/kitsmoke/InstalledKit.kt). The baseline has [a theme and bottom-sheet example](android/kit-smoke/src/baseline/kotlin/dev/composeantislop/kitsmoke/InstalledKit.kt). Adjust the imports to match your chosen package. The [Android workflow](.github/workflows/android-catalog.yml) installs, audits, and compiles both examples in a separate module.

## Try Compose Studio

Studio opens on **Compare**. Try the same library filters in two designs and tap **Try 200% text** to see how the redesigned sheet adapts. **Copy Kotlin** gives you the pattern that runs in the Android catalog.

[Open Compose Studio](https://kamehamehacoder.github.io/jetpack-compose-antislop/compose-studio.html) · [Read the Kotlin pattern](skills/jetpack-compose-antislop/assets/patterns/LibraryFiltersPattern.kt)

Play and queue music in **Vesper**, write and search notes in **Daybook**, or scale a recipe and run a timer in **Mise**. Try the phone preview or the wider canvas and adjust the palette, text size, and motion. Vesper ships with [Creative Commons vocal recordings](docs/studio-audio/credits.html) and plays audio files you add from your device.

## Run the Android catalog

Open [`android/`](android) in Android Studio or build it with JDK 17 and Android SDK 37.1. The catalog uses the shipped Kotlin sources directly. Try a palette, switch appearances, and open the library filter sheet.

```sh
cd android
./gradlew :catalog:assembleExpressiveDebug :catalog:assembleBaselineDebug
```

On Windows, use `gradlew.bat`. Choose `expressiveDebug` to run the nine-file kit and open **Library filter pattern** under **Library**. Choose `baselineDebug` to run the Material 3 1.4 theme and sheet. The [Android CI workflow](.github/workflows/android-catalog.yml) exercises applying and dismissing filters at standard and 200% font scale.

## See the auditor work

The browser runs the same Python checker on a pasted Kotlin file. You can also copy the skill install command or the pinned GitHub Actions workflow from the [browser auditor](https://kamehamehacoder.github.io/jetpack-compose-antislop/audit.html).

To run the same example locally, audit [Before.kt](examples/audit/Before.kt) and [After.kt](examples/audit/After.kt).

```sh
python3 skills/jetpack-compose-antislop/scripts/audit_compose.py examples/audit/Before.kt
python3 skills/jetpack-compose-antislop/scripts/audit_compose.py examples/audit/After.kt --fail-on-warning
```

Run it on your own Kotlin source. The auditor requires Python 3.8 or newer.

```sh
python3 skills/jetpack-compose-antislop/scripts/audit_compose.py app/src/main/java
python3 skills/jetpack-compose-antislop/scripts/audit_compose.py app/src/main/java --json --fail-on-warning
```

The auditor checks Material API migrations, scrollable modal sheets, ViewModel lookups in functions named `…Screen`, data-layer imports in composables, fixed-height text controls, and excessive expressive shape use. The sheet warning uses vertical scrolling visible in the sheet's Kotlin body. Verify gestures and inset behavior on a device.

By default, errors return exit code `1`. `--fail-on-warning` makes warnings fail CI as well. If the auditor flags valid code or misses a problem, [report it with a small Kotlin example](https://github.com/KamehamehaCoder/jetpack-compose-antislop/issues/new?template=audit-finding.yml).

### Add it to a GitHub Actions workflow

Save this workflow as `.github/workflows/compose-audit.yml` in your Android repository. Adjust `path` if your app module lives elsewhere.

```yaml
name: Compose audit

on: pull_request

permissions:
  contents: read

jobs:
  audit:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@d23441a48e516b6c34aea4fa41551a30e30af803 # v6.1.0
        with:
          persist-credentials: false
      - uses: KamehamehaCoder/jetpack-compose-antislop@7cdccc34757392fcbb3f81b828c87b8d74138432 # Baseline support
        with:
          path: app/src/main
          fail-on-warning: 'true'
```

The action adds file and line annotations to pull requests. Set `material3: '1.4.0'` for apps using that version.

For a deliberate exception, put `// antislop-ignore: RULE_ID -- reason` on the finding's line or directly above it. Malformed suppressions are errors, and unused suppressions are warnings.

### Adopt the auditor in an existing app

Use a baseline to record existing findings and fail on new ones. These commands assume your app and this repository are cloned side by side. Run them from your app repository's root and adjust `app/src/main` to match your Kotlin source.

```sh
python3 ../jetpack-compose-antislop/skills/jetpack-compose-antislop/scripts/audit_compose.py \
  app/src/main --write-baseline compose-audit-baseline.json
python3 ../jetpack-compose-antislop/skills/jetpack-compose-antislop/scripts/audit_compose.py \
  app/src/main --baseline compose-audit-baseline.json --fail-on-warning
```

Commit the baseline. Use the same source path and Material 3 version when recording and checking it. Findings are matched by file, rule, severity, and a fingerprint of the trimmed source line. Moving a finding down the file preserves the match. A file rename or an additional occurrence is reported as new. Stale entries show how many recorded findings are absent and pass CI on their own.

After the baseline lands on the target branch, add this step before the audit action in the pull request workflow. Set checkout's `fetch-depth` to `2` to include the merge commit's parents.

```yaml
      - name: Read the baseline from the target branch
        shell: bash
        env:
          BASE_SHA: ${{ github.event.pull_request.base.sha }}
        run: git show "${BASE_SHA}:compose-audit-baseline.json" > "$RUNNER_TEMP/compose-audit-baseline.json"
```

Set `baseline: ${{ runner.temp }}/compose-audit-baseline.json` in the audit action's `with` block. This uses the target branch's recorded findings even when the pull request edits the baseline. Review baseline changes alongside their code changes.

## Design kit

The [nine starter files](skills/jetpack-compose-antislop/assets/designsystem) target [Material 3 1.5.0](https://developer.android.com/jetpack/androidx/releases/compose-material3#1.5.0) or [Compose BOM 2026.11.01](https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler), or newer compatible versions. Use the [kit installer](#install-the-kotlin-kit) to add them under your app's Kotlin package.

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

If you change the auditor, example files, or documented setup commands, regenerate the browser data with `python3 scripts/build_audit_preview.py`.

Licensed under [MIT](LICENSE).
