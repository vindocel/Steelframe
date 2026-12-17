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
 * positioned in panel coordinates as usual.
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

    //? if >=26.1 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        host.updateWindows();
        // slots and items under a window do not react to the mouse
        boolean covered = host.covered(mouseX, mouseY);
        super.extractRenderState(g, covered ? -10000 : mouseX, covered ? -10000 : mouseY, partialTick);
        host.renderContent(g, font, mouseX, mouseY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        host.renderPanel(g, font);
        Canvas c = Canvas.of(g, font, spec.theme.get()).withStyle(spec.style);
        for (Slot slot : menu.slots) {
            c.slot(leftPos + slot.x - 1, topPos + slot.y - 1, 18, 18);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        // the library writes the title; the mod draws anything else in its home content
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return host.mouseClicked(event, doubleClick) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        return host.mouseReleased(event) || super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return host.mouseDragged(event, dx, dy) || super.mouseDragged(event, dx, dy);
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
        boolean covered = host.covered(mouseX, mouseY);
        super.render(g, covered ? -10000 : mouseX, covered ? -10000 : mouseY, partialTick);
        host.renderContent(g, font, mouseX, mouseY);
        if (!covered) {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        host.renderPanel(g, font);
        Canvas c = Canvas.of(g, font, spec.theme.get()).withStyle(spec.style);
        for (Slot slot : menu.slots) {
            c.slot(leftPos + slot.x - 1, topPos + slot.y - 1, 18, 18);
        }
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

    @Override
    public void removed() {
        host.closeAll();
        super.removed();
    }
}
