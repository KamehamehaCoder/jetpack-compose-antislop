# Changelog

## Unreleased

- Run the Python auditor [in your browser](https://kamehamehacoder.github.io/jetpack-compose-antislop/audit.html) on pasted Kotlin or a shareable before-and-after example.
- Scope the bottom-sheet warning to vertical scrolling visible inside the modal sheet's content.
- Warn on ViewModel factory calls in screen functions, including generic calls. Route functions can live in the same file.
- Record existing audit findings in a baseline so local checks and the GitHub Action can fail on new findings.
- Install the Kotlin kit into your app's package for Material 3 1.4 or Expressive. CI installs and compiles both variants in a separate Android module.
- Compare [Library Filters](https://kamehamehacoder.github.io/jetpack-compose-antislop/compose-studio.html?app=compare) with the **Try 200% text** control and copy the Kotlin pattern used by the Android catalog.

## v1.0.0

- Install the Jetpack Compose Anti-Slop skill with the Skills CLI or copy it into an agent's project skills directory.
- Start with nine Material 3 Expressive Kotlin files or use the separate Material 3 1.4 theme and sheet. The Android catalog builds both variants and tests the filter flow at standard and 200% font sizes.
- Audit local code with the dependency-free Python CLI or use the GitHub Action for pull-request annotations. Suppress individual findings with a rule ID and a reason.
- Try the live Compose Studio and reproduce the auditor's findings with the [library filter example](examples/audit).
