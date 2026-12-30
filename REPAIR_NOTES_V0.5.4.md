# Repair notes – v0.5.4 Custom HUD & GUI

This update adds persistent presentation settings:
- HUD scale: 60%–160%, 10% increments.
- HUD anchor: top-left, top-right, bottom-left, bottom-right.
- Menu panel/button sizing: 80%–150%, 10% increments.

The HUD uses a pose transform for scaling and is anchored within the scaled GUI viewport. The menu uses scaled panel and button dimensions. Text remains at the normal Minecraft font size.

No claim of successful compilation or in-game validation is made. Existing experimental Auto Build limitations remain: schematic transforms, broad block orientation handling, inventory replenishment, and server acknowledgement require further work and testing. Fabric API remains a declared dependency.
