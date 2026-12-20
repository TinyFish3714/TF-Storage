package tf.storage.platform.forge.client.screen;

import tf.storage.platform.forge.compat.TrashSlotAnchorProvider;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.world.inventory.Slot;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.items.SlotItemHandler;
import tf.storage.core.inventory.IItemHandlerSize;
import tf.storage.core.util.TextFormatter;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import tf.storage.platform.forge.TFStorageMod;
import tf.storage.platform.forge.block.TFChestBlockEntity;
import tf.storage.platform.forge.menu.ChestMenu;
import tf.storage.platform.forge.client.screen.GuiButtonIds.Chest;
import tf.storage.platform.forge.network.GuiActions;
import tf.storage.platform.forge.network.ModNetworking;
import tf.storage.platform.forge.network.packets.ActionPacket;

/**
 * Screen for TF Chest.
 */
public class ChestScreen extends AbstractContainerScreen<ChestMenu> implements TrashSlotAnchorProvider {

    private static final ResourceLocation TEXTURE_0 = ResourceLocation.parse(TFStorageMod.MOD_ID + ":textures/gui/gui.container.tf_chest.0.png");
    private static final ResourceLocation TEXTURE_1 = ResourceLocation.parse(TFStorageMod.MOD_ID + ":textures/gui/gui.container.tf_chest.1.png");
    private static final ResourceLocation TEXTURE_2 = ResourceLocation.parse(TFStorageMod.MOD_ID + ":textures/gui/gui.container.tf_chest.2.png");

    private static final ResourceLocation WIDGETS = ResourceLocation.parse(TFStorageMod.MOD_ID + ":textures/gui/gui.widgets.png");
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
    private int lastGuiLeft;
    private int lastGuiTop;
    private int totalRows;
    private int columns = 9;
    private boolean needsScrollbar;
    private float currentScroll;
    private boolean isScrolling;
    private static final int visibleRows = 7;

    private int lastTier = -1;
    private static Field slotXField;
    private static Field slotYField;

    static {
        initSlotFields();
    }

    public ChestScreen(ChestMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        
        refreshLayoutFromInventory();
    }

    private void refreshLayoutFromInventory() {
        int tier = this.menu.getChestTier();
        this.columns = (tier >= 2) ? 12 : 9;
        this.totalRows = (tier == 0) ? 3 : (tier == 1) ? 6 : (tier == 2) ? 7 : 12;
        this.needsScrollbar = (tier >= 3);

        switch (tier) {
            case 0 -> { this.imageWidth = 176; this.imageHeight = 186; }
            case 1 -> { this.imageWidth = 176; this.imageHeight = 240; }
            case 2 -> { this.imageWidth = 230; this.imageHeight = 256; }
            default -> { this.imageWidth = 241; this.imageHeight = 256; }
        }
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        refreshLayoutFromInventory();
        super.init();
        updatePositions();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        renderSuperWithoutVanillaCounts(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);

        if (this.menu.getChestTier() != this.lastTier) {
            refreshLayoutFromInventory();
            super.init();
            updatePositions();
            this.lastTier = this.menu.getChestTier();
        }
        if (needsPositionUpdate()) {
            updatePositions();
        }

        renderButtonTooltips(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        
        int tier = this.menu.getChestTier();
        ResourceLocation texture = (tier == 0) ? TEXTURE_0 : (tier == 1) ? TEXTURE_1 : TEXTURE_2;
        int panelWidth = (tier >= 2) ? 230 : 176;

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        guiGraphics.blit(texture, x, y, 0, 0, panelWidth, this.imageHeight);

        if (this.needsScrollbar) {
            int bgX = this.leftPos + 225;
            int bgY = this.topPos;
            // Draw scrollbar frame stretched vertically for 7 rows (track height 124)
            guiGraphics.blit(WIDGETS, bgX, bgY, 0, 64, 17, 40, WIDGETS_SIZE, WIDGETS_SIZE);
            for (int dy = 40; dy < 156; dy += 20) {
                int h = Math.min(20, 156 - dy);
                guiGraphics.blit(WIDGETS, bgX, bgY + dy, 0, 104, 17, h, WIDGETS_SIZE, WIDGETS_SIZE);
            }
            guiGraphics.blit(WIDGETS, bgX, bgY + 156, 0, 188, 17, 8, WIDGETS_SIZE, WIDGETS_SIZE);

            int trackX = bgX + 2;
            int trackY = bgY + 37;
            int trackHeight = 120;
            int handleHeight = getHandleHeight();
            float draggableTrackHeight = trackHeight - handleHeight;
            int handleY = trackY + (int)(draggableTrackHeight * this.currentScroll);

            guiGraphics.blit(WIDGETS, trackX, handleY, 17, 64, 7, 3, WIDGETS_SIZE, WIDGETS_SIZE);

            int middleHeight = handleHeight - 6;
            if (middleHeight > 0) {
                for (int i = 0; i < middleHeight; i++) {
                    guiGraphics.blit(WIDGETS, trackX, handleY + 3 + i, 17, 67, 7, 1, WIDGETS_SIZE, WIDGETS_SIZE);
                }
            }

            guiGraphics.blit(WIDGETS, trackX, handleY + handleHeight - 3, 17, 76, 7, 3, WIDGETS_SIZE, WIDGETS_SIZE);
        }

        int invSize = (tier == 0) ? 27 : (tier == 1) ? 54 : (tier == 2) ? 84 : 144;
        int selected = this.menu.getBlockEntity().getSelectedMemoryCardIndex();

        if (selected >= 0 && selected < 4) {
            int cardBtnBaseX = (tier >= 2) ? 157 : 103;
            int cardBtnY = (tier >= 2) ? 26 : 27;
            int buttonX = this.leftPos + cardBtnBaseX + 1 + selected * 18;
            int buttonY = this.topPos + cardBtnY + 1;
            guiGraphics.blit(WIDGETS, buttonX - 1, buttonY - 1, 112, 0, 6, 6, WIDGETS_SIZE, WIDGETS_SIZE);

            int slotIndex = invSize + selected;
            if (slotIndex < this.menu.slots.size()) {
                var slot = this.menu.getSlot(slotIndex);
                guiGraphics.blit(WIDGETS, this.leftPos + slot.x - 1, this.topPos + slot.y - 1, 46, 18, 18, 18, WIDGETS_SIZE, WIDGETS_SIZE);
            }
        }

        if (!this.menu.getBlockEntity().isInventoryAccessible(this.minecraft.player)) {
            if (this.needsScrollbar) {
                int scrollableRows = this.totalRows - visibleRows;
                int firstVisibleRow = (int)(this.currentScroll * scrollableRows + 0.5f);
                for (int i = 0; i < visibleRows * this.columns; i++) {
                    int actualSlot = firstVisibleRow * this.columns + i;
                    if (actualSlot < invSize) {
                        var slot = this.menu.getSlot(actualSlot);
                        if (slot.y > 0) {
                            guiGraphics.blit(WIDGETS, this.leftPos + slot.x - 1, this.topPos + slot.y - 1, 46, 0, 18, 18, WIDGETS_SIZE, WIDGETS_SIZE);
                        }
                    }
                }
            } else {
                for (int i = 0; i < invSize; i++) {
                    var slot = this.menu.getSlot(i);
                    guiGraphics.blit(WIDGETS, this.leftPos + slot.x - 1, this.topPos + slot.y - 1, 46, 0, 18, 18, WIDGETS_SIZE, WIDGETS_SIZE);
                }
            }
        }

        for (int i = 0; i < 4; i++) {
            if (this.menu.getBlockEntity().getMemoryCardInventory().getStackInSlot(i).isEmpty()) {
                int slotIndex = invSize + i;
                var slot = this.menu.getSlot(slotIndex);
                guiGraphics.blit(WIDGETS, this.leftPos + slot.x + 1, this.topPos + slot.y + 1, 32, 48, 16, 16, WIDGETS_SIZE, WIDGETS_SIZE);
            }
        }
    }

    private int getHandleHeight() {
        if (!this.needsScrollbar) {
            return 0;
        }
        float handleProportion = (float)visibleRows / (float)totalRows;
        int handleHeight = (int)(120 * handleProportion);
        return Math.max(15, Math.min(handleHeight, 120));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (handleButtonClick(mouseX, mouseY, button)) {
            return true;
        }
        if (this.needsScrollbar && button == 0) {
            int trackX = this.leftPos + 225 + 2;
            int trackY = this.topPos + 37;
            if (mouseX >= trackX && mouseX < trackX + 7 && mouseY >= trackY && mouseY < trackY + 120) {
                this.isScrolling = true;
                int handleHeight = getHandleHeight();
                float draggableTrackHeight = 120 - handleHeight;
                if (draggableTrackHeight > 0) {
                    this.currentScroll = Math.max(0.0f, Math.min(1.0f,
                        ((float)(mouseY - trackY) - (float)handleHeight / 2.0f) / draggableTrackHeight));
                } else {
                    this.currentScroll = 0.0f;
                }
                updateSlotPositions();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.isScrolling) {
            this.isScrolling = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }


    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (this.needsScrollbar) {
            int scrollableRows = this.totalRows - visibleRows;
            if (scrollableRows > 0) {
                int direction = delta > 0 ? -1 : 1;
                float step = 1.0f / (float) scrollableRows;
                this.currentScroll = Math.max(0.0f, Math.min(1.0f, this.currentScroll + direction * step));
                updateSlotPositions();
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.isScrolling) {
            int trackY = this.topPos + 37;
            int handleHeight = getHandleHeight();
            float draggableTrackHeight = 120 - handleHeight;
            if (draggableTrackHeight > 0) {
                this.currentScroll = Math.max(0.0f, Math.min(1.0f,
                    ((float)(mouseY - trackY) - (float)handleHeight / 2.0f) / draggableTrackHeight));
            } else {
                this.currentScroll = 0.0f;
            }
            updateSlotPositions();
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    private void updateSlotPositions() {
        if (!this.needsScrollbar) {
            return;
        }
        int scrollableRows = this.totalRows - visibleRows;
        int firstVisibleRow = (int)(this.currentScroll * scrollableRows + 0.5f);
        int invSize = this.totalRows * this.columns;
        int startY = (this.columns == 12) ? 35 : 37;
        for (int i = 0; i < invSize; ++i) {
            Slot slot = this.menu.getSlot(i);
            int row = i / this.columns;
            int col = i % this.columns;
            if (row >= firstVisibleRow && row < firstVisibleRow + visibleRows) {
                setSlotPos(slot, 8 + col * 18, startY + (row - firstVisibleRow) * 18);
            } else {
                setSlotPos(slot, 8 + col * 18, -2000);
            }
        }
    }

    private static void initSlotFields() {
        try {
            Field x = Slot.class.getDeclaredField("f_40220_");
            Field y = Slot.class.getDeclaredField("f_40221_");
            x.setAccessible(true);
            y.setAccessible(true);
            slotXField = x;
            slotYField = y;
            return;
        } catch (NoSuchFieldException ignored) {
        }
        try {
            Field x = Slot.class.getDeclaredField("x");
            Field y = Slot.class.getDeclaredField("y");
            x.setAccessible(true);
            y.setAccessible(true);
            slotXField = x;
            slotYField = y;
            return;
        } catch (NoSuchFieldException ignored) {
        }
        try {
            Field x = Slot.class.getDeclaredField("xPos");
            Field y = Slot.class.getDeclaredField("yPos");
            x.setAccessible(true);
            y.setAccessible(true);
            slotXField = x;
            slotYField = y;
        } catch (NoSuchFieldException ignored) {
            slotXField = null;
            slotYField = null;
        }
    }


    private static void setSlotPos(Slot slot, int x, int y) {
        if (slotXField == null || slotYField == null) {
            return;
        }
        try {
            slotXField.setInt(slot, x);
            slotYField.setInt(slot, y);
        } catch (IllegalAccessException ignored) {
        }
    }

    private void updatePositions() {
        createButtons();
        if (this.needsScrollbar) {
            updateSlotPositions();
        }
        this.lastGuiLeft = this.leftPos;
        this.lastGuiTop = this.topPos;
    }

    private boolean needsPositionUpdate() {
        return this.lastGuiLeft != this.leftPos || this.lastGuiTop != this.topPos;
    }

    private void createButtons() {
        this.clearWidgets();
        this.buttons.clear();

        int x = this.leftPos;
        int y = this.topPos;
        int tier = this.menu.getChestTier();

        int cardBtnBaseX = (tier >= 2) ? 157 : 103;
        int cardBtnY = (tier >= 2) ? 26 : 27;
        for (int i = 0; i < Chest.SELECT_MEMORY_CARD_COUNT; i++) {
            final int cardIdx = i;
            this.buttons.add(new IconButton(Chest.SELECT_MEMORY_CARD_START + i, x + cardBtnBaseX + i * 18, y + cardBtnY, 6, 6, 96, 0, WIDGETS, 4, 0) {
                @Override
                protected void renderWidget(GuiGraphics gg, int mx, int my, float pt) {
                    if (!this.visible) return;
                    boolean hovered = mx >= this.getX() && my >= this.getY() && mx < this.getX() + this.width && my < this.getY() + this.height;
                    boolean sel = ChestScreen.this.menu.getBlockEntity().getSelectedMemoryCardIndex() == cardIdx;
                    int u = (sel ? 104 : 96) + (hovered ? 4 : 0);
                    gg.blit(this.texture, this.getX() + 1, this.getY() + 1, u, 0, 4, 4, WIDGETS_SIZE, WIDGETS_SIZE);
                }
            });
        }

        int quickY = (tier == 0) ? 92 : (tier == 1) ? 146 : 162;
        int xShift = (tier >= 2) ? 27 : 0;
        int[] xOffs = new int[] { 7, 23, 40, 126, 143, 160 };
        int[] quickButtonVs = new int[] { 16, 25, 34, 43, 52, 61 };

        for (int i = 0; i < 6; i++) {
            this.buttons.add(new HoverButton(Chest.MOVE_ITEMS_START + i, x + xOffs[i] + xShift, y + quickY, 9, 9, 96, quickButtonVs[i], WIDGETS, 9, 0, BUTTON_STRINGS[i]));
        }

        int sortTopY = (tier >= 2) ? 22 : 24;
        this.buttons.add(new HoverButton(Chest.SORT_START, x + 8, y + sortTopY, 9, 9, 96, 70, WIDGETS, 9, 0, BUTTON_STRINGS[6]));
        this.buttons.add(new HoverButton(Chest.SORT_START + 1, x + 83 + xShift, y + quickY, 9, 9, 96, 70, WIDGETS, 9, 0, "tfstorage.gui.label.sortitems.player"));

        for (IconButton button : this.buttons) {
            this.addRenderableWidget(button);
        }
    }

    private boolean handleButtonClick(double mouseX, double mouseY, int button) {
        for (IconButton btn : this.buttons) {
            if (btn.isMouseOver(mouseX, mouseY) && btn.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        return false;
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

    private void onButtonPressed(int id, int mouseButton) {
        if (id >= Chest.SELECT_MEMORY_CARD_START && id < Chest.SELECT_MEMORY_CARD_START + Chest.SELECT_MEMORY_CARD_COUNT) {
            ModNetworking.sendToServer(ActionPacket.forChest(GuiActions.Chest.SELECT_MEMORY_CARD, id - Chest.SELECT_MEMORY_CARD_START, this.menu.getBlockEntity().getBlockPos()));
            // Client-side prediction for smoother UI
            this.menu.getBlockEntity().setSelectedMemoryCard(id - Chest.SELECT_MEMORY_CARD_START);
        } else if (id >= Chest.MOVE_ITEMS_START && id < Chest.MOVE_ITEMS_END_EXCLUSIVE) {
            ModNetworking.sendToServer(ActionPacket.forChest(GuiActions.Chest.MOVE_ITEMS, id - Chest.MOVE_ITEMS_START, this.menu.getBlockEntity().getBlockPos()));
        } else if (id >= Chest.SORT_START && id <= Chest.SORT_END_INCLUSIVE) {
            ModNetworking.sendToServer(ActionPacket.forChest(GuiActions.Chest.SORT_ITEMS, id - Chest.SORT_START, this.menu.getBlockEntity().getBlockPos()));
        }
    }

    private class IconButton extends AbstractWidget {
        protected final int id;
        protected final ResourceLocation texture;
        protected int u;
        protected int v;
        protected int hoverOffsetU;
        protected int hoverOffsetV;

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

        protected int getU() { return this.u; }
        protected int getV() { return this.v; }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (this.visible && this.isMouseOver(mouseX, mouseY)) {
                onButtonPressed(this.id, button);
                return true;
            }
            return false;
        }

        @Override
        protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            if (!this.visible) {
                return;
            }
            boolean hovered = mouseX >= this.getX() && mouseY >= this.getY() &&
                mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
            int state = hovered ? 1 : 0;
            guiGraphics.blit(this.texture, this.getX(), this.getY(), this.getU() + state * this.hoverOffsetU,
                this.getV() + state * this.hoverOffsetV, this.width, this.height, WIDGETS_SIZE, WIDGETS_SIZE);
        }

        @Override
        protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput narration) {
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
            if (stack.isEmpty()) {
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
        return "tfstorage_chest_" + this.menu.getChestTier();
    }
}
