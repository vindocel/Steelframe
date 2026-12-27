package steelframe.api.screen;

import java.util.List;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
*///?}
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import steelframe.impl.client.ClientScreens;

/**
 * A Steelframe screen without a menu (settings, a guide, a showcase): the panel centered on the screen, with its home
 * content, side tabs and windows, described in {@link #build}. Escape or {@link #onClose()} returns to the parent.
 */
public abstract class SteelframeScreen extends Screen implements SteelframeAreas {

    private final ScreenBuilder spec = new ScreenBuilder();
    private ScreenHost host;
    @Nullable
    private final Screen parent;

    /**
     * A screen without a menu.
     *
     * @param title  the title, written at the top of the panel
     * @param parent the screen Escape returns to, or null to return to the game
     */
    protected SteelframeScreen(Component title, @Nullable Screen parent) {
        super(title);
        this.parent = parent;
    }

    /** Describes the screen; called each time it is laid out. */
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

    /** What the pinned windows of this screen belong to; see {@link SteelframeContainerScreen#pinScope()}. */
    protected String pinScope() {
        return getClass().getName();
    }

    @Override
    protected void init() {
        ScreenBuilder fresh = new ScreenBuilder();
        build(fresh);
        if (host == null) host = new ScreenHost(fresh, title, pinScope());
        else host = host.rebuild(fresh);
        host.layoutCentered(width, height, 32);
    }

    @Override
    public List<Rect2i> steelframeAreas() {
        return host.extraAreas();
    }

    //? if >=26.4 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int mouseX = g.mouseX(), mouseY = g.mouseY();
        host.updateWindows();
        if (host.covered(mouseX, mouseY)) {
            g.extractWithoutMouse(() -> super.extractRenderState(g));
        } else {
            super.extractRenderState(g);
        }
        host.renderPanel(g, font);
        host.renderContent(g, font, mouseX, mouseY);
    }
    *///?} else if >=26.1 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        host.updateWindows();
        boolean covered = host.covered(mouseX, mouseY);
        super.extractRenderState(g, covered ? -10000 : mouseX, covered ? -10000 : mouseY, partialTick);
        host.renderPanel(g, font);
        host.renderContent(g, font, mouseX, mouseY);
    }
    //?}
    //? if >=26.1 {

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
        return host.keyPressed(event) || super.keyPressed(event);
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
        host.renderPanel(g, font);
        host.renderContent(g, font, mouseX, mouseY);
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
        return host.keyPressed(keyCode, scanCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers);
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
    public void onClose() {
        host.closeAll();
        ClientScreens.set(parent);
    }
}
