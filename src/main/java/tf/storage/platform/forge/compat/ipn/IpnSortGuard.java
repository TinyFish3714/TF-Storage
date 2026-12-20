package tf.storage.platform.forge.compat.ipn;

import java.util.ArrayList;
import java.util.List;
import tf.storage.platform.forge.inventory.slot.ISortingExcluded;

/**
 * Filters TF Storage's marked slots out of IPN's ItemArea index list.
 * Returns null when nothing changed so the mixin can leave IPN untouched.
 */
public final class IpnSortGuard {
    private IpnSortGuard() {
    }

    public static List<Integer> filter(List<?> slots, List<?> indices) {
        try {
            if (slots == null || indices == null || slots.isEmpty()) {
                return null;
            }
            List<Integer> filtered = new ArrayList<>(indices.size());
            boolean changed = false;
            for (Object obj : indices) {
                if (!(obj instanceof Integer index)) {
                    return null;
                }
                if (index >= 0 && index < slots.size() && slots.get(index) instanceof ISortingExcluded) {
                    changed = true;
                    continue;
                }
                filtered.add(index);
            }
            return changed ? filtered : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
