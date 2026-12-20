package tf.storage.platform.forge.event;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import tf.storage.platform.forge.TFStorageMod;
import tf.storage.platform.forge.client.screen.BagScreen;
import tf.storage.platform.forge.config.TFStorageConfig;
import tf.storage.platform.forge.item.TFBagItem;
import tf.storage.platform.forge.network.GuiActions;
import tf.storage.platform.forge.network.ModNetworking;
import tf.storage.platform.forge.network.packets.ActionPacket;

/**
 * InputEvents - 客户端输入事件处理
 * 主要功能：快捷键打开TF包、双击Shift切换模式
 * 
 * 适配 Minecraft 1.20.1
 * 注意：这是纯客户端类，使用 @OnlyIn(Dist.CLIENT)
 */
@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = TFStorageMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class InputEvents {
    
    public static int doubleTapLimit = 500; // 双击时间限制（毫秒）
    private static int lastShiftKey = -1;
    private static long lastShiftPress = 0L;
    
    /**
     * 监听键盘输入事件
     * 当按下背包键时，根据配置决定是否打开TF包
     */
    @SubscribeEvent
    public static void onKeyInputEvent(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        
        if (mc.screen == null && mc.player != null) {
            int keyCode = event.getKey();
            int action = event.getAction(); // GLFW.GLFW_PRESS = 1, GLFW.GLFW_RELEASE = 0
            KeyMapping keyBindInventory = mc.options.keyInventory;
            
            // 检查是否按下了背包键
            if (keyBindInventory.matches(keyCode, event.getScanCode())) {
                Player player = mc.player;
                boolean keyPressed = (action == InputConstants.PRESS);
                
                boolean requiresSneak = TFStorageConfig.CLIENT.tfBagOpenRequiresSneak.get();
                boolean shouldOpen = keyPressed && (player.isShiftKeyDown() == requiresSneak);
                
                GuiEvents.instance().setTFBagShouldOpen(shouldOpen);
            }
            else if (keyCode == InputConstants.KEY_ESCAPE) {
                GuiEvents.instance().setTFBagShouldOpen(false);
            }
        }
    }

    /**
     * 监听GUI中的键盘输入事件，用于在 TF 包 GUI 中检测双击 Shift。
     * 只有在按键释放后才能再次触发双击检测，避免长按触发。
     */
    @SubscribeEvent
    public static void onGuiKeyInputEventPre(ScreenEvent.KeyPressed.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof BagScreen) {
            int key = event.getKeyCode();
            if ((key == InputConstants.KEY_LSHIFT || key == InputConstants.KEY_RSHIFT)
                    && checkForDoubleTap(key)) {
                ModNetworking.sendToServer(ActionPacket.forBag(
                    GuiActions.Bag.TOGGLE_SHIFTCLICK_DOUBLETAP, 0));
            }
        }
    }

    /**
     * 检查是否为双击。
     *
     * ScreenEvent.KeyPressed 只会在真实按下时触发，长按产生的重复事件不会进入这里；
     * 所以只需记录“上一次按下”的时间和是哪一侧 Shift 即可。旧实现把第一次按下
     * 漏掉了（要求先有 release 记录），实际要连按三次才会触发。
     */
    private static boolean checkForDoubleTap(int key) {
        long now = System.currentTimeMillis();
        boolean doubleTap = lastShiftKey == key && now - lastShiftPress <= doubleTapLimit;
        if (doubleTap) {
            lastShiftKey = -1;
            lastShiftPress = 0L;
        } else {
            lastShiftKey = key;
            lastShiftPress = now;
        }
        return doubleTap;
    }
}
