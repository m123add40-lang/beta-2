package vn.donutbuilder.placement;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

/** Dependency-free regression checks for planning logic; run with ./gradlew smokeTest. */
public final class CoreSmokeTest {
    private static final class FakeInventory implements InventoryView {
        private final Map<String, Integer> counts = new HashMap<>();
        private final Map<String, Integer> hotbarCounts = new HashMap<>();
        private final Map<String, Integer> slots = new HashMap<>();
        FakeInventory add(String id, int count, int slot) {
            counts.put(id, count); hotbarCounts.put(id, count); slots.put(id, slot); return this;
        }
        FakeInventory addMainInventoryOnly(String id, int totalCount) {
            counts.put(id, totalCount); hotbarCounts.put(id, 0); return this;
        }
        @Override public OptionalInt findHotbarSlot(String id) {
            Integer slot = slots.get(id);
            return slot == null ? OptionalInt.empty() : OptionalInt.of(slot);
        }
        @Override public int countHotbar(String id) { return hotbarCounts.getOrDefault(id, 0); }
        @Override public int count(String id) { return counts.getOrDefault(id, 0); }
    }

    public static void main(String[] args) {
        String stone = "minecraft:stone";
        String sand = "minecraft:sand";
        var targets = List.of(
                new PlacementTarget(new GridPos(0, 1, 0), new BlockKey(sand, "sand"), sand, "gravity"),
                new PlacementTarget(new GridPos(0, 0, 0), new BlockKey(stone, "stone"), stone, "support"),
                new PlacementTarget(new GridPos(1, 0, 0), new BlockKey(stone, "stone"), stone, "normal")
        );
        var inventory = new FakeInventory().add(stone, 2, 0).add(sand, 1, 1);
        var result = new SmartBuildQueue().analyze(targets, inventory);
        check(result.ready().size() == 3, "all targets with hotbar materials should be ready");
        check(result.missingTargets().isEmpty(), "no targets should be missing");
        check(result.ready().get(0).target().placementHint().equals("support"), "support must sort first");
        check(result.ready().get(2).target().placementHint().equals("gravity"), "gravity target should sort after normal");

        var shortInventory = new FakeInventory().add(stone, 1, 0);
        var shortage = new SmartBuildQueue().analyze(targets, shortInventory);
        check(shortage.ready().size() == 1, "only one stone target should be ready");
        check(shortage.missingTargets().size() == 2, "sand and second stone target should be blocked");
        check(shortage.missingMaterials().size() == 2, "both material shortages should be reported");

        // Items in main inventory must not be treated as immediately placeable.
        var mainOnly = new FakeInventory().addMainInventoryOnly(stone, 10);
        var mainOnlyResult = new SmartBuildQueue().analyze(
                List.of(new PlacementTarget(new GridPos(2, 0, 0), new BlockKey(stone, "stone"), stone, "normal")),
                mainOnly);
        check(mainOnlyResult.ready().isEmpty(), "main-inventory-only items must not be marked ready");
        check(mainOnlyResult.missingTargets().size() == 1, "main-inventory-only target must be deferred");
        check(mainOnlyResult.missingMaterials().get(0).availableCount() == 10, "total stock should be reported");
        check(mainOnlyResult.missingMaterials().get(0).missingCount() == 0, "total stock is sufficient");
        check(mainOnlyResult.missingMaterials().get(0).missingHotbarCount() == 1, "hotbar deficit should be reported");

        var door = BlockSemanticClassifier.classify("minecraft:oak_door", "oak_door[facing=north,half=lower]");
        check(door.kind() == BlockSemanticClassifier.Kind.MULTIBLOCK, "doors must be recognized as multi-block");
        check(!door.safeForGenericClick(), "multi-block placements must not use generic click automation");
        var redstone = BlockSemanticClassifier.classify("minecraft:repeater", "repeater[facing=east,delay=2]");
        check(redstone.kind() == BlockSemanticClassifier.Kind.REDSTONE, "repeater must be classified as redstone");
        var stairs = BlockSemanticClassifier.classify("minecraft:stone_brick_stairs", "stairs[facing=west,half=top]");
        check(stairs.kind() == BlockSemanticClassifier.Kind.STATEFUL, "oriented stairs must require state-aware placement");
        var gravity = BlockSemanticClassifier.classify("minecraft:sand", "sand[]");
        check(gravity.kind() == BlockSemanticClassifier.Kind.GRAVITY, "sand must be classified as gravity block");

        BuildSession session = new BuildSession();
        session.loadPlan(result.ready(), result.missingTargets().size());
        session.markCompleted();
        check(session.completed() == 1, "session completion counter should advance");
        check(session.percent() > 0, "session progress should be non-zero");
        System.out.println("DonutBuilder core smoke tests passed");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
