package tf.storage.platform.forge.compat.ipn.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tf.storage.platform.forge.client.screen.BagScreen;
import tf.storage.platform.forge.client.screen.ChestScreen;
import tf.storage.platform.forge.client.screen.JunkStorageScreen;
import tf.storage.platform.forge.config.TFStorageConfig;

/**
 * Optional IPN compat: hide only IPN's sorting/move button collection in TF
 * screens when hideIpnButtons is enabled. Settings/profile/editor widgets and
 * keyboard shortcuts are untouched.
 */
@Mixin(targets = "org.anti_ad.mc.ipnext.gui.inject.SortingButtonCollectionWidget", remap = false)
public class IpnScreenButtonsMixin {
    @Shadow
    @Final
    private AbstractContainerScreen<?> screen;

    @Inject(method = "init", at = @At("HEAD"), cancellable = true, remap = false)
    private void tfstorage$hideIpnButtons(CallbackInfo ci) {
        try {
            if (TFStorageConfig.CLIENT.hideIpnButtons.get() && isTfStorageScreen(this.screen)) {
                ci.cancel();
            }
        } catch (Throwable ignored) {
            // Never break IPN if config/class shape is unexpected.
        }
    }

    private static boolean isTfStorageScreen(Object screen) {
        return screen instanceof BagScreen || screen instanceof ChestScreen || screen instanceof JunkStorageScreen;
    }
}
