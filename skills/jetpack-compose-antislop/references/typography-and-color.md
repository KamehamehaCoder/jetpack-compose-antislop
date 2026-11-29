# Typography and color

Let typography organize the screen. Use a display or headline role to establish hierarchy, body roles for sustained reading, and emphasized roles where weight adds meaning. `AppTypographyPresets.kt` provides Editorial Serif, Google Flex, and Neo-Geometric treatments of all 30 Material roles. Supply licensed font families from the app for display and body and test glyph coverage, system font scaling, and `tnum` support.

Use `AppExpressiveTheme` to choose one of the five curated palettes or opt into Dynamic Color on supported Android versions. Keep semantic `on…` colors paired with their containers and validate contrast for custom combinations. Check dark mode independently, including mixed emphasis and disabled states.

Use `AppThemeSwatchRow` for visual palette selection. Each 48 dp radio target contains a circular swatch with primary, secondary, and tertiary wedges. Use a selection ring and checkmark, and pass localized labels through `paletteLabel`. Consider an accompanying text label when palette names affect the choice.
