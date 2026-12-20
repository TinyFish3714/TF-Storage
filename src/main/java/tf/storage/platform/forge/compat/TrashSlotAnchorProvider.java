package tf.storage.platform.forge.compat;

/**
 * Implemented by TF Storage screens to give TrashSlot a fixed on-panel default
 * position (right of the player hotbar) without depending on TrashSlot.
 */
public interface TrashSlotAnchorProvider {
    /** Value returned from IGuiContainerLayout#getDefaultSlotX. */
    int getTrashSlotDefaultX();

    /** Value returned from IGuiContainerLayout#getDefaultSlotY. */
    int getTrashSlotDefaultY();

    /** Per-screen key so TrashSlot does not reuse a position from another GUI. */
    String getTrashSlotContainerId();
}
