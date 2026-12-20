package tf.storage.platform.forge.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import tf.storage.platform.forge.item.TFBagItem;
import tf.storage.platform.forge.item.TFUnitItem;

public class PreserveNbtRecipe extends ShapedRecipe implements CraftingRecipe {

    public PreserveNbtRecipe(ResourceLocation id, String group, CraftingBookCategory category, int width, int height,
                             NonNullList<net.minecraft.world.item.crafting.Ingredient> ingredients, ItemStack result) {
        super(id, group, category, width, height, ingredients, result);
    }

    @Override
    public ItemStack assemble(CraftingContainer container, net.minecraft.core.RegistryAccess registryAccess) {
        ItemStack result = super.assemble(container, registryAccess);
        if (result.isEmpty()) {
            return result;
        }

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            // 升级配方要保留输入容器的 NBT：
            //  - TFUnit -> TFUnit（存储卡升级，带 TFStorageId/摘要）
            //  - TFBag  -> TFBag（背包升级，带 UUID/MemoryCards/TFBag 设置）
            // 之前只处理了 TFUnit，导致 TF Bag (Large) 一升级就丢掉卡槽和设置。
            boolean sameUnit = stack.getItem() instanceof TFUnitItem && result.getItem() instanceof TFUnitItem;
            boolean sameBag = stack.getItem() instanceof TFBagItem && result.getItem() instanceof TFBagItem;
            if (!stack.isEmpty() && stack.hasTag() && (sameUnit || sameBag)) {
                result.setTag(stack.getTag().copy());
                break;
            }
        }
        return result;
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        return super.matches(container, level);
    }
}
