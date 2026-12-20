package tf.storage.platform.forge.compat;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;
import tf.storage.platform.forge.TFStorageMod;

/**
 * Optional Polymorph compatibility (Forge 1.20.1).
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

    /**
     * Ask Polymorph for the player's selected crafting recipe, including conflicting alternatives.
     * Returns empty if Polymorph is absent or no recipe matches.
     */
    @SuppressWarnings("unchecked")
    public static Optional<CraftingRecipe> findPlayerRecipe(AbstractContainerMenu menu, Player player,
                                                            Container craftMatrix, Level level) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        try {
            Class<?> apiClass = Class.forName("com.illusivesoulworks.polymorph.api.PolymorphApi");
            Object common = apiClass.getMethod("common").invoke(null);

            Class<?> commonIface = Class.forName(
                    "com.illusivesoulworks.polymorph.api.common.base.IPolymorphCommon");
            Object dataOpt = commonIface.getMethod("getRecipeData", Player.class).invoke(common, player);
            if (!(dataOpt instanceof Optional<?> opt) || opt.isEmpty()) {
                return Optional.empty();
            }
            Object data = opt.get();

            Class<?> playerData = Class.forName(
                    "com.illusivesoulworks.polymorph.api.common.capability.IPlayerRecipeData");
            playerData.getMethod("setContainerMenu", AbstractContainerMenu.class).invoke(data, menu);

            Class<?> recipeData = Class.forName(
                    "com.illusivesoulworks.polymorph.api.common.capability.IRecipeData");
            Method getRecipe = recipeData.getMethod("getRecipe", RecipeType.class, Container.class,
                    Level.class, java.util.List.class);
            Object result = getRecipe.invoke(data, RecipeType.CRAFTING, craftMatrix, level, new ArrayList<>());
            if (result instanceof Optional<?> recipeOpt && recipeOpt.isPresent()
                    && recipeOpt.get() instanceof CraftingRecipe recipe) {
                return Optional.of(recipe);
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
