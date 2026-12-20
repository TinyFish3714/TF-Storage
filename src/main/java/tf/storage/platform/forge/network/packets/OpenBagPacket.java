package tf.storage.platform.forge.network.packets;

import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import tf.storage.core.util.NBTHelper;
import tf.storage.platform.forge.TFStorageMod;
import tf.storage.platform.forge.item.TFBagItem;
import tf.storage.platform.forge.menu.provider.BagMenuProvider;

/**
 * Client -> server request to open the TF Bag GUI.
 */
public class OpenBagPacket implements CustomPacketPayload {

    public static final Type<OpenBagPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TFStorageMod.MOD_ID, "open_bag"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenBagPacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
            },
            buf -> new OpenBagPacket());

    public OpenBagPacket() {
    }

    @Override
    public Type<OpenBagPacket> type() {
        return TYPE;
    }

    public static void handle(OpenBagPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }

            ItemStack bagStack = TFBagItem.getOpenableBag(player);

            if (!bagStack.isEmpty()) {
                UUID uuid = NBTHelper.getUUIDFromItemStack(bagStack, "UUID", true);

                if (player.containerMenu != null) {
                    player.containerMenu.broadcastChanges();
                }

                player.openMenu(new BagMenuProvider(bagStack), buf -> buf.writeUUID(uuid));

                TFStorageMod.LOGGER.debug("OpenBagPacket: Opening bag GUI for player {}", player.getName().getString());
            }
        });
    }
}
