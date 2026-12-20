package tf.storage.platform.forge.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

public class PreserveNbtRecipeSerializer implements RecipeSerializer<PreserveNbtRecipe> {

    public static final MapCodec<PreserveNbtRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            com.mojang.serialization.Codec.STRING.optionalFieldOf("group", "").forGetter(PreserveNbtRecipe::getGroup),
            CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC)
                    .forGetter(PreserveNbtRecipe::category),
            ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(PreserveNbtRecipe::resultStack),
            com.mojang.serialization.Codec.BOOL.optionalFieldOf("show_notification", true)
                    .forGetter(PreserveNbtRecipe::showNotificationFlag)
    ).apply(inst, PreserveNbtRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, PreserveNbtRecipe> STREAM_CODEC = StreamCodec.of(
            PreserveNbtRecipeSerializer::toNetwork, PreserveNbtRecipeSerializer::fromNetwork);

    private static PreserveNbtRecipe fromNetwork(RegistryFriendlyByteBuf buf) {
        String group = buf.readUtf();
        CraftingBookCategory category = buf.readEnum(CraftingBookCategory.class);
        ShapedRecipePattern pattern = ShapedRecipePattern.STREAM_CODEC.decode(buf);
        ItemStack result = ItemStack.STREAM_CODEC.decode(buf);
        boolean showNotification = buf.readBoolean();
        return new PreserveNbtRecipe(group, category, pattern, result, showNotification);
    }

    private static void toNetwork(RegistryFriendlyByteBuf buf, PreserveNbtRecipe recipe) {
        buf.writeUtf(recipe.getGroup());
        buf.writeEnum(recipe.category());
        ShapedRecipePattern.STREAM_CODEC.encode(buf, recipe.pattern);
        ItemStack.STREAM_CODEC.encode(buf, recipe.resultStack());
        buf.writeBoolean(recipe.showNotificationFlag());
    }

    @Override
    public MapCodec<PreserveNbtRecipe> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, PreserveNbtRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}
