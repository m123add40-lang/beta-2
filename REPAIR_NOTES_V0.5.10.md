# DonutBuilder v0.5.10 — semantic placement safety

## Changes
- Added a dependency-free `BlockSemanticClassifier` for foundation, normal, gravity, attached, redstone, multi-block, stateful, and unknown categories.
- Litematica scan targets now carry the classifier category in `placementHint`.
- SmartBuildPlanner prioritizes likely foundations before normal and gravity blocks, while placing special/stateful categories later.
- MinecraftPlacementExecutor refuses generic-click placement for multi-block, redstone, attached, stateful, and unknown categories. This avoids falsely claiming exact placement for blocks that need a dedicated context.
- Added smoke checks for doors, repeaters, oriented stairs, and sand.

## Important limitations
- Classification is heuristic, not a complete semantic model of Minecraft block behavior.
- Foundation detection uses block identifiers, not the actual sturdy-face shape. Runtime support collision is still checked by the executor.
- Rotation/mirror/subregion coordinate transformation is not solved by this release.
- Dedicated placement contexts for doors, beds, redstone, attached blocks, and directional blocks are not implemented; those targets are intentionally blocked by generic executor.
- No Fabric/Loom build or in-game integration test is claimed.
