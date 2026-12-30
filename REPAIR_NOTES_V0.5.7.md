# DonutBuilder v0.5.7 — Auto Build regression baseline

This pass adds executable, dependency-free smoke tests for the current planning layer:

- deterministic support/normal/gravity ordering;
- hotbar availability and material-shortage accounting;
- BuildSession progress accounting.

Run `./gradlew smokeTest` with JDK 21 and the project's Gradle wrapper (if supplied), or run the configured Gradle task after installing Gradle.

## Scope and limitations (not represented as completed)

This is not a completed Advanced Auto Build release. The runtime Litematica bridge still assumes the selected placement bounding box and schematic world share world-space coordinates; transformed placements, subregions, mirror and rotation need integration tests. The placement executor uses a conservative adjacent-collision-shape heuristic and does not yet implement correct face/rotation logic for all block families. Inventory planning can find items in the full inventory while the executor only selects hotbar items; automatic restocking is not implemented. Server authorization is a user confirmation, not automatic permission detection. No full Fabric/Loom compile or Minecraft 1.21.11 in-game test has been performed.
