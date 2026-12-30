package vn.donutbuilder.placement;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import vn.donutbuilder.DonutBuilderSettings;

/**
 * Conservative client-side executor. It uses the ordinary vanilla useItemOn interaction path;
 * it does not craft, move inventory items, send custom packets, or bypass server protections.
 * A target is advanced only after the client world reflects the requested block type.
 */
public final class MinecraftPlacementExecutor implements PlacementExecutor {
    private final LitematicaRuntimeBridge schematic;
    private BlockPos pendingPos;
    private int pendingChecks;
    private boolean running;

    public MinecraftPlacementExecutor(LitematicaRuntimeBridge schematic) {
        this.schematic = schematic;
    }

    @Override
    public Result tryPlace(PlacementPlanner.PlannedBlock planned) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gameMode == null) return Result.PAUSED;
        if (planned == null || planned.target() == null) return Result.INVALID_TARGET;
        PlacementTarget target = planned.target();
        // Generic face-click placement cannot guarantee exact state for these semantic
        // families. Defer them rather than creating a wrong door/bed/redstone/oriented block.
        String semantic = target.placementHint() == null ? "unknown" : target.placementHint().toLowerCase(java.util.Locale.ROOT);
        if (semantic.equals("multiblock") || semantic.equals("redstone") || semantic.equals("attached")
                || semantic.equals("stateful") || semantic.equals("unknown")) return Result.INVALID_TARGET;
        BlockPos targetPos = new BlockPos(target.position().x(), target.position().y(), target.position().z());

        // Wait for the server-synchronized client-world update before advancing the queue.
        // This is an observed state acknowledgement, not proof of server permission in advance.
        if (pendingPos != null) {
            if (!pendingPos.equals(targetPos)) return Result.PAUSED;
            // Acknowledge only the complete requested BlockState, including properties
            // such as facing, half, axis, waterlogged and powered. Matching the block ID
            // alone can incorrectly mark a visibly wrong placement as complete.
            if (schematic.isTargetAlreadyCorrect(target)) {
                clearPending();
                return Result.PLACED_OR_ACCEPTED;
            }
            if (++pendingChecks >= 4) {
                clearPending();
                return Result.REJECTED;
            }
            return Result.RETRYABLE;
        }

        if (schematic.isTargetAlreadyCorrect(target)) return Result.PLACED_OR_ACCEPTED;
        // Do not overwrite a different existing block, and do not silently accept a
        // same-type block with incorrect properties. Such cases need a dedicated
        // correction/removal policy and are deliberately blocked in this safe build.
        if (schematic.targetBlockTypePresent(target)) return Result.INVALID_TARGET;
        BlockState targetState = mc.level.getBlockState(targetPos);
        if (!targetState.canBeReplaced()) return Result.INVALID_TARGET;
        if (!DonutBuilderSettings.isWithinRange(mc.player.getX(), mc.player.getY(), mc.player.getZ(), target.position()))
            return Result.PAUSED;

        MinecraftInventoryView inventory = new MinecraftInventoryView();
        inventory.ensureHotbarItem(target.requiredItemId());
        var slot = inventory.findHotbarSlot(target.requiredItemId());
        // The plan may have become stale after the player used or moved an item.
        // Stop instead of advancing or repeatedly clicking with the wrong stack.
        if (slot.isEmpty()) return Result.INVALID_TARGET;
        mc.player.getInventory().setSelectedSlot(slot.getAsInt());

        // Use an adjacent solid support face. Unsupported/attached placements are safely deferred.
        BlockHitResult hit = findSupportHit(mc, targetPos);
        if (hit == null) return Result.RETRYABLE;
        var result = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        if (!result.consumesAction()) return Result.RETRYABLE;

        pendingPos = targetPos.immutable();
        pendingChecks = 0;
        running = true;
        return Result.RETRYABLE;
    }

    private BlockHitResult findSupportHit(Minecraft mc, BlockPos target) {
        // Deterministic face order: floor, north, south, west, east, ceiling.
        Direction[] order = { Direction.DOWN, Direction.NORTH, Direction.SOUTH,
                Direction.WEST, Direction.EAST, Direction.UP };
        for (Direction towardSupport : order) {
            BlockPos supportPos = target.relative(towardSupport);
            BlockState support = mc.level.getBlockState(supportPos);
            if (support.isAir() || support.getCollisionShape(mc.level, supportPos).isEmpty()) continue;
            Direction clickedFace = towardSupport.getOpposite();
            Vec3 hitPoint = Vec3.atCenterOf(supportPos).add(
                    clickedFace.getStepX() * 0.499, clickedFace.getStepY() * 0.499,
                    clickedFace.getStepZ() * 0.499);
            double reach = mc.player.getEyePosition().distanceToSqr(hitPoint);
            if (reach > DonutBuilderSettings.placementRange() * DonutBuilderSettings.placementRange()) continue;
            return new BlockHitResult(hitPoint, clickedFace, supportPos, false);
        }
        return null;
    }

    private void clearPending() {
        pendingPos = null;
        pendingChecks = 0;
        running = false;
    }

    @Override public void stop() { clearPending(); }
    @Override public boolean isRunning() { return running; }
}
