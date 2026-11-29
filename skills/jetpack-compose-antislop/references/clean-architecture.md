# Clean architecture

Keep the ViewModel at the route or navigation destination. Collect `StateFlow` with `collectAsStateWithLifecycle()` there and supply the screen with state and callbacks. New events travel back through the callback to the route. Keep programmatic navigation and other one-shot effects under the screen host's lifecycle.

Model screen state explicitly, including loading, content, empty, and failure states where relevant. Perform network and database work below the UI and pass values and actions into reusable composables. Build previews from representative state values so each screen can render independently.
