package steelframe.impl.client.showcase;

import java.util.Comparator;
import java.util.List;
import java.util.function.DoubleSupplier;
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
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import steelframe.api.bind.Bind;
import steelframe.api.icon.Icon;
import steelframe.api.icon.Icons;
import steelframe.api.paint.Canvas;
import steelframe.api.style.GaugeContent;
import steelframe.api.style.Metrics;
import steelframe.api.style.Style;
import steelframe.api.style.Styles;
import steelframe.api.theme.Accent;
import steelframe.api.theme.Metal;
import steelframe.api.theme.StatusColor;
import steelframe.api.theme.Theme;
import steelframe.api.widget.Button;
import steelframe.api.widget.Cycle;
import steelframe.api.widget.EnergyGauge;
import steelframe.api.widget.Field;
import steelframe.api.widget.Gauge;
import steelframe.api.widget.Label;
import steelframe.api.widget.LevelGauge;
import steelframe.api.widget.ProgressArrow;
import steelframe.api.widget.Selector;
import steelframe.api.widget.Slider;
import steelframe.api.widget.Toggle;
import steelframe.api.widget.WidgetHost;
import steelframe.api.widget.WidgetState;
import steelframe.impl.client.ClientScreens;

/**
 * The Showcase: in-game samples of every interface element of the library, usable with no other mod installed. Each
 * implementation stage adds its page. Pages: Paint (stage 2: panel, band, ears, glass, text cells, slots, fields),
 * Widgets (stage 3: every component, live, and every state side by side), Icons, and Gauges (progress arrows, energy
 * bar and level gauges with every option). The toolbar (itself library widgets)
 * changes the look, the accent, the split accent and the metal of every page.
 */
public final class ShowcaseScreen extends Screen {

    private static final int[] ACCENTS = {-1, 0x73AE30, 0x9366DE, 0xEF8B32, 0x808080};
    private static final List<Metal> METALS = List.of(Metal.STEEL, Metal.DARK_GREY, Metal.LIGHT_BLUE_GREY,
            Metal.REDDISH_BROWN, Metal.WARM_WHITE, Metal.MEDIUM_GREY);
    private static final String[] METAL_KEYS = {"steel", "dark_grey", "light_blue_grey", "reddish_brown", "warm_white",
            "medium_grey"};
    private static final String[] PAGES = {"paint", "widgets", "icons", "gauges"};

    /** The page settings, kept while the game runs. */
    private static boolean sDark, sFixedMetal;
    private static int sAccent, sSplit = -1, sMetal, sPage = 1, sStyle, sCustomAccent = -1;
    // live sample values of the Widgets page
    private static final Bind<Boolean> ON = Bind.holder(true);
    private static final Bind<Integer> TWO = Bind.holder(0), THREE = Bind.holder(1), MODE = Bind.holder(0),
            REDSTONE = Bind.holder(0), LEVEL = Bind.holder(40);
    private static final Bind<String> NAME = Bind.holder("Steelframe"), CODE = Bind.holder("52D9DB");

    private static final int PANEL_W = 236, PANEL_H = 172;
    private static final List<Icon> ORDERED_ICONS = Icons.all().stream()
            .sorted(Comparator.comparingInt(Icon::width).reversed()).toList();

    @Nullable
    private final Screen parent;
    private final WidgetHost host = new WidgetHost();
    private int panelX, panelY, panelW = PANEL_W, panelH = PANEL_H;
    private int iconScroll, iconContentH, iconRowWidth = PANEL_W - 16;

    public ShowcaseScreen(@Nullable Screen parent) {
        super(Component.translatable("steelframe.showcase.title"));
        this.parent = parent;
    }

    /** The style chosen in the toolbar. */
    public static Style style() {
        return sStyle == 0 ? Styles.STEELFRAME : Styles.PLAIN;
    }

    /** Whether the Showcase is in the dark look. */
    public static boolean dark() {
        return sDark;
    }

    /** Switches the Showcase look. */
    public static void setDark(boolean value) {
        sDark = value;
    }

    /** Moves the Showcase accent to the next sample. */
    public static void nextAccent() {
        sAccent = (sAccent + 1) % ACCENTS.length;
        sCustomAccent = -1;
    }

    /** A color of the sample machine's palette or picker as the accent ({@code 0xRRGGBB}). */
    public static void setAccentColor(int rgb) {
        sCustomAccent = rgb & 0xFFFFFF;
    }

    /** The accent color now ({@code 0xRRGGBB}), or -1 for the default accent. */
    public static int accentColor() {
        return sCustomAccent >= 0 ? sCustomAccent : ACCENTS[sAccent];
    }

    /** The theme the page settings describe. */
    public static Theme theme() {
        Theme theme = sDark ? Theme.DARK : Theme.LIGHT;
        theme = theme.withAccent(accentColor()).withMetal(METALS.get(sMetal)).withFixedMetal(sFixedMetal);
        return sSplit < 0 ? theme : theme.withSplit(Accent.of(ACCENTS[sSplit]));
    }

    private static Component t(String key, Object... args) {
        return Component.translatable("steelframe.showcase." + key, args);
    }

    @Override
    protected void init() {
        host.clear();
        if (sPage == 2) {
            layoutIconsPanel();
        } else {
            panelW = PANEL_W;
            panelH = PANEL_H;
            iconScroll = 0;
            iconContentH = 0;
        }
        panelX = (width - panelW) / 2;
        panelY = Math.max(32, (height - panelH) / 2);
        toolbar();
        if (sPage == 0) paintPageWidgets();
        else if (sPage == 1) widgetsPage();
        else if (sPage == 3) gaugesPage();
        host.add(Button.text(CommonComponents.GUI_DONE, this::onClose).size(100, 20).at(width / 2 - 50, height - 26));
        host.add(Cycle.of(Bind.of(() -> sFixedMetal ? 1 : 0, v -> sFixedMetal = v == 1), t("frame.darkens"), t("frame.fixed"))
                .tooltip(t("frame.tip")).size(110, 20).at(width / 2 - 166, height - 26));
        host.add(Button.text(t("sample"), SampleMachineScreen::open).withIcon(Icons.MACHINES).size(110, 20)
                .disabledWhen(() -> minecraft == null || minecraft.player == null, t("sample.needs_world"))
                .at(width / 2 + 56, height - 26));
    }

    private void layoutIconsPanel() {
        int maxH = Math.max(80, height - 64);
        int maxW = Math.max(PANEL_W, width - 24);
        int w = PANEL_W;
        int contentH = measureIconsHeight(ORDERED_ICONS, w - 16);
        int neededH = contentH + 24;
        while (neededH > maxH && w + 17 <= maxW) {
            w += 17;
            contentH = measureIconsHeight(ORDERED_ICONS, w - 16);
            neededH = contentH + 24;
        }
        int rowW = w - 16;
        if (neededH > maxH) {
            rowW = Math.max(17, w - 22);
            contentH = measureIconsHeight(ORDERED_ICONS, rowW);
            neededH = contentH + 24;
        }
        panelW = w;
        iconRowWidth = rowW;
        iconContentH = contentH;
        panelH = Math.min(neededH, maxH);
        iconScroll = Math.clamp(iconScroll, 0, iconMaxScroll());
    }

    private int iconMaxScroll() {
        return Math.max(0, iconContentH - (panelH - 24));
    }

    private static int measureIconsHeight(List<Icon> icons, int availableWidth) {
        if (icons.isEmpty()) return 0;
        int y = 0, col = 0, lastGrid = -1, rowHeight = 0;
        for (Icon icon : icons) {
            int cell = icon.width() >= 16 ? 17 : 11;
            int perRow = Math.max(1, availableWidth / cell);
            if (lastGrid != -1 && (icon.width() != lastGrid || col >= perRow)) {
                y += rowHeight + (icon.width() != lastGrid ? 3 : 0);
                col = 0;
            }
            lastGrid = icon.width();
            rowHeight = cell;
            col++;
        }
        return y + rowHeight;
    }

    /** Look, accent, split, metal and page: library widgets on the screen background. */
    private void toolbar() {
        int gap = 4, w = Math.max(56, Math.min(84, (width - 16 - 5 * gap) / 6)), total = 6 * w + 5 * gap;
        int x = (width - total) / 2, y = 6;
        Component[] accents = new Component[ACCENTS.length];
        Component[] splits = new Component[ACCENTS.length + 1];
        splits[0] = t("split", t("off"));
        for (int i = 0; i < ACCENTS.length; i++) {
            Component name = ACCENTS[i] < 0 ? t("accent.default") : Component.literal(String.format("#%06X", ACCENTS[i]));
            accents[i] = t("accent", name);
            splits[i + 1] = t("split", name);
        }
        Component[] metals = new Component[METAL_KEYS.length];
        for (int i = 0; i < METAL_KEYS.length; i++) metals[i] = t("metal." + METAL_KEYS[i]);
        host.add(Cycle.of(Bind.of(() -> sDark ? 1 : 0, v -> sDark = v == 1), t("look.light"), t("look.dark"))
                .size(w, 20).at(x, y));
        host.add(Cycle.of(Bind.of(() -> sAccent, v -> { sAccent = v; sCustomAccent = -1; }), accents).size(w, 20).at(x + (w + gap), y));
        host.add(Cycle.of(Bind.of(() -> sSplit + 1, v -> sSplit = v - 1), splits).size(w, 20).at(x + 2 * (w + gap), y));
        host.add(Cycle.of(Bind.of(() -> sMetal, v -> sMetal = v), metals).size(w, 20).at(x + 3 * (w + gap), y));
        Component[] pages = new Component[PAGES.length];
        for (int i = 0; i < PAGES.length; i++) pages[i] = t("page." + PAGES[i]);
        host.add(Cycle.of(Bind.of(() -> sPage, v -> {
            sPage = v;
            iconScroll = 0;
            rebuildWidgets();
        }), pages).size(w, 20).at(x + 4 * (w + gap), y));
        host.add(Cycle.of(Bind.of(() -> sStyle, v -> sStyle = v), t("style.steelframe"), t("style.plain"))
                .size(w, 20).at(x + 5 * (w + gap), y));
    }

    /** The side tabs of the Paint page: real tab buttons on the ears, 20×20 with their icons centered. */
    private void paintPageWidgets() {
        int leftX = panelX - Metrics.EAR + Metrics.TAB_BUTTON_INSET;
        int rightX = panelX + PANEL_W + Metrics.EAR - Metrics.TAB_BUTTON_INSET - Metrics.TAB_BUTTON;
        int top = panelY + 6 + 4;
        host.add(Button.icon(Icons.HOME, () -> { }).activeWhen(() -> true).tooltip(t("paint.tab.home")).at(leftX, top));
        host.add(Button.icon(Icons.STATISTICS, () -> { }).tooltip(t("paint.tab.statistics")).at(leftX, top + Metrics.TAB_PITCH));
        host.add(Button.icon(Icons.SETTINGS, () -> { }).tooltip(t("paint.tab.settings")).at(rightX, top));
        host.add(Button.icon(Icons.MEMBERS, () -> { }).tooltip(t("paint.tab.members")).at(rightX, top + Metrics.TAB_PITCH));
        host.add(Button.icon(Icons.CONNECTIONS, () -> { }).tooltip(t("paint.tab.connections"))
                .at(rightX, top + 2 * Metrics.TAB_PITCH));
    }

    /** Every component, live, with tooltips; the disabled ones say why. */
    private void widgetsPage() {
        int x = panelX + 8, y = panelY + 8;
        host.add(Label.of(t("widgets.title")).size(PANEL_W - 16, 9).at(x, y));
        y += 14;
        host.add(Button.text(t("widgets.button"), () -> { }).tooltip(t("widgets.button.tip")).size(64, 20).at(x, y));
        host.add(Button.text(t("widgets.delete"), () -> { }).labelColor(0xFFE05050).size(52, 20).at(x + 68, y));
        host.add(Button.text(t("widgets.locked"), () -> { }).size(56, 20).at(x + 124, y)
                .disabledWhen(() -> true, t("widgets.locked.reason")));
        host.add(Button.icon(Icons.SETTINGS, () -> { }).tooltip(t("widgets.icon")).at(x + 184, y));
        host.add(Button.icon(Icons.STATISTICS, () -> { }).activeWhen(() -> true).tooltip(t("widgets.tab")).at(x + 206, y));
        y += 26;
        host.add(Button.icon(Icons.EDIT, () -> { }).tooltip(t("widgets.action")).at(x, y));
        host.add(Button.icon(Icons.HIGHLIGHT, () -> { }).activeWhen(() -> ON.get()).at(x + 16, y));
        host.add(Button.icon(Icons.TRASH, () -> { }).disabledWhen(() -> true, t("widgets.locked.reason")).at(x + 32, y));
        host.add(Toggle.of(ON).tooltip(t("widgets.toggle")).at(x + 52, y));
        host.add(Toggle.of(ON).status(StatusColor.RED).at(x + 88, y));
        host.add(Selector.of(TWO, 2).cellTips(t("widgets.cell.off"), t("widgets.cell.on")).at(x + 124, y));
        host.add(Selector.of(THREE, 3).cellTips(t("widgets.cell.left"), t("widgets.cell.default"), t("widgets.cell.right"))
                .cellStatus(1, StatusColor.SILVER).at(x + 160, y));
        y += 20;
        host.add(Cycle.of(MODE, t("widgets.mode.fast"), t("widgets.mode.fine"), t("widgets.mode.eco"))
                .tooltip(t("widgets.cycle")).size(70, 20).at(x, y));
        host.add(Cycle.of(REDSTONE, t("widgets.redstone.ignore"), t("widgets.redstone.high"), t("widgets.redstone.low"))
                .icons(Icons.REDSTONE_IGNORE, Icons.REDSTONE_WITH_SIGNAL, Icons.REDSTONE_WITHOUT_SIGNAL).at(x + 74, y));
        host.add(Slider.of(LEVEL, 0, 100).step(5).tooltip(() -> List.of(Component.literal(LEVEL.get() + "%")))
                .size(124, 12).at(x + 98, y + 4));
        y += 26;
        host.add(Field.text(NAME).label(t("widgets.field.name")).maxLength(32).size(130, 14).at(x, y));
        host.add(Field.text(CODE).label(Component.literal("# ")).hex().maxLength(6).size(86, 14).at(x + 134, y));
        y += 20;
        host.add(Gauge.segmented(() -> LEVEL.get() / 100.0)
                .tooltip(() -> List.of(Component.literal(LEVEL.get() + "%"))).size(PANEL_W - 16, 6).at(x, y));
    }

    /** Progress arrows and level gauges, all following the slider at the top. */
    private void gaugesPage() {
        int x = panelX + 8, y = panelY + 6;
        host.add(Label.of(t("gauges.title")).size(PANEL_W - 16, 9).at(x, y));
        host.add(Slider.of(LEVEL, 0, 100).tooltip(() -> List.of(Component.literal(LEVEL.get() + "%")))
                .size(PANEL_W - 16, 12).at(x, y + 13));
        y += 32;
        DoubleSupplier level = () -> LEVEL.get() / 100.0;
        host.add(ProgressArrow.of(() -> 0).at(x, y));
        host.add(ProgressArrow.of(level).tooltip(t("gauges.arrow")).at(x + 28, y));
        host.add(ProgressArrow.of(() -> 1).at(x + 56, y));
        host.add(ProgressArrow.of(level).onClick(() -> LEVEL.set(LEVEL.get() >= 100 ? 0 : Math.min(100, LEVEL.get() + 10)))
                .tooltip(t("gauges.arrow.click")).at(x + 96, y));
        host.add(ProgressArrow.of(level).onClick(() -> { }).disabledWhen(() -> true, t("widgets.locked.reason"))
                .at(x + 124, y));
        host.add(EnergyGauge.horizontal(level).tooltip(t("gauges.energy")).width(64).at(x + 156, y + 2));
        y += 26;
        for (int width : new int[]{LevelGauge.MIN_WIDTH, LevelGauge.MAX_WIDTH}) {
            for (int i = 0; i < 4; i++) {
                boolean marks = i % 2 == 0, background = i < 2;
                host.add(LevelGauge.of(level, ShowcaseScreen::warmth).flat(GaugeContent.color(0xFFE0562B))
                        .marks(marks).background(background).width(width)
                        .tooltip(t("gauges.level", width), t(marks ? "gauges.marks.on" : "gauges.marks.off"),
                                t(background ? "gauges.background.on" : "gauges.background.off")).at(x, y));
                x += width + 4;
            }
        }
        host.add(Label.of(t("gauges.hint")).size(PANEL_W - 16, 9).at(panelX + 8, y + 72));
    }

    /** A mod's own content: rows from yellow at the bottom to red at the top. */
    private static void warmth(Canvas c, int x, int y, int width, int height) {
        for (int row = 0; row < height; row++) {
            c.fill(x, y + row, x + width, y + row + 1, 0xFFE05020 + (0x90 * row / height << 8));
        }
    }

    @Override
    //? if >=26.4 {
    /*public void extractRenderState(GuiGraphicsExtractor g) {
        int mouseX = g.mouseX(), mouseY = g.mouseY();
        super.extractRenderState(g);
    *///?} else if >=26.1 {
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    //?} else {
    /*public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
    *///?}
        host.style(style());
        Canvas c = Canvas.of(g, font, theme()).withStyle(style());
        c.panel(panelX, panelY, panelW, panelH);
        if (sPage == 0) {
            paintPage(c, panelX, panelY);
        } else if (sPage == 1) {
            statesStrip(c, panelX, panelY + panelH - 46);
        } else if (sPage == 2) {
            iconsPage(c, panelX, panelY, mouseX, mouseY);
        }
        host.render(c, mouseX, mouseY);
    }

    /**
     * The Icons page: every library icon at native size on a slate cell, grouped by grid, with its id in the tooltip;
     * the icons take the accent hover color under the mouse, as a mod may recolor them. The panel grows dynamically to
     * fit all icons and clips with vertical scrolling when the screen is shorter.
     */
    private void iconsPage(Canvas c, int x, int y, int mouseX, int mouseY) {
        c.scrollingPanelText(t("icons.title", ORDERED_ICONS.size()).getString(), x + 8, y + 5, panelW - 16, c.theme().text());
        int gx = x + 4, gy = y + 14, gw = panelW - 8, gh = panelH - 18;
        c.glass(gx, gy, gw, gh);
        int left = x + 8, rowTop = y + 17 - iconScroll, col = 0, lastGrid = -1, rowHeight = 0;
        int maxScroll = iconMaxScroll();
        boolean insideGlass = mouseX >= gx + 1 && mouseX < gx + gw - (maxScroll > 0 ? 6 : 1)
                && mouseY >= gy + 1 && mouseY < gy + gh - 1;
        String hovered = null;
        c.graphics().enableScissor(gx + 1, gy + 1, gx + gw - 1, gy + gh - 1);
        for (Icon icon : ORDERED_ICONS) {
            int cell = icon.width() >= 16 ? 17 : 11, perRow = Math.max(1, iconRowWidth / cell);
            if (lastGrid != -1 && (icon.width() != lastGrid || col >= perRow)) {
                rowTop += rowHeight + (icon.width() != lastGrid ? 3 : 0); // each grid starts a new row
                col = 0;
            }
            lastGrid = icon.width();
            rowHeight = cell;
            int cx = left + col * cell, cy = rowTop;
            if (cy + cell > gy && cy < gy + gh) {
                boolean over = insideGlass && mouseX >= cx && mouseX < cx + cell - 1 && mouseY >= cy && mouseY < cy + cell - 1;
                String id = icon.texture().getPath();
                if (id.contains("/slot_")) {
                    // slot backgrounds belong in a slot, not on a button
                    c.slot(cx - 1, cy - 1, cell + 1, cell + 1, icon);
                } else {
                    // a catalogue, not buttons: each icon at native size on the read-out glass
                    c.iconCentered(icon, cx, cy, cell - 1, cell - 1, over ? c.accentAt(cx).hover() : 0xFFFFFFFF);
                }
                if (over) {
                    String path = icon.texture().getPath();
                    hovered = path.substring(path.indexOf("icon/") + 5, path.length() - 4);
                }
            }
            col++;
        }
        if (maxScroll > 0) {
            int trackH = gh - 4;
            int thumbH = Math.max(12, trackH * (gh - 6) / Math.max(1, iconContentH));
            int thumbY = gy + 2 + (trackH - thumbH) * iconScroll / maxScroll;
            c.fill(gx + gw - 4, thumbY, gx + gw - 2, thumbY + thumbH, c.accentAt(gx + gw - 4).hover());
        }
        c.graphics().disableScissor();
        if (hovered != null) {
            //? if >=26.1 {
            c.graphics().setTooltipForNextFrame(font, Component.literal(hovered), mouseX, mouseY);
            //?} else {
            /*c.graphics().renderTooltip(font, Component.literal(hovered), mouseX, mouseY);
            *///?}
        }
    }

    /** One button and one switch in each state, side by side, at the bottom of the Widgets page. */
    private void statesStrip(Canvas c, int x, int y) {
        Style style = style();
        String[] names = {"normal", "hover", "pressed", "active", "focus", "disabled"};
        WidgetState[] states = {WidgetState.NORMAL, new WidgetState(true, false, false, false, false),
                new WidgetState(true, true, false, false, false), new WidgetState(false, false, true, false, false),
                new WidgetState(false, false, false, true, false), new WidgetState(false, false, false, false, true)};
        int cell = (PANEL_W - 8) / names.length;
        x += 4;
        c.fill(x, y - 3, x + PANEL_W - 8, y - 2, (c.theme().text() & 0x00FFFFFF) | 0x40000000);
        for (int i = 0; i < names.length; i++) {
            int cx = x + i * cell + (cell - 34) / 2;
            style.button(c, cx, y + 4, 34, 14, states[i]);
            style.toggle(c, cx + 1, y + 21, states[i].withActive(i == 3 || states[i].active()), null);
            c.centeredPanelText(t("state." + names[i]).getString(), x + i * cell, y + 36, cell, c.theme().textMuted());
        }
    }

    /** The Paint page: the pieces of the paint layer on the panel. */
    private void paintPage(Canvas c, int x, int y) {
        Theme theme = c.theme();
        c.ear(x - Canvas.EAR, y + 6, 52, true);
        c.ear(x + PANEL_W, y + 6, 76, false);
        int left = x + 8, inner = PANEL_W - 16;
        c.panelText(t("paint.title").getString(), left, y + 7, theme.text());
        c.scrollingPanelText(t("paint.long").getString(), left, y + 19, inner, theme.textMuted());
        int gx = left, gy = y + 32, gw = 132, gh = 50;
        c.glass(gx, gy, gw, gh);
        c.displayLabel(t("paint.stored").getString(), gx + 6, gy + 6, 56);
        c.displayText("1.25 MFE", gx + 66, gy + 6, 60);
        c.displayLabel(t("paint.rate").getString(), gx + 6, gy + 18, 56);
        c.displayText("+2,048 FE/t", gx + 66, gy + 18, 60);
        c.displayText(t("paint.long").getString(), gx + 6, gy + 34, gw - 12);
        c.glassInOwnHue(gx + gw + 6, gy, inner - gw - 6, gh);
        c.displayText(t("paint.hud").getString(), gx + gw + 12, gy + 6, inner - gw - 18);
        int row = y + 90;
        // slots with the armor backgrounds, as the game's armor slots show what they take
        var armor = new steelframe.api.icon.Icon[]{Icons.SLOT_HELMET, Icons.SLOT_CHESTPLATE, Icons.SLOT_LEGGINGS, Icons.SLOT_BOOTS};
        for (int i = 0; i < 4; i++) c.slot(left + i * 18, row, 18, 18, armor[i]);
        c.field(left + 80, row + 4, 70, 10, false);
        c.text("abc", left + 82, row + 5, 0xFFE0E0E0);
        c.field(left + 156, row + 4, 64, 10, true);
        int sx = left;
        for (StatusColor status : StatusColor.values()) {
            c.fill(sx, row + 24, sx + 12, row + 32, status.cellFill);
            c.fill(sx, row + 24, sx + 12, row + 25, status.cellTop);
            sx += 14;
        }
        c.panelText(t("paint.inputs").getString(), left + 92, row + 24, theme.inputColor());
        c.panelText(t("paint.outputs").getString(), left + 150, row + 24, theme.outputColor());
        c.panelText(t("paint.icons", Icons.all().size()).getString(), left, row + 40, theme.warningColor());
    }

    // ---- input goes to the widgets first ---------------------------------------------------------------------------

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
        if (sPage == 2 && iconMaxScroll() > 0 && mouseX >= panelX + 4 && mouseX < panelX + panelW - 4
                && mouseY >= panelY + 14 && mouseY < panelY + panelH - 4) {
            iconScroll = Math.clamp(iconScroll - (int) Math.round(scrollY * 14), 0, iconMaxScroll());
            return true;
        }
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
    //?} else {
    /*@Override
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
        if (sPage == 2 && iconMaxScroll() > 0 && mouseX >= panelX + 4 && mouseX < panelX + panelW - 4
                && mouseY >= panelY + 14 && mouseY < panelY + panelH - 4) {
            iconScroll = Math.clamp(iconScroll - (int) Math.round(scrollY * 14), 0, iconMaxScroll());
            return true;
        }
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
    *///?}

    @Override
    public void onClose() {
        ClientScreens.set(parent);
    }
}
