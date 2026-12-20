package tf.storage.platform.forge.network.packets;

import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import tf.storage.platform.forge.TFStorageMod;
import tf.storage.platform.forge.menu.BaseMenu;

/**
 * Server -> client slot sync for large stack sizes.
 */
public class SyncSlotPacket implements CustomPacketPayload {

    public static final Type<SyncSlotPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TFStorageMod.MOD_ID, "sync_slot"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncSlotPacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeInt(packet.containerId);
                buf.writeVarInt(packet.slotNum);
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, packet.stack);
            },
            buf -> new SyncSlotPacket(buf.readInt(), buf.readVarInt(), ItemStack.OPTIONAL_STREAM_CODEC.decode(buf)));

    private final int containerId;
    private final int slotNum;
    private final ItemStack stack;

    public SyncSlotPacket(int containerId, int slotNum, ItemStack stack) {
        this.containerId = containerId;
        this.slotNum = slotNum;
        this.stack = stack;
    }

    @Override
    public Type<SyncSlotPacket> type() {
        return TYPE;
    }

    public static void handle(SyncSlotPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> handleClient(packet));
    }

    private static void handleClient(SyncSlotPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        if (player == null) {
            TFStorageMod.LOGGER.error("SyncSlotPacket: player is null");
            return;
        }

        if (player.containerMenu instanceof BaseMenu menu && packet.containerId == menu.containerId) {
            menu.syncStackInSlot(packet.slotNum, packet.stack);
        }
    }
}
