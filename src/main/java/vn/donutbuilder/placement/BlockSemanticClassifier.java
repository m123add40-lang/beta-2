package vn.donutbuilder.placement;

import java.util.Locale;

/**
 * Conservative semantic classifier for placement ordering. It is deliberately rule-based:
 * it does not claim to understand arbitrary modded blocks or all vanilla placement contexts.
 */
public final class BlockSemanticClassifier {
    public enum Kind { FOUNDATION, NORMAL, GRAVITY, ATTACHED, REDSTONE, MULTIBLOCK, STATEFUL, UNKNOWN }

    public record Classification(Kind kind, boolean safeForGenericClick, String reason) { }

    private BlockSemanticClassifier() { }

    public static Classification classify(String blockId, String stateText) {
        if (blockId == null || blockId.isBlank())
            return new Classification(Kind.UNKNOWN, false, "Missing block identifier");
        String id = blockId.toLowerCase(Locale.ROOT);
        String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        String state = stateText == null ? "" : stateText.toLowerCase(Locale.ROOT);

        if (containsAny(path, "door", "bed", "tall_", "double_plant", "sunflower", "rose_bush",
                "peony", "lilac", "large_fern", "pitcher_plant", "big_dripleaf"))
            return new Classification(Kind.MULTIBLOCK, false, "Multi-block placement needs paired-part handling");
        if (containsAny(path, "redstone_wire", "repeater", "comparator", "redstone_torch", "lever",
                "button", "pressure_plate", "tripwire", "observer", "piston", "dispenser", "dropper", "hopper"))
            return new Classification(Kind.REDSTONE, false, "Redstone or interactive block needs a dedicated placement context");
        if (containsAny(path, "torch", "ladder", "vine", "wall_sign", "wall_banner", "wall_torch",
                "rail", "carpet", "flower_pot", "button", "lever", "wall_"))
            return new Classification(Kind.ATTACHED, false, "Attached block needs support-face and orientation logic");
        // Generic useItemOn cannot reliably reproduce player-facing, half, hinge, axis,
        // rotation, powered, or multipart state. Check before broad material-name rules.
        if (containsAny(state, "facing=", "axis=", "half=", "hinge=", "part=", "rotation=", "shape=", "powered="))
            return new Classification(Kind.STATEFUL, false, "Block state needs state-aware placement simulation");
        if (containsAny(path, "sand", "gravel", "anvil", "concrete_powder", "dragon_egg", "pointed_dripstone"))
            return new Classification(Kind.GRAVITY, true, "Gravity block; place after its support");
        if (containsAny(path, "stone", "dirt", "grass_block", "deepslate", "planks", "cobblestone",
                "bricks", "concrete", "terracotta", "glass", "log", "wood", "ore", "netherrack"))
            return new Classification(Kind.FOUNDATION, true, "Likely structural block; actual support shape is checked at runtime");
        return new Classification(Kind.NORMAL, true, "Generic placement candidate; full state acknowledgement is still required");
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) if (value.contains(needle)) return true;
        return false;
    }
}
