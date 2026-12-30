package vn.donutbuilder;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Full-screen editor: drag the preview panel to any position and save normalized coordinates. */
public final class DonutBuilderHudEditorScreen extends Screen {
    private static final int BASE_W = 220;
    private static final int BASE_H = 94;
    private boolean dragging;
    private int dragOffsetX;
    private int dragOffsetY;
    private int hudX;
    private int hudY;

    public DonutBuilderHudEditorScreen() {
        super(Component.literal("DonutBuilder HUD Editor"));
    }

    @Override
    protected void init() {
        int scale = DonutBuilderSettings.hudScale();
        int w = Math.round(BASE_W * scale / 100f);
        int h = Math.round(BASE_H * scale / 100f);
        if (DonutBuilderSettings.hasCustomHudPosition()) {
            hudX = Math.round((width - w) * DonutBuilderSettings.hudXPercent() / 100f);
            hudY = Math.round((height - h) * DonutBuilderSettings.hudYPercent() / 100f);
        } else {
            int pos = DonutBuilderSettings.hudPosition();
            hudX = (pos == 1 || pos == 3) ? width - w - 12 : 12;
            hudY = (pos == 2 || pos == 3) ? height - h - 42 : 32;
        }
        clampPosition();
    }

    private int hudWidth() { return Math.round(BASE_W * DonutBuilderSettings.hudScale() / 100f); }
    private int hudHeight() { return Math.round(BASE_H * DonutBuilderSettings.hudScale() / 100f); }

    private void clampPosition() {
        hudX = Math.max(0, Math.min(Math.max(0, width - hudWidth()), hudX));
        hudY = Math.max(24, Math.min(Math.max(24, height - hudHeight() - 24), hudY));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (button == 0 && mouseX >= hudX && mouseX <= hudX + hudWidth()
                && mouseY >= hudY && mouseY <= hudY + hudHeight()) {
            dragging = true;
            dragOffsetX = (int) mouseX - hudX;
            dragOffsetY = (int) mouseY - hudY;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (dragging && button == 0) {
            hudX = (int) mouseX - dragOffsetX;
            hudY = (int) mouseY - dragOffsetY;
            clampPosition();
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        int button = event.button();
        if (button == 0 && dragging) {
            dragging = false;
            DonutBuilderSettings.setHudPositionPixels(hudX, hudY, width, height, hudWidth(), hudHeight());
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xB8000000);
        g.drawCenteredString(font, "HUD EDITOR  /  DRAG THE PANEL", width / 2, 12, 0xFFFFA347);
        g.drawCenteredString(font, "Release to save · ESC to return", width / 2, 25, 0xFFDDD0C7);

        g.pose().pushMatrix();
        g.pose().translate(hudX, hudY);
        float scale = DonutBuilderSettings.hudScale() / 100f;
        g.pose().scale(scale, scale);
        g.fill(2, 3, BASE_W + 2, BASE_H + 3, 0x66000000);
        g.fill(0, 0, BASE_W, BASE_H, 0xE9161413);
        g.fill(0, 0, BASE_W, 3, 0xFFFF8A24);
        g.fill(0, 3, 2, BASE_H, 0xFFFF8A24);
        g.fill(0, BASE_H - 2, BASE_W, BASE_H, 0xFF7B3B16);
        g.fill(BASE_W - 2, 3, BASE_W, BASE_H, 0xFF7B3B16);
        g.drawString(font, "◆ DONUTBUILDER", 9, 9, 0xFFFFA347, false);
        g.fill(8, 21, BASE_W - 8, 22, 0x66FF8A24);
        g.drawString(font, "SCHEMATIC  " + DonutBuilderClient.SCHEMATIC.name(), 9, 28, 0xFFFFFFFF, false);
        g.drawString(font, "BLOCKS  " + DonutBuilderClient.SCHEMATIC.blockCount(), 9, 42, 0xFFFFC18A, false);
        g.drawString(font, "RANGE  " + DonutBuilderSettings.placementRange() + " blocks", 9, 56, 0xFFFFC18A, false);
        g.drawString(font, "RATE  " + DonutBuilderSettings.placementsPerSecond() + " blocks/s", 9, 70, 0xFFB8AAA0, false);
        g.drawString(font, "BUILD  " + DonutBuilderClient.BUILD_SESSION.status(), 9, 82, 0xFFFFC18A, false);
        g.pose().popMatrix();
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        DonutBuilderSettings.setHudPositionPixels(hudX, hudY, width, height, hudWidth(), hudHeight());
        if (minecraft != null) minecraft.setScreen(new DonutBuilderScreen());
    }
}
