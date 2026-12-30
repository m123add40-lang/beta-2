package vn.donutbuilder;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import vn.donutbuilder.placement.GridPos;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persistent client preferences. The configured rate is not an execution guarantee. */
public final class DonutBuilderSettings {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("donutbuilder").resolve("settings.json");
    private static int placementRange = 4;
    private static int placementsPerSecond = 2;
    // HUD and menu presentation preferences; values are percentages.
    private static int hudScale = 100;
    private static int hudPosition = 0; // 0 TL, 1 TR, 2 BL, 3 BR
    private static int guiScale = 100;
    // -1 means use the selected corner; otherwise normalized screen percentages.
    private static int hudXPercent = -1;
    private static int hudYPercent = -1;

    private DonutBuilderSettings() {}

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            try (Reader reader = Files.newBufferedReader(FILE)) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                placementRange = clamp(root.has("placementRange")
                        ? root.get("placementRange").getAsInt() : 4, 1, 4);
                placementsPerSecond = clamp(root.has("placementsPerSecond")
                        ? root.get("placementsPerSecond").getAsInt() : 2, 1, 4);
                hudScale = clamp(root.has("hudScale") ? root.get("hudScale").getAsInt() : 100, 60, 160);
                hudPosition = clamp(root.has("hudPosition") ? root.get("hudPosition").getAsInt() : 0, 0, 3);
                guiScale = clamp(root.has("guiScale") ? root.get("guiScale").getAsInt() : 100, 80, 150);
                hudXPercent = clamp(root.has("hudXPercent") ? root.get("hudXPercent").getAsInt() : -1, -1, 100);
                hudYPercent = clamp(root.has("hudYPercent") ? root.get("hudYPercent").getAsInt() : -1, -1, 100);
            }
        } catch (Exception ignored) {
            placementRange = 4;
            placementsPerSecond = 2;
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            JsonObject root = new JsonObject();
            root.addProperty("placementRange", placementRange);
            root.addProperty("placementsPerSecond", placementsPerSecond);
            root.addProperty("hudScale", hudScale);
            root.addProperty("hudPosition", hudPosition);
            root.addProperty("guiScale", guiScale);
            root.addProperty("hudXPercent", hudXPercent);
            root.addProperty("hudYPercent", hudYPercent);
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(root, writer);
            }
        } catch (Exception ignored) {
            // Keep the game running if the config directory is read-only.
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static int placementRange() { return placementRange; }
    public static int placementsPerSecond() { return placementsPerSecond; }

    public static void cycleRange() {
        placementRange = placementRange >= 4 ? 1 : placementRange + 1;
        save();
    }

    public static void cycleSpeed() {
        placementsPerSecond = placementsPerSecond >= 4 ? 1 : placementsPerSecond + 1;
        save();
    }

    public static int hudScale() { return hudScale; }
    public static int guiScale() { return guiScale; }
    public static int hudPosition() { return hudPosition; }
    public static int hudXPercent() { return hudXPercent; }
    public static int hudYPercent() { return hudYPercent; }
    public static boolean hasCustomHudPosition() { return hudXPercent >= 0 && hudYPercent >= 0; }
    public static void setHudPositionPixels(int x, int y, int screenWidth, int screenHeight, int hudWidth, int hudHeight) {
        int maxX = Math.max(1, screenWidth - hudWidth);
        int maxY = Math.max(1, screenHeight - hudHeight);
        hudXPercent = clamp(Math.round(100f * Math.max(0, Math.min(maxX, x)) / maxX), 0, 100);
        hudYPercent = clamp(Math.round(100f * Math.max(0, Math.min(maxY, y)) / maxY), 0, 100);
        save();
    }
    public static void resetHudPosition() { hudXPercent = -1; hudYPercent = -1; save(); }

    public static void cycleHudScale() {
        hudScale = hudScale >= 160 ? 60 : hudScale + 10;
        save();
    }

    public static void cycleGuiScale() {
        guiScale = guiScale >= 150 ? 80 : guiScale + 10;
        save();
    }

    public static void cycleHudPosition() {
        hudPosition = (hudPosition + 1) % 4;
        save();
    }

    public static String hudPositionLabel() {
        return switch (hudPosition) {
            case 1 -> "Top right";
            case 2 -> "Bottom left";
            case 3 -> "Bottom right";
            default -> "Top left";
        };
    }

    /** 3D radius check from player position to target block center. */
    public static boolean isWithinRange(double px, double py, double pz, GridPos target) {
        if (target == null) return false;
        double dx = target.x() + 0.5 - px;
        double dy = target.y() + 0.5 - py;
        double dz = target.z() + 0.5 - pz;
        double r = placementRange;
        return dx * dx + dy * dy + dz * dz <= r * r;
    }
}
