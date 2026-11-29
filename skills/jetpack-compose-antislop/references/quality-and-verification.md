# Android UI review checklist

Write an observable acceptance check before editing a screen. Record the app variant, device profile, relevant state, and the evidence you need. An example is a filter sheet that restores the selected filter, dismisses with Back, and keeps all actions reachable with the keyboard open at 200% font scale.

## Check the build and behavior

| Area | Verify | Evidence |
| --- | --- | --- |
| State and lifecycle | Exercise loading, content, empty, and recoverable error. Check retry and state restoration after recreation. Collect flows with lifecycle awareness and keep UI state and events explicit. [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations) | A state test or UI test that asserts a transition and its result |
| Adaptive layout and insets | Resize the window through compact, medium, and expanded widths. Check split screen, system bars, and an open IME where applicable. Base layout decisions on the available window. [Window size classes](https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes) | A set of named preview or device captures with device and width recorded |
| Accessibility | Check 48 dp targets, visible focus where applicable, TalkBack order and labels, and large text in both appearances. Use Compose accessibility checks alongside manual verification. [Compose accessibility testing](https://developer.android.com/develop/ui/compose/accessibility/testing) | A semantics assertion plus a manual pass for the critical interaction |
| Visual changes | Render representative states with fixed data. Compare against an approved screenshot from the same configuration and review intentional changes. [Android screenshot testing](https://developer.android.com/training/testing/ui-tests/screenshot) | A before-and-after pair with the same device, font scale, and theme |
| Performance | Reproduce the slow user journey in a profileable build. Measure startup or frame timing with Macrobenchmark on a representative physical device before and after a fix. [Android App Performance Score](https://developer.android.com/topic/performance/app-score) | The named journey, device, metric, and measured change when performance is in scope |

For a fast first review, open a representative Compose Preview and turn on **UI Check**. Inspect the Problems panel, fix the flagged configurations, and then exercise the critical interaction on a device or emulator. Use multipreview annotations such as `@PreviewLightDark`, `@PreviewFontScales`, and `@PreviewScreenSizes` when available in the app's tooling version. [Compose UI Check](https://developer.android.com/develop/ui/compose/tooling/debug#compose-ui-check) · [Compose previews](https://developer.android.com/develop/ui/compose/tooling/previews)

## Run the static check

Run the bundled auditor against the destination app's changed Kotlin sources. Review its findings, build the affected variant, and run the tests that exercise the changed behavior. A lint result provides evidence for source patterns. Device and test results provide evidence for runtime behavior.

```sh
python3 /path/to/skill/scripts/audit_compose.py app/src/main/java --fail-on-warning
```

In your handoff, list the paths changed, the checks actually run, their results, and any scenario that still needs verification. Keep the report tied to the acceptance check.
