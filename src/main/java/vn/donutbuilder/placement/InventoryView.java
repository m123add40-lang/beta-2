package vn.donutbuilder.placement;

import java.util.OptionalInt;

/** Read-only inventory abstraction. Counts distinguish usable hotbar stock from total stock. */
public interface InventoryView {
    OptionalInt findHotbarSlot(String itemId);
    /** Number of items in the hotbar that the placement executor can select immediately. */
    int countHotbar(String itemId);
    /** Number of items in the complete player inventory, including the hotbar. */
    int count(String itemId);
}
