# 版本迁移起点 · TF-Storage → TF-Storage-neoforge-1-21-1

- 来源工程：D:\MC-MOD\TF-Storage
- 原版本：1.20.1
- 目标版本：1.21.1
- 目标加载器：neoforge
- 时间：2026-12-18T21:59:41.325Z

## 已搬过来的源码（138 个文件，390762 字节）

这些文件是**起点，不是能编译的代码**：包名、modId 与主工程一致，但 API 一定对不上。

- `src/main/java/tf/storage/core/inventory/IItemHandlerSelective.java`
- `src/main/java/tf/storage/core/inventory/IItemHandlerSize.java`
- `src/main/java/tf/storage/core/inventory/IItemHandlerSyncable.java`
- `src/main/java/tf/storage/core/inventory/MergeSlotRange.java`
- `src/main/java/tf/storage/core/inventory/SlotRange.java`
- `src/main/java/tf/storage/core/util/CardHelper.java`
- `src/main/java/tf/storage/core/util/EntityHelper.java`
- `src/main/java/tf/storage/core/util/ItemType.java`
- `src/main/java/tf/storage/core/util/NBTHelper.java`
- `src/main/java/tf/storage/core/util/StackHelper.java`
- `src/main/java/tf/storage/core/util/TextFormatter.java`
- `src/main/java/tf/storage/platform/forge/ModRegistry.java`
- `src/main/java/tf/storage/platform/forge/TFStorageMod.java`
- `src/main/java/tf/storage/platform/forge/block/JunkStorageBlock.java`
- `src/main/java/tf/storage/platform/forge/block/JunkStorageBlockEntity.java`
- `src/main/java/tf/storage/platform/forge/block/TFChestBlock.java`
- `src/main/java/tf/storage/platform/forge/block/TFChestBlockEntity.java`
- `src/main/java/tf/storage/platform/forge/client/screen/BagScreen.java`
- `src/main/java/tf/storage/platform/forge/client/screen/ButtonStateCallback.java`
- `src/main/java/tf/storage/platform/forge/client/screen/ChestScreen.java`
- `src/main/java/tf/storage/platform/forge/client/screen/GuiButtonIds.java`
- `src/main/java/tf/storage/platform/forge/client/screen/JunkStorageScreen.java`
- `src/main/java/tf/storage/platform/forge/compat/CuriosCompat.java`
- `src/main/java/tf/storage/platform/forge/compat/InventorySortCompat.java`
- `src/main/java/tf/storage/platform/forge/compat/jei/BagMenuRecipeTransferInfo.java`
- `src/main/java/tf/storage/platform/forge/compat/jei/JeiTfStoragePlugin.java`
- `src/main/java/tf/storage/platform/forge/config/TFStorageConfig.java`
- `src/main/java/tf/storage/platform/forge/crafting/PreserveNbtRecipe.java`
- `src/main/java/tf/storage/platform/forge/crafting/PreserveNbtRecipeSerializer.java`
- `src/main/java/tf/storage/platform/forge/event/GuiEvents.java`
- `src/main/java/tf/storage/platform/forge/event/InputEvents.java`
- `src/main/java/tf/storage/platform/forge/event/PlayerEvents.java`
- `src/main/java/tf/storage/platform/forge/event/PotionEffectHudHandler.java`
- `src/main/java/tf/storage/platform/forge/inventory/handler/BasicHandler.java`
- `src/main/java/tf/storage/platform/forge/inventory/handler/ItemHandler.java`
- `src/main/java/tf/storage/platform/forge/inventory/handler/ModularHandler.java`
- `src/main/java/tf/storage/platform/forge/inventory/handler/TileHandler.java`
- `src/main/java/tf/storage/platform/forge/inventory/slot/ArmorSlot.java`
- `src/main/java/tf/storage/platform/forge/inventory/slot/CardSlot.java`
- `src/main/java/tf/storage/platform/forge/inventory/slot/GenericSlot.java`
- `src/main/java/tf/storage/platform/forge/inventory/slot/ResultSlot.java`
- `src/main/java/tf/storage/platform/forge/inventory/slot/StorageSlot.java`
- `src/main/java/tf/storage/platform/forge/item/CoreItem.java`
- `src/main/java/tf/storage/platform/forge/item/TFBagItem.java`
- `src/main/java/tf/storage/platform/forge/item/TFUnitItem.java`
- `src/main/java/tf/storage/platform/forge/menu/BagMenu.java`
- `src/main/java/tf/storage/platform/forge/menu/BaseMenu.java`
- `src/main/java/tf/storage/platform/forge/menu/ChestMenu.java`
- `src/main/java/tf/storage/platform/forge/menu/JunkStorageMenu.java`
- `src/main/java/tf/storage/platform/forge/menu/provider/BagMenuProvider.java`
- `src/main/java/tf/storage/platform/forge/network/GuiActions.java`
- `src/main/java/tf/storage/platform/forge/network/ModNetworking.java`
- `src/main/java/tf/storage/platform/forge/network/packets/ActionPacket.java`
- `src/main/java/tf/storage/platform/forge/network/packets/OpenBagPacket.java`
- `src/main/java/tf/storage/platform/forge/network/packets/SyncMultipleSlotsPacket.java`
- `src/main/java/tf/storage/platform/forge/network/packets/SyncSlotPacket.java`
- `src/main/java/tf/storage/platform/forge/storage/CellStorageData.java`
- `src/main/resources/assets/tfstorage/blockstates/junk_storage_unit.json`
- `src/main/resources/assets/tfstorage/blockstates/tf_chest_0.json`
- `src/main/resources/assets/tfstorage/blockstates/tf_chest_1.json`
- `src/main/resources/assets/tfstorage/blockstates/tf_chest_2.json`
- `src/main/resources/assets/tfstorage/blockstates/tf_chest_3.json`
- `src/main/resources/assets/tfstorage/lang/en_us.json`
- `src/main/resources/assets/tfstorage/lang/zh_cn.json`
- `src/main/resources/assets/tfstorage/models/block/junk_storage_unit.json`
- `src/main/resources/assets/tfstorage/models/block/tf_chest_0.json`
- `src/main/resources/assets/tfstorage/models/block/tf_chest_1.json`
- `src/main/resources/assets/tfstorage/models/block/tf_chest_2.json`
- `src/main/resources/assets/tfstorage/models/block/tf_chest_3.json`
- `src/main/resources/assets/tfstorage/models/block/tf_chest_base.json`
- `src/main/resources/assets/tfstorage/models/item/edcore.json`
- `src/main/resources/assets/tfstorage/models/item/junk_storage_unit.json`
- `src/main/resources/assets/tfstorage/models/item/sycore.json`
- `src/main/resources/assets/tfstorage/models/item/tf_chest_0.json`
- `src/main/resources/assets/tfstorage/models/item/tf_chest_1.json`
- `src/main/resources/assets/tfstorage/models/item/tf_chest_2.json`
- `src/main/resources/assets/tfstorage/models/item/tf_chest_3.json`
- `src/main/resources/assets/tfstorage/models/item/tfbag.json`
- `src/main/resources/assets/tfstorage/models/item/tfbag_large.json`
- `src/main/resources/assets/tfstorage/models/item/tfcore.json`
- `src/main/resources/assets/tfstorage/models/item/tfunit_10b.json`
- `src/main/resources/assets/tfstorage/models/item/tfunit_12b.json`
- `src/main/resources/assets/tfstorage/models/item/tfunit_6b.json`
- `src/main/resources/assets/tfstorage/models/item/tfunit_8b.json`
- `src/main/resources/assets/tfstorage/textures/block/junk_storage_unit_front.png`
- `src/main/resources/assets/tfstorage/textures/block/junk_storage_unit_side.png`
- `src/main/resources/assets/tfstorage/textures/block/junk_storage_unit_top.png`
- `src/main/resources/assets/tfstorage/textures/block/tf_chest_0_front.png`
- `src/main/resources/assets/tfstorage/textures/block/tf_chest_0_side.png`
- `src/main/resources/assets/tfstorage/textures/block/tf_chest_0_top.png`
- `src/main/resources/assets/tfstorage/textures/block/tf_chest_1_front.png`
- `src/main/resources/assets/tfstorage/textures/block/tf_chest_1_side.png`
- `src/main/resources/assets/tfstorage/textures/block/tf_chest_1_top.png`
- `src/main/resources/assets/tfstorage/textures/block/tf_chest_2_front.png`
- `src/main/resources/assets/tfstorage/textures/block/tf_chest_2_side.png`
- `src/main/resources/assets/tfstorage/textures/block/tf_chest_2_top.png`
- `src/main/resources/assets/tfstorage/textures/block/tf_chest_3_front.png`
- `src/main/resources/assets/tfstorage/textures/block/tf_chest_3_side.png`
- `src/main/resources/assets/tfstorage/textures/block/tf_chest_3_top.png`
- `src/main/resources/assets/tfstorage/textures/gui/gui.container.tf_chest.0.png`
- `src/main/resources/assets/tfstorage/textures/gui/gui.container.tf_chest.1.png`
- `src/main/resources/assets/tfstorage/textures/gui/gui.container.tfbag.0.png`
- `src/main/resources/assets/tfstorage/textures/gui/gui.container.tfbag.1.png`
- `src/main/resources/assets/tfstorage/textures/gui/gui.widgets.png`
- `src/main/resources/assets/tfstorage/textures/item/edcore.png`
- `src/main/resources/assets/tfstorage/textures/item/item_overlay_locked.png`
- `src/main/resources/assets/tfstorage/textures/item/sycore.png`
- `src/main/resources/assets/tfstorage/textures/item/tfbag_0.png`
- `src/main/resources/assets/tfstorage/textures/item/tfbag_1.png`
- `src/main/resources/assets/tfstorage/textures/item/tfcore.png`
- `src/main/resources/assets/tfstorage/textures/item/tfunit_items_10b.png`
- `src/main/resources/assets/tfstorage/textures/item/tfunit_items_12b.png`
- `src/main/resources/assets/tfstorage/textures/item/tfunit_items_6b.png`
- `src/main/resources/assets/tfstorage/textures/item/tfunit_items_8b.png`
- `src/main/resources/assets/tfstorage/textures/logo.png`
- `src/main/resources/data/curios/curios/entities/player.json`
- `src/main/resources/data/curios/curios/slots/tf.json`
- `src/main/resources/data/curios/tags/items/tf.json`
- `src/main/resources/data/minecraft/tags/blocks/mineable/pickaxe.json`
- `src/main/resources/data/tfstorage/loot_tables/blocks/junk_storage_unit.json`
- `src/main/resources/data/tfstorage/loot_tables/blocks/tf_chest_0.json`
- `src/main/resources/data/tfstorage/loot_tables/blocks/tf_chest_1.json`
- `src/main/resources/data/tfstorage/loot_tables/blocks/tf_chest_2.json`
- `src/main/resources/data/tfstorage/loot_tables/blocks/tf_chest_3.json`
- `src/main/resources/data/tfstorage/recipes/edcore.json`
- `src/main/resources/data/tfstorage/recipes/junk_storage_unit.json`
- `src/main/resources/data/tfstorage/recipes/sycore.json`
- `src/main/resources/data/tfstorage/recipes/tf_chest_0.json`
- `src/main/resources/data/tfstorage/recipes/tf_chest_1.json`
- `src/main/resources/data/tfstorage/recipes/tf_chest_2.json`
- `src/main/resources/data/tfstorage/recipes/tf_chest_3.json`
- `src/main/resources/data/tfstorage/recipes/tfbag.json`
- `src/main/resources/data/tfstorage/recipes/tfbag_large.json`
- `src/main/resources/data/tfstorage/recipes/tfcore.json`
- `src/main/resources/data/tfstorage/recipes/tfunit_10b.json`
- `src/main/resources/data/tfstorage/recipes/tfunit_12b.json`
- `src/main/resources/data/tfstorage/recipes/tfunit_6b.json`
- `src/main/resources/data/tfstorage/recipes/tfunit_8b.json`


## 没搬的（2）

- `src/main/resources/META-INF/mods.toml` · 加载器元数据 / 生成物，保留新脚手架的版本
- `src/main/resources/pack.mcmeta` · 加载器元数据 / 生成物，保留新脚手架的版本

## 跨版本高危点（按命中次数排序）

### ItemStack / 数据组件（1.20.5 起 DataComponents） · 468 处

- `src/main/java/tf/storage/core/inventory/IItemHandlerSelective.java:3` import net.minecraft.world.item.ItemStack;
- `src/main/java/tf/storage/core/inventory/IItemHandlerSelective.java:15` boolean isItemValidForSlot(int slot, ItemStack stack);
- `src/main/java/tf/storage/core/inventory/IItemHandlerSize.java:3` import net.minecraft.world.item.ItemStack;
- `src/main/java/tf/storage/core/inventory/IItemHandlerSize.java:22` int getItemStackLimit(int slot, ItemStack stack);
- `src/main/java/tf/storage/core/inventory/IItemHandlerSyncable.java:3` import net.minecraft.world.item.ItemStack;
- `src/main/java/tf/storage/core/inventory/IItemHandlerSyncable.java:10` * Used to sync an ItemStack into a slot, even if the stack normally
- `src/main/java/tf/storage/core/inventory/IItemHandlerSyncable.java:15` void syncStackInSlot(int slot, ItemStack stack);
- `src/main/java/tf/storage/core/util/CardHelper.java:4` import net.minecraft.world.item.ItemStack;
- `src/main/java/tf/storage/core/util/CardHelper.java:30` public static int getInstalledMemoryCardCount(ItemStack containerStack)
- `src/main/java/tf/storage/core/util/CardHelper.java:45` ItemStack moduleStack = NBTHelper.loadItemStackFromTag(tag);
- `src/main/java/tf/storage/core/util/CardHelper.java:55` public static ItemStack getSelectedMemoryCardStack(ItemStack containerStack)
- `src/main/java/tf/storage/core/util/CardHelper.java:62` return ItemStack.EMPTY;

### Forge 专有 API · 128 处

- `src/main/java/tf/storage/core/inventory/IItemHandlerSize.java:4` import net.minecraftforge.items.IItemHandler;
- `src/main/java/tf/storage/core/inventory/MergeSlotRange.java:3` import net.minecraftforge.items.IItemHandler;
- `src/main/java/tf/storage/core/inventory/SlotRange.java:3` import net.minecraftforge.items.IItemHandler;
- `src/main/java/tf/storage/core/util/CardHelper.java:9` import net.minecraftforge.registries.ForgeRegistries;
- `src/main/java/tf/storage/core/util/ItemType.java:5` import net.minecraftforge.registries.ForgeRegistries;
- `src/main/java/tf/storage/core/util/StackHelper.java:16` import net.minecraftforge.items.IItemHandler;
- `src/main/java/tf/storage/core/util/StackHelper.java:17` import net.minecraftforge.items.IItemHandlerModifiable;
- `src/main/java/tf/storage/core/util/StackHelper.java:19` import net.minecraftforge.items.ItemHandlerHelper;
- `src/main/java/tf/storage/core/util/StackHelper.java:20` import net.minecraftforge.registries.ForgeRegistries;
- `src/main/java/tf/storage/platform/forge/ModRegistry.java:12` import net.minecraftforge.common.extensions.IForgeMenuType;
- `src/main/java/tf/storage/platform/forge/ModRegistry.java:13` import net.minecraftforge.eventbus.api.IEventBus;
- `src/main/java/tf/storage/platform/forge/ModRegistry.java:14` import net.minecraftforge.registries.DeferredRegister;

### SimpleChannel / 网络包（1.21 起改 CustomPayload） · 10 处

- `src/main/java/tf/storage/platform/forge/compat/CuriosCompat.java:15` import net.minecraftforge.network.PacketDistributor;
- `src/main/java/tf/storage/platform/forge/compat/CuriosCompat.java:116` Method send = channel.getClass().getMethod("send", PacketDistributor.PacketTarget.class,
- `src/main/java/tf/storage/platform/forge/compat/CuriosCompat.java:118` send.invoke(channel, PacketDistributor.SERVER.noArg(), packet);
- `src/main/java/tf/storage/platform/forge/network/ModNetworking.java:6` import net.minecraftforge.network.NetworkRegistry;
- `src/main/java/tf/storage/platform/forge/network/ModNetworking.java:7` import net.minecraftforge.network.PacketDistributor;
- `src/main/java/tf/storage/platform/forge/network/ModNetworking.java:8` import net.minecraftforge.network.simple.SimpleChannel;
- `src/main/java/tf/storage/platform/forge/network/ModNetworking.java:19` * Uses SimpleChannel for packet registration and handling.
- `src/main/java/tf/storage/platform/forge/network/ModNetworking.java:25` public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
- `src/main/java/tf/storage/platform/forge/network/ModNetworking.java:72` CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
- `src/main/java/tf/storage/platform/forge/network/ModNetworking.java:86` CHANNEL.send(PacketDistributor.ALL.noArg(), message);

### Component / 文本（1.19 起统一） · 9 处

- `src/main/java/tf/storage/platform/forge/client/screen/BagScreen.java:152` tooltip.add(Component.literal(amplifiedName));
- `src/main/java/tf/storage/platform/forge/client/screen/BagScreen.java:158` tooltip.add(Component.literal(ChatFormatting.GRAY + duration));
- `src/main/java/tf/storage/platform/forge/client/screen/BagScreen.java:477` for (String key : hoverStrings) this.hoverText.add(translate ? Component.translatable(key) : Component.literal(key));
- `src/main/java/tf/storage/platform/forge/item/TFBagItem.java:137` return Component.literal(itemName.getString() + " ")
- `src/main/java/tf/storage/platform/forge/item/TFBagItem.java:138` .append(Component.literal("\u00A7a\u00A7o" + memoryCardStack.getHoverName().getString() + "\u00A7r"));
- `src/main/java/tf/storage/platform/forge/item/TFBagItem.java:175` tooltip.add(Component.literal(strPickupMode + " / " + strRestockMode));
- `src/main/java/tf/storage/platform/forge/item/TFBagItem.java:186` tooltip.add(Component.literal(str));
- `src/main/java/tf/storage/platform/forge/item/TFBagItem.java:199` tooltip.add(Component.literal(String.format("%s %s(%s%d%s / %s%d%s)",
- `src/main/java/tf/storage/platform/forge/item/TFBagItem.java:218` tooltip.add(Component.literal(String.format("%s %s (%s%d%s / %s%d%s)",

### DeferredRegister（注册方式随版本变） · 8 处

- `src/main/java/tf/storage/platform/forge/ModRegistry.java:14` import net.minecraftforge.registries.DeferredRegister;
- `src/main/java/tf/storage/platform/forge/ModRegistry.java:32` * 使用DeferredRegister进行所有游戏对象的注册
- `src/main/java/tf/storage/platform/forge/ModRegistry.java:37` public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, TFStorageMod.MOD_ID);
- `src/main/java/tf/storage/platform/forge/ModRegistry.java:38` public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, TFStorageMod.MOD_ID);
- `src/main/java/tf/storage/platform/forge/ModRegistry.java:39` public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, TFStorageMod.MOD_ID);
- `src/main/java/tf/storage/platform/forge/ModRegistry.java:40` public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, TFStorageMod.MOD_ID);
- `src/main/java/tf/storage/platform/forge/ModRegistry.java:41` public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, TFStorageMod.MOD_ID);
- `src/main/java/tf/storage/platform/forge/ModRegistry.java:42` public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TFStorageMod.MOD_ID);

### @Mod 入口（NeoForge/26.x 注解参数变了） · 5 处

- `src/main/java/tf/storage/platform/forge/TFStorageMod.java:26` @Mod(TFStorageMod.MOD_ID)
- `src/main/java/tf/storage/platform/forge/event/GuiEvents.java:29` @Mod.EventBusSubscriber(modid = TFStorageMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
- `src/main/java/tf/storage/platform/forge/event/InputEvents.java:29` @Mod.EventBusSubscriber(modid = TFStorageMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
- `src/main/java/tf/storage/platform/forge/event/PlayerEvents.java:43` @Mod.EventBusSubscriber(modid = TFStorageMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
- `src/main/java/tf/storage/platform/forge/event/PotionEffectHudHandler.java:19` @Mod.EventBusSubscriber(modid = TFStorageMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)

### ResourceLocation（1.21 起构造器变化） · 3 处

- `src/main/java/tf/storage/platform/forge/client/screen/JunkStorageScreen.java:20` private static final ResourceLocation TEXTURE = new ResourceLocation(
- `src/main/java/tf/storage/platform/forge/client/screen/JunkStorageScreen.java:22` private static final ResourceLocation WIDGETS = new ResourceLocation(
- `src/main/java/tf/storage/platform/forge/inventory/slot/ArmorSlot.java:18` private static final ResourceLocation[] ARMOR_SLOT_TEXTURES = new ResourceLocation[] {

## 迁移顺序（照这个走，别一次全改）

1. 先让新脚手架的 `build.gradle` 能跑 `gradlew compileJava`（空工程），确认工具链通了。
2. 一次搬一个类：改 import / 注册方式 / 构造器签名，编过一次再搬下一个。
3. 注册表相关的（DeferredRegister、BuiltInRegistries、ResourceLocation）集中处理，它们互相牵连。
4. 网络包（SimpleChannel / CustomPayload）单独一轮，客户端服务端要一起改。
5. mixin 最后做，逐条核对目标类签名。
6. 全部编译通过后再跑 gametest / 真机。

迁移过程中不要动主工程 —— 两份代码并存正是这个分支存在的意义。