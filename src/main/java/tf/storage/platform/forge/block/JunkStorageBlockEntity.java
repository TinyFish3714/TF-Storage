package tf.storage.platform.forge.block;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import tf.storage.core.util.NBTHelper;
import tf.storage.platform.forge.ModRegistry;
import tf.storage.platform.forge.inventory.handler.BasicHandler;
import tf.storage.platform.forge.menu.JunkStorageMenu;

/**
 * Block Entity for Junk Storage Unit.
 * Stores up to 270 slots of non-stackable items (maxStackSize == 1),
 * with up to 256 identical items (same item + same NBT) stacked per slot.
 */
public class JunkStorageBlockEntity extends BlockEntity implements MenuProvider {

    public static final int SLOT_COUNT = 264;
    public static final int MAX_STACK_SIZE = 256;
    private static final String TAG_ITEMS = "Items";

    private final BasicHandler itemHandler;
    private LazyOptional<IItemHandler> itemHandlerLazy;

    public JunkStorageBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.JUNK_STORAGE_BE.get(), pos, state);
        this.itemHandler = new BasicHandler(SLOT_COUNT, MAX_STACK_SIZE, true, TAG_ITEMS) {
            @Override
            public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
                return !stack.isEmpty() && stack.getMaxStackSize() == 1;
            }

            @Override
            public int getSlotLimit(int slot) {
                return MAX_STACK_SIZE;
            }

            @Override
            public int getItemStackLimit(int slot, @Nonnull ItemStack stack) {
                return isItemValid(slot, stack) ? MAX_STACK_SIZE : 0;
            }

            @Override
            public void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
                JunkStorageBlockEntity.this.setChanged();
            }
        };
        this.itemHandlerLazy = LazyOptional.of(() -> this.itemHandler);
    }

    public BasicHandler getItemHandler() {
        return this.itemHandler;
    }

    public boolean isUseableByPlayer(Player player) {
        if (this.level == null || this.level.getBlockEntity(this.worldPosition) != this) {
            return false;
        }
        return player.distanceToSqr(
                this.worldPosition.getX() + 0.5D,
                this.worldPosition.getY() + 0.5D,
                this.worldPosition.getZ() + 0.5D) <= 64.0D;
    }

    public void performGuiAction(Player player, int action, int elementId) {
        if (action == tf.storage.platform.forge.network.GuiActions.Chest.MOVE_ITEMS) {
            int op = elementId & 0x7FFF;
            boolean shift = (elementId & 0x8000) != 0;
            if (op >= 0 && op < 6) {
                IItemHandler inventory = this.itemHandler;
                net.minecraftforge.items.IItemHandlerModifiable playerMainInv = new net.minecraftforge.items.wrapper.RangedWrapper(
                        new net.minecraftforge.items.wrapper.InvWrapper(player.getInventory()), 0, player.getInventory().items.size());
                net.minecraftforge.items.IItemHandlerModifiable offhandInv = new net.minecraftforge.items.wrapper.PlayerOffhandInvWrapper(player.getInventory());
                net.minecraftforge.items.IItemHandler playerInv = new net.minecraftforge.items.wrapper.CombinedInvWrapper(playerMainInv, offhandInv);

                tf.storage.core.inventory.SlotRange junkSlotRange = new tf.storage.core.inventory.SlotRange(inventory);
                tf.storage.core.inventory.SlotRange playerSlotRange = new tf.storage.core.inventory.SlotRange(9, 27);

                switch (op) {
                    case 0 -> {
                        if (shift) {
                            tf.storage.core.util.StackHelper.tryMoveAllItems(playerInv, inventory);
                        } else {
                            tf.storage.core.util.StackHelper.tryMoveAllItemsWithinSlotRange(playerInv, inventory, playerSlotRange, junkSlotRange);
                        }
                    }
                    case 1 -> {
                        if (shift) {
                            tf.storage.core.util.StackHelper.tryMoveMatchingItems(playerInv, inventory);
                        } else {
                            tf.storage.core.util.StackHelper.tryMoveMatchingItemsWithinSlotRange(playerInv, inventory, playerSlotRange, junkSlotRange);
                        }
                    }
                    case 2 -> tf.storage.core.util.StackHelper.leaveOneFullStackOfEveryItem(playerInv, inventory, true);
                    case 3 -> tf.storage.core.util.StackHelper.fillStacksOfMatchingItems(inventory, playerInv);
                    case 4 -> tf.storage.core.util.StackHelper.tryMoveMatchingItems(inventory, playerInv);
                    case 5 -> tf.storage.core.util.StackHelper.tryMoveAllItems(inventory, playerInv);
                    default -> {
                    }
                }
                setChanged();
            }
        } else if (action == tf.storage.platform.forge.network.GuiActions.Chest.SORT_ITEMS && elementId >= 0 && elementId <= 1) {
            if (elementId == 0) {
                tf.storage.core.util.StackHelper.sortInventoryWithinRange(this.itemHandler, new tf.storage.core.inventory.SlotRange(0, this.itemHandler.getSlots()));
                setChanged();
            } else {
                net.minecraftforge.items.IItemHandlerModifiable inv = new net.minecraftforge.items.wrapper.RangedWrapper(
                        new net.minecraftforge.items.wrapper.InvWrapper(player.getInventory()), 0, player.getInventory().items.size());
                tf.storage.core.util.StackHelper.sortInventoryWithinRange(inv, new tf.storage.core.inventory.SlotRange(9, 27));
            }
        }
    }

    public int getComparatorSignal() {
        int nonEmpty = 0;
        float fill = 0.0F;
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack stack = this.itemHandler.getStackInSlot(i);
            if (!stack.isEmpty()) {
                fill += Math.min(1.0F, (float) stack.getCount() / (float) MAX_STACK_SIZE);
                nonEmpty++;
            }
        }
        fill /= (float) SLOT_COUNT;
        return (int) Math.floor(fill * 14.0F) + (nonEmpty > 0 ? 1 : 0);
    }

    @Override
    protected void saveAdditional(@Nonnull CompoundTag tag) {
        super.saveAdditional(tag);
        NonNullList<ItemStack> list = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        for (int i = 0; i < SLOT_COUNT; i++) {
            list.set(i, this.itemHandler.getStackInSlot(i));
        }
        NBTHelper.writeItemsToTag(tag, list, TAG_ITEMS);
    }

    @Override
    public void load(@Nonnull CompoundTag tag) {
        super.load(tag);
        NonNullList<ItemStack> list = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        NBTHelper.readStoredItemsFromTag(tag, list, TAG_ITEMS);
        for (int i = 0; i < SLOT_COUNT; i++) {
            this.itemHandler.setStackInSlot(i, list.get(i));
        }
    }

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return this.itemHandlerLazy.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.itemHandlerLazy.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        this.itemHandlerLazy = LazyOptional.of(() -> this.itemHandler);
    }

    @Nonnull
    @Override
    public Component getDisplayName() {
        return Component.translatable("block.tfstorage.junk_storage_unit");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, @Nonnull Inventory playerInventory, @Nonnull Player player) {
        return new JunkStorageMenu(containerId, playerInventory, this);
    }
}
