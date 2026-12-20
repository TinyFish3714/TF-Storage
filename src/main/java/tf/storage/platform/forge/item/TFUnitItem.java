package tf.storage.platform.forge.item;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import tf.storage.platform.forge.storage.CellStorageData;

/**
 * TFUnitItem - TF单元存储卡物品
 * 支持多种容量等级(6B/8B/10B/12B)
 * 
 * 适配 Minecraft 1.20.1
 */
public class TFUnitItem extends Item {
    
    private final Tier tier;
    
    public enum Tier {
        TIER_6B(6, 64),      // 2^6 = 64
        TIER_8B(8, 256),     // 2^8 = 256
        TIER_10B(10, 1024),  // 2^10 = 1024
        TIER_12B(12, 4096);  // 2^12 = 4096
        
        private final int bits;
        private final int maxStackSize;
        
        Tier(int bits, int maxStackSize) {
            this.bits = bits;
            this.maxStackSize = maxStackSize;
        }
        
        public int getBits() { return bits; }
        public int getMaxStackSize() { return maxStackSize; }
        
        public String getSuffix() {
            return bits + "b";
        }
    }
    
    public TFUnitItem(Tier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }
    
    public Tier getTier() {
        return tier;
    }
    
    public int getTFUnitTier(ItemStack stack) {
        return tier.getBits();
    }
    
    public int getMaxStorageStackSize() {
        return tier.getMaxStackSize();
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            CellStorageData.ensureId(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        super.onCraftedBy(stack, level, player);
        if (!level.isClientSide) {
            CellStorageData.ensureId(stack);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        // 服务端尽早给存储卡分配 UUID；内容存档按这个 UUID 索引。
        if (!level.isClientSide && !stack.isEmpty()) {
            if (stack.getCount() > 1 && entity instanceof Player player) {
                int extrasCount = stack.getCount() - 1;
                ItemStack template = stack.copy();
                template.setCount(1);
                stack.setCount(1);
                CellStorageData.ensureId(stack);
                for (int i = 0; i < extrasCount; i++) {
                    ItemStack extra = template.copy();
                    extra.setCount(1);
                    CellStorageData.resetStorageIdentity(extra);
                    CellStorageData.ensureId(extra);
                    if (!player.getInventory().add(extra)) {
                        player.drop(extra, false);
                    }
                }
            } else {
                CellStorageData.ensureId(stack);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);

        // 内容已移到世界存档；客户端只读卡 NBT 上很小的缓存摘要
        if (CellStorageData.getId(stack) == null) {
            tooltip.add(Component.translatable("tfstorage.tooltip.item.tfunit.nodata"));
            return;
        }

        int stackCount = CellStorageData.getStoredStackCount(stack);
        long itemCount = CellStorageData.getStoredItemCount(stack);
        if (stackCount > 0) {
            tooltip.add(Component.translatable("tfstorage.tooltip.item.tfunit.items.stackcount", stackCount, itemCount));
        } else {
            tooltip.add(Component.translatable("tfstorage.tooltip.item.tfunit.noitems"));
        }
    }
    
    /**
     * 检查物品栈是否为有效的存储卡
     */
    public boolean isValidCard(ItemStack stack) {
        return stack.getItem() instanceof TFUnitItem;
    }
}