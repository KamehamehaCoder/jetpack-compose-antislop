# Sheets and scrolling

Use `AppModalBottomSheet` for a scrollable modal sheet. Specify whether the partially expanded anchor is needed. Put navigation bar and IME padding inside the sheet content and avoid duplicating those insets on the underlying list.

Give vertical scrolling to one owner. Use a `LazyColumn` for long sheet content and provide keys for repeatable items. The wrapper consumes leftover upward drag and fling when expanded. Keep downward drag available for the native dismissal gesture.

For edge-to-edge lists in a `Scaffold`, pass the supplied padding as `contentPadding` and test the initial and final rows under the system bars. Verify an empty and a full sheet, fling past both boundaries, open the keyboard, and dismiss with both a swipe and Back.
