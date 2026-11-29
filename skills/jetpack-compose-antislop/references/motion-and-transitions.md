# Motion and transitions

Read `MaterialTheme.motionScheme` in composition. Use a spatial spec for size, position, and shape. Use an effects spec for color and alpha. Keep motion proportional to the interaction and verify that the state remains readable with reduced system animation.

Resolve `rememberAppNavigationTransitions()` before passing transition lambdas to the navigation graph. Use shared-axis motion for related destinations and fade-through for independent content. Match the direction on forward and back and verify how it behaves with your version of predictive back.
