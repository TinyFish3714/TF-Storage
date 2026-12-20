package tf.storage.platform.forge.client.screen;

import tf.storage.platform.forge.compat.TrashSlotAnchorProvider;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import tf.storage.core.inventory.IItemHandlerSize;
import tf.storage.core.util.TextFormatter;
import tf.storage.platform.forge.TFStorageMod;
import tf.storage.platform.forge.client.screen.GuiButtonIds.Chest;
import tf.storage.platform.forge.menu.JunkStorageMenu;
import tf.storage.platform.forge.network.GuiActions;
import tf.storage.platform.forge.network.ModNetworking;
import tf.storage.platform.forge.network.packets.ActionPacket;

/**
 * Screen for Junk Storage Unit, based on TF Chest GUI (no memory card slots, with scrollbar & quick-action buttons).
 */
public class JunkStorageScreen extends AbstractContainerScreen<JunkStorageMenu> implements TrashSlotAnchorProvider {

    private static final ResourceLocation TEXTURE = ResourceLocation.parse(
            TFStorageMod.MOD_ID + ":textures/gui/gui.container.tf_chest.2.png");
    private static final ResourceLocation WIDGETS = ResourceLocation.parse(
            TFStorageMod.MOD_ID + ":textures/gui/gui.widgets.png");
    private static final int WIDGETS_SIZE = 256;

    private static final String[] BUTTON_STRINGS = new String[] {
            "tfstorage.gui.label.moveallitemsexcepthotbar",
            "tfstorage.gui.label.movematchingitemsexcepthotbar",
            "tfstorage.gui.label.leaveonefilledstack",
            "tfstorage.gui.label.fillstacks",
            "tfstorage.gui.label.movematchingitems",
            "tfstorage.gui.label.moveallitems",
            "tfstorage.gui.label.sortitems"
    };

    private final List<IconButton> buttons = new ArrayList<>();
    private final List<FormattedCharSequence> tooltipLines = new ArrayList<>();
    private float currentScroll = 0.0f;
    private boolean isScrolling = false;
    private int lastGuiLeft;
    private int lastGuiTop;

    public JunkStorageScreen(JunkStorageMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 241;
        this.imageHeight = 256;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        updatePositions();
    }

    private void updatePositions() {
        createButtons();
        this.lastGuiLeft = this.leftPos;
        this.lastGuiTop = this.topPos;
    }

    private void createButtons() {
        this.clearWidgets();
        this.buttons.clear();

        int x = this.leftPos;
        int y = this.topPos;

        int quickY = 162;
        int[] xOffs = new int[] { 34, 50, 67, 153, 170, 187 };
        int[] quickButtonVs = new int[] { 16, 25, 34, 43, 52, 61 };

        for (int i = 0; i < 6; i++) {
            this.buttons.add(new HoverButton(Chest.MOVE_ITEMS_START + i, x + xOffs[i], y + quickY, 9, 9, 96, quickButtonVs[i], WIDGETS, 9, 0, BUTTON_STRINGS[i]));
        }

        // Container sort (top-left) and player inventory sort (middle bar)
        this.buttons.add(new HoverButton(Chest.SORT_START, x + 8, y + 22, 9, 9, 96, 70, WIDGETS, 9, 0, BUTTON_STRINGS[6]));
        this.buttons.add(new HoverButton(Chest.SORT_START + 1, x + 110, y + quickY, 9, 9, 96, 70, WIDGETS, 9, 0, "tfstorage.gui.label.sortitems.player"));

        for (IconButton button : this.buttons) {
            this.addRenderableWidget(button);
        }
    }

    @Override
    protected void renderLabels(@Nonnull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);

        int startRow = this.menu.getScrollRow() + 1;
        int endRow = startRow + JunkStorageMenu.VISIBLE_ROWS - 1;
        String pageText = startRow + "-" + endRow + " / " + JunkStorageMenu.TOTAL_ROWS;
        int textWidth = this.font.width(pageText);
        guiGraphics.drawString(this.font, pageText, 222 - textWidth, 24, 0x555555, false);
    }

    @Override
    protected void renderBg(@Nonnull GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        int x = this.leftPos;
        int y = this.topPos;
        guiGraphics.blit(TEXTURE, x, y, 0, 0, 230, this.imageHeight);

        // Cover the 4 unused TF card slots + 4 card select button frames on top-right
        guiGraphics.fill(x + 149, y + 5, x + 224, y + 34, 0xFFC6C6C6);

        // Draw TF Chest style scrollbar on the right side
        int bgX = x + 225;
        int bgY = y;
        guiGraphics.blit(WIDGETS, bgX, bgY, 0, 64, 17, 40, WIDGETS_SIZE, WIDGETS_SIZE);
        for (int dy = 40; dy < 156; dy += 20) {
            int h = Math.min(20, 156 - dy);
            guiGraphics.blit(WIDGETS, bgX, bgY + dy, 0, 104, 17, h, WIDGETS_SIZE, WIDGETS_SIZE);
        }
        guiGraphics.blit(WIDGETS, bgX, bgY + 156, 0, 188, 17, 8, WIDGETS_SIZE, WIDGETS_SIZE);

        int trackX = bgX + 2;
        int trackY = bgY + 37;
        int handleHeight = getHandleHeight();
        float draggableTrackHeight = 120 - handleHeight;
        int handleY = trackY + (int) (draggableTrackHeight * this.currentScroll);

        guiGraphics.blit(WIDGETS, trackX, handleY, 17, 64, 7, 3, WIDGETS_SIZE, WIDGETS_SIZE);
        int middleHeight = handleHeight - 6;
        if (middleHeight > 0) {
            for (int i = 0; i < middleHeight; i++) {
                guiGraphics.blit(WIDGETS, trackX, handleY + 3 + i, 17, 67, 7, 1, WIDGETS_SIZE, WIDGETS_SIZE);
            }
        }
        guiGraphics.blit(WIDGETS, trackX, handleY + handleHeight - 3, 17, 76, 7, 3, WIDGETS_SIZE, WIDGETS_SIZE);
    }

    private int getHandleHeight() {
        float handleProportion = (float) JunkStorageMenu.VISIBLE_ROWS / (float) JunkStorageMenu.TOTAL_ROWS;
        int handleHeight = (int) (120 * handleProportion);
        return Math.max(15, Math.min(handleHeight, 120));
    }

    @Override
    public void render(@Nonnull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        renderSuperWithoutVanillaCounts(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);

        if (this.lastGuiLeft != this.leftPos || this.lastGuiTop != this.topPos) {
            updatePositions();
        }
        renderButtonTooltips(guiGraphics, mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (delta != 0) {
            int direction = delta > 0 ? -1 : 1;
            int nextRow = Math.max(0, Math.min(JunkStorageMenu.MAX_SCROLL_ROW, this.menu.getScrollRow() + direction));
            this.menu.setScrollRow(nextRow);
            this.currentScroll = (float) nextRow / (float) JunkStorageMenu.MAX_SCROLL_ROW;
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (IconButton btn : this.buttons) {
            if (btn.isMouseOver(mouseX, mouseY) && btn.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        if (button == 0) {
            int trackX = this.leftPos + 225 + 2;
            int trackY = this.topPos + 37;
            if (mouseX >= trackX && mouseX < trackX + 7 && mouseY >= trackY && mouseY < trackY + 120) {
                this.isScrolling = true;
                updateScrollFromMouse(mouseY);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.isScrolling && button == 0) {
            updateScrollFromMouse(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && this.isScrolling) {
            this.isScrolling = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void updateScrollFromMouse(double mouseY) {
        int trackY = this.topPos + 37;
        int handleHeight = getHandleHeight();
        float draggableTrackHeight = 120 - handleHeight;
        if (draggableTrackHeight > 0) {
            this.currentScroll = Math.max(0.0f, Math.min(1.0f,
                    ((float) (mouseY - trackY) - (float) handleHeight / 2.0f) / draggableTrackHeight));
        } else {
            this.currentScroll = 0.0f;
        }
        int row = Math.round(this.currentScroll * JunkStorageMenu.MAX_SCROLL_ROW);
        this.menu.setScrollRow(row);
    }

    private void onButtonPressed(int id, int mouseButton) {
        if (id >= Chest.MOVE_ITEMS_START && id < Chest.MOVE_ITEMS_END_EXCLUSIVE) {
            int op = id - Chest.MOVE_ITEMS_START;
            if (Screen.hasShiftDown()) {
                op |= 0x8000;
            }
            ModNetworking.sendToServer(ActionPacket.forJunk(GuiActions.Chest.MOVE_ITEMS, op, this.menu.getBlockEntity().getBlockPos()));
        } else if (id >= Chest.SORT_START && id <= Chest.SORT_END_INCLUSIVE) {
            ModNetworking.sendToServer(ActionPacket.forJunk(GuiActions.Chest.SORT_ITEMS, id - Chest.SORT_START, this.menu.getBlockEntity().getBlockPos()));
        }
    }

    private void renderButtonTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        for (IconButton button : this.buttons) {
            if (button.isMouseOver(mouseX, mouseY) && !button.getHoverText().isEmpty()) {
                tooltipLines.clear();
                for (Component line : button.getHoverText()) {
                    tooltipLines.add(line.getVisualOrderText());
                }
                guiGraphics.renderTooltip(this.font, tooltipLines, mouseX, mouseY);
                return;
            }
        }
    }

    private void renderSuperWithoutVanillaCounts(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        java.util.List<Slot> maskedSlots = new java.util.ArrayList<>();
        java.util.List<Integer> originalCounts = new java.util.ArrayList<>();
        for (Slot slot : this.menu.slots) {
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty() && stack.getCount() >= 100 && slot.y >= 0) {
                maskedSlots.add(slot);
                originalCounts.add(stack.getCount());
                stack.setCount(1);
            }
        }
        try {
            super.render(guiGraphics, mouseX, mouseY, partialTick);
        } finally {
            for (int i = 0; i < maskedSlots.size(); i++) {
                maskedSlots.get(i).getItem().setCount(originalCounts.get(i));
            }
        }
        renderLargeStackOverlays(guiGraphics);
    }

    private void renderLargeStackOverlays(GuiGraphics guiGraphics) {
        for (Slot slot : this.menu.slots) {
            ItemStack stack = slot.getItem();
            if (stack.isEmpty() || slot.y < 0) {
                continue;
            }
            if (stack.getCount() >= 100) {
                if (stack.getCount() != 1) {
                    renderLargeStackItemOverlay(guiGraphics, stack, this.leftPos + slot.x, this.topPos + slot.y);
                }
            }
        }
    }

    private void renderLargeStackItemOverlay(GuiGraphics guiGraphics, ItemStack stack, int xPosition, int yPosition) {
        String str = TextFormatter.getStackSizeString(stack, 4);
        if (stack.getCount() < 1) {
            str = ChatFormatting.RED + str;
        }
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(xPosition, yPosition, 200.0f);
        guiGraphics.pose().scale(0.5f, 0.5f, 1.0f);
        int textWidth = this.font.width(str);
        guiGraphics.drawString(this.font, str, (31 - textWidth), 23, 0xFFFFFF, true);
        guiGraphics.pose().popPose();
    }

    private class IconButton extends AbstractWidget {
        protected final int id;
        protected final ResourceLocation texture;
        protected final int u;
        protected final int v;
        protected final int hoverOffsetU;
        protected final int hoverOffsetV;
        private final List<Component> hoverText = new ArrayList<>();

        public IconButton(int id, int x, int y, int w, int h, int u, int v, ResourceLocation texture, int hoverOffsetU, int hoverOffsetV) {
            super(x, y, w, h, Component.empty());
            this.id = id;
            this.u = u;
            this.v = v;
            this.texture = texture;
            this.hoverOffsetU = hoverOffsetU;
            this.hoverOffsetV = hoverOffsetV;
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (this.visible && this.isMouseOver(mouseX, mouseY)) {
                onButtonPressed(this.id, button);
                return true;
            }
            return false;
        }

        @Override
        protected void renderWidget(@Nonnull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            if (!this.visible) {
                return;
            }
            boolean hovered = mouseX >= this.getX() && mouseY >= this.getY()
                    && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
            int state = hovered ? 1 : 0;
            guiGraphics.blit(this.texture, this.getX(), this.getY(),
                    this.u + state * this.hoverOffsetU, this.v + state * this.hoverOffsetV,
                    this.width, this.height, WIDGETS_SIZE, WIDGETS_SIZE);
        }

        @Override
        protected void updateWidgetNarration(@Nonnull net.minecraft.client.gui.narration.NarrationElementOutput narration) {
        }

        public List<Component> getHoverText() {
            return hoverText;
        }
    }

    private class HoverButton extends IconButton {
        public HoverButton(int id, int x, int y, int w, int h, int u, int v, ResourceLocation texture,
                           int hoverOffsetU, int hoverOffsetV, String... hoverStrings) {
            super(id, x, y, w, h, u, v, texture, hoverOffsetU, hoverOffsetV);
            for (String key : hoverStrings) {
                this.getHoverText().add(Component.translatable(key));
            }
        }
    }

    @Override
    public int getTrashSlotDefaultX() {
        int hotbarRight = this.menu.getPlayerHotbarSlotX() + 9 * 18;
        return hotbarRight + 8 - this.imageWidth / 2;
    }

    @Override
    public int getTrashSlotDefaultY() {
        return this.menu.getPlayerHotbarSlotY() - this.imageHeight / 2;
    }

    @Override
    public String getTrashSlotContainerId() {
        return "tfstorage_junk";
    }
}
