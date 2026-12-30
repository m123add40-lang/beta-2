# DonutBuilder 0.5.2 repair notes

This source revision replaces the previous Litematica bridge stub with a bounded, reflective scan of the selected placement's enclosing box and schematic world. It produces pending targets for non-air schematic states that differ from the live client world and derives the required item from the block registry.

## Important status

This is a source-level repair of schematic discovery only. It is NOT a completed automatic builder. The current project still needs a concrete placement executor, acknowledgement/retry handling, controller wiring into the client tick, inventory refresh/replanning, and in-game verification against the exact Litematica/MaLiLib builds used by the player. Do not arm automatic building from this revision.

The scanner refuses boxes larger than 250,000 cells, skips air and blocks without an item form, and returns an empty list with a diagnostic if the optional Litematica runtime API cannot be resolved.

## Build

Use GitHub Actions workflow `Build DonutBuilder`; retrieve the artifact only if the workflow completes successfully. The produced JAR from this source is not yet an operational auto-builder.
