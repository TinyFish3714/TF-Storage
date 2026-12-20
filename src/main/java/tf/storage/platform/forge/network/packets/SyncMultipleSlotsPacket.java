package tf.storage.platform.forge.network.packets;

import java.util.ArrayList;
import java.util.List;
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
 * Server -> client batch slot sync for large stack sizes.
 */
public class SyncMultipleSlotsPacket implements CustomPacketPayload {

    public static final Type<SyncMultipleSlotsPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TFStorageMod.MOD_ID, "sync_slots"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncMultipleSlotsPacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeInt(packet.containerId);
                buf.writeVarInt(packet.slotIds.length);
                for (int i = 0; i < packet.slotIds.length; i++) {
                    buf.writeVarInt(packet.slotIds[i]);
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, packet.stacks[i]);
                }
            },
            buf -> {
                int containerId = buf.readInt();
                int count = buf.readVarInt();
                int[] slotIds = new int[count];
                ItemStack[] stacks = new ItemStack[count];
                for (int i = 0; i < count; i++) {
                    slotIds[i] = buf.readVarInt();
                    stacks[i] = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
                }
                return new SyncMultipleSlotsPacket(containerId, slotIds, stacks);
            });

    private static final int MAX_SLOTS_PER_PACKET = 64;
    private static final int MAX_PACKET_BYTES = 48 * 1024;
    private static final int BASE_PACKET_BYTES = 6;

    private final int containerId;
    private final int[] slotIds;
    private final ItemStack[] stacks;

    public SyncMultipleSlotsPacket(int containerId, List<Integer> dirtySlots, List<ItemStack> newStacks) {
        this.containerId = containerId;

        int size = dirtySlots.size();
        this.slotIds = new int[size];
        this.stacks = new ItemStack[size];

        for (int i = 0; i < size; i++) {
            this.slotIds[i] = dirtySlots.get(i);
            this.stacks[i] = newStacks.get(i);
        }
    }

    private SyncMultipleSlotsPacket(int containerId, int[] slotIds, ItemStack[] stacks) {
        this.containerId = containerId;
        this.slotIds = slotIds;
        this.stacks = stacks;
    }

    public static List<SyncMultipleSlotsPacket> splitPackets(int containerId, List<Integer> slotIds, List<ItemStack> stacks) {
        List<SyncMultipleSlotsPacket> packets = new ArrayList<>();
        if (slotIds.isEmpty()) {
            return packets;
        }

        List<Integer> currentSlotIds = new ArrayList<>();
        List<ItemStack> currentStacks = new ArrayList<>();
        int currentBytes = BASE_PACKET_BYTES;

        for (int i = 0; i < slotIds.size(); i++) {
            int entryBytes = estimateEntryBytes(stacks.get(i));

            boolean wouldOverflow = currentBytes + entryBytes > MAX_PACKET_BYTES;
            boolean slotLimitReached = currentSlotIds.size() >= MAX_SLOTS_PER_PACKET;

            if (!currentSlotIds.isEmpty() && (wouldOverflow || slotLimitReached)) {
                packets.add(buildPacket(containerId, currentSlotIds, currentStacks));
                currentSlotIds = new ArrayList<>();
                currentStacks = new ArrayList<>();
                currentBytes = BASE_PACKET_BYTES;
            }

            currentSlotIds.add(slotIds.get(i));
            currentStacks.add(stacks.get(i));
            currentBytes += entryBytes;
        }

        if (!currentSlotIds.isEmpty()) {
            packets.add(buildPacket(containerId, currentSlotIds, currentStacks));
        }

        return packets;
    }

    private static SyncMultipleSlotsPacket buildPacket(int containerId, List<Integer> slotIds, List<ItemStack> stacks) {
        int[] slotIdsArray = new int[slotIds.size()];
        ItemStack[] stacksArray = new ItemStack[slotIds.size()];

        for (int i = 0; i < slotIds.size(); i++) {
            slotIdsArray[i] = slotIds.get(i);
            stacksArray[i] = stacks.get(i);
        }

        return new SyncMultipleSlotsPacket(containerId, slotIdsArray, stacksArray);
    }

    private static int estimateEntryBytes(ItemStack stack) {
        if (stack.isEmpty()) {
            return 2;
        }
        return 64 + stack.getComponents().size() * 16;
    }

    @Override
    public Type<SyncMultipleSlotsPacket> type() {
        return TYPE;
    }

    public static void handle(SyncMultipleSlotsPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> handleClient(packet));
    }

    private static void handleClient(SyncMultipleSlotsPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        if (player == null) {
            TFStorageMod.LOGGER.error("SyncMultipleSlotsPacket: player is null");
            return;
        }

        if (player.containerMenu instanceof BaseMenu menu && packet.containerId == menu.containerId) {
            for (int i = 0; i < packet.slotIds.length; i++) {
                menu.syncStackInSlot(packet.slotIds[i], packet.stacks[i]);
            }
        }
    }
}
