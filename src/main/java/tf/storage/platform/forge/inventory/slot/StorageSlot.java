package tf.storage.platform.forge.inventory.slot;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import tf.storage.platform.forge.item.TFBagItem;
import tf.storage.platform.forge.item.TFUnitItem;

/**
 * 存储区（TF 包 / TF 箱子的物品格）专用槽位。
 *
 * 除了正常的 mayPlace 检查外，这里还兜底拦截第三方整理模组直接调用
 * {@code Slot#set} 的情况：它们往往绕过 mayPlace，把 TF 单元（存储卡）
 * 塞进存储区。TF 箱子/背包的存储内容本身写在“当前选中的那张卡”的 NBT 里，
 * 卡被放进存储区会造成卡自己包含自己的递归 NBT，进而丢物品甚至打不开界面。
 * 被拦截的物品会退回玩家背包（背包满则掉落在玩家脚下），不会凭空消失。
 */
public class StorageSlot extends GenericSlot implements ISortingExcluded {

    private final Player owner;

    public StorageSlot(IItemHandler itemHandler, int index, int xPosition, int yPosition, Player owner) {
        super(itemHandler, index, xPosition, yPosition);
        this.owner = owner;
    }

    @Override
    public void set(ItemStack stack) {
        if (owner != null && !owner.level().isClientSide && isForbidden(stack)) {
            rescue(stack.copy());
            super.set(ItemStack.EMPTY);
            return;
        }
        super.set(stack);
    }

    private static boolean isForbidden(ItemStack stack) {
        return !stack.isEmpty()
                && (stack.getItem() instanceof TFUnitItem || stack.getItem() instanceof TFBagItem);
    }

    private void rescue(ItemStack stack) {
        if (owner.isRemoved() || owner.isDeadOrDying()) {
            return;
        }
        if (!owner.getInventory().add(stack)) {
            owner.drop(stack, false);
        }
    }
}
