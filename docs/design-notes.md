# Design notes

Terracotta Ink is the visual starting point for the project. Warm surfaces carry the layout, dark ink carries the text, and terracotta marks the primary action. The README artwork illustrates the palette and component geometry.

- Use an emphasized headline to establish hierarchy before adding another card or badge.
- Put tonal surfaces behind related content. Keep reading surfaces quiet and reserve stronger color for selection and primary actions.
- Use standard Material corners for structure. Subtract the inset from the outer radius when nesting media, and reserve a focal silhouette for a moment that needs emphasis.
- Present appearance choices as three-tone circular swatches with a visible selection ring and accessible radio semantics.
- Check light and dark modes, large text, and touch targets before shipping a screen.

## Compose Studio

The standalone [Compose Studio](compose-studio.html) uses inline HTML, CSS, and JavaScript. Vesper draws the record with a vector path, morphs it and the transport with playback state, and measures its waveform from the audio samples. It generates three original tracks in the browser and plays optional local files through object URLs.

Vesper preferences and favorites, Daybook notes, and Mise serving counts, checklists, and timers are stored in the current browser. Imported audio and edits to the Up next queue last for the current tab session.
