package vn.donutbuilder;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Main menu with user-adjustable panel and HUD presentation sizes. */
public final class DonutBuilderScreen extends Screen {
    private static final int ORANGE = 0xFFFF8A24;

    public DonutBuilderScreen() { super(Component.literal("DonutBuilder")); }

    @Override
    protected void init() {
        int scale = DonutBuilderSettings.guiScale();
        int factorWidth = Math.round(200 * scale / 100.0f);
        int factorHeight = Math.max(20, Math.round(20 * scale / 100.0f));
        int gap = Math.max(5, Math.round(6 * scale / 100.0f));
        int panelWidth = Math.round(264 * scale / 100.0f);
        int panelHeight = Math.round(390 * scale / 100.0f);
        int cx = width / 2;
        int top = Math.max(8, (height - panelHeight) / 2);
        int left = cx - panelWidth / 2;
        int buttonX = cx - factorWidth / 2;
        int buttonY = top + Math.round(174 * scale / 100.0f);

        addRenderableWidget(Button.builder(rangeLabel(), b -> {
            DonutBuilderSettings.cycleRange(); b.setMessage(rangeLabel());
        }).bounds(buttonX, buttonY, factorWidth, factorHeight).build());
        buttonY += factorHeight + gap;
        addRenderableWidget(Button.builder(speedLabel(), b -> {
            DonutBuilderSettings.cycleSpeed(); b.setMessage(speedLabel());
        }).bounds(buttonX, buttonY, factorWidth, factorHeight).build());
        buttonY += factorHeight + gap;
        addRenderableWidget(Button.builder(hudScaleLabel(), b -> {
            DonutBuilderSettings.cycleHudScale(); b.setMessage(hudScaleLabel());
        }).bounds(buttonX, buttonY, factorWidth, factorHeight).build());
        buttonY += factorHeight + gap;
        addRenderableWidget(Button.builder(hudPositionLabel(), b -> {
            DonutBuilderSettings.cycleHudPosition(); b.setMessage(hudPositionLabel());
        }).bounds(buttonX, buttonY, factorWidth, factorHeight).build());
        buttonY += factorHeight + gap;
        addRenderableWidget(Button.builder(guiScaleLabel(), b -> {
            DonutBuilderSettings.cycleGuiScale(); onClose(); minecraft.setScreen(new DonutBuilderScreen());
        }).bounds(buttonX, buttonY, factorWidth, factorHeight).build());
        buttonY += factorHeight + gap;
        buttonY += factorHeight + gap;
        addRenderableWidget(Button.builder(Component.literal("Edit HUD: drag to move"), b ->
            minecraft.setScreen(new DonutBuilderHudEditorScreen())
        ).bounds(buttonX, buttonY, factorWidth, factorHeight).build());
        addRenderableWidget(Button.builder(Component.literal("Scan Litematica / Prepare plan"), b ->
            DonutBuilderClient.prepareBuildPlan()
        ).bounds(buttonX, buttonY, factorWidth, factorHeight).build());
        buttonY += factorHeight + gap;
        addRenderableWidget(Button.builder(Component.literal("I have server permission: START"), b ->
            DonutBuilderClient.confirmPermissionAndStart()
        ).bounds(buttonX, buttonY, factorWidth, factorHeight).build());
        buttonY += factorHeight + gap;
        int half = (factorWidth - gap) / 2;
        addRenderableWidget(Button.builder(Component.literal("STOP AUTO BUILD"), b ->
            DonutBuilderClient.stopAutoBuild()
        ).bounds(buttonX, buttonY, half, factorHeight).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
            .bounds(buttonX + half + gap, buttonY, half, factorHeight).build());
    }

    private static Component rangeLabel() { return Component.literal("Build range: " + DonutBuilderSettings.placementRange() + " blocks"); }
    private static Component speedLabel() { return Component.literal("Placement rate: " + DonutBuilderSettings.placementsPerSecond() + " blocks/s"); }
    private static Component hudScaleLabel() { return Component.literal("HUD size: " + DonutBuilderSettings.hudScale() + "%"); }
    private static Component hudPositionLabel() { return Component.literal("HUD position: " + DonutBuilderSettings.hudPositionLabel()); }
    private static Component guiScaleLabel() { return Component.literal("Menu size: " + DonutBuilderSettings.guiScale() + "%  [reopen]"); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int scale = DonutBuilderSettings.guiScale();
        int panelWidth = Math.round(264 * scale / 100.0f);
        int panelHeight = Math.round(390 * scale / 100.0f);
        int left = width / 2 - panelWidth / 2;
        int top = Math.max(8, (height - panelHeight) / 2);
        g.fill(0, 0, width, height, 0x99000000);
        g.fill(left, top, left + panelWidth, top + panelHeight, 0xF0181412);
        g.fill(left, top, left + panelWidth, top + 3, ORANGE);
        g.drawString(font, "DONUTBUILDER  /  SMART BUILD", left + 12, top + 12, 0xFFFFA347, false);
        g.drawString(font, "Schematic: " + DonutBuilderClient.SCHEMATIC.name(), left + 12, top + 34, 0xFFFFFFFF, false);
        g.drawString(font, "Blocks: " + DonutBuilderClient.SCHEMATIC.blockCount(), left + 12, top + 48, 0xFFFFC18A, false);
        g.drawString(font, "Status: " + DonutBuilderClient.SCHEMATIC.status(), left + 12, top + 62, 0xFFB8AAA0, false);
        g.drawString(font, DonutBuilderClient.LITEMATICA.diagnostic(), left + 12, top + 78, 0xFFFFC18A, false);
        g.drawString(font, DonutBuilderClient.planSummary(), left + 12, top + 92, 0xFFFFC18A, false);
        g.drawString(font, "State: " + DonutBuilderClient.buildStateText(), left + 12, top + 106, 0xFFFFFFFF, false);
        g.drawString(font, "Only start if this server explicitly allows automation.", left + 12, top + 120, 0xFFFFA347, false);
        g.drawString(font, "Unsupported orientations/attached blocks may be skipped.", left + 12, top + 134, 0xFFB8AAA0, false);
        super.render(g, mouseX, mouseY, delta);
    }
}
