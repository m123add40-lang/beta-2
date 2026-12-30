package vn.donutbuilder.placement;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.ClickType;

import java.util.OptionalInt;

/** Read-only view of the player's inventory and hotbar. */
public final class MinecraftInventoryView implements InventoryView {
    @Override
    public OptionalInt findHotbarSlot(String itemId) {
        var player = Minecraft.getInstance().player;
        if (player == null || itemId == null) return OptionalInt.empty();
        Identifier id = Identifier.tryParse(itemId);
        if (id == null) return OptionalInt.empty();
        Item wanted = BuiltInRegistries.ITEM.get(id).map(reference -> reference.value()).orElse(null);
        if (wanted == null) return OptionalInt.empty();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.isEmpty() && stack.is(wanted)) return OptionalInt.of(slot);
        }
        return OptionalInt.empty();
    }

    @Override
    public int countHotbar(String itemId) {
        var player = Minecraft.getInstance().player;
        if (player == null || itemId == null) return 0;
        Identifier id = Identifier.tryParse(itemId);
        if (id == null) return 0;
        Item wanted = BuiltInRegistries.ITEM.get(id).map(reference -> reference.value()).orElse(null);
        if (wanted == null) return 0;
        int total = 0;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.isEmpty() && stack.is(wanted)) total += stack.getCount();
        }
        return total;
    }

    /** Move a matching stack from the main inventory into the selected hotbar slot using
     * the normal inventory SWAP operation. Never runs while another screen is open. */
    public boolean ensureHotbarItem(String itemId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null || mc.screen != null) return false;
        if (findHotbarSlot(itemId).isPresent()) return true;
        Identifier id = Identifier.tryParse(itemId);
        if (id == null) return false;
        Item wanted = BuiltInRegistries.ITEM.get(id).map(reference -> reference.value()).orElse(null);
        if (wanted == null) return false;
        int selected = mc.player.getInventory().getSelectedSlot();
        for (int inventoryIndex = 9; inventoryIndex < 36; inventoryIndex++) {
            ItemStack stack = mc.player.getInventory().getItem(inventoryIndex);
            if (!stack.isEmpty() && stack.is(wanted)) {
                // Player inventory menu maps main inventory indices directly to slot IDs.
                mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId,
                        inventoryIndex, selected, ClickType.SWAP, mc.player);
                return findHotbarSlot(itemId).isPresent();
            }
        }
        return false;
    }

    @Override
    public int count(String itemId) {
        var player = Minecraft.getInstance().player;
        if (player == null || itemId == null) return 0;
        Identifier id = Identifier.tryParse(itemId);
        if (id == null) return 0;
        Item wanted = BuiltInRegistries.ITEM.get(id).map(reference -> reference.value()).orElse(null);
        if (wanted == null) return 0;
        int total = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.isEmpty() && stack.is(wanted)) total += stack.getCount();
        }
        return total;
    }
}
