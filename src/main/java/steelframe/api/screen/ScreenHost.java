package steelframe.api.screen;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.gui.Font;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import steelframe.api.screen.WindowPins.Offset;
import steelframe.api.icon.Icons;
import steelframe.api.paint.Canvas;
import steelframe.api.style.Metrics;
import steelframe.api.style.TabSize;
import steelframe.api.theme.Theme;
import steelframe.api.widget.Button;
import steelframe.api.widget.WidgetHost;

/**
 * The engine behind every Steelframe screen: the panel and its title, the side tabs on their ears, the home content
 * and the floating windows, with their painting, z-order, drag, kept positions and input (origin of the behavior:
 * Dimensional Flux {@code GuiPopupHost}, {@code GuiPopupCore} and {@code GuiTabCore}, by the same author).
 */
final class ScreenHost {

    /**
     * Where each window was left, as its offset from its default position, while the game runs; keyed like the pins
     * (screen, then window), so windows of other screens and other mods that share a key keep their own place.
     */
    private static final Map<String, Offset> OFFSETS = new HashMap<>();
    private static final Offset CENTER = new Offset(0, 0);
    private static final int CASCADE = Metrics.WINDOW_BAR + 4;
    private static final int TITLE_COLOR = Theme.TEXT;
    private static final int TITLE_X = 5 + Metrics.CLOSE_BUTTON + 4;
    /** Depth between windows on 1.21.1: more than an item rises (its model and count) inside a window. */
    private static final int WINDOW_Z_STEP = 300;
    private static final Component PIN = Component.translatable("steelframe.window.pin");
    private static final Component UNPIN = Component.translatable("steelframe.window.unpin");

    private final ScreenBuilder spec;
    private final Component title;
    private final String screenKey;
    private final Map<String, Window> pinnable = new LinkedHashMap<>();
    private boolean restorePins = true;
    private int panelX, panelY, panelWidth, panelHeight, screenWidth, screenHeight;
    private Panel home;
    private final WidgetHost tabs = new WidgetHost();
    private final List<TabPlacement> placedTabs = new ArrayList<>();
    private final List<OpenWindow> windows = new ArrayList<>();
    @Nullable
    private OpenWindow dragging;
    private double grabX, grabY;
    /** What took the current mouse press: a window, the home, the tabs, or nothing. */
    @Nullable
    private Object pressTarget;
    private record TabPlacement(Tab tab, TabButton button, int earY, int index) {}
    /** Every menu slot a window of this screen declares, so the closed windows' slots stay hidden. */
    private final List<Window.SlotSpec> windowSlots = new ArrayList<>();
    /** Whether the screen has a menu whose slots windows may hold. */
    private boolean slotsEnabled;
    private static final int HIDDEN = -10000;
    /** Windows to open again after the next layout, when the screen was rebuilt with them open. */
    private final List<Window> reopen = new ArrayList<>();

    ScreenHost(ScreenBuilder spec, Component title, String screenKey) {
        this.spec = spec;
        this.title = title;
        this.screenKey = screenKey;
        this.panelWidth = spec.width;
        this.panelHeight = spec.height;
        this.home = new Panel(this, spec.width, spec.height);
        for (Tab tab : spec.tabs) {
            if (tab.window() != null) know(tab.window(), 0);
        }
        for (Window window : spec.registeredWindows.values()) know(window, 0);
    }

    /** Notes a window this screen may open: its pin and its slots, and those of the windows its own tabs open. */
    private void know(Window window, int depth) {
        if (window.canPin()) pinnable.putIfAbsent(window.key(), window);
        for (Window.SlotSpec slot : window.slots()) {
            if (windowSlots.stream().noneMatch(known -> known.slot() == slot.slot())) windowSlots.add(slot);
        }
        if (depth < 4) {
            for (Tab tab : window.tabs()) {
                if (tab.window() != null && tab.window() != window) know(tab.window(), depth + 1);
            }
        }
    }

    /** Lets this screen's windows hold real slots of its menu (container screens). */
    void enableSlots() {
        slotsEnabled = true;
    }

    /** Whether the slot belongs to a window (its well is drawn by the window, not under the panel). */
    boolean isWindowSlot(Slot slot) {
        for (Window.SlotSpec spec : windowSlots) {
            if (spec.slot() == slot) return true;
        }
        return false;
    }

    /** Moves every window slot to its open window, and the slots of closed windows out of reach. */
    void placeSlots() {
        if (!slotsEnabled) return;
        for (Window.SlotSpec spec : windowSlots) {
            spec.slot().x = HIDDEN;
            spec.slot().y = HIDDEN;
        }
        for (OpenWindow window : windows) {
            for (Window.SlotSpec spec : window.spec.slots()) {
                spec.slot().x = window.x + spec.x() + 1 - panelX;
                spec.slot().y = window.y + Metrics.WINDOW_BAR + spec.y() + 1 - panelY;
            }
        }
    }

    /**
     * Whether the game may treat the 16×16 slot area at ({@code slotX}, {@code slotY}) (menu coordinates) as hovered:
     * a slot under a window only when it is one of that window's own.
     */
    boolean slotReachable(int slotX, int slotY, double mouseX, double mouseY) {
        OpenWindow top = windowAt(mouseX, mouseY);
        if (top == null) return !onEars(mouseX, mouseY);
        for (Window.SlotSpec spec : top.spec.slots()) {
            if (spec.slot().x == slotX && spec.slot().y == slotY) return true;
        }
        return false;
    }

    /** Whether the point is on a slot of the top window under it, so the press belongs to the game's slot handling. */
    private boolean onWindowSlot(OpenWindow window, double mouseX, double mouseY) {
        if (!slotsEnabled) return false;
        for (Window.SlotSpec spec : window.spec.slots()) {
            int sx = panelX + spec.slot().x, sy = panelY + spec.slot().y;
            if (mouseX >= sx - 1 && mouseY >= sy - 1 && mouseX < sx + 17 && mouseY < sy + 17) return true;
        }
        return false;
    }

    /** Whether the point is on the screen's own parts outside the panel: tab ears and windows (with their ears). */
    boolean onChrome(double mouseX, double mouseY) {
        if (windowAt(mouseX, mouseY) != null) return true;
        return onEars(mouseX, mouseY);
    }

    /** The same areas as {@link #panelEars()}, checked without building them: the game asks once per slot a frame. */
    private boolean onEars(double mouseX, double mouseY) {
        int earHeight = panelTabs().pitch();
        int leftTabs = stackedTabs(true), rightTabs = stackedTabs(false);
        if (leftTabs > 0 && inside(mouseX, mouseY, panelX - panelTabs().ear(), earTop(), panelTabs().ear(), 8 + leftTabs * earHeight)) {
            return true;
        }
        if (rightTabs > 0 && inside(mouseX, mouseY, panelX + panelWidth, earTop(), panelTabs().ear(), 8 + rightTabs * earHeight)) {
            return true;
        }
        for (TabPlacement placed : placedTabs) {
            if (placed.index < 0 && placed.button.isVisible()
                    && inside(mouseX, mouseY, earX(placed.tab.isLeft()), placed.earY, panelTabs().ear(), earHeight + 4)) {
                return true;
            }
        }
        return false;
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
    }

    /** Lays the screen out centered on the screen after resolving any auto-sized home panel dimensions. */
    void layoutCentered(int screenWidth, int screenHeight, int minTop) {
        buildHome(screenWidth, screenHeight);
        this.panelX = (screenWidth - panelWidth) / 2;
        this.panelY = Math.max(minTop, (screenHeight - panelHeight) / 2);
        layoutChrome();
    }

    /** Lays the screen out with the panel's top-left corner at (x, y); open windows keep their place. */
    void layout(int x, int y, int screenWidth, int screenHeight) {
        this.panelX = x;
        this.panelY = y;
        buildHome(screenWidth, screenHeight);
        layoutChrome();
    }

    private void buildHome(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        home = new Panel(this, spec.width, spec.height);
        spec.home.accept(home);
        if (spec.autoWidth || spec.autoHeight) {
            panelWidth = spec.resolveWidth(home);
            panelHeight = spec.resolveHeight(home);
            home.resize(panelWidth, panelHeight);
        } else {
            panelWidth = spec.width;
            panelHeight = spec.height;
        }
        home.host().style(spec.style);
    }

    private void layoutChrome() {
        tabs.clear();
        tabs.style(spec.style);
        placedTabs.clear();
        int leftTabs = 0, rightTabs = 0;
        for (Tab tab : spec.tabs) {
            int index = tab.offset != null ? -1 : tab.isLeft() ? leftTabs++ : rightTabs++;
            int earX = earX(tab.isLeft());
            int bx = earX + (tab.isLeft() ? panelTabs().inset() : panelTabs().ear() - panelTabs().inset() - panelTabs().button());
            int earY = tab.offset == null ? earTop() + index * panelTabs().pitch()
                    : panelY + tab.offset.applyAsInt(panelHeight);
            int by = earY + 4;
            TabButton button = tabButton(tab, panelTabs());
            tabs.add(button.at(bx, by));
            placedTabs.add(new TabPlacement(tab, button, earY, index));
        }
        for (OpenWindow window : windows) place(window, false);
        for (Window window : reopen) open(window);
        reopen.clear();
        placeSlots();
        if (restorePins) {
            restorePins = false;
            for (Window window : pinnable.values()) {
                if (!isOpen(window.key()) && WindowPins.client().get(pinKey(window)) != null) open(window);
            }
        }
    }

    /** The size of the panel's side tabs. */
    private TabSize panelTabs() {
        return spec.tabSize;
    }

    private TabButton tabButton(Tab tab, TabSize size) {
        Window window = tab.window();
        return new TabButton(tab, size, () -> {
            if (window != null) toggle(window);
            Runnable action = tab.action();
            if (action != null) action.run();
        }, () -> window != null && isOpen(window.key()));
    }

    /** A host for a rebuilt description of the same screen, which opens the windows open now again. */
    ScreenHost rebuild(ScreenBuilder fresh) {
        ScreenHost next = new ScreenHost(fresh, title, screenKey);
        next.restorePins = restorePins;
        for (OpenWindow window : windows) next.reopen.add(window.spec);
        return next;
    }

    private int earTop() {
        return panelY + 4;
    }

    private int earX(boolean left) {
        return left ? panelX - panelTabs().ear() : panelX + panelWidth;
    }

    private int stackedTabs(boolean left) {
        int count = 0;
        for (TabPlacement placed : placedTabs) {
            if (placed.tab.isLeft() == left && placed.button.isVisible()) {
                count = Math.max(count, placed.index + 1);
            }
        }
        return count;
    }

    private Theme theme() {
        return spec.theme.get();
    }

    // ---- windows ---------------------------------------------------------------------------------------------------

    /** Opens a window, or brings it to the front if a window with its key is open. */
    void open(Window window) {
        OpenWindow existing = find(window.key());
        if (existing != null) {
            windows.remove(existing);
            windows.add(existing);
            return;
        }
        know(window, 0);
        OpenWindow opened = new OpenWindow(window);
        place(opened, true);
        windows.add(opened);
        placeSlots();
    }

    /** Opens the window, or closes it when it is open (a tab's behavior). */
    void toggle(Window window) {
        OpenWindow existing = find(window.key());
        if (existing != null) close(existing);
        else open(window);
    }

    boolean isOpen(String key) {
        return find(key) != null;
    }

    void close(String key) {
        OpenWindow window = find(key);
        if (window != null) close(window);
    }

    void closeAll() {
        for (OpenWindow window : List.copyOf(windows)) close(window);
        pressTarget = null;
        restorePins = true;
    }

    private void close(OpenWindow window) {
        windows.remove(window);
        if (dragging == window) finishDrag();
        placeSlots();
        Runnable action = window.spec.closeAction();
        if (action != null) action.run();
    }

    @Nullable
    private OpenWindow find(String key) {
        for (OpenWindow window : windows) {
            if (window.spec.key().equals(key)) return window;
        }
        return null;
    }

    /** Default position: centered over the panel or where the window asks; then the kept offset; then cascaded off other windows. */
    private void place(OpenWindow window, boolean cascade) {
        int defaultX = defaultX(window), defaultY = defaultY(window);
        Offset offset = window.pinnedOffset != null ? window.pinnedOffset
                : OFFSETS.getOrDefault(pinKey(window.spec), CENTER);
        window.x = defaultX + offset.x();
        window.y = defaultY + offset.y();
        if (cascade && window.pinnedOffset == null) {
            for (int i = 0; i < 12 && overlapsAnother(window); i++) {
                window.x += CASCADE;
                window.y += CASCADE;
            }
        }
        keepOnScreen(window);
        window.defaultX = defaultX;
        window.defaultY = defaultY;
    }

    private int defaultX(OpenWindow window) {
        Integer left = window.spec.openLeft();
        return left != null ? panelX + left : panelX + (panelWidth - window.panel.width()) / 2;
    }

    private int defaultY(OpenWindow window) {
        Integer top = window.spec.openTop();
        return top != null ? panelY + top : panelY + (panelHeight - window.outerHeight()) / 2;
    }

    private String pinKey(Window window) {
        return screenKey + "/" + window.key();
    }

    private void finishDrag() {
        OpenWindow window = dragging;
        if (window == null) return;
        dragging = null;
        pressTarget = null;
        Offset offset = window.offset();
        OFFSETS.put(pinKey(window.spec), offset);
        if (window.pinnedOffset != null) window.setPin(offset);
    }

    private boolean overlapsAnother(OpenWindow window) {
        for (OpenWindow other : windows) {
            // only windows of the same kind (the key before its last dot) step aside, as one editor per row does
            if (other != window && kind(other).equals(kind(window))
                    && Math.abs(other.x - window.x) < CASCADE && Math.abs(other.y - window.y) < CASCADE) {
                return true;
            }
        }
        return false;
    }

    private static String kind(OpenWindow window) {
        String key = window.spec.key();
        // "member.<id>" windows are one kind; a key without a dot is a single window and steps aside for none
        int dot = key.lastIndexOf('.');
        return dot < 0 ? "\u0000" + key : key.substring(0, dot);
    }

    private void keepOnScreen(OpenWindow window) {
        int band = Metrics.BAND;
        int left = window.hasEars(true) ? window.tabSize().ear() : band, right = window.hasEars(false) ? window.tabSize().ear() : band;
        window.x = Math.max(left, Math.min(screenWidth - window.panel.width() - right, window.x));
        // two pixels more at the bottom, for the shadow under the band
        window.y = Math.max(band, Math.min(screenHeight - window.outerHeight() - band - 2, window.y));
    }

    @Nullable
    private OpenWindow windowAt(double mouseX, double mouseY) {
        for (int i = windows.size() - 1; i >= 0; i--) {
            if (windows.get(i).contains(mouseX, mouseY)) return windows.get(i);
        }
        return null;
    }

    boolean hasWindows() {
        return !windows.isEmpty();
    }

    /** Whether the point is on a window, so the screen below must not react to it. */
    boolean covered(double mouseX, double mouseY) {
        return windowAt(mouseX, mouseY) != null;
    }

    /** Applies live window dimensions and content revisions before screen extraction starts. */
    void updateWindows() {
        for (OpenWindow window : List.copyOf(windows)) window.refresh();
        placeSlots();
    }

    // ---- painting --------------------------------------------------------------------------------------------------

    /** The panel, its ears and title: drawn first, under the slots and items. */
    //? if >=26.1 {
    void renderPanel(GuiGraphicsExtractor g, Font font) {
    //?} else {
    /*void renderPanel(GuiGraphics g, Font font) {
    *///?}
        Canvas c = Canvas.of(g, font, theme()).withStyle(spec.style);
        c.panel(panelX, panelY, panelWidth, panelHeight);
        int leftTabs = stackedTabs(true), rightTabs = stackedTabs(false);
        if (leftTabs > 0) c.ear(panelX - panelTabs().ear(), earTop(), panelTabs().ear(), 8 + leftTabs * panelTabs().pitch() - 4, true);
        if (rightTabs > 0) c.ear(panelX + panelWidth, earTop(), panelTabs().ear(), 8 + rightTabs * panelTabs().pitch() - 4, false);
        for (TabPlacement placed : placedTabs) {
            boolean left = placed.tab.isLeft();
            if (placed.index < 0 && placed.button.isVisible()) {
                c.ear(earX(left), placed.earY, panelTabs().ear(), panelTabs().pitch() + 4, left);
            }
        }
        if (spec.title) c.scrollingPanelText(title.getString(), panelX + 8, panelY + 6, panelWidth - 16, TITLE_COLOR);
    }

    /** Home content, tabs and windows: drawn over the slots; windows over everything. */
    //? if >=26.1 {
    void renderContent(GuiGraphicsExtractor g, Font font, int mouseX, int mouseY) {
        Theme theme = theme();
        boolean covered = covered(mouseX, mouseY);
        int hx = covered ? -10000 : mouseX, hy = covered ? -10000 : mouseY;
        g.pose().pushMatrix();
        g.pose().translate(panelX, panelY);
        Canvas home = Canvas.of(g, font, theme).withStyle(spec.style).withSplitAt(panelWidth / 2);
        this.home.paintAll(home);
        this.home.host().render(home, hx - panelX, hy - panelY, mouseX, mouseY);
        g.pose().popMatrix();
        tabs.render(Canvas.of(g, font, theme).withStyle(spec.style).withSplitAt(panelX + panelWidth / 2), hx, hy);
        OpenWindow top = windowAt(mouseX, mouseY);
        for (OpenWindow window : windows) {
            boolean hovered = window == top;
            g.nextStratum();
            g.pose().pushMatrix();
            g.pose().translate(window.x, window.y);
            Canvas c = Canvas.of(g, font, theme).withStyle(spec.style).withSplitAt(window.panel.width() / 2);
            int wx = hovered ? mouseX - window.x : -10000, wy = hovered ? mouseY - window.y : -10000;
            paintWindowChrome(c, window);
            g.pose().translate(0, Metrics.WINDOW_BAR);
            window.panel.paintAll(c);
            paintWindowSlots(c, window, wx, wy - Metrics.WINDOW_BAR);
            window.panel.host().render(c, wx, wy - Metrics.WINDOW_BAR, mouseX, mouseY);
            g.pose().popMatrix();
        }
    }
    //?} else {
    /*void renderContent(GuiGraphics g, Font font, int mouseX, int mouseY) {
        Theme theme = theme();
        boolean covered = covered(mouseX, mouseY);
        int hx = covered ? -10000 : mouseX, hy = covered ? -10000 : mouseY;
        g.flush();
        var pose = g.pose();
        pose.pushPose();
        pose.translate(0, 0, 250);
        pose.pushPose();
        pose.translate(panelX, panelY, 0);
        Canvas home = Canvas.of(g, font, theme).withStyle(spec.style).withSplitAt(panelWidth / 2);
        this.home.paintAll(home);
        List<Component> tooltip = this.home.host().renderCollectTooltip(home, hx - panelX, hy - panelY);
        pose.popPose();
        List<Component> tabTip = tabs.renderCollectTooltip(
                Canvas.of(g, font, theme).withStyle(spec.style).withSplitAt(panelX + panelWidth / 2), hx, hy);
        if (tabTip != null) tooltip = tabTip;
        OpenWindow top = windowAt(mouseX, mouseY);
        for (OpenWindow window : windows) {
            boolean hovered = window == top;
            g.flush();
            pose.translate(0, 0, WINDOW_Z_STEP);
            pose.pushPose();
            pose.translate(window.x, window.y, 0);
            Canvas c = Canvas.of(g, font, theme).withStyle(spec.style).withSplitAt(window.panel.width() / 2);
            int wx = hovered ? mouseX - window.x : -10000, wy = hovered ? mouseY - window.y : -10000;
            paintWindowChrome(c, window);
            pose.translate(0, Metrics.WINDOW_BAR, 0);
            window.panel.paintAll(c);
            paintWindowSlots(c, window, wx, wy - Metrics.WINDOW_BAR);
            List<Component> winTip = window.panel.host().renderCollectTooltip(c, wx, wy - Metrics.WINDOW_BAR);
            if (winTip != null) tooltip = winTip;
            pose.popPose();
        }
        g.flush();
        pose.popPose();
        if (tooltip != null) {
            pose.pushPose();
            pose.setIdentity();
            pose.translate(0, 0, topZ());
            g.renderComponentTooltip(font, tooltip, mouseX, mouseY);
            pose.popPose();
        }
    }

    /^* Height above every window on 1.21.1, for what must stay on top (the carried item, tooltips). ^/
    int topZ() {
        return Math.max(800, 250 + WINDOW_Z_STEP * (windows.size() + 1));
    }
    *///?}

    /** The window's panel and band, the ears of its side tabs, and its title between the close and the right buttons. */
    private void paintWindowChrome(Canvas c, OpenWindow window) {
        c.panel(0, 0, window.panel.width(), window.outerHeight());
        for (boolean left : new boolean[]{true, false}) {
            int stacked = window.stackedTabs(left);
            if (stacked > 0) {
                c.ear(left ? -window.tabSize().ear() : window.panel.width(), 4, window.tabSize().ear(), 8 + stacked * window.tabSize().pitch() - 4, left);
            }
        }
        for (OpenWindow.WindowTab placed : window.tabs) {
            if (placed.index() < 0 && placed.button().isVisible()) {
                boolean left = placed.tab().isLeft();
                c.ear(left ? -window.tabSize().ear() : window.panel.width(), placed.earY(), window.tabSize().ear(),
                        window.tabSize().pitch() + 4, left);
            }
        }
        int titleWidth = window.titleRight() - TITLE_X;
        if (titleWidth > 0) {
            c.scrollingPanelText(window.spec.currentTitle().getString(), TITLE_X, 6, titleWidth, TITLE_COLOR);
        }
    }

    /** The window's real slots, in its own layer: well, item or faded hint, count, and the hover highlight. */
    private void paintWindowSlots(Canvas c, OpenWindow window, int mouseX, int mouseY) {
        if (!slotsEnabled) return;
        for (Window.SlotSpec spec : window.spec.slots()) {
            boolean hovered = mouseX >= spec.x() + 1 && mouseY >= spec.y() + 1 && mouseX < spec.x() + 17 && mouseY < spec.y() + 17;
            steelframe.impl.client.SlotPaint.paint(c, spec.slot(), spec.x(), spec.y(), spec.ghost().get(),
                    hovered && spec.slot().isHighlightable());
        }
    }

    // ---- areas for recipe viewers ----------------------------------------------------------------------------------

    /** The areas outside the panel: tab ears and every window with its band and ears, in screen coordinates. */
    List<Rect2i> extraAreas() {
        List<Rect2i> areas = panelEars();
        for (OpenWindow window : windows) {
            areas.add(new Rect2i(window.x - Metrics.BAND, window.y - Metrics.BAND,
                    window.panel.width() + 2 * Metrics.BAND, window.outerHeight() + 2 * Metrics.BAND + 2));
            areas.addAll(window.ears());
        }
        return areas;
    }

    /** The ears of the panel's side tabs, in screen coordinates. */
    private List<Rect2i> panelEars() {
        List<Rect2i> areas = new ArrayList<>();
        int earHeight = panelTabs().pitch();
        int leftTabs = stackedTabs(true), rightTabs = stackedTabs(false);
        if (leftTabs > 0) areas.add(new Rect2i(panelX - panelTabs().ear(), earTop(), panelTabs().ear(), 8 + leftTabs * earHeight));
        if (rightTabs > 0) areas.add(new Rect2i(panelX + panelWidth, earTop(), panelTabs().ear(), 8 + rightTabs * earHeight));
        for (TabPlacement placed : placedTabs) {
            if (placed.index < 0 && placed.button.isVisible()) {
                areas.add(new Rect2i(earX(placed.tab.isLeft()), placed.earY, panelTabs().ear(), earHeight + 4));
            }
        }
        return areas;
    }

    // ---- input -----------------------------------------------------------------------------------------------------

    //? if >=26.1 {
    boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        OpenWindow window = windowAt(event.x(), event.y());
        if (window != null) {
            windows.remove(window);
            windows.add(window);
            pressTarget = window;
            double lx = event.x() - window.x, ly = event.y() - window.y;
            if (window.panel.host().mouseClicked(shift(event, window.x, window.y + Metrics.WINDOW_BAR), doubleClick)) {
                return true;
            }
            if (onWindowSlot(window, event.x(), event.y())) {
                // the game's own slot handling takes the press (pick up, place, Shift click, drag)
                pressTarget = null;
                return false;
            }
            if (ly < Metrics.WINDOW_BAR) {
                if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                    dragging = window;
                    grabX = lx;
                    grabY = ly;
                }
            }
            return true;
        }
        if (tabs.mouseClicked(event, doubleClick)) {
            pressTarget = tabs;
            return true;
        }
        if (home.host().mouseClicked(shift(event, panelX, panelY), doubleClick)) {
            pressTarget = home;
            return true;
        }
        pressTarget = null;
        return false;
    }

    boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != null) {
            finishDrag();
            return true;
        }
        Object target = pressTarget;
        pressTarget = null;
        if (target instanceof OpenWindow window) {
            window.panel.host().mouseReleased(shift(event, window.x, window.y + Metrics.WINDOW_BAR));
            return true;
        }
        if (target == tabs) return tabs.mouseReleased(event);
        if (target == home) return home.host().mouseReleased(shift(event, panelX, panelY));
        return false;
    }

    boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging != null) {
            dragging.x = (int) Math.round(event.x() - grabX);
            dragging.y = (int) Math.round(event.y() - grabY);
            keepOnScreen(dragging);
            placeSlots();
            return true;
        }
        if (pressTarget instanceof OpenWindow window) {
            return window.panel.host().mouseDragged(shift(event, window.x, window.y + Metrics.WINDOW_BAR), dx, dy);
        }
        if (pressTarget == home) return home.host().mouseDragged(shift(event, panelX, panelY), dx, dy);
        return pressTarget == tabs && tabs.mouseDragged(event, dx, dy);
    }

    boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        OpenWindow window = windowAt(mouseX, mouseY);
        if (window != null) {
            window.panel.host().mouseScrolled(mouseX - window.x, mouseY - window.y - Metrics.WINDOW_BAR, amount);
            return true;
        }
        return home.host().mouseScrolled(mouseX - panelX, mouseY - panelY, amount);
    }

    /** Keys go to the top window when one of its widgets is focused, otherwise to the home. */
    boolean keyPressed(KeyEvent event) {
        OpenWindow top = windows.isEmpty() ? null : windows.getLast();
        if (top != null && (event.key() == InputConstants.KEY_LSHIFT || event.key() == InputConstants.KEY_RSHIFT)) {
            if (top.panel.host().keyPressed(event)) return true;
        }
        if (top != null && top.panel.host().focused() != null) {
            return top.panel.host().keyPressed(event);
        }
        if (event.key() == InputConstants.KEY_TAB && top != null && home.host().focused() == null) {
            return top.panel.host().keyPressed(event);
        }
        return home.host().keyPressed(event);
    }

    void keyReleased(KeyEvent event) {
        home.host().keyReleased(event);
        for (OpenWindow window : windows) window.panel.host().keyReleased(event);
    }

    boolean charTyped(CharacterEvent event) {
        OpenWindow top = windows.isEmpty() ? null : windows.getLast();
        if (top != null && top.panel.host().focused() != null) return top.panel.host().charTyped(event);
        return home.host().charTyped(event);
    }
    //?} else {
    /*boolean mouseClicked(double mouseX, double mouseY, int button) {
        OpenWindow window = windowAt(mouseX, mouseY);
        if (window != null) {
            windows.remove(window);
            windows.add(window);
            pressTarget = window;
            double lx = mouseX - window.x, ly = mouseY - window.y;
            if (window.panel.host().mouseClicked(lx, mouseY - window.y - Metrics.WINDOW_BAR, button)) {
                return true;
            }
            if (onWindowSlot(window, mouseX, mouseY)) {
                pressTarget = null;
                return false;
            }
            if (ly < Metrics.WINDOW_BAR) {
                if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                    dragging = window;
                    grabX = lx;
                    grabY = ly;
                }
            }
            return true;
        }
        if (tabs.mouseClicked(mouseX, mouseY, button)) {
            pressTarget = tabs;
            return true;
        }
        if (home.host().mouseClicked(mouseX - panelX, mouseY - panelY, button)) {
            pressTarget = home;
            return true;
        }
        pressTarget = null;
        return false;
    }

    boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging != null) {
            finishDrag();
            return true;
        }
        Object target = pressTarget;
        pressTarget = null;
        if (target instanceof OpenWindow window) {
            window.panel.host().mouseReleased(mouseX - window.x, mouseY - window.y - Metrics.WINDOW_BAR, button);
            return true;
        }
        if (target == tabs) return tabs.mouseReleased(mouseX, mouseY, button);
        if (target == home) return home.host().mouseReleased(mouseX - panelX, mouseY - panelY, button);
        return false;
    }

    boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragging != null) {
            dragging.x = (int) Math.round(mouseX - grabX);
            dragging.y = (int) Math.round(mouseY - grabY);
            keepOnScreen(dragging);
            placeSlots();
            return true;
        }
        if (pressTarget instanceof OpenWindow window) {
            return window.panel.host().mouseDragged(mouseX - window.x, mouseY - window.y - Metrics.WINDOW_BAR, button, dx, dy);
        }
        if (pressTarget == home) return home.host().mouseDragged(mouseX - panelX, mouseY - panelY, button, dx, dy);
        return pressTarget == tabs && tabs.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        OpenWindow window = windowAt(mouseX, mouseY);
        if (window != null) {
            window.panel.host().mouseScrolled(mouseX - window.x, mouseY - window.y - Metrics.WINDOW_BAR, amount);
            return true;
        }
        return home.host().mouseScrolled(mouseX - panelX, mouseY - panelY, amount);
    }

    /^* Keys go to the top window when one of its widgets is focused, otherwise to the home. ^/
    boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        OpenWindow top = windows.isEmpty() ? null : windows.getLast();
        if (top != null && (keyCode == InputConstants.KEY_LSHIFT || keyCode == InputConstants.KEY_RSHIFT)) {
            if (top.panel.host().keyPressed(keyCode, scanCode, modifiers)) return true;
        }
        if (top != null && top.panel.host().focused() != null) {
            return top.panel.host().keyPressed(keyCode, scanCode, modifiers);
        }
        if (keyCode == InputConstants.KEY_TAB && top != null && home.host().focused() == null) {
            return top.panel.host().keyPressed(keyCode, scanCode, modifiers);
        }
        return home.host().keyPressed(keyCode, scanCode, modifiers);
    }

    void keyReleased(int keyCode, int scanCode, int modifiers) {
        home.host().keyReleased(keyCode, scanCode, modifiers);
        for (OpenWindow window : windows) window.panel.host().keyReleased(keyCode, scanCode, modifiers);
    }

    boolean charTyped(char codePoint, int modifiers) {
        OpenWindow top = windows.isEmpty() ? null : windows.getLast();
        if (top != null && top.panel.host().focused() != null) return top.panel.host().charTyped(codePoint, modifiers);
        return home.host().charTyped(codePoint, modifiers);
    }
    *///?}

    /** Whether a text field has the focus, so the screen leaves typing keys (and the inventory key) to it. */
    boolean editingText() {
        if (home.host().editingText()) return true;
        for (OpenWindow window : windows) {
            if (window.panel.host().editingText()) return true;
        }
        return false;
    }

    //? if >=26.1 {
    private static MouseButtonEvent shift(MouseButtonEvent event, double dx, double dy) {
        return new MouseButtonEvent(event.x() - dx, event.y() - dy, event.buttonInfo());
    }
    //?}

    // ---- an open window --------------------------------------------------------------------------------------------

    private final class OpenWindow {
        final Window spec;
        Panel panel;
        @Nullable Object revision;
        final Button closeButton;
        @Nullable final Button pinButton;
        @Nullable
        final String pinKey;
        @Nullable
        Offset pinnedOffset;
        int x, y, defaultX, defaultY;
        /** The window's side tabs: their button, the top of their ear from the window's top, and their stack index. */
        record WindowTab(Tab tab, TabButton button, int earY, int index) {
        }
        final List<WindowTab> tabs = new ArrayList<>();

        /** The size of this window's side tabs. */
        TabSize tabSize() {
            return spec.tabSize();
        }

        OpenWindow(Window spec) {
            this.spec = spec;
            var size = spec.sizeFor(screenWidth, screenHeight);
            this.panel = new Panel(ScreenHost.this,
                    size != null ? size.width() : spec.initialWidth(),
                    size != null ? size.height() : spec.initialHeight());
            this.revision = spec.revision();
            String key = spec.canPin() && pinnable.containsKey(spec.key()) ? pinKey(spec) : null;
            this.pinKey = key;
            this.pinnedOffset = key == null ? null : WindowPins.client().get(key);
            int buttonSize = Metrics.CLOSE_BUTTON;
            closeButton = Button.icon(Icons.CLOSE, () -> close(this))
                    .tooltip(Component.translatable("steelframe.window.close"))
                    .size(buttonSize, buttonSize);
            pinButton = key == null ? null : Button.icon(Icons.PIN_SMALL, this::togglePin).activeIcon(Icons.PINNED_SMALL)
                        .activeWhen(() -> pinnedOffset != null)
                        .tooltip(() -> List.of(pinnedOffset == null ? PIN : UNPIN))
                        .size(buttonSize, buttonSize);
            populate(panel);
        }

        private void populate(Panel content) {
            spec.content().accept(content);
            if (slotsEnabled) {
                for (Window.SlotSpec slot : spec.slots()) content.reserve(slot.x(), slot.y(), 18, 18);
            }
            if (spec.isAutoSized() && spec.sizeFor(screenWidth, screenHeight) == null) {
                Window.Size fitted = spec.resolveAutoSize(content);
                content.resize(fitted.width(), fitted.height());
            }
            int buttonY = 5 - Metrics.WINDOW_BAR;
            content.addChrome(closeButton, 5, buttonY);
            if (pinButton != null) content.addChrome(pinButton, 0, buttonY);
            for (Button header : spec.headerButtons()) content.addChrome(header, 0, buttonY);
            tabs.clear();
            int leftTabs = 0, rightTabs = 0;
            for (Tab tab : spec.tabs()) {
                int index = tab.offset != null ? -1 : tab.isLeft() ? leftTabs++ : rightTabs++;
                TabButton button = tabButton(tab, tabSize());
                tabs.add(new WindowTab(tab, button, 0, index));
                content.addChrome(button, 0, 0);
            }
            placeChrome(content);
            content.host().style(ScreenHost.this.spec.style);
        }

        /** Places the right-hand bar buttons and the side tabs for the content's current size. */
        private void placeChrome(Panel content) {
            int buttonY = 5 - Metrics.WINDOW_BAR, right = content.width() - 5;
            // the pin mirrors the close button, at the right end of the top bar; header buttons line up left of it
            if (pinButton != null) {
                pinButton.at(right - Metrics.CLOSE_BUTTON, buttonY);
                right -= Metrics.CLOSE_BUTTON + 4;
            }
            for (Button header : spec.headerButtons()) {
                header.at(right - Metrics.CLOSE_BUTTON, buttonY);
                right -= Metrics.CLOSE_BUTTON + 4;
            }
            int outer = content.height() + Metrics.WINDOW_BAR;
            for (int i = 0; i < tabs.size(); i++) {
                WindowTab placed = tabs.get(i);
                boolean left = placed.tab().isLeft();
                int earY = placed.index() >= 0 ? 4 + placed.index() * tabSize().pitch() : placed.tab().offset.applyAsInt(outer);
                int bx = left ? -tabSize().ear() + tabSize().inset()
                        : content.width() + tabSize().ear() - tabSize().inset() - tabSize().button();
                placed.button().at(bx, earY + 4 - Metrics.WINDOW_BAR);
                tabs.set(i, new WindowTab(placed.tab(), placed.button(), earY, placed.index()));
            }
        }

        /** Right end of the title: left of the pin and header buttons. */
        int titleRight() {
            int right = panel.width() - 5;
            if (pinButton != null) right -= Metrics.CLOSE_BUTTON + 4;
            right -= spec.headerButtons().size() * (Metrics.CLOSE_BUTTON + 4);
            return right;
        }

        int stackedTabs(boolean left) {
            int count = 0;
            for (WindowTab placed : tabs) {
                if (placed.tab().isLeft() == left && placed.index() >= 0 && placed.button().isVisible()) {
                    count = Math.max(count, placed.index() + 1);
                }
            }
            return count;
        }

        boolean hasEars(boolean left) {
            for (WindowTab placed : tabs) {
                if (placed.tab().isLeft() == left && placed.button().isVisible()) return true;
            }
            return false;
        }

        /** The ears of the window's side tabs, in screen coordinates. */
        List<Rect2i> ears() {
            List<Rect2i> areas = new ArrayList<>();
            for (boolean left : new boolean[]{true, false}) {
                int stacked = stackedTabs(left);
                if (stacked > 0) {
                    areas.add(new Rect2i(left ? x - tabSize().ear() : x + panel.width(), y + 4, tabSize().ear(),
                            8 + stacked * tabSize().pitch()));
                }
            }
            for (WindowTab placed : tabs) {
                if (placed.index() < 0 && placed.button().isVisible()) {
                    areas.add(new Rect2i(placed.tab().isLeft() ? x - tabSize().ear() : x + panel.width(), y + placed.earY(),
                            tabSize().ear(), tabSize().pitch() + 4));
                }
            }
            return areas;
        }

        void refresh() {
            var size = spec.sizeFor(screenWidth, screenHeight);
            Object nextRevision = spec.revision();
            boolean revChanged = !Objects.equals(nextRevision, revision);
            if (size != null) {
                if (size.width() == panel.width() && size.height() == panel.height() && !revChanged) return;
                panel = panel.rebuild(size.width(), size.height(), this::populate);
            } else if (spec.isAutoSized()) {
                if (revChanged) {
                    panel = panel.rebuild(spec.initialWidth(), spec.initialHeight(), this::populate);
                } else {
                    Window.Size fitted = spec.resolveAutoSize(panel);
                    if (fitted.width() == panel.width() && fitted.height() == panel.height()) return;
                    panel.resize(fitted.width(), fitted.height());
                    placeChrome(panel);
                }
            } else {
                int width = spec.width();
                int height = spec.height();
                if (width == panel.width() && height == panel.height() && !revChanged) return;
                panel = panel.rebuild(width, height, this::populate);
            }
            revision = nextRevision;
            defaultX = defaultX(this);
            defaultY = defaultY(this);
            keepOnScreen(this);
            if (pinnedOffset != null) setPin(offset());
        }

        Offset offset() {
            return new Offset(x - defaultX, y - defaultY);
        }

        void togglePin() {
            Offset offset = offset();
            OFFSETS.put(pinKey(spec), offset);
            setPin(pinnedOffset == null ? offset : null);
        }

        void setPin(@Nullable Offset offset) {
            if (pinKey == null) return;
            pinnedOffset = offset;
            WindowPins.client().set(pinKey, offset);
        }

        int outerHeight() {
            return panel.height() + Metrics.WINDOW_BAR;
        }

        boolean contains(double mouseX, double mouseY) {
            if (mouseX >= x - Metrics.BAND && mouseY >= y - Metrics.BAND
                    && mouseX < x + panel.width() + Metrics.BAND && mouseY < y + outerHeight() + Metrics.BAND) return true;
            if (tabs.isEmpty()) return false;
            for (Rect2i ear : ears()) {
                if (mouseX >= ear.getX() && mouseY >= ear.getY() && mouseX < ear.getX() + ear.getWidth()
                        && mouseY < ear.getY() + ear.getHeight()) return true;
            }
            return false;
        }
    }
}
