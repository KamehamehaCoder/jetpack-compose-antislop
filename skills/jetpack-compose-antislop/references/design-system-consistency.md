# Design system consistency

Share spacing through `AppSpacing`. Use a consistent screen gutter, internal padding, and vertical section rhythm. The 2 dp token is intended for segmented rows, where the shape and gap work together to convey grouping.

Use `AppGroupedListSection` and `AppGroupedListItem` for related settings. Assign row positions from the visible group, including a single-item variant. Keep text and controls legible at large font scales and verify focus order when adding interactive trailing content.

Use `AppEmptyState` and `AppErrorState` with a direct explanation and a single useful action when appropriate. Let the host supply localized strings and Material Symbol resources. Preview loading, content, empty, and recoverable error states where applicable.
