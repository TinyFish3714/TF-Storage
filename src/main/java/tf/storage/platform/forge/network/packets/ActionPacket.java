package tf.storage.platform.forge.network.packets;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import tf.storage.platform.forge.TFStorageMod;
import tf.storage.platform.forge.block.TFChestBlockEntity;
import tf.storage.platform.forge.item.TFBagItem;
import tf.storage.platform.forge.menu.BagMenu;
import tf.storage.platform.forge.network.GuiActions;
import tf.storage.platform.forge.network.ModNetworking;

/**
 * Packet for GUI actions (button clicks, etc.). Client -> server.
 */
public class ActionPacket implements CustomPacketPayload {

    public static final Type<ActionPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TFStorageMod.MOD_ID, "action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ActionPacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeInt(packet.guiType);
                buf.writeInt(packet.action);
                buf.writeInt(packet.elementId);
                buf.writeBlockPos(packet.pos);
            },
            buf -> new ActionPacket(buf.readInt(), buf.readInt(), buf.readInt(), buf.readBlockPos()));

    private final int guiType;
    private final int action;
    private final int elementId;
    private final BlockPos pos;

    public ActionPacket(int guiType, int action, int elementId, BlockPos pos) {
        this.guiType = guiType;
        this.action = action;
        this.elementId = elementId;
        this.pos = pos;
    }

    public static ActionPacket forBag(int action, int elementId) {
        return new ActionPacket(GuiActions.GuiType.BAG, action, elementId, BlockPos.ZERO);
    }

    public static ActionPacket forChest(int action, int elementId, BlockPos pos) {
        return new ActionPacket(GuiActions.GuiType.CHEST, action, elementId, pos);
    }

    public static ActionPacket forJunk(int action, int elementId, BlockPos pos) {
        return new ActionPacket(GuiActions.GuiType.JUNK, action, elementId, pos);
    }

    @Override
    public Type<ActionPacket> type() {
        return TYPE;
    }

    public static void handle(ActionPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }

            ServerLevel level = player.serverLevel();

            switch (packet.guiType) {
                case GuiActions.GuiType.CHEST -> {
                    if (level.isLoaded(packet.pos)) {
                        BlockEntity be = level.getBlockEntity(packet.pos);
                        if (be instanceof TFChestBlockEntity chest) {
                            if (!(player.containerMenu instanceof tf.storage.platform.forge.menu.ChestMenu menu)
                                    || menu.getBlockEntity() != chest
                                    || !chest.isUseableByPlayer(player)) {
                                return;
                            }
                            chest.performGuiAction(player, packet.action, packet.elementId);
                            menu.markAllSlotsDirty();
                            menu.broadcastChanges();
                        }
                    }
                }
                case GuiActions.GuiType.BAG -> {
                    TFBagItem.performGuiAction(player, packet.action, packet.elementId);
                    if (player.containerMenu instanceof BagMenu bagMenu) {
                        bagMenu.refreshAfterAction();
                        bagMenu.broadcastChanges();
                        int slotIndex = bagMenu.getBagMenuSlotIndex();
                        if (slotIndex >= 0) {
                            ModNetworking.sendToPlayer(new SyncSlotPacket(bagMenu.containerId, slotIndex, bagMenu.getContainerItem()), player);
                        }
                    }
                }
                case GuiActions.GuiType.JUNK -> {
                    if (level.isLoaded(packet.pos)) {
                        BlockEntity be = level.getBlockEntity(packet.pos);
                        if (be instanceof tf.storage.platform.forge.block.JunkStorageBlockEntity junk) {
                            if (!(player.containerMenu instanceof tf.storage.platform.forge.menu.JunkStorageMenu menu)
                                    || menu.getBlockEntity() != junk
                                    || !junk.isUseableByPlayer(player)) {
                                return;
                            }
                            junk.performGuiAction(player, packet.action, packet.elementId);
                            menu.broadcastChanges();
                        }
                    }
                }
                default -> {
                }
            }
        });
    }
}
