package vn.donutbuilder.placement;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Best-effort runtime adapter for Litematica 1.21.x. Reflection is intentional: Litematica
 * does not expose a stable public API and must remain an optional runtime dependency.
 * Coordinates returned by getEnclosingBox() are placement/world coordinates.
 */
public final class LitematicaRuntimeBridge implements LitematicaBridge {
    private static final String DATA_MANAGER = "fi.dy.masa.litematica.data.DataManager";
    private static final String SCHEMATIC_WORLD_HANDLER = "fi.dy.masa.litematica.world.SchematicWorldHandler";
    private static final int HARD_SCAN_LIMIT = 250_000;
    private final Map<Long, BlockState> scannedStates = new ConcurrentHashMap<>();
    private volatile String lastError = "";

    @Override
    public boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded("litematica");
    }

    @Override
    public Optional<String> activePlacementName() {
        try {
            Object placement = selectedPlacement();
            if (placement == null) return Optional.empty();
            Object name = invoke(placement, "getName");
            return name instanceof String value && !value.isBlank() ? Optional.of(value) : Optional.empty();
        } catch (ReflectiveOperationException | LinkageError ex) {
            lastError = concise(ex);
            return Optional.empty();
        }
    }

    @Override
    public List<PlacementTarget> getPendingTargets(int maxTargets) {
        scannedStates.clear();
        lastError = "";
        if (!isLoaded() || maxTargets <= 0) return List.of();
        try {
            Object placement = selectedPlacement();
            if (placement == null) {
                lastError = "No selected Litematica placement";
                return List.of();
            }
            Object box = invoke(placement, "getEnclosingBox");
            if (box == null) {
                lastError = "Selected placement has no bounding box";
                return List.of();
            }
            int minX = readBound(box, "minX", "getMinX");
            int minY = readBound(box, "minY", "getMinY");
            int minZ = readBound(box, "minZ", "getMinZ");
            int maxX = readBound(box, "maxX", "getMaxX");
            int maxY = readBound(box, "maxY", "getMaxY");
            int maxZ = readBound(box, "maxZ", "getMaxZ");
            long volume = (long)(maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
            if (volume <= 0 || volume > HARD_SCAN_LIMIT) {
                lastError = "Placement scan refused: bounding box volume " + volume + " exceeds limit";
                return List.of();
            }

            Object schematicWorld = schematicWorld();
            Minecraft mc = Minecraft.getInstance();
            if (schematicWorld == null || mc.level == null) {
                lastError = "Schematic world or client world is unavailable";
                return List.of();
            }
            List<PlacementTarget> targets = new ArrayList<>();
            for (int y = minY; y <= maxY && targets.size() < maxTargets; y++) {
                for (int z = minZ; z <= maxZ && targets.size() < maxTargets; z++) {
                    for (int x = minX; x <= maxX && targets.size() < maxTargets; x++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        BlockState desired = readBlockState(schematicWorld, pos);
                        if (desired == null || desired.isAir()) continue;
                        if (desired.equals(mc.level.getBlockState(pos))) continue;
                        Block block = desired.getBlock();
                        String blockId = BuiltInRegistries.BLOCK.getKey(block).toString();
                        String itemId = BuiltInRegistries.ITEM.getKey(block.asItem()).toString();
                        if (itemId.equals("minecraft:air")) continue;
                        GridPos gridPos = new GridPos(x, y, z);
                        PlacementTarget target = new PlacementTarget(
                                gridPos,
                                new BlockKey(blockId, desired.toString()),
                                itemId,
                                BlockSemanticClassifier.classify(blockId, desired.toString()).kind().name().toLowerCase(java.util.Locale.ROOT));
                        targets.add(target);
                        scannedStates.put(pos.asLong(), desired);
                    }
                }
            }
            return List.copyOf(targets);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
            lastError = concise(ex);
            scannedStates.clear();
            return List.of();
        }
    }

    @Override
    public boolean isTargetAlreadyCorrect(PlacementTarget target) {
        if (target == null || target.position() == null) return false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        BlockPos pos = new BlockPos(target.position().x(), target.position().y(), target.position().z());
        BlockState expected = scannedStates.get(pos.asLong());
        return expected != null && expected.equals(mc.level.getBlockState(pos));
    }

    /** Desired state captured by the most recent scan, used by the executor for acknowledgement. */
    public Optional<BlockState> desiredState(PlacementTarget target) {
        if (target == null || target.position() == null) return Optional.empty();
        BlockPos pos = new BlockPos(target.position().x(), target.position().y(), target.position().z());
        return Optional.ofNullable(scannedStates.get(pos.asLong()));
    }

    /** Checks block identity only; used to block unsafe overwrites when properties differ. */
    public boolean targetBlockTypePresent(PlacementTarget target) {
        if (target == null || target.position() == null || target.desiredBlock() == null) return false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        BlockPos pos = new BlockPos(target.position().x(), target.position().y(), target.position().z());
        String actual = BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(pos).getBlock()).toString();
        return actual.equals(target.desiredBlock().blockId());
    }

    public String diagnostic() {
        if (!isLoaded()) return "Litematica not detected";
        Optional<String> placement = activePlacementName();
        if (placement.isEmpty()) return "Litematica detected · no selected placement/API unavailable";
        return "Litematica detected · " + placement.get() + (lastError.isBlank() ? "" : " · " + lastError);
    }

    private Object selectedPlacement() throws ReflectiveOperationException {
        Class<?> dataManager = Class.forName(DATA_MANAGER, false, getClass().getClassLoader());
        Object manager = invokeStatic(dataManager, "getSchematicPlacementManager");
        return manager == null ? null : invoke(manager, "getSelectedSchematicPlacement");
    }

    private Object schematicWorld() throws ReflectiveOperationException {
        Class<?> handler = Class.forName(SCHEMATIC_WORLD_HANDLER, false, getClass().getClassLoader());
        return invokeStatic(handler, "getSchematicWorld");
    }

    private static BlockState readBlockState(Object world, BlockPos pos) throws ReflectiveOperationException {
        for (Method method : world.getClass().getMethods()) {
            if (method.getName().equals("getBlockState") && method.getParameterCount() == 1
                    && method.getParameterTypes()[0].isAssignableFrom(BlockPos.class)) {
                Object value = method.invoke(world, pos);
                return value instanceof BlockState state ? state : null;
            }
        }
        throw new NoSuchMethodException("Schematic world getBlockState(BlockPos)");
    }

    private static int readBound(Object box, String fieldName, String getter) throws ReflectiveOperationException {
        try {
            Method method = box.getClass().getMethod(getter);
            return ((Number) method.invoke(box)).intValue();
        } catch (NoSuchMethodException ignored) {
            for (Class<?> type = box.getClass(); type != null; type = type.getSuperclass()) {
                try {
                    Field field = type.getDeclaredField(fieldName);
                    field.setAccessible(true);
                    return ((Number) field.get(box)).intValue();
                } catch (NoSuchFieldException ignoredField) { /* inspect parent */ }
            }
            throw new NoSuchFieldException("Bounding box coordinate " + fieldName);
        }
    }


    private static Object invokeStatic(Class<?> owner, String name) throws ReflectiveOperationException {
        return owner.getMethod(name).invoke(null);
    }

    private static Object invoke(Object owner, String name) throws ReflectiveOperationException {
        return owner.getClass().getMethod(name).invoke(owner);
    }

    private static String concise(Throwable error) {
        Throwable cause = error instanceof java.lang.reflect.InvocationTargetException ite && ite.getCause() != null
                ? ite.getCause() : error;
        return cause.getClass().getSimpleName() + (cause.getMessage() == null ? "" : ": " + cause.getMessage());
    }
}
