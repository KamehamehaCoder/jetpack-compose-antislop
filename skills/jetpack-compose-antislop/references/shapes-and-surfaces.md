# Shapes and surfaces

Use shape to convey structure, state, or focus. Apply the app's `MaterialTheme.shapes` to repeated rows and cards so users can recognize related controls. Keep nested corners concentric by subtracting the inset from the outer radius and clamping at zero. A 28 dp outer radius with a 12 dp inset gives a 16 dp inner radius.

- **Structure** uses standard corners on text-bearing surfaces, controls, and list segments. Choose a consistent radius for each component family.
- **Interaction** uses a small shape change to communicate state. `AppMorphingPrimaryControl` pairs its spring-driven corner change with toggle semantics and a 56 dp target.
- **Focus** uses a single Material Shapes silhouette for an artwork mask, emblem, or illustration. `AppFocalShapeFrame` wraps AndroidX polygons. Keep essential text outside fixed masks so it wraps at large font scales.

Use the `surfaceContainer` ladder to group related content and preserve readable typography. Start from the screen's surface and move one step in the ladder when a container adds meaning. Check hierarchy with color turned down and text enlarged.
