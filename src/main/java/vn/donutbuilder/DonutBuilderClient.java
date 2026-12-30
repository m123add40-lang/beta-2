package vn.donutbuilder;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import vn.donutbuilder.placement.LitematicaRuntimeBridge;
import vn.donutbuilder.placement.AutoBuildController;
import vn.donutbuilder.placement.BuildSession;
import vn.donutbuilder.placement.MinecraftInventoryView;
import vn.donutbuilder.placement.MinecraftPlacementExecutor;
import vn.donutbuilder.placement.PlacementPlanner;
import vn.donutbuilder.placement.PlacementPolicy;
import vn.donutbuilder.placement.SmartBuildQueue;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class DonutBuilderClient implements ClientModInitializer {
    public static final String MOD_ID = "donutbuilder";
    public static final SchematicStore SCHEMATIC = new SchematicStore();
    public static final LitematicaRuntimeBridge LITEMATICA = new LitematicaRuntimeBridge();
    public static boolean hudVisible = true;
    private static KeyMapping openMenu;
    private static KeyMapping toggleHud;
    public static final BuildSession BUILD_SESSION = new BuildSession();
    private static final AutoBuildController BUILD_CONTROLLER = new AutoBuildController(
            new MinecraftPlacementExecutor(LITEMATICA), BUILD_SESSION);
    private static boolean serverPermissionConfirmed;
    private static String planSummary = "Chưa chuẩn bị kế hoạch";

    @Override
    public void onInitializeClient() {
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.donutbuilder.open", GLFW.GLFW_KEY_P,
                KeyMapping.Category.MISC));
        toggleHud = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.donutbuilder.toggle_hud", GLFW.GLFW_KEY_O,
                KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                client.setScreen(new DonutBuilderScreen());
            }
            while (toggleHud.consumeClick()) {
                hudVisible = !hudVisible;
            }
            boolean hasPlayer = client.player != null;
            boolean hasWorld = client.level != null;
            boolean screenOpen = client.screen != null;
            BUILD_CONTROLLER.tick(new PlacementPolicy(true, serverPermissionConfirmed,
                    DonutBuilderSettings.placementsPerSecond(), true, true),
                    hasPlayer, hasWorld, screenOpen);
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(MOD_ID, "status_hud"),
                (graphics, tickCounter) -> renderHud(graphics, Minecraft.getInstance()));
        DonutBuilderSettings.load();
        SCHEMATIC.loadDefault();
    }

    /** Scan the active Litematica placement and prepare a hotbar-backed build plan. */
    public static void prepareBuildPlan() {
        var targets = LITEMATICA.getPendingTargets(250_000);
        var result = new SmartBuildQueue().analyze(targets, new MinecraftInventoryView());
        BUILD_CONTROLLER.loadPlan(result.ready(), result.missingTargets().size());
        serverPermissionConfirmed = false;
        planSummary = "Quét " + targets.size() + " · sẵn sàng " + result.ready().size()
                + " · thiếu vật liệu " + result.missingTargets().size()
                + " · bỏ qua " + result.ignoredTargets();
        BUILD_SESSION.setStatus(planSummary);
    }

    /** Called only by the explicit in-game confirmation button. */
    public static void confirmPermissionAndStart() {
        if (BUILD_CONTROLLER.remaining() <= 0) return;
        serverPermissionConfirmed = true;
        BUILD_CONTROLLER.arm(true, true);
    }

    public static void stopAutoBuild() {
        serverPermissionConfirmed = false;
        BUILD_CONTROLLER.stop("Người chơi đã dừng Auto Build");
    }

    public static String buildStateText() {
        return BUILD_CONTROLLER.state() + " · " + BUILD_CONTROLLER.reason();
    }

    public static String planSummary() { return planSummary; }

    private static void renderHud(GuiGraphics g, Minecraft client) {
        if (!hudVisible || client.player == null || client.options.hideGui) return;

        float scale = DonutBuilderSettings.hudScale() / 100.0f;
        int baseW = 220, baseH = 94;
        int w = Math.round(baseW * scale), h = Math.round(baseH * scale);
        int margin = 8;
        int position = DonutBuilderSettings.hudPosition();
        int screenW = client.getWindow().getGuiScaledWidth();
        int screenH = client.getWindow().getGuiScaledHeight();
        int x = (position == 1 || position == 3) ? screenW - w - margin : margin;
        int y = (position == 2 || position == 3) ? screenH - h - margin : margin;
        if (DonutBuilderSettings.hasCustomHudPosition()) {
            x = Math.round((screenW - w) * DonutBuilderSettings.hudXPercent() / 100.0f);
            y = Math.round((screenH - h) * DonutBuilderSettings.hudYPercent() / 100.0f);
        }

        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.fill(2, 3, baseW + 2, baseH + 3, 0x66000000);
        g.fill(0, 0, baseW, baseH, 0xE9161413);
        g.fill(0, 0, baseW, 2, 0xFFFF8A24);
        g.fill(0, 2, 2, baseH, 0xFFFF8A24);
        g.fill(0, baseH - 2, baseW, baseH, 0xFF7B3B16);
        g.fill(baseW - 2, 2, baseW, baseH, 0xFF7B3B16);
        g.drawString(client.font, Component.literal("◆ DONUTBUILDER"), 8, 7, 0xFFFFA347, false);
        g.fill(8, 18, baseW - 8, 19, 0x66FF8A24);
        g.drawString(client.font, Component.literal("SCHEMATIC  " + SCHEMATIC.name()),
                8, 21, 0xFFFFFFFF, false);
        g.drawString(client.font, Component.literal("BLOCKS  " + SCHEMATIC.blockCount()),
                8, 34, 0xFFFFC18A, false);
        g.drawString(client.font, Component.literal("RANGE  " + DonutBuilderSettings.placementRange() + " blocks"),
                8, 46, 0xFFFFC18A, false);
        g.drawString(client.font, Component.literal("RATE  " + DonutBuilderSettings.placementsPerSecond() + " blocks/s   P: MENU"),
                8, 58, 0xFFB8AAA0, false);
        g.drawString(client.font, Component.literal("BUILD  " + BUILD_CONTROLLER.state()
                + "  LEFT " + BUILD_CONTROLLER.remaining()), 8, 70, 0xFFFFC18A, false);
        g.drawString(client.font, Component.literal("DRAG: P > HUD EDITOR"), 8, 80, 0xFF8F8178, false);
        g.pose().popMatrix();
    }
}
