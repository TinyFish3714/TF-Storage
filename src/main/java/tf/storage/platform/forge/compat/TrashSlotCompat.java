package tf.storage.platform.forge.compat;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.fml.ModList;
import tf.storage.platform.forge.TFStorageMod;
import tf.storage.platform.forge.client.screen.BagScreen;
import tf.storage.platform.forge.client.screen.ChestScreen;
import tf.storage.platform.forge.client.screen.JunkStorageScreen;


/**
 * Optional TrashSlot compatibility via reflection (no compile-time dependency).
 * Gives Bag/Chest/Junk screens a custom layout that places the trash slot right
 * of the player hotbar (and a few pixels lower for the Large TF Bag), instead
 * of TrashSlot's default position outside the GUI panel.
 */
public final class TrashSlotCompat {
    private TrashSlotCompat() {
    }

    public static void registerScreens() {
        if (!ModList.get().isLoaded("trashslot")) {
            return;
        }
        try {
            Class<?> apiClass = Class.forName("net.blay09.mods.trashslot.api.TrashSlotAPI");
            Class<?> layoutIface = Class.forName("net.blay09.mods.trashslot.api.IGuiContainerLayout");
            Class<?> styleClass = Class.forName("net.blay09.mods.trashslot.api.SlotRenderStyle");
            Object lone = Enum.valueOf((Class) styleClass, "LONE");
            Method registerLayout = apiClass.getMethod("registerLayout", Class.class, layoutIface);

            Object layout = Proxy.newProxyInstance(layoutIface.getClassLoader(), new Class<?>[] { layoutIface },
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("getDefaultSlotX".equals(name) && args != null && args.length == 1) {
                            return ((TrashSlotAnchorProvider) args[0]).getTrashSlotDefaultX();
                        }
                        if ("getDefaultSlotY".equals(name) && args != null && args.length == 1) {
                            return ((TrashSlotAnchorProvider) args[0]).getTrashSlotDefaultY();
                        }
                        if ("getContainerId".equals(name) && args != null && args.length == 1) {
                            return ((TrashSlotAnchorProvider) args[0]).getTrashSlotContainerId();
                        }
                        if ("isEnabledByDefault".equals(name)) {
                            return true;
                        }
                        if ("getSlotRenderStyle".equals(name) && args != null && args.length == 3) {
                            return lone;
                        }
                        if ("getSlotOffsetX".equals(name) || "getSlotOffsetY".equals(name)) {
                            return 0;
                        }
                        if ("getCollisionAreas".equals(name) || "getSnaps".equals(name)) {
                            return Collections.emptyList();
                        }
                        if ("toString".equals(name)) {
                            return "tfstorage_trashslot_layout";
                        }
                        if ("hashCode".equals(name)) {
                            return System.identityHashCode(proxy);
                        }
                        if ("equals".equals(name)) {
                            return proxy == args[0];
                        }
                        return null;
                    });

            for (Class<?> screenClass : new Class<?>[] { BagScreen.class, ChestScreen.class, JunkStorageScreen.class }) {
                registerLayout.invoke(null, screenClass, layout);
            }
            TFStorageMod.LOGGER.info("Registered TF Storage screens with TrashSlot (hotbar-right layout)");
        } catch (Throwable t) {
            TFStorageMod.LOGGER.warn("Failed to register TF Storage screens with TrashSlot", t);
        }
    }
}
