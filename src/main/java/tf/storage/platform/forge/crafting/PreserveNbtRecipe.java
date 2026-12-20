package tf.storage.platform.forge.crafting;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import tf.storage.platform.forge.item.TFBagItem;
import tf.storage.platform.forge.item.TFUnitItem;

public class PreserveNbtRecipe extends ShapedRecipe {

    private final ItemStack resultStack;
    private final boolean showNotificationFlag;

    public PreserveNbtRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern,
                             ItemStack result, boolean showNotification) {
        super(group, category, pattern, result, showNotification);
        this.resultStack = result;
        this.showNotificationFlag = showNotification;
    }

    public ItemStack resultStack() {
        return this.resultStack;
    }

    public boolean showNotificationFlag() {
        return this.showNotificationFlag;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return tf.storage.platform.forge.ModRegistry.PRESERVE_NBT_RECIPE.get();
    }

    @Override
    public ItemStack assemble(CraftingInput input, net.minecraft.core.HolderLookup.Provider registryAccess) {
        ItemStack result = super.assemble(input, registryAccess);
        if (result.isEmpty()) {
            return result;
        }

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            boolean sameUnit = stack.getItem() instanceof TFUnitItem && result.getItem() instanceof TFUnitItem;
            boolean sameBag = stack.getItem() instanceof TFBagItem && result.getItem() instanceof TFBagItem;
            if (!stack.isEmpty() && (sameUnit || sameBag)) {
                net.minecraft.nbt.CompoundTag inputTag =
                        tf.storage.core.util.NBTHelper.getRootCompoundTag(stack, false);
                if (inputTag != null) {
                    result.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                            net.minecraft.world.item.component.CustomData.of(inputTag.copy()));
                    break;
                }
            }
        }
        return result;
    }
}
