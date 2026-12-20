package tf.storage.platform.forge.compat;

import java.lang.reflect.Method;
import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import tf.storage.platform.forge.TFStorageMod;

/**
 * Optional Polymorph compatibility (NeoForge 1.21.1).
 * Uses reflection so TF Storage still loads without Polymorph installed.
 */
public final class PolymorphCompat {

    private static final String MOD_ID = "polymorph";
    private static boolean warned;

    private PolymorphCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    @SuppressWarnings("unchecked")
    public static Optional<RecipeHolder<CraftingRecipe>> findPlayerRecipe(AbstractContainerMenu menu, Player player,
                                                                        CraftingInput input, Level level) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        try {
            Class<?> apiClass = Class.forName("com.illusivesoulworks.polymorph.api.PolymorphApi");
            Object instance = apiClass.getMethod("getInstance").invoke(null);
            Object recipeManager = apiClass.getMethod("getRecipeManager").invoke(instance);

            Class<?> managerIface = Class.forName(
                    "com.illusivesoulworks.polymorph.api.common.base.IPolymorphRecipeManager");
            Method getPlayerRecipe = managerIface.getMethod("getPlayerRecipe",
                    AbstractContainerMenu.class, RecipeType.class, net.minecraft.world.item.crafting.RecipeInput.class,
                    Level.class, Player.class);
            Object result = getPlayerRecipe.invoke(recipeManager, menu, RecipeType.CRAFTING, input, level, player);
            if (result instanceof Optional<?> opt && opt.isPresent()
                    && opt.get() instanceof RecipeHolder<?> holder
                    && holder.value() instanceof CraftingRecipe) {
                return Optional.of((RecipeHolder<CraftingRecipe>) holder);
            }
        } catch (Throwable t) {
            if (!warned) {
                warned = true;
                TFStorageMod.LOGGER.warn("TF Storage: Polymorph compatibility unavailable: {}", t.toString());
            }
        }
        return Optional.empty();
    }
}
