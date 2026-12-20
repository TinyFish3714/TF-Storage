package tf.storage.platform.forge.compat;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Optional;
import net.minecraftforge.fml.ModList;
import net.minecraft.world.inventory.MenuType;
import tf.storage.platform.forge.ModRegistry;
import tf.storage.platform.forge.TFStorageMod;
import tf.storage.platform.forge.menu.BaseMenu;

/**
 * Optional L2 Backpack compatibility via reflection (no compile-time dependency).
 * Registers the TF menus in L2's MenuSourceRegistry so right-clicking an L2 backpack
 * in the player inventory also works while a TF Bag / TF Chest / Junk Storage menu is open.
 */
public final class L2BackpackCompat {
    private L2BackpackCompat() {
    }

    public static void register() {
        if (!ModList.get().isLoaded("l2backpack")) {
            return;
        }
        String[] prefixes = new String[] { "dev.xkmc.l2menustacker", "dev.xkmc.l2screentracker" };
        for (String prefix : prefixes) {
            try {
                registerWith(prefix);
                TFStorageMod.LOGGER.info("Registered TF Storage menus with L2Backpack via {}", prefix);
                return;
            } catch (ClassNotFoundException ignored) {
                // try the other L2 screen tracker generation
            } catch (Throwable t) {
                TFStorageMod.LOGGER.warn("Failed to register TF Storage menus with L2Backpack via {}", prefix, t);
                return;
            }
        }
        TFStorageMod.LOGGER.warn("L2Backpack is loaded but its menu source registry was not found");
    }

    private static void registerWith(String prefix) throws Exception {
        Class<?> registry = Class.forName(prefix + ".screen.source.MenuSourceRegistry");
        Class<?> getterClass = Class.forName(prefix + ".screen.source.MenuSourceGetter");
        Class<?> playerSlotClass = Class.forName(prefix + ".screen.source.PlayerSlot");
        Method ofInventory = playerSlotClass.getMethod("ofInventory", int.class);
        Method register = registry.getMethod("register", MenuType.class, getterClass);

        Object getter = Proxy.newProxyInstance(getterClass.getClassLoader(), new Class<?>[] { getterClass },
                (proxy, method, args) -> {
                    if (method.getName().equals("getSlot") && args != null && args.length == 4) {
                        Object menuObj = args[0];
                        int menuSlot = args[2] instanceof Integer i ? i : -1;
                        if (menuObj instanceof BaseMenu baseMenu) {
                            int invIndex = baseMenu.getPlayerInventoryIndexForMenuSlot(menuSlot);
                            if (invIndex >= 0) {
                                return Optional.of(ofInventory.invoke(null, invIndex));
                            }
                        }
                        return Optional.empty();
                    }
                    if (method.getName().equals("toString")) {
                        return "tfstorage_l2backpack_compat";
                    }
                    if (method.getName().equals("hashCode")) {
                        return System.identityHashCode(proxy);
                    }
                    if (method.getName().equals("equals")) {
                        return proxy == args[0];
                    }
                    return null;
                });

        MenuType<?>[] menus = new MenuType<?>[] {
                ModRegistry.TF_BAG_MENU.get(), ModRegistry.TF_CHEST_MENU.get(), ModRegistry.JUNK_STORAGE_MENU.get()
        };
        for (MenuType<?> menu : menus) {
            register.invoke(null, menu, getter);
        }
    }
}
