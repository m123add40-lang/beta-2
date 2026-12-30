# DonutBuilder v0.5.9 — inventory restock safety

## Implemented in this source revision
- The placement executor now attempts to move a required stack from player main inventory into the currently selected hotbar slot using the vanilla inventory `SWAP` interaction before placement.
- The restock operation is skipped while another GUI screen is open, when the player/game mode is unavailable, or when the item is absent.
- Placement still uses vanilla `useItemOn`; no custom packets, anti-cheat bypass, or server-side automation are added.

## Not implemented / not verified
- Rotation and mirror: the Litematica bridge still reads schematic-world states using the enclosing-box world coordinates. It does not yet prove correct transformed coordinate mapping. Do not use rotated/mirrored placements for unattended building.
- Special blocks: doors, beds, redstone, multi-blocks, block entities, directional/attached blocks and fluids do not have dedicated placement strategies. Full BlockState acknowledgement can stop on mismatch, but this is not complete support.
- Resume: durable checkpointing is not implemented. Re-scan after reconnect is currently required and progress may be lost.
- Server permission: the UI confirmation is a user attestation only. There is no generic protocol to verify permission from arbitrary servers. Actual server-side verification requires a cooperating server plugin/mod or a documented server protocol. DonutBuilder must not infer permission from a button click or bypass protections.
- Full Fabric/Loom build and in-game tests were not run in this environment. Pure Java core smoke tests do not verify Minecraft API compilation or runtime behavior.
