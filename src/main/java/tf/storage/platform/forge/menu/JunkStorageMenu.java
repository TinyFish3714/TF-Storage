package tf.storage.platform.forge.menu;

import javax.annotation.Nonnull;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import tf.storage.core.inventory.MergeSlotRange;
import tf.storage.platform.forge.ModRegistry;
import tf.storage.platform.forge.block.JunkStorageBlockEntity;
import tf.storage.platform.forge.inventory.slot.GenericSlot;

/**
 * Menu for Junk Storage Unit (270 slots = 30 rows x 9 cols, 5 visible rows with scrolling).
 */
public class JunkStorageMenu extends BaseMenu {

    public static final int COLUMNS = 12;
    public static final int TOTAL_ROWS = 22;
    public static final int VISIBLE_ROWS = 7;
    public static final int MAX_SCROLL_ROW = TOTAL_ROWS - VISIBLE_ROWS; // 25

    private final JunkStorageBlockEntity blockEntity;
    private int scrollRow = 0;

    public JunkStorageMenu(int containerId, Inventory playerInventory, JunkStorageBlockEntity blockEntity) {
        super(ModRegistry.JUNK_STORAGE_MENU.get(), containerId, playerInventory.player, blockEntity.getItemHandler());
        this.blockEntity = blockEntity;
        this.addCustomInventorySlots();
        this.addPlayerInventorySlots(35, 174);
    }

    public JunkStorageMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, buf));
    }

    private static JunkStorageBlockEntity getBlockEntity(Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        var pos = buf.readBlockPos();
        var level = playerInventory.player.level();
        var be = level.getBlockEntity(pos);
        if (be instanceof JunkStorageBlockEntity junkBe) {
            return junkBe;
        }
        throw new IllegalStateException("Block entity at " + pos + " is not a JunkStorageBlockEntity");
    }

    @Override
    protected void addCustomInventorySlots() {
        int start = this.slots.size();
        IItemHandler handler = this.blockEntity.getItemHandler();
        for (int row = 0; row < TOTAL_ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                int index = row * COLUMNS + col;
                int x = row < VISIBLE_ROWS ? (8 + col * 18) : -2000;
                int y = row < VISIBLE_ROWS ? (35 + row * 18) : -2000;
                this.addSlot(new JunkSlot(handler, index, x, y));
            }
        }
        this.customInventorySlots = new MergeSlotRange(start, TOTAL_ROWS * COLUMNS);
    }

    public void setScrollRow(int newRow) {
        int clamped = Math.max(0, Math.min(MAX_SCROLL_ROW, newRow));
        this.scrollRow = clamped;
        int start = this.customInventorySlots.first;
        for (int row = 0; row < TOTAL_ROWS; row++) {
            int visibleRow = row - clamped;
            boolean visible = visibleRow >= 0 && visibleRow < VISIBLE_ROWS;
            for (int col = 0; col < COLUMNS; col++) {
                Slot slot = this.slots.get(start + row * COLUMNS + col);
                if (slot instanceof JunkSlot junkSlot) {
                    junkSlot.setPosition(visible ? (8 + col * 18) : -2000, visible ? (35 + visibleRow * 18) : -2000);
                }
            }
        }
    }

    public int getScrollRow() {
        return this.scrollRow;
    }

    public JunkStorageBlockEntity getBlockEntity() {
        return this.blockEntity;
    }

    @Override
    public boolean stillValid(@Nonnull Player player) {
        return this.blockEntity.isUseableByPlayer(player);
    }

    /**
     * Slot that only accepts non-stackable items and supports dynamic repositioning for scrolling.
     */
    private static class JunkSlot extends GenericSlot {
        public JunkSlot(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition);
        }

        @Override
        public boolean mayPlace(@Nonnull ItemStack stack) {
            return !stack.isEmpty() && stack.getMaxStackSize() == 1 && super.mayPlace(stack);
        }

        public void setPosition(int newX, int newY) {
            setSlotPos(this, newX, newY);
        }
    }

    private static java.lang.reflect.Field slotXField;
    private static java.lang.reflect.Field slotYField;
    private static boolean slotFieldsResolved = false;

    private static void setSlotPos(Slot slot, int newX, int newY) {
        if (!slotFieldsResolved) {
            slotFieldsResolved = true;
            for (String[] pair : new String[][] { { "f_40220_", "f_40221_" }, { "x", "y" }, { "xPos", "yPos" } }) {
                try {
                    slotXField = Slot.class.getDeclaredField(pair[0]);
                    slotYField = Slot.class.getDeclaredField(pair[1]);
                    slotXField.setAccessible(true);
                    slotYField.setAccessible(true);
                    break;
                } catch (NoSuchFieldException ignored) {
                }
            }
        }
        if (slotXField != null && slotYField != null) {
            try {
                slotXField.setInt(slot, newX);
                slotYField.setInt(slot, newY);
            } catch (IllegalAccessException ignored) {
            }
        }
    }
}
