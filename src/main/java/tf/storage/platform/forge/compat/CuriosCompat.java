package tf.storage.platform.forge.compat;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.items.IItemHandler;
import tf.storage.core.util.StackHelper;
import tf.storage.platform.forge.TFStorageMod;
import tf.storage.platform.forge.item.TFBagItem;

/**
 * Optional Curios compatibility. Uses reflection so the mod loads without Curios.
 */
public final class CuriosCompat {

    private static final String CURIOS_MODID = "curios";
    private static final String CURIOS_API = "top.theillusivec4.curios.api.CuriosApi";
    private static final String CURIOS_SCREEN = "top.theillusivec4.curios.client.gui.CuriosScreen";
    private static final String CURIOS_SCREEN_V2 = "top.theillusivec4.curios.client.gui.CuriosScreenV2";

    private CuriosCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(CURIOS_MODID);
    }

    public static boolean isCuriosScreen(Screen screen) {
        if (screen == null || !isLoaded()) {
            return false;
        }
        String name = screen.getClass().getName();
        return CURIOS_SCREEN.equals(name) || CURIOS_SCREEN_V2.equals(name);
    }

    public static IItemHandler getEquippedCurios(Player player) {
        if (!isLoaded() || player == null) {
            return null;
        }
        try {
            Class<?> curiosApi = Class.forName(CURIOS_API);
            Method getCuriosInventory = curiosApi.getMethod("getCuriosInventory", LivingEntity.class);
            Object result = getCuriosInventory.invoke(null, player);
            Object handler = null;
            if (result instanceof Optional<?> optional) {
                if (optional.isEmpty()) {
                    return null;
                }
                handler = optional.get();
            } else if (result instanceof IItemHandler itemHandler) {
                return itemHandler;
            } else if (result != null) {
                try {
                    Object resolved = result.getClass().getMethod("resolve").invoke(result);
                    if (resolved instanceof Optional<?> optional && optional.isPresent()) {
                        handler = optional.get();
                    }
                } catch (NoSuchMethodException ignored) {
                }
            }
            if (handler == null) {
                return null;
            }
            Method getEquippedCurios = handler.getClass().getMethod("getEquippedCurios");
            Object equipped = getEquippedCurios.invoke(handler);
            if (equipped instanceof IItemHandler itemHandler) {
                return itemHandler;
            }
            if (equipped instanceof Optional<?> optional && optional.isPresent()
                    && optional.get() instanceof IItemHandler itemHandler) {
                return itemHandler;
            }
        } catch (Throwable t) {
            TFStorageMod.LOGGER.debug("Curios compat: failed to access curios inventory", t);
        }
        return null;
    }

    public static ItemStack findStackByUUID(Player player, UUID uuid) {
        if (uuid == null) {
            return ItemStack.EMPTY;
        }
        IItemHandler curiosInv = getEquippedCurios(player);
        if (curiosInv == null) {
            return ItemStack.EMPTY;
        }
        return StackHelper.getItemStackByUUID(curiosInv, uuid, "UUID");
    }

    public static ItemStack findOpenableBag(Player player) {
        IItemHandler curiosInv = getEquippedCurios(player);
        if (curiosInv == null) {
            return ItemStack.EMPTY;
        }

        for (int i = 0; i < curiosInv.getSlots(); i++) {
            ItemStack stack = curiosInv.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() instanceof TFBagItem && TFBagItem.bagIsAutoOpenable(stack)) {
                return stack;
            }
        }

        return ItemStack.EMPTY;
    }

    public static boolean openCuriosScreen(ItemStack carried) {
        if (!isLoaded()) {
            return false;
        }
        try {
            Class<?> packetClass = Class.forName(
                    "top.theillusivec4.curios.common.network.client.CPacketOpenCurios");
            Object packet = packetClass.getConstructor(ItemStack.class)
                    .newInstance(carried == null ? ItemStack.EMPTY : carried.copy());
            Class<?> payloadClass = Class.forName(
                    "net.minecraft.network.protocol.common.custom.CustomPacketPayload");
            Class<?> distributor = Class.forName("net.neoforged.neoforge.network.PacketDistributor");
            java.lang.reflect.Method sendToServer = distributor.getMethod(
                    "sendToServer", payloadClass, payloadClass.arrayType());
            sendToServer.invoke(null, packet, java.lang.reflect.Array.newInstance(payloadClass, 0));
            return true;
        } catch (Throwable t) {
            TFStorageMod.LOGGER.debug("Curios compat: failed to open curios screen", t);
            return false;
        }
    }
}
