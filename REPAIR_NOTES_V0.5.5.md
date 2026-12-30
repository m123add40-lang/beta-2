# DonutBuilder v0.5.5 — Free-drag HUD editor

## Changes
- Added `DonutBuilderHudEditorScreen`, opened from the main DonutBuilder menu.
- Drag the HUD preview with the left mouse button; releasing saves its normalized screen position.
- Custom coordinates are stored as `hudXPercent` and `hudYPercent` in `config/donutbuilder/settings.json` and remain stable across screen resolutions.
- HUD rendering now honors the saved free position and uses a more structured dark panel with orange accent rails, divider, and shadow.
- Existing corner placement remains the fallback when no custom coordinates have been saved.

## Validation and limitations
- ZIP integrity can be checked locally; full Gradle compilation and in-game validation have not been run in this environment.
- The editor uses mouse input, so it is intended for Minecraft Java desktop controls. Touch behavior on Android launchers is not verified.
- This change does not complete or certify Auto Build; existing placement limitations and Fabric API dependency remain.
