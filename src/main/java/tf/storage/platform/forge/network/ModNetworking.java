package tf.storage.platform.forge.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import tf.storage.platform.forge.TFStorageMod;
import tf.storage.platform.forge.network.packets.ActionPacket;
import tf.storage.platform.forge.network.packets.OpenBagPacket;
import tf.storage.platform.forge.network.packets.SyncMultipleSlotsPacket;
import tf.storage.platform.forge.network.packets.SyncSlotPacket;

/**
 * Network handler for TF Storage mod (NeoForge 1.21.1 CustomPacketPayload).
 */
public class ModNetworking {

    private ModNetworking() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        // Client -> server
        registrar.playToServer(ActionPacket.TYPE, ActionPacket.STREAM_CODEC, ActionPacket::handle);
        registrar.playToServer(OpenBagPacket.TYPE, OpenBagPacket.STREAM_CODEC, OpenBagPacket::handle);

        // Server -> client
        registrar.playToClient(SyncSlotPacket.TYPE, SyncSlotPacket.STREAM_CODEC, SyncSlotPacket::handle);
        registrar.playToClient(SyncMultipleSlotsPacket.TYPE, SyncMultipleSlotsPacket.STREAM_CODEC, SyncMultipleSlotsPacket::handle);

        TFStorageMod.LOGGER.info("TF Storage network packets registered");
    }

    public static void sendToPlayer(CustomPacketPayload message, ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, message);
    }

    public static void sendToServer(CustomPacketPayload message) {
        PacketDistributor.sendToServer(message);
    }

    public static void sendToAll(CustomPacketPayload message) {
        PacketDistributor.sendToAllPlayers(message);
    }
}
