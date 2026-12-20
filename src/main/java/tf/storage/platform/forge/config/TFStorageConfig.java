package tf.storage.platform.forge.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class TFStorageConfig {
    public static final ModConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        CLIENT = new Client(builder);
        CLIENT_SPEC = builder.build();
    }

    private TFStorageConfig() {
    }

    public static final class Client {
        public final ModConfigSpec.BooleanValue tfBagOpenRequiresSneak;
        public final ModConfigSpec.BooleanValue autoBlacklistInventorySort;

        private Client(ModConfigSpec.Builder builder) {
            builder.push("client");
            tfBagOpenRequiresSneak = builder
                .comment("Invert the sneak behavior when opening TF Bag instead of the vanilla inventory")
                .define("tfBagOpenRequiresSneak", false);
            autoBlacklistInventorySort = builder
                .comment("If the 'Inventory Sort' mod (inventory_sort) is installed, add TF Storage's Bag/Chest screens to its GUI blacklist so its R-key sort does not touch storage card slots.",
                    "安装了 Inventory Sort（inventory_sort）时，把 TF 包/箱子界面加入它的 GUI 黑名单，避免 R 键整理动到存储卡槽。")
                .define("autoBlacklistInventorySort", true);
            builder.pop();
        }
    }
}
