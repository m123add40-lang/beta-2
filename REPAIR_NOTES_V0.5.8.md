# DonutBuilder v0.5.8 — inventory planning correction

## Changes
- Separated total inventory count from immediately usable hotbar count in `InventoryView`.
- `PlacementPlanner` now marks a target ready only when enough matching items are present in the hotbar, which matches the current executor's actual capability.
- Material diagnostics distinguish total stock from hotbar stock. If the player owns enough items in the main inventory but not in the hotbar, the target is deferred rather than incorrectly advertised as ready.
- Added a regression test for the main-inventory-only case.

## Limits
- This release does not move items from the main inventory into the hotbar. That requires a safe, screen-aware inventory transfer implementation and in-game testing.
- No Fabric/Loom build or Minecraft 1.21.11 in-game test has been completed in this environment. The dependency-free core smoke test is not proof that the full mod compiles or runs.
