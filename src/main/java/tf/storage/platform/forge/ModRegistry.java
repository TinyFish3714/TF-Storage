package tf.storage.platform.forge;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import tf.storage.platform.forge.crafting.PreserveNbtRecipe;
import tf.storage.platform.forge.crafting.PreserveNbtRecipeSerializer;
import tf.storage.platform.forge.item.TFUnitItem;
import tf.storage.platform.forge.item.TFBagItem;
import tf.storage.platform.forge.item.CoreItem;
import tf.storage.platform.forge.block.JunkStorageBlock;
import tf.storage.platform.forge.block.JunkStorageBlockEntity;
import tf.storage.platform.forge.block.TFChestBlock;
import tf.storage.platform.forge.block.TFChestBlockEntity;
import tf.storage.platform.forge.menu.BagMenu;
import tf.storage.platform.forge.menu.ChestMenu;
import tf.storage.platform.forge.menu.JunkStorageMenu;

/**
 * ModRegistry - 统一的注册管理器
 * 使用DeferredRegister进行所有游戏对象的注册
 */
public class ModRegistry {
    
    // Deferred Registers
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, TFStorageMod.MOD_ID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, TFStorageMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, TFStorageMod.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, TFStorageMod.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, TFStorageMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TFStorageMod.MOD_ID);
    
    // ==================== Items ====================
    
    // TF单元 (存储卡) - 4种容量等级
    public static final DeferredHolder<Item, Item> TF_UNIT_6B = ITEMS.register("tfunit_6b", 
        () -> new TFUnitItem(TFUnitItem.Tier.TIER_6B, new Item.Properties().stacksTo(64)));
    public static final DeferredHolder<Item, Item> TF_UNIT_8B = ITEMS.register("tfunit_8b", 
        () -> new TFUnitItem(TFUnitItem.Tier.TIER_8B, new Item.Properties().stacksTo(64)));
    public static final DeferredHolder<Item, Item> TF_UNIT_10B = ITEMS.register("tfunit_10b", 
        () -> new TFUnitItem(TFUnitItem.Tier.TIER_10B, new Item.Properties().stacksTo(64)));
    public static final DeferredHolder<Item, Item> TF_UNIT_12B = ITEMS.register("tfunit_12b", 
        () -> new TFUnitItem(TFUnitItem.Tier.TIER_12B, new Item.Properties().stacksTo(64)));
    
    // TF包 - 2种等级
    public static final DeferredHolder<Item, Item> TF_BAG = ITEMS.register("tfbag", 
        () -> new TFBagItem(TFBagItem.Tier.TIER_1, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> TF_BAG_LARGE = ITEMS.register("tfbag_large", 
        () -> new TFBagItem(TFBagItem.Tier.TIER_2, new Item.Properties().stacksTo(1)));
    
    // 核心材料物品
    public static final DeferredHolder<Item, Item> SYCORE = ITEMS.register("sycore", 
        () -> new CoreItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> EDCORE = ITEMS.register("edcore", 
        () -> new CoreItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> TFCORE = ITEMS.register("tfcore", 
        () -> new CoreItem(new Item.Properties()));
    
    // ==================== Blocks ====================
    
    // TF箱子 - 4种等级
    public static final DeferredHolder<Block, Block> TF_CHEST_0 = BLOCKS.register("tf_chest_0",
        () -> new TFChestBlock(TFChestBlock.Tier.TIER_0));
    public static final DeferredHolder<Block, Block> TF_CHEST_1 = BLOCKS.register("tf_chest_1",
        () -> new TFChestBlock(TFChestBlock.Tier.TIER_1));
    public static final DeferredHolder<Block, Block> TF_CHEST_2 = BLOCKS.register("tf_chest_2",
        () -> new TFChestBlock(TFChestBlock.Tier.TIER_2));
    public static final DeferredHolder<Block, Block> TF_CHEST_3 = BLOCKS.register("tf_chest_3",
        () -> new TFChestBlock(TFChestBlock.Tier.TIER_3));
    public static final DeferredHolder<Block, Block> JUNK_STORAGE_UNIT = BLOCKS.register("junk_storage_unit",
        JunkStorageBlock::new);
    
    // TF箱子方块物品
    public static final DeferredHolder<Item, Item> TF_CHEST_0_ITEM = ITEMS.register("tf_chest_0",
        () -> new net.minecraft.world.item.BlockItem(TF_CHEST_0.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> TF_CHEST_1_ITEM = ITEMS.register("tf_chest_1",
        () -> new net.minecraft.world.item.BlockItem(TF_CHEST_1.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> TF_CHEST_2_ITEM = ITEMS.register("tf_chest_2",
        () -> new net.minecraft.world.item.BlockItem(TF_CHEST_2.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> TF_CHEST_3_ITEM = ITEMS.register("tf_chest_3",
        () -> new net.minecraft.world.item.BlockItem(TF_CHEST_3.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> JUNK_STORAGE_UNIT_ITEM = ITEMS.register("junk_storage_unit",
        () -> new net.minecraft.world.item.BlockItem(JUNK_STORAGE_UNIT.get(), new Item.Properties()));
    
    // ==================== Block Entities ====================
    
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TFChestBlockEntity>> TF_CHEST_BE = BLOCK_ENTITIES.register("tf_chest",
        () -> BlockEntityType.Builder.of(TFChestBlockEntity::new, 
            TF_CHEST_0.get(), TF_CHEST_1.get(), TF_CHEST_2.get(), TF_CHEST_3.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<JunkStorageBlockEntity>> JUNK_STORAGE_BE = BLOCK_ENTITIES.register("junk_storage_unit",
        () -> BlockEntityType.Builder.of(JunkStorageBlockEntity::new, JUNK_STORAGE_UNIT.get()).build(null));
    
    // ==================== Menus ====================
    
    public static final DeferredHolder<MenuType<?>, MenuType<ChestMenu>> TF_CHEST_MENU = MENUS.register("tf_chest",
        () -> IMenuTypeExtension.create(ChestMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<BagMenu>> TF_BAG_MENU = MENUS.register("tf_bag",
        () -> IMenuTypeExtension.create(BagMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<JunkStorageMenu>> JUNK_STORAGE_MENU = MENUS.register("junk_storage_unit",
        () -> IMenuTypeExtension.create(JunkStorageMenu::new));

    // ==================== Recipes ====================

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PreserveNbtRecipe>> PRESERVE_NBT_RECIPE = RECIPE_SERIALIZERS.register("preserve_nbt",
        PreserveNbtRecipeSerializer::new);
    
    // ==================== Creative Tab ====================
    
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TF_STORAGE_TAB = CREATIVE_TABS.register("tfstorage_tab",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.tfstorage"))
            .icon(() -> new ItemStack(TF_BAG.get()))
            .displayItems((params, output) -> {
                // TF单元
                output.accept(TF_UNIT_6B.get());
                output.accept(TF_UNIT_8B.get());
                output.accept(TF_UNIT_10B.get());
                output.accept(TF_UNIT_12B.get());
                // TF包
                output.accept(TF_BAG.get());
                output.accept(TF_BAG_LARGE.get());
                // TF箱子
                output.accept(TF_CHEST_0_ITEM.get());
                output.accept(TF_CHEST_1_ITEM.get());
                output.accept(TF_CHEST_2_ITEM.get());
                output.accept(TF_CHEST_3_ITEM.get());
                output.accept(JUNK_STORAGE_UNIT_ITEM.get());
                // 核心材料
                output.accept(SYCORE.get());
                output.accept(EDCORE.get());
                output.accept(TFCORE.get());
            })
            .build());
    
    /**
     * 注册所有内容到事件总线
     */
    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        BLOCKS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        MENUS.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        
        TFStorageMod.LOGGER.info("TF Storage registries initialized");
    }

    /**
     * 注册方块/方块实体的物品处理器能力（漏斗、管道等自动化使用）。
     */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TF_CHEST_BE.get(),
                (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, JUNK_STORAGE_BE.get(),
                (be, side) -> be.getItemHandler());
    }
}
