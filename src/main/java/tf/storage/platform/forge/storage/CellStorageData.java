package tf.storage.platform.forge.storage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import tf.storage.platform.forge.item.TFBagItem;
import tf.storage.platform.forge.item.TFUnitItem;
import tf.storage.core.util.NBTHelper;

/**
 * 存储卡内容的世界级存储（1.20.1）。
 *
 * 以前 TF 单元把物品列表写在卡自己的 NBT 里：只要种类/单物品 NBT 多了，
 * 整张卡（进而整只背包）的 NBT 就会膨胀，超过 Forge 开界面包的 32600 字节上限，
 * 并且每次物品栏同步、tooltip、整理模组都在搬运这坨数据。
 *
 * 现在改为 Refined Storage 磁盘 / 精妙背包 的模型：
 *   - 卡物品的 NBT 只保存一个 UUID（TFStorageId）和很小的摘要数字；
 *   - 真正的内容存在主世界 SavedData 的 tfstorage_cells.dat 中，按卡 UUID 索引；
 *   - 客户端永远不直接读这个文件，内容通过容器槽位同步到客户端；
 *   - 每张卡最多 108 个槽位（对应最大 TF 箱子），在小容器中只显示/修改前 N 格，
 *     其余格子保留在存档里，不会因为把卡从大箱子挪到小背包而丢物品。
 *
 * 注意：不迁移旧版存放在卡 NBT 里的 "Items" 数据。
 */
public class CellStorageData extends SavedData {

    /** 最大 TF 箱子（108 格）决定的单卡容量。 */
    public static final int MAX_SLOTS = 144;

    /** 卡物品 root NBT 中保存 UUID 的 key。 */
    public static final String TAG_ID = "TFStorageId";
    /** 客户端 tooltip 用的缓存摘要（由服务端在写入内容时更新）。 */
    public static final String TAG_STORED_STACKS = "TFStoredStacks";
    public static final String TAG_STORED_ITEMS = "TFStoredItems";

    private static final String DATA_NAME = "tfstorage_cells";
    private static final String TAG_CELLS = "Cells";
    private static final String TAG_ITEMS = "Items";

    private final Map<UUID, NonNullList<ItemStack>> cells = new HashMap<>();

    public CellStorageData() {
    }

    /** 只在服务端主线程调用；客户端返回 null。 */
    public static CellStorageData get() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return null;
        }
        return server.overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(CellStorageData::new, CellStorageData::load), DATA_NAME);
    }

    private static CellStorageData load(CompoundTag root, HolderLookup.Provider provider) {
        CellStorageData data = new CellStorageData();
        ListTag list = root.getList(TAG_CELLS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag cellTag = list.getCompound(i);
            if (!cellTag.hasUUID(TAG_ID)) {
                continue;
            }
            NonNullList<ItemStack> items = NonNullList.withSize(MAX_SLOTS, ItemStack.EMPTY);
            NBTHelper.readStoredItemsFromTag(cellTag, items, TAG_ITEMS);
            data.cells.put(cellTag.getUUID(TAG_ID), items);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag root, HolderLookup.Provider provider) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, NonNullList<ItemStack>> entry : this.cells.entrySet()) {
            CompoundTag cellTag = new CompoundTag();
            cellTag.putUUID(TAG_ID, entry.getKey());
            NBTHelper.writeItemsToTag(cellTag, entry.getValue(), TAG_ITEMS);
            list.add(cellTag);
        }
        root.put(TAG_CELLS, list);
        return root;
    }

    private NonNullList<ItemStack> cell(UUID id, boolean create) {
        NonNullList<ItemStack> items = this.cells.get(id);
        if (items == null && create) {
            items = NonNullList.withSize(MAX_SLOTS, ItemStack.EMPTY);
            this.cells.put(id, items);
            this.setDirty();
        }
        return items;
    }

    /** 把某张卡的存档内容复制到 handler 的可见槽位（按 handler 大小截取）。 */
    public boolean readInto(UUID id, NonNullList<ItemStack> target) {
        NonNullList<ItemStack> source = this.cells.get(id);
        for (int i = 0; i < target.size(); i++) {
            ItemStack stack = source != null && i < source.size() ? source.get(i) : ItemStack.EMPTY;
            target.set(i, stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        }
        return source != null;
    }

    /**
     * 把 handler 的可见槽位写回存档。只覆盖 source 大小对应的前 N 格；后面的格子
     * 保留（卡从大箱子挪到小背包时，原本不可见的格子不丢）。
     */
    public void writeFrom(UUID id, NonNullList<ItemStack> source) {
        NonNullList<ItemStack> target = this.cell(id, true);
        int n = Math.min(source.size(), MAX_SLOTS);
        for (int i = 0; i < n; i++) {
            ItemStack stack = source.get(i);
            target.set(i, stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        }
        this.setDirty();
    }

    /** 卡被销毁/清空后不需要立刻清理；读到不存在的 id 就是空。 */
    public boolean hasCell(UUID id) {
        return this.cells.containsKey(id);
    }

    /* ------------------------------------------------------------------ */
    /* 卡物品上的小元数据（只在服务端写，客户端只读）                    */
    /* ------------------------------------------------------------------ */

    /** 卡物品上是否已有存储 UUID（客户端也可调用，不触达 SavedData）。 */
    public static UUID getId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        CompoundTag tag = NBTHelper.getRootCompoundTag(stack, false);
        return tag != null && tag.hasUUID(TAG_ID) ? tag.getUUID(TAG_ID) : null;
    }

    /**
     * 取卡 UUID，没有就生成一个并写进物品 NBT。必须在服务端调用
     * （客户端生成 UUID 会和服务端不一致）。
     */
    public static UUID ensureId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        UUID id = getId(stack);
        if (id == null) {
            id = UUID.randomUUID();
            final UUID generated = id;
            NBTHelper.mutateTag(stack, null, tag -> tag.putUUID(TAG_ID, generated));
        }
        return id;
    }

    /**
     * 用内容写完后更新卡 NBT 里的摘要。备份在物品上，这样客户端 tooltip
     * 不用访问世界存档也能显示“X 组 / Y 个物品”，且这个摘要大小恒定。
     */
    public static void updateSummary(ItemStack cardStack) {
        if (cardStack == null || cardStack.isEmpty()) {
            return;
        }
        UUID id = getId(cardStack);
        if (id == null) {
            NBTHelper.mutateTag(cardStack, null, tag -> {
                tag.remove(TAG_STORED_STACKS);
                tag.remove(TAG_STORED_ITEMS);
            });
            return;
        }
        CellStorageData data = get();
        if (data == null) {
            return;
        }
        NonNullList<ItemStack> contents = data.cells.get(id);
        int stacks = 0;
        long items = 0;
        if (contents != null) {
            for (ItemStack stack : contents) {
                if (!stack.isEmpty()) {
                    stacks++;
                    items += stack.getCount();
                }
            }
        }
        final int fStacks = stacks;
        final long fItems = items;
        NBTHelper.mutateTag(cardStack, null, tag -> {
            tag.putInt(TAG_STORED_STACKS, fStacks);
            tag.putLong(TAG_STORED_ITEMS, fItems);
        });
    }

    /** 客户端可调用：读取卡 NBT 上的缓存摘要。 */
    public static int getStoredStackCount(ItemStack cardStack) {
        CompoundTag tag = cardStack == null || cardStack.isEmpty() ? null : NBTHelper.getRootCompoundTag(cardStack, false);
        return tag != null ? tag.getInt(TAG_STORED_STACKS) : 0;
    }

    /** 客户端可调用：读取卡 NBT 上的缓存摘要。 */
    public static long getStoredItemCount(ItemStack cardStack) {
        CompoundTag tag = cardStack == null || cardStack.isEmpty() ? null : NBTHelper.getRootCompoundTag(cardStack, false);
        return tag != null ? tag.getLong(TAG_STORED_ITEMS) : 0L;
    }

    /** 去掉卡/背包的存储 UUID 与摘要，得到一张全新的空卡（不复制原内容）。 */
    public static void resetStorageIdentity(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        CompoundTag root = NBTHelper.getRootCompoundTag(stack, false);
        boolean isBag = stack.getItem() instanceof TFBagItem;
        boolean hasBagIdentity = isBag && (root != null && (root.contains("UUID") || root.contains("MemoryCards") || root.contains("SelectedMemoryCard")));
        if (root == null || (!root.contains(TAG_ID) && !root.contains(TAG_STORED_STACKS) && !root.contains(TAG_STORED_ITEMS) && !hasBagIdentity)) {
            return;
        }
        NBTHelper.mutateTag(stack, null, tag -> {
            tag.remove(TAG_ID);
            tag.remove(TAG_STORED_STACKS);
            tag.remove(TAG_STORED_ITEMS);
            if (isBag) {
                tag.remove("UUID");
                tag.remove("MemoryCards");
                tag.remove("SelectedMemoryCard");
            }
        });
    }

    /**
     * 打开容器时清理旧版遗留：把一叠多张卡拆成单张；同一容器内重复 UUID 只保留
     * 优先槽位（当前选中的卡）的原内容，其余换成新的空 UUID。不会复制物品。
     */
    public static void sanitizeCardHandler(IItemHandlerModifiable handler, int preferredSlot, Consumer<ItemStack> extraSink) {
        if (handler == null) {
            return;
        }
        int slots = handler.getSlots();
        List<Integer> order = new ArrayList<>(slots);
        if (preferredSlot >= 0 && preferredSlot < slots) {
            order.add(preferredSlot);
        }
        for (int i = 0; i < slots; i++) {
            if (i != preferredSlot) {
                order.add(i);
            }
        }
        Set<UUID> seen = new HashSet<>();
        for (int slot : order) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (stack.isEmpty() || !(stack.getItem() instanceof TFUnitItem)) {
                continue;
            }
            int count = stack.getCount();
            ItemStack one = stack.copy();
            one.setCount(1);
            UUID id = getId(one);
            if (id != null && !seen.add(id)) {
                resetStorageIdentity(one);
                id = null;
            }
            if (id == null) {
                id = ensureId(one);
                if (id != null) {
                    seen.add(id);
                }
            }
            for (int k = 1; k < count; k++) {
                ItemStack extra = stack.copy();
                extra.setCount(1);
                resetStorageIdentity(extra);
                ensureId(extra);
                if (extraSink != null) {
                    extraSink.accept(extra);
                }
            }
            if (count != 1 || !ItemStack.matches(stack, one)) {
                handler.setStackInSlot(slot, one);
            }
        }
    }
}
