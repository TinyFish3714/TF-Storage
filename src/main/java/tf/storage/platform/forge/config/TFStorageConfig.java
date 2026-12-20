package tf.storage.platform.forge.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class TFStorageConfig {
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        CLIENT = new Client(builder);
        CLIENT_SPEC = builder.build();
    }

    private TFStorageConfig() {
    }

    public static final class Client {
        public final ForgeConfigSpec.BooleanValue tfBagOpenRequiresSneak;
        public final ForgeConfigSpec.BooleanValue autoBlacklistInventorySort;
        public final ForgeConfigSpec.BooleanValue hideIpnButtons;

        private Client(ForgeConfigSpec.Builder builder) {
            builder.push("client");
            tfBagOpenRequiresSneak = builder
                .comment("Invert the sneak behavior when opening TF Bag instead of the vanilla inventory")
                .define("tfBagOpenRequiresSneak", false);
            autoBlacklistInventorySort = builder
                .comment("If the 'Inventory Sort' mod (inventory_sort) is installed, add TF Storage's Bag/Chest screens to its GUI blacklist so its R-key sort does not touch storage card slots.",
                    "安装了 Inventory Sort（inventory_sort）时，把 TF 包/箱子界面加入它的 GUI 黑名单，避免 R 键整理动到存储卡槽。")
                .define("autoBlacklistInventorySort", true);
            hideIpnButtons = builder
                .comment("If Inventory Profiles Next (IPN) is installed, hide its sorting/move buttons on TF Storage's Bag/Chest/Junk screens. TF Storage already has its own quick-action buttons; IPN's buttons overlap the layout. IPN's top-left settings/profile buttons and keyboard shortcuts are unaffected.",
                    "安装了 Inventory Profiles Next（IPN）时，隐藏 TF 包/箱子/杂物箱界面里的 IPN 排序/移动按钮。TF 存储自带快捷操作按钮，IPN 按钮会影响布局；IPN 左上角的设置/配置按钮和快捷键不受影响。")
                .define("hideIpnButtons", true);
            builder.pop();
        }
    }
}
