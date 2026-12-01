# Design notes

Terracotta Ink is the visual starting point for the project. Warm surfaces carry the layout, dark ink carries the text, and terracotta marks the primary action. The README artwork illustrates the palette and component geometry.

- Use an emphasized headline to establish hierarchy before adding another card or badge.
- Put tonal surfaces behind related content. Keep reading surfaces quiet and reserve stronger color for selection and primary actions.
- Use standard Material corners for structure. Subtract the inset from the outer radius when nesting media, and reserve a focal silhouette for a moment that needs emphasis.
- Present appearance choices as three-tone circular swatches with a visible selection ring and accessible radio semantics.
- Check light and dark modes, large text, and touch targets before shipping a screen.

## Compose Studio

The [Compose Studio](compose-studio.html) uses inline HTML, CSS, and JavaScript. Vesper opens with a code-drawn cover and playback controls. Its library provides search, favorites, history, and file import, with a mini-player beneath the list. The browser preview plays bundled [Creative Commons vocal recordings](studio-audio/credits.html) and optional local files through object URLs. The played portion of the scrubber animates during playback when motion is enabled.

Vesper preferences, favorites, and listening history, Daybook notes, and Mise serving counts, checklists, and timers are stored in the current browser. Imported audio and edits to the Up next queue last for the current tab session. Mise keeps the timer available while you work through a recipe and displays both checklists in the wide canvas.
