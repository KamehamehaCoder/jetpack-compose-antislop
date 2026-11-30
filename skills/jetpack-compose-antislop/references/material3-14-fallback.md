# Material 3 1.4 compatibility

Check the target app's version catalog and module dependencies. A direct dependency or version override can change the version resolved by the BOM. Check the resolved answer with Gradle when needed.

```sh
./gradlew :app:dependencyInsight --dependency androidx.compose.material3:material3 --configuration debugRuntimeClasspath
```

- Keep the app's existing `MaterialTheme`, or start from [AppBaselineTheme](../assets/designsystem-m3-14/AppBaselineTheme.kt).
- Use [AppBaselineBottomSheet](../assets/designsystem-m3-14/AppBaselineBottomSheet.kt) for a scrollable modal sheet with one owner for navigation bar and keyboard insets. It uses the sheet state API available in Material 3 1.4.
- Use the app's existing type scale, shapes, and animation specs. Check each expressive API against the project's resolved version and opt-in requirements before copying a component.
- Run the normal Android build and the auditor with `--material3 1.4.0`. The audit changes its migration advice for this version. Gradle compilation verifies the actual API signatures.

The Android catalog's `baselineDebug` variant builds these two snippets against Material 3 1.4.0. See the [Compose BOM mapping](https://developer.android.com/develop/ui/compose/bom/bom-mapping?from=2026.09.00&to=2026.11.01) and [Material 3 release notes](https://developer.android.com/jetpack/androidx/releases/compose-material3) for version details.
