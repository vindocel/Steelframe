package steelframe.api.screen;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
*///?}
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import steelframe.api.paint.Canvas;

/**
 * A Steelframe screen for a menu (a machine, a block with an inventory). Describe it in {@link #build}: home content,
 * side tabs and the windows they open; the library draws the panel in its metal band, a slot well under every slot of
 * the menu, the tabs and the windows, and routes the input. Slots and items work as in any container screen.
 *
 * <p>The panel size is given to the constructor (the game needs it before the screen is built); the menu's slots are
 * positioned in panel coordinates as usual. A floating window may hold real slots of the menu ({@link Window#slot}):
 * the library moves them with the window and draws them in its layer; slots that a window holds, and slots that are
 * not active, get no well under the panel. Windows cover the panel's slots below them; the item on the cursor and
 * the tooltips stay above every window.
 *
 * @param <M> the menu
 */
public abstract class SteelframeContainerScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M>
        implements SteelframeAreas {

    private final ScreenBuilder spec = new ScreenBuilder();
    private ScreenHost host;

    /**
     * A screen for {@code menu} whose panel is {@code width}×{@code height}.
     *
     * @param menu      the menu
     * @param inventory the player's inventory
     * @param title     the title, written at the top of the panel
     * @param width     width of the panel
     * @param height    height of the panel
     */
    protected SteelframeContainerScreen(M menu, Inventory inventory, Component title, int width, int height) {
        //? if >=26.1 {
        super(menu, inventory, title, width, height);
        //?} else {
        /*super(menu, inventory, title);
        this.imageWidth = width;
        this.imageHeight = height;
        *///?}
        spec.panel(width, height);
        build(spec);
        spec.panel(width, height);
        host = new ScreenHost(spec, title, pinScope());
        host.enableSlots();
    }

    /**
     * What the pinned windows of this screen belong to; by default the screen class, so every screen of the class shares
     * them. A screen opened for one block returns a key of that block (its dimension and position), so each block keeps
     * its own pinned windows. Called from the constructor, after the menu is set.
     */
    protected String pinScope() {
        return getClass().getName();
    }

    /** Describes the screen; called once, when the screen is created. */
    protected abstract void build(ScreenBuilder screen);

    /** Opens a window of this screen (or brings it to the front). */
    public void openWindow(Window window) {
        host.open(window);
    }

    /** Closes the window with this key, when it is open. */
    public void closeWindow(String key) {
        host.close(key);
    }

    /** Whether the window with this key is open. */
    public boolean isWindowOpen(String key) {
        return host.isOpen(key);
    }

    /**
     * How far the panel sits from the centered place, in GUI pixels (right and down); zero by default. A mod moving
     * its screens to the library returns the offset of its earlier placement, so the panel does not move for players.
     */
    protected int panelOffsetX() {
        return 0;
    }

    /** See {@link #panelOffsetX()}. */
    protected int panelOffsetY() {
        return 0;
    }

    @Override
    protected void init() {
        super.init();
        leftPos += panelOffsetX();
        topPos += panelOffsetY();
        host.layout(leftPos, topPos, width, height);
    }

    @Override
    public List<Rect2i> steelframeAreas() {
        return host.extraAreas();
    }

    //? if >=26.4 {
    /*@Override
    protected void updateSlotWidgets() {
        List<net.minecraft.client.gui.components.inventory.SlotWidget> widgets = new java.util.ArrayList<>();
        var tooltips = net.minecraft.client.gui.components.inventory.SlotWidget.defaultTooltip(this.minecraft);
        for (Slot slot : this.menu.slots) {
            widgets.add(new WindowSlotWidget(slot, tooltips));
        }
        this.setSlotWidgets(widgets);
    }

    private final class WindowSlotWidget extends net.minecraft.client.gui.components.inventory.SlotWidget {
        WindowSlotWidget(Slot slot, TooltipProvider tooltips) {
            super(slot, SteelframeContainerScreen.this.minecraft, SteelframeContainerScreen.this.imageWidth,
                    SteelframeContainerScreen.this.leftPos, SteelframeContainerScreen.this.topPos, tooltips);
        }

        @Override
        public void updateX(int leftPos) {
            this.setPosition(this.slot().x + leftPos - 1, this.slot().y + topPos - 1);
        }

        @Override
        protected boolean areCoordinatesInRectangle(double mx, double my) {
            return super.areCoordinatesInRectangle(mx, my) && host.slotReachable(this.slot().x, this.slot().y, mx, my);
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
            // Window slots are drawn in their window's own layer by SlotPaint; keep only their tooltip/hit widget here.
            if (host.isWindowSlot(this.slot())) return;
            super.extractWidgetRenderState(graphics);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        host.updateWindows();
        this.updateScreenPositions();
        // slots under a window do not react to the mouse (WindowSlotWidget); the carried item and tooltips come after the windows
        super.extractRenderState(g);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor g) {
        super.extractContents(g);
        host.renderContent(g, font, g.mouseX(), g.mouseY());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g) {
        super.extractBackground(g);
        host.renderPanel(g, font);
        paintWells(Canvas.of(g, font, spec.theme.get()).withStyle(spec.style));
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY) {
        return !host.onChrome(mouseX, mouseY) && super.hasClickedOutside(mouseX, mouseY);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g) {
        // the library writes the title; the mod draws anything else in its home content
    }
    *///?} else if >=26.1 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        host.updateWindows();
        // slots under a window do not react to the mouse (isHovering); the carried item and tooltips come after the windows
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractContents(g, mouseX, mouseY, partialTick);
        host.renderContent(g, font, mouseX, mouseY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        host.renderPanel(g, font);
        paintWells(Canvas.of(g, font, spec.theme.get()).withStyle(spec.style));
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top) {
        return !host.onChrome(mouseX, mouseY) && super.hasClickedOutside(mouseX, mouseY, left, top);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        // the library writes the title; the mod draws anything else in its home content
    }
    //?}
    //? if >=26.1 {

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        boolean handled = host.mouseClicked(event, doubleClick);
        //? if >=26.4 {
        /*if (handled) this.updateScreenPositions();
        *///?}
        return handled || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        boolean handled = host.mouseReleased(event);
        //? if >=26.4 {
        /*if (handled) this.updateScreenPositions();
        *///?}
        return handled || super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        boolean handled = host.mouseDragged(event, dx, dy);
        //? if >=26.4 {
        /*if (handled) this.updateScreenPositions();
        *///?}
        return handled || super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return host.mouseScrolled(mouseX, mouseY, scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (host.keyPressed(event)) return true;
        // while a field is being typed in, the inventory key types its letter instead of closing the screen
        if (host.editingText() && event.key() != InputConstants.KEY_ESCAPE) return true;
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return host.charTyped(event) || super.charTyped(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        host.keyReleased(event);
        return super.keyReleased(event);
    }
    //?} else {
    /*@Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        host.updateWindows();
        super.render(g, mouseX, mouseY, partialTick);
        host.renderContent(g, font, mouseX, mouseY);
        g.flush();
        g.pose().pushPose();
        g.pose().translate(0, 0, host.topZ() - 300);
        // the game draws the carried item under the windows and under items drawn by the home's widgets; draw it again
        // above them, also when no window is open
        net.minecraft.world.item.ItemStack carried = menu.getCarried();
        if (!carried.isEmpty()) {
            g.renderItem(carried, mouseX - 8, mouseY - 8);
            g.renderItemDecorations(font, carried, mouseX - 8, mouseY - 8);
        }
        g.flush();
        g.pose().translate(0, 0, 200);
        renderTooltip(g, mouseX, mouseY);
        g.pose().popPose();
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        host.renderPanel(g, font);
        paintWells(Canvas.of(g, font, spec.theme.get()).withStyle(spec.style));
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        return !host.onChrome(mouseX, mouseY) && super.hasClickedOutside(mouseX, mouseY, left, top, button);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // the library writes the title; the mod draws anything else in its home content
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return host.mouseClicked(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return host.mouseReleased(mouseX, mouseY, button) || super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        return host.mouseDragged(mouseX, mouseY, button, dx, dy) || super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return host.mouseScrolled(mouseX, mouseY, scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (host.keyPressed(keyCode, scanCode, modifiers)) return true;
        if (host.editingText() && keyCode != InputConstants.KEY_ESCAPE) return true;
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        return host.charTyped(codePoint, modifiers) || super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        host.keyReleased(keyCode, scanCode, modifiers);
        return super.keyReleased(keyCode, scanCode, modifiers);
    }
    *///?}

    /** A well under every active slot of the panel; slots held by windows are drawn by their window. */
    private void paintWells(Canvas c) {
        for (Slot slot : menu.slots) {
            if (!slot.isActive() || host.isWindowSlot(slot)) continue;
            c.slot(leftPos + slot.x - 1, topPos + slot.y - 1, 18, 18);
        }
    }

    /** A slot (or any area the game tests) under a floating window reacts only when it is that window's own slot. */
    @Override
    protected boolean isHovering(int left, int top, int width, int height, double mouseX, double mouseY) {
        return host.slotReachable(left, top, mouseX, mouseY) && super.isHovering(left, top, width, height, mouseX, mouseY);
    }

    @Override
    public void removed() {
        host.closeAll();
        super.removed();
    }
}
