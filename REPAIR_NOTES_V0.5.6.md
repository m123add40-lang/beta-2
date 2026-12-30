# DonutBuilder v0.5.6 — Auto Build safety pass

## Changes in this source pass

- Placement acknowledgement now requires the complete expected Minecraft `BlockState`, not merely the same block registry ID. Properties such as facing, half, axis, powered and waterlogged therefore cannot be reported as complete when they differ.
- A target occupied by a different non-replaceable block is stopped as invalid instead of being overwritten.
- A same-block-type target with mismatched properties is also blocked; automatic correction/removal is not implemented.
- Updated project version to 0.5.6.

## Important limitations

- The Litematica bridge still relies on reflection and the assumption that `getEnclosingBox()` and `SchematicWorldHandler.getSchematicWorld()` provide matching world-space coordinates. Rotation, mirror and subregion transforms have not been verified against Litematica 1.21.11.
- Placement support-face selection remains a simple adjacent-collision-shape heuristic. It is not sufficient for every attached, gravity, redstone, fluid, multi-block or block-entity block.
- The inventory adapter only selects items already in the hotbar. It does not move items from the main inventory.
- Server permission cannot be inferred reliably by a generic client mod. The user must have explicit permission from the server/operator and confirm it in the UI. Server rejection causes the build to stop after acknowledgement timeout.
- Full Fabric/Loom compilation and in-game tests have not been run in this environment. This ZIP is source, not a verified release JAR.

## Required tests

1. Compile using JDK 21, Fabric Loom and Minecraft 1.21.11.
2. Verify Litematica scan coordinates for rotation, mirror, subregions and negative coordinates.
3. Test full-state acknowledgement for directional and multi-state blocks.
4. Test item depletion, missing hotbar items, occupied target positions and delayed server updates.
5. Test only in single-player or on a server where automation is explicitly authorized.
