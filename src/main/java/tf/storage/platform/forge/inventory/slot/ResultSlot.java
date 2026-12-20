package tf.storage.platform.forge.inventory.slot;

import java.util.Optional;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.EventHooks;
import net.minecraft.world.item.crafting.CraftingInput;

/**
 * A slot for crafting results.
 * Handles recipe unlocking and remaining items distribution.
 */
public class ResultSlot extends Slot implements ISortingExcluded {
    
    private final Player player;
    private final CraftingContainer craftMatrix;
    private int amountCrafted;

    public ResultSlot(CraftingContainer craftMatrix, ResultContainer craftResult,
                      int index, int xPosition, int yPosition, Player player) {
        super(craftResult, index, xPosition, yPosition);

        this.player = player;
        this.craftMatrix = craftMatrix;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }

    @Override
    public ItemStack remove(int amount) {
        if (this.hasItem()) {
            this.amountCrafted += Math.min(amount, this.getItem().getCount());
        }

        return super.remove(amount);
    }

    @Override
    protected void onQuickCraft(ItemStack stack, int amount) {
        this.amountCrafted += amount;
        this.checkTakeAchievements(stack);
    }

    @Override
    protected void onSwapCraft(int amount) {
        this.amountCrafted += amount;
    }

    @Override
    protected void checkTakeAchievements(ItemStack stack) {
        if (this.amountCrafted > 0) {
            stack.onCraftedBy(this.player.level(), this.player, this.amountCrafted);
            EventHooks.firePlayerCraftingEvent(this.player, stack, this.craftMatrix);
        }

        this.amountCrafted = 0;

        if (this.container instanceof ResultContainer resultContainer) {
            resultContainer.awardUsedRecipes(this.player, this.craftMatrix.getItems());
        }
    }

    @Override
    public void onTake(Player player, ItemStack stack) {
        this.checkTakeAchievements(stack);
        net.minecraft.world.item.crafting.CraftingInput.Positioned positioned =
                this.craftMatrix.asPositionedCraftInput();
        CraftingInput recipeInput = positioned.input();
        int left = positioned.left();
        int top = positioned.top();
        CommonHooks.setCraftingPlayer(player);
        Level level = player.level();
        NonNullList<ItemStack> remainingItems = level.getRecipeManager()
                .getRemainingItemsFor(RecipeType.CRAFTING, recipeInput, level);
        CommonHooks.setCraftingPlayer(null);
        int gridWidth = this.craftMatrix.getWidth();
        for (int row = 0; row < recipeInput.height(); row++) {
            for (int col = 0; col < recipeInput.width(); col++) {
                int gridIndex = col + left + (row + top) * gridWidth;
                ItemStack stackInSlot = this.craftMatrix.getItem(gridIndex);
                ItemStack remainingItemsInSlot = remainingItems.get(col + row * recipeInput.width());
                if (!stackInSlot.isEmpty()) {
                    this.craftMatrix.removeItem(gridIndex, 1);
                    stackInSlot = this.craftMatrix.getItem(gridIndex);
                }
                if (!remainingItemsInSlot.isEmpty()) {
                    if (stackInSlot.isEmpty()) {
                        this.craftMatrix.setItem(gridIndex, remainingItemsInSlot);
                    } else if (ItemStack.isSameItem(stackInSlot, remainingItemsInSlot)
                            && ItemStack.isSameItemSameComponents(stackInSlot, remainingItemsInSlot)) {
                        remainingItemsInSlot.grow(stackInSlot.getCount());
                        this.craftMatrix.setItem(gridIndex, remainingItemsInSlot);
                    } else if (!this.player.getInventory().add(remainingItemsInSlot)) {
                        this.player.drop(remainingItemsInSlot, false);
                    }
                }
            }
        }
        this.craftMatrix.setChanged();
        if (this.player.containerMenu instanceof tf.storage.platform.forge.menu.BagMenu bagMenu) {
            bagMenu.syncCraftingSlots();
        }
    }
}
