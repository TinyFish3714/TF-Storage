package tf.storage.platform.forge.inventory.slot;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import tf.storage.core.inventory.IItemHandlerSelective;
import tf.storage.platform.forge.item.TFUnitItem;
import tf.storage.platform.forge.storage.CellStorageData;
import tf.storage.core.util.NBTHelper;

/**
 * A slot specifically for memory cards (TFUnit items).
 * This class simplifies slot logic, specifically handling memory card related validation and restrictions.
 */
public class CardSlot extends GenericSlot implements ISortingExcluded {

    private final Player owner;

    /**
     * Constructor, creates a memory card specific slot.
     *
     * @param inventory The item handler
     * @param slot The slot index
     * @param posX The slot X coordinate
     * @param posY The slot Y coordinate
     */
    public CardSlot(IItemHandler inventory, int slot, int posX, int posY) {
        this(inventory, slot, posX, posY, null);
    }

    public CardSlot(IItemHandler inventory, int slot, int posX, int posY, Player owner) {
        super(inventory, slot, posX, posY);
        this.owner = owner;
    }

    /**
     * 整理模组可能直接调用 Slot#set 绕过 mayPlace：这里兜底保证卡槽里只会出现
     * TF 单元。被拒收的物品退回玩家背包（或掉在脚下）；多出来的堆叠也退回。
     */
    @Override
    public void set(ItemStack stack) {
        if (owner != null && !owner.level().isClientSide && !stack.isEmpty()) {
            if (!(stack.getItem() instanceof TFUnitItem)) {
                rescue(stack.copy());
                super.set(ItemStack.EMPTY);
                return;
            }
            if (stack.getCount() > getMaxStackSize(stack)) {
                ItemStack extra = stack.copy();
                extra.setCount(stack.getCount() - getMaxStackSize(stack));
                NBTHelper.mutateTag(extra, null, tag -> tag.remove(CellStorageData.TAG_ID));
                CellStorageData.ensureId(extra);
                ItemStack one = stack.copy();
                one.setCount(getMaxStackSize(stack));
                CellStorageData.ensureId(one);
                super.set(one);
                rescue(extra);
                return;
            }
            CellStorageData.ensureId(stack);
        }
        super.set(stack);
    }

    private void rescue(ItemStack stack) {
        if (owner == null || owner.isRemoved() || owner.isDeadOrDying()) {
            return;
        }
        if (!owner.getInventory().add(stack)) {
            owner.drop(stack, false);
        }
    }

    /**
     * Check if the given item stack can be placed in this slot.
     * Only TFUnit type items can be placed in this slot.
     *
     * @param stack The item stack to check
     * @return true if the item is of TFUnit type, false otherwise
     */
    @Override
    public boolean mayPlace(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        if (this.getItemHandler() instanceof IItemHandlerSelective) {
            IItemHandlerSelective selective = (IItemHandlerSelective) this.getItemHandler();
            if (!selective.isItemValidForSlot(this.getSlotIndex(), stack)) {
                return false;
            }
        }

        // Only allow TFUnit type items
        return stack.getItem() instanceof TFUnitItem;
    }

    /**
     * Get the maximum stack limit for this slot.
     * Each slot can only hold one memory card.
     * 
     * @return Always returns 1
     */
    @Override
    public int getMaxStackSize() {
        return 1;
    }

    /**
     * Get the maximum stack limit for the specified item stack in this slot.
     * Memory card slots only allow placing one memory card.
     *
     * @param stack The item stack
     * @return Always returns 1
     */
    @Override
    public int getMaxStackSize(ItemStack stack) {
        return 1;
    }
}
