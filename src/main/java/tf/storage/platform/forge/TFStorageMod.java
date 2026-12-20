package tf.storage.platform.forge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tf.storage.core.util.CardHelper;
import tf.storage.platform.forge.client.screen.BagScreen;
import tf.storage.platform.forge.client.screen.ChestScreen;
import tf.storage.platform.forge.client.screen.JunkStorageScreen;
import tf.storage.platform.forge.config.TFStorageConfig;
import tf.storage.platform.forge.network.ModNetworking;

/**
 * TF Storage - 主模组类 (NeoForge 1.21.1)
 */
@Mod(TFStorageMod.MOD_ID)
public class TFStorageMod {

    public static final String MOD_ID = "tfstorage";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public TFStorageMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, TFStorageConfig.CLIENT_SPEC);

        // 注册所有内容
        ModRegistry.register(modEventBus);

        // 注册生命周期事件
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::clientSetup);
        modEventBus.addListener(this::registerMenuScreens);
        modEventBus.addListener(ModRegistry::registerCapabilities);
        modEventBus.addListener(ModNetworking::register);

        LOGGER.info("TF Storage mod initialized!");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // 设置存储卡ID供CardHelper使用
            CardHelper.setMemoryCardId(MOD_ID + ":tfunit_6b");
            tf.storage.platform.forge.compat.L2BackpackCompat.register();
            LOGGER.info("TF Storage common setup complete");
        });
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            if (TFStorageConfig.CLIENT.autoBlacklistInventorySort.get()) {
                tf.storage.platform.forge.compat.InventorySortCompat.blacklistOurScreens();
            }
            tf.storage.platform.forge.compat.TrashSlotCompat.registerScreens();
            LOGGER.info("TF Storage client setup complete");
        });
    }

    private void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModRegistry.TF_CHEST_MENU.get(), ChestScreen::new);
        event.register(ModRegistry.TF_BAG_MENU.get(), BagScreen::new);
        event.register(ModRegistry.JUNK_STORAGE_MENU.get(), JunkStorageScreen::new);
    }
}
