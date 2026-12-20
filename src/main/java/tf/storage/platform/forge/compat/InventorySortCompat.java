package tf.storage.platform.forge.compat;

import java.lang.reflect.Method;
import net.minecraftforge.fml.ModList;
import tf.storage.platform.forge.TFStorageMod;

/**
 * 与第三方整理模组 Inventory Sort（modid: inventory_sort）的兼容处理。
 *
 * 该模组在容器界面按 R 整理时，会直接对 menu.slots 里除“最后 36 格”以外的
 * 所有槽位调用 Slot#set 重排物品，且不尊重 mayPlace / mayPickup。
 * 我们的界面除了物品格，还有 4 个存储卡槽、护甲、副手、合成格等辅助槽位，
 * 它会把存储卡当成普通物品在槽位间重排，甚至塞进背包/箱子的内容区，
 * 造成存储卡里嵌套自己、NBT 膨胀和物品丢失。
 *
 * 它本身提供了 GUI 黑名单配置（可按界面类名跳过整理）。如果装了它，就把
 * 我们的两个界面加进黑名单：TF 界面的整理继续用模组自带的整理按钮即可。
 * 用反射调用，没装/版本不符时静默跳过，不影响本模组加载。
 */
public final class InventorySortCompat {

    private static final String MOD_ID = "inventory_sort";
    private static final String CONFIG_CLASS = "com.wzz.inventory_sort.config.SortConfig";
    private static final String[] SCREEN_CLASSES = { "BagScreen", "ChestScreen", "JunkStorageScreen" };

    private InventorySortCompat() {
    }

    /** 必须在客户端设置阶段调用（此时 Inventory Sort 的配置已加载）。 */
    public static void blacklistOurScreens() {
        if (!ModList.get().isLoaded(MOD_ID)) {
            return;
        }
        try {
            Class<?> configClass = Class.forName(CONFIG_CLASS);
            Method addToBlacklist = configClass.getMethod("addToGuiBlacklist", String.class);
            for (String screenClass : SCREEN_CLASSES) {
                addToBlacklist.invoke(null, screenClass);
            }
            TFStorageMod.LOGGER.info("TF Storage: added BagScreen/ChestScreen to Inventory Sort GUI blacklist");
        } catch (Throwable t) {
            TFStorageMod.LOGGER.warn("TF Storage: could not register Inventory Sort GUI blacklist compatibility: {}", t.toString());
        }
    }
}
