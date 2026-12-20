package tf.storage.platform.forge.compat.ipn.mixin;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tf.storage.platform.forge.compat.ipn.IpnSortGuard;

/**
 * Optional IPN compat: HEAD-inject into ItemArea.Companion.invoke and remove
 * marked slots from the indices list. No compile dependency on IPN.
 */
@Mixin(targets = "org.anti_ad.mc.ipnext.inventory.ItemArea$Companion", remap = false)
public class IpnItemAreaMixin {

    @Inject(method = "invoke", at = @At("HEAD"), cancellable = true, remap = false)
    private void tfstorage$excludeSortingSlots(List<?> slots, List<?> indices, boolean orderSensitive,
                                               CallbackInfoReturnable<Object> cir) {
        try {
            List<Integer> filtered = IpnSortGuard.filter(slots, indices);
            if (filtered == null) {
                return;
            }
            Class<?> areaTypes = Class.forName("org.anti_ad.mc.ipnext.inventory.AreaTypesKt");
            Method toPointList = areaTypes.getMethod("access$toPointList", List.class);
            Object pointList = toPointList.invoke(null, slots);
            Class<?> areaClass = Class.forName("org.anti_ad.mc.ipnext.inventory.ItemArea");
            Constructor<?> ctor = areaClass.getConstructor(List.class, List.class, boolean.class);
            cir.setReturnValue(ctor.newInstance(pointList, filtered, orderSensitive));
        } catch (Throwable ignored) {
            // Keep IPN behaviour unchanged if anything unexpected happens.
        }
    }
}
