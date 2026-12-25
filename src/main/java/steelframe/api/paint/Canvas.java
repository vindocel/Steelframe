package steelframe.api.paint;

//? if >=26.4 {
/*import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
*///?} else if >=26.1 {
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
//?} else {
/*import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
*///?}
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import steelframe.api.icon.Icon;
import steelframe.api.style.Style;
import steelframe.api.style.Styles;
import steelframe.api.theme.Accent;
import steelframe.api.theme.Metal;
import steelframe.api.theme.Theme;
import steelframe.impl.Ids;
import steelframe.impl.paint.ColorMath;
import steelframe.impl.paint.SteelframePaint;

/**
 * The drawing surface of Steelframe Lib for one frame of one screen, in GUI pixels. It paints the pieces of the
 * Steelframe look (panel and metal band, side-tab ears, glass displays, slots, fields, text that scrolls inside its
 * cell) in the colors of a {@link Theme}, through the library's own render pipelines, so mods that recolor screens
 * (dark mode mods, shader tints) never reach them.
 *
 * <p>Create one at the start of a screen's draw with {@link #of(GuiGraphicsExtractor, Font, Theme)} and use it for that
 * frame only. Coordinates follow the game's GUI: x to the right, y down, rectangles as {@code x, y, width, height}
 * unless a method says {@code x0, y0, x1, y1}. Colors are {@code 0xAARRGGBB}; a color without alpha is invisible.
 * Client only.
 */
public final class Canvas {

    /** Width of the metal band outside a panel. */
    public static final int BAND = 4;
    /** Width of a side-tab ear, band included. */
    public static final int EAR = 28;

    private static final int SHADOW = 0x66000000;
    // inset edge of a glass display on the panel
    private static final int EDGE_SHADE = 0xFF6E767F, EDGE_LIGHT = 0xFFF4F6F7, EDGE_CORNER = 0xFF9EA4AA;
    // sunken text field and inventory slot
    private static final int FIELD_FILL = 0xFF000000, FIELD_LIGHT = 0xFF636363, FIELD_SHADOW = 0xFF252525;
    private static final int SLOT_FILL = 0xFF8B8B8B, SLOT_SHADOW = 0xFF373737;

    //? if >=26.1 {
    private final GuiGraphicsExtractor graphics;
    //?} else {
    /*private final GuiGraphics graphics;
    *///?}
    private final Font font;
    private final Theme theme;
    private Style style = Styles.STEELFRAME;
    /** Accent of the band being drawn (the split accent on the right half). */
    private Accent bandAccent;
    /** Columns a chrome or metal fill is kept within, so each half of a split window takes its own color. */
    private int clipX0 = Integer.MIN_VALUE, clipX1 = Integer.MAX_VALUE;
    /** Width of the ear being drawn. */
    private int earWidth = EAR;
    /** Column where the right (split) half of the last panel starts. */
    private int splitX = Integer.MAX_VALUE;

    //? if >=26.1 {
    private Canvas(GuiGraphicsExtractor graphics, Font font, Theme theme) {
    //?} else {
    /*private Canvas(GuiGraphics graphics, Font font, Theme theme) {
    *///?}
        this.graphics = graphics;
        this.font = font;
        this.theme = theme;
        this.bandAccent = theme.accent();
    }

    //? if >=26.1 {
    /**
     * A canvas for one frame.
     *
     * @param graphics the frame's GUI graphics, as the screen receives it
     * @param font     the font for text, usually the screen's
     * @param theme    the colors of the screen
     * @return a canvas valid for this frame only
     */
    public static Canvas of(GuiGraphicsExtractor graphics, Font font, Theme theme) {
        return new Canvas(graphics, font, theme);
    }
    //?} else {
    /*public static Canvas of(GuiGraphics graphics, Font font, Theme theme) {
        return new Canvas(graphics, font, theme);
    }
    *///?}

    /** This canvas painting its panels, ears and displays in {@code value} (the Steelframe style by default). */
    public Canvas withStyle(Style value) {
        style = value;
        return this;
    }

    /** Sets the split accent boundary for controls painted separately from the panel. */
    public Canvas withSplitAt(int x) {
        splitX = x;
        return this;
    }

    /** The style panels, ears and displays are painted in. */
    public Style style() {
        return style;
    }

    /** The theme this canvas paints with. */
    public Theme theme() {
        return theme;
    }

    /** The font this canvas writes with. */
    public Font font() {
        return font;
    }

    /**
     * The game's graphics of this frame, for drawing the library does not offer (items, entities). Its API differs
     * between Minecraft versions; prefer the canvas methods.
     */
    //? if >=26.1 {
    public GuiGraphicsExtractor graphics() {
    //?} else {
    /*public GuiGraphics graphics() {
    *///?}
        return graphics;
    }

    /** The accent that applies at screen column {@code x}: the split accent on the right half of a split window. */
    public Accent accentAt(int x) {
        Accent split = theme.split();
        return split != null && x >= splitX ? split : theme.accent();
    }

    /**
     * Outline of the component under the mouse at screen column {@code x}, also used for focus: the light shade of the
     * accent. On a metal with its own tones (every one but {@link Metal#STEEL}) with the default accent, it is the color
     * of the frame ({@link Metal#hover}); an accent you choose always wins.
     */
    public int hoverAt(int x) {
        Accent accent = accentAt(x);
        return accent.rgb() < 0 && !theme.metal().followsAccent() ? theme.metal().hover() : accent.hover();
    }

    // ---- primitives ------------------------------------------------------------------------------------------------

    /** A rectangle from (x0, y0) to (x1, y1) in exactly {@code argb}, in any corner order. */
    public void fill(int x0, int y0, int x1, int y1, int argb) {
        SteelframePaint.fill(graphics, x0, y0, x1, y1, argb);
    }

    /** A rectangle in a neutral chrome color: unchanged in the light look, darkened in the dark one. */
    public void fillChrome(int x0, int y0, int x1, int y1, int argb) {
        fillClipped(x0, y0, x1, y1, theme.chrome(argb));
    }

    /** A rectangle of the band or an ear: a chrome color, unless the theme keeps the metal as it is in both looks. */
    private void fillMetal(int x0, int y0, int x1, int y1, int argb) {
        fillClipped(x0, y0, x1, y1, theme.fixedMetal() ? argb : theme.chrome(argb));
    }

    private void fillClipped(int x0, int y0, int x1, int y1, int argb) {
        int left = Math.max(x0, clipX0), right = Math.min(x1, clipX1);
        if (right > left) SteelframePaint.fill(graphics, left, y0, right, y1, argb);
    }

    /** One pixel in exactly {@code argb}. */
    public void pixel(int x, int y, int argb) {
        SteelframePaint.fill(graphics, x, y, x + 1, y + 1, argb);
    }

    /** A one-pixel frame along the inside of the rectangle. */
    public void frame(int x, int y, int width, int height, int argb) {
        fill(x, y, x + width, y + 1, argb);
        fill(x, y + height - 1, x + width, y + height, argb);
        fill(x, y + 1, x + 1, y + height - 1, argb);
        fill(x + width - 1, y + 1, x + width, y + height - 1, argb);
    }

    /** One line of text at native size, without shadow, in exactly {@code argb}. */
    public void text(@Nullable String text, int x, int y, int argb) {
        SteelframePaint.text(graphics, font, text, x, y, argb, false);
    }

    /** One line of text at native size, without shadow, in exactly {@code argb}. */
    public void text(Component text, int x, int y, int argb) {
        SteelframePaint.text(graphics, font, text, x, y, argb, false);
    }

    /** One line of already laid out text (such as a line of {@link Font#split}) at native size, without shadow. */
    public void text(FormattedCharSequence text, int x, int y, int argb) {
        SteelframePaint.text(graphics, font, text, x, y, argb, false);
    }

    /**
     * One line of text with the game's drop shadow under it (for text on a picture or a colored button rather than on
     * the panel), still drawn through the library's pipelines.
     */
    public void shadowedText(@Nullable String text, int x, int y, int argb) {
        SteelframePaint.text(graphics, font, text, x, y, argb, true);
    }

    /** {@link #shadowedText(String, int, int, int)} for a component. */
    public void shadowedText(Component text, int x, int y, int argb) {
        SteelframePaint.text(graphics, font, text, x, y, argb, true);
    }

    /** Panel text: no shadow, in a color kept readable on the panel of this look ({@link Theme#readable(int)}). */
    public void panelText(String text, int x, int y, int argb) {
        text(theme.readable(text), x, y, theme.readable(argb));
    }

    /**
     * Text at native size kept inside a cell {@code width} wide: when it is wider than the cell it slides back and forth
     * inside it and never covers its neighbors.
     */
    public void scrollingText(String text, int x, int y, int width, int argb) {
        if (width <= 0) return;
        int textWidth = font.width(text);
        if (textWidth <= width) {
            // it fits: no cut needed, and leaving the scissor alone lets the game batch it with its neighbors
            SteelframePaint.text(graphics, font, text, x, y, argb, false);
            return;
        }
        int offset = scrollOffset(textWidth, width);
        // the scissor follows the current pose, so it also works in moved windows
        //? if >=26.1 {
        graphics.enableScissor(x, y - 1, x + width, y + font.lineHeight + 1);
        //?} else {
        /*SteelframePaint.enableScissor(graphics, x, y - 1, x + width, y + font.lineHeight + 1);
        *///?}
        SteelframePaint.text(graphics, font, text, x - offset, y, argb, false);
        graphics.disableScissor();
    }

    /** {@link #scrollingText} for panel text, in a readable color. */
    public void scrollingPanelText(String text, int x, int y, int width, int argb) {
        scrollingText(theme.readable(text), x, y, width, theme.readable(argb));
    }

    /** Panel text centered in a cell {@code width} wide, scrolling when it is wider. */
    public void centeredPanelText(String text, int x, int y, int width, int argb) {
        String shown = theme.readable(text);
        int textWidth = font.width(shown);
        scrollingText(shown, x + Math.max(0, (width - textWidth) / 2), y, Math.min(width, textWidth), theme.readable(argb));
    }

    /**
     * How far text {@code contentWidth} wide is shifted inside a cell {@code width} wide right now: 0 when it fits,
     * otherwise a smooth back-and-forth over the overflow, at least 3 seconds per cycle.
     */
    public static int scrollOffset(int contentWidth, int width) {
        int overflow = contentWidth - width;
        if (overflow <= 0) return 0;
        double seconds = Util.getMillis() / 1000.0;
        double period = Math.max(overflow * 0.5, 3.0);
        double phase = Math.sin(Math.PI / 2 * Math.cos(2 * Math.PI * seconds / period)) / 2 + 0.5;
        return (int) Math.round(phase * overflow);
    }

    /**
     * A texture region drawn at native size, tinted with {@code argb} (white keeps its colors). Use it for icons and
     * pictures; never scale pixel art except by whole multiples.
     *
     * @param texture the texture, such as {@code mymod:textures/gui/icons/fuel.png}
     * @param x       left edge on screen
     * @param y       top edge on screen
     * @param width   width drawn, in GUI pixels
     * @param height  height drawn, in GUI pixels
     * @param textureWidth  width of the texture file
     * @param textureHeight height of the texture file
     * @param argb    tint
     */
    //? if >=26.4 {
    /*public void texture(Identifier texture, int x, int y, int width, int height, int textureWidth, int textureHeight,
                        int argb) {
        graphics.blit(GuiPipeline.TEXTURED, texture, x, y, 0, 0, width, height, textureWidth, textureHeight,
                textureWidth, textureHeight, argb);
    }

    public void texture(Identifier texture, int x, int y, int width, int height, float u, float v, int regionWidth,
                        int regionHeight, int textureWidth, int textureHeight, int argb) {
        graphics.blit(GuiPipeline.TEXTURED, texture, x, y, u, v, width, height, regionWidth, regionHeight,
                textureWidth, textureHeight, argb);
    }

    public void sprite(Identifier sprite, int x, int y, int width, int height, int argb) {
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, width, height, argb);
    }
    *///?} else if >=26.1 {
    public void texture(Identifier texture, int x, int y, int width, int height, int textureWidth, int textureHeight,
                        int argb) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, width, height, textureWidth, textureHeight,
                textureWidth, textureHeight, argb);
    }

    /**
     * A region of a texture: {@code regionWidth}×{@code regionHeight} pixels from (u, v) drawn into
     * {@code width}×{@code height} (stretched only when the sizes differ), tinted with {@code argb}.
     */
    public void texture(Identifier texture, int x, int y, int width, int height, float u, float v, int regionWidth,
                        int regionHeight, int textureWidth, int textureHeight, int argb) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, regionWidth, regionHeight,
                textureWidth, textureHeight, argb);
    }

    /**
     * A GUI sprite of the game or a resource pack (such as {@code minecraft:widget/button}), stretched or nine-sliced as
     * its metadata says, tinted with {@code argb}. Sprites follow resource packs; use them for the plain style.
     */
    public void sprite(Identifier sprite, int x, int y, int width, int height, int argb) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, argb);
    }
    //?} else {
    /*public void texture(ResourceLocation texture, int x, int y, int width, int height, int textureWidth, int textureHeight,
                        int argb) {
        if ((argb >>> 24) == 0) return;
        tint(argb);
        graphics.blit(texture, x, y, 0, 0, width, height, textureWidth, textureHeight);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public void texture(ResourceLocation texture, int x, int y, int width, int height, float u, float v, int regionWidth,
                        int regionHeight, int textureWidth, int textureHeight, int argb) {
        if ((argb >>> 24) == 0) return;
        tint(argb);
        graphics.blit(texture, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public void sprite(ResourceLocation sprite, int x, int y, int width, int height, int argb) {
        if ((argb >>> 24) == 0) return;
        tint(argb);
        graphics.blitSprite(sprite, x, y, width, height);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void tint(int argb) {
        RenderSystem.enableBlend();
        graphics.setColor(((argb >>> 16) & 0xFF) / 255.0F, ((argb >>> 8) & 0xFF) / 255.0F,
                (argb & 0xFF) / 255.0F, ((argb >>> 24) & 0xFF) / 255.0F);
    }
    *///?}

    /**
     * A whole texture from {@code "namespace:path"} (such as {@code "mymod:textures/gui/fuel.png"}), as the other
     * {@code texture}. The same call works on every supported Minecraft version.
     *
     * @throws IllegalArgumentException when {@code texture} is not a valid {@code "namespace:path"}
     */
    public void texture(String texture, int x, int y, int width, int height, int textureWidth, int textureHeight,
                        int argb) {
        texture(Ids.parse(texture), x, y, width, height, textureWidth, textureHeight, argb);
    }

    /**
     * A region of the texture {@code "namespace:path"}, as the other region {@code texture}. The same call works on
     * every supported Minecraft version.
     */
    public void texture(String texture, int x, int y, int width, int height, float u, float v, int regionWidth,
                        int regionHeight, int textureWidth, int textureHeight, int argb) {
        texture(Ids.parse(texture), x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight,
                argb);
    }

    /**
     * A GUI sprite from {@code "namespace:path"} (such as {@code "minecraft:widget/button"}), as the other
     * {@code sprite}. The same call works on every supported Minecraft version.
     */
    public void sprite(String sprite, int x, int y, int width, int height, int argb) {
        sprite(Ids.parse(sprite), x, y, width, height, argb);
    }

    /**
     * An item with its top-left corner at (x, y), 16×16, without count or durability bar. The same call works on every
     * supported Minecraft version.
     */
    public void item(ItemStack stack, int x, int y) {
        //? if >=26.1 {
        graphics.item(stack, x, y);
        //?} else {
        /*graphics.renderItem(stack, x, y);
        *///?}
    }

    /** An icon at its native size with its top-left corner at (x, y), tinted with {@code argb} (white keeps its colors). */
    public void icon(Icon icon, int x, int y, int argb) {
        texture(icon.texture(), x, y, icon.width(), icon.height(), icon.width(), icon.height(), argb);
    }

    /**
     * An icon on a button of (x, y, width, height): its drawn part (not its transparent margin) centered, at native
     * size, with at least one pixel of the button's fill showing on every side inside the 2-pixel frame. When the
     * button is too small for that, the drawing is cut to keep the margin.
     */
    public void buttonIcon(Icon icon, int x, int y, int width, int height, int argb) {
        steelframe.impl.paint.ButtonIcons.paint(this, icon, x, y, width, height, argb, 3); // 2-pixel frame + 1 of margin
    }

    // ---- pixel labels and level bars ---------------------------------------------------------------------------

    /** Rows of the 3×5 pixel font, top to bottom; '#' is lit. */
    private static final java.util.Map<Character, String[]> PIXEL_FONT = java.util.Map.ofEntries(
            java.util.Map.entry('0', new String[]{"###", "#.#", "#.#", "#.#", "###"}),
            java.util.Map.entry('1', new String[]{".#.", "##.", ".#.", ".#.", "###"}),
            java.util.Map.entry('2', new String[]{"###", "..#", "###", "#..", "###"}),
            java.util.Map.entry('3', new String[]{"###", "..#", "###", "..#", "###"}),
            java.util.Map.entry('4', new String[]{"#.#", "#.#", "###", "..#", "..#"}),
            java.util.Map.entry('5', new String[]{"###", "#..", "###", "..#", "###"}),
            java.util.Map.entry('6', new String[]{"###", "#..", "###", "#.#", "###"}),
            java.util.Map.entry('7', new String[]{"###", "..#", "..#", ".#.", ".#."}),
            java.util.Map.entry('8', new String[]{"###", "#.#", "###", "#.#", "###"}),
            java.util.Map.entry('9', new String[]{"###", "#.#", "###", "..#", "###"}),
            java.util.Map.entry('x', new String[]{"...", "#.#", ".#.", "#.#", "..."}));
    /** Height of the 3×5 pixel font. */
    public static final int PIXEL_TEXT_HEIGHT = 5;
    /** Height of a level bar. */
    public static final int LEVEL_BAR_HEIGHT = 2;
    /** Track of a level bar. */
    private static final int LEVEL_TRACK = 0xFF182229;

    /**
     * Width of {@code text} in the 3×5 pixel font: 3 pixels a character and 1 between them, so {@code "10x"} is 11.
     */
    public static int pixelTextWidth(String text) {
        return text.isEmpty() ? 0 : text.length() * 4 - 1;
    }

    /**
     * Text in the 3×5 pixel font, for labels that must fit a small button (such as {@code "10x"} on an 18×18 tab):
     * digits {@code 0}–{@code 9} and {@code x} (also {@code X}); any other character leaves a 3-pixel gap. The top-left
     * corner of the first character is at (x, y). Drawn through the library's pipelines like every fill.
     */
    public void pixelText(String text, int x, int y, int argb) {
        for (int i = 0; i < text.length(); i++) {
            String[] rows = PIXEL_FONT.get(Character.toLowerCase(text.charAt(i)));
            int cx = x + i * 4;
            if (rows == null) continue;
            for (int row = 0; row < PIXEL_TEXT_HEIGHT; row++) {
                String line = rows[row];
                int col = 0;
                while (col < 3) {
                    if (line.charAt(col) != '#') {
                        col++;
                        continue;
                    }
                    int start = col;
                    while (col < 3 && line.charAt(col) == '#') col++;
                    fill(cx + start, y + row, cx + col, y + row + 1, argb);
                }
            }
        }
    }

    /**
     * A level bar {@link #LEVEL_BAR_HEIGHT} pixels tall and {@code width} wide: a dark track filled from the left in
     * {@code argb}. Any {@code fraction} above 0 lights at least one pixel; 0 or less leaves the track empty.
     */
    public void levelBar(int x, int y, int width, double fraction, int argb) {
        if (width <= 0) return;
        fill(x, y, x + width, y + LEVEL_BAR_HEIGHT, LEVEL_TRACK);
        double safe = Double.isNaN(fraction) ? 0 : Math.min(1, fraction);
        if (safe <= 0) return;
        int filled = Math.max(1, Math.min(width, (int) Math.round(width * safe)));
        fill(x, y, x + filled, y + LEVEL_BAR_HEIGHT, argb);
    }

    /**
     * A level badge centered in (x, y, width, height), such as the inside of a speed tab: {@code label} in the 3×5
     * pixel font in {@code textArgb}, and 2 pixels under it a 10-pixel {@link #levelBar} (narrower when the area is)
     * filled with {@code fraction} in {@code barArgb}. The badge is 9 pixels tall; {@code "10x"} is 11 wide, so it fits
     * the 14×14 inside of a compact tab button with room to spare.
     */
    public void levelBadge(int x, int y, int width, int height, String label, double fraction, int barArgb,
                           int textArgb) {
        int top = y + (height - (PIXEL_TEXT_HEIGHT + 2 + LEVEL_BAR_HEIGHT)) / 2;
        pixelText(label, x + (width - pixelTextWidth(label)) / 2, top, textArgb);
        int barWidth = Math.min(10, width);
        levelBar(x + (width - barWidth) / 2, top + PIXEL_TEXT_HEIGHT + 2, barWidth, fraction, barArgb);
    }

    /** An icon at native size centered in the rectangle (x, y, width, height), on whole pixels. */
    public void iconCentered(Icon icon, int x, int y, int width, int height, int argb) {
        icon(icon, x + (width - icon.width()) / 2, y + (height - icon.height()) / 2, argb);
    }

    /** Runs {@code drawing} with everything outside the rectangle cut off. */
    public void clip(int x, int y, int width, int height, Runnable drawing) {
        //? if >=26.1 {
        graphics.enableScissor(x, y, x + width, y + height);
        //?} else {
        /*SteelframePaint.enableScissor(graphics, x, y, x + width, y + height);
        *///?}
        try {
            drawing.run();
        } finally {
            graphics.disableScissor();
        }
    }

    // ---- Steelframe pieces -----------------------------------------------------------------------------------------

    /**
     * The light panel at (x, y, width, height) set into the riveted metal band, which lies {@link #BAND} pixels outside
     * it, with a soft shadow under it. With a split theme the right half takes the split accent.
     */
    public void panel(int x, int y, int width, int height) {
        style.panel(this, x, y, width, height);
    }

    /** The Steelframe panel in its riveted band (what {@link #panel} draws in the Steelframe style). */
    public void steelframePanel(int x, int y, int width, int height) {
        Accent split = theme.split();
        if (split == null) {
            splitX = Integer.MAX_VALUE;
            panelPart(x, y, width, height);
            return;
        }
        splitX = x + width / 2;
        clipX1 = splitX;
        bandAccent = theme.accent();
        panelPart(x, y, width, height);
        clipX0 = splitX;
        clipX1 = Integer.MAX_VALUE;
        bandAccent = split;
        panelPart(x, y, width, height);
        clipX0 = Integer.MIN_VALUE;
        bandAccent = theme.accent();
    }

    private void panelPart(int x, int y, int width, int height) {
        batched(() -> panelPartRects(x, y, width, height));
    }

    private void panelPartRects(int x, int y, int width, int height) {
        Metal m = theme.metal();
        int x0 = x - BAND, y0 = y - BAND, x1 = x + width + BAND, y1 = y + height + BAND;
        fillChrome(x0 + 2, y1, x1 - 2, y1 + 1, SHADOW);
        fillChrome(x0 + 3, y1 + 1, x1 - 3, y1 + 2, SHADOW);
        int outline = band(m.outline());
        fillMetal(x0 + 2, y0, x1 - 2, y0 + 1, outline);
        fillMetal(x0 + 2, y1 - 1, x1 - 2, y1, outline);
        fillMetal(x0, y0 + 2, x0 + 1, y1 - 2, outline);
        fillMetal(x1 - 1, y0 + 2, x1, y1 - 2, outline);
        metalPixel(x0 + 1, y0 + 1, outline);
        metalPixel(x1 - 2, y0 + 1, outline);
        metalPixel(x0 + 1, y1 - 2, outline);
        metalPixel(x1 - 2, y1 - 2, outline);
        fillMetal(x0 + 2, y0 + 1, x1 - 2, y0 + 2, band(m.lightTop()));
        fillMetal(x0 + 1, y0 + 2, x0 + 2, y1 - 2, band(m.lightSide()));
        fillMetal(x0 + 2, y1 - 2, x1 - 2, y1 - 1, band(m.shade()));
        fillMetal(x1 - 2, y0 + 2, x1 - 1, y1 - 2, band(m.shade()));
        fillMetal(x0 + 2, y0 + 2, x1 - 2, y1 - 2, band(m.body()));
        rivet(x0 + 2, y0 + 2);
        rivet(x1 - 4, y0 + 2);
        rivet(x0 + 2, y1 - 4);
        rivet(x1 - 4, y1 - 4);
        fillChrome(x, y, x + width, y + height, Theme.PANEL);
        fillMetal(x, y, x + width, y + 1, band(m.inner()));
        fillMetal(x, y, x + 1, y + height, band(m.inner()));
        fillMetal(x, y + height - 1, x + width, y + height, band(m.innerLight()));
        fillMetal(x + width - 1, y + 1, x + width, y + height, band(m.innerLight()));
    }

    /**
     * A metal ear {@link #EAR} wide and {@code height} tall at (x, y) that holds stacked side tabs. On the left it ends
     * on the panel's left edge, on the right it starts on the panel's right edge; the side next to the panel opens into
     * the band. Draw it after the panel. With a split theme, ears on the right take the split accent.
     */
    public void ear(int x, int y, int height, boolean leftSide) {
        style.ear(this, x, y, height, leftSide);
    }

    /**
     * A metal ear {@code width} wide ({@link steelframe.api.style.TabSize#ear()}, such as the 26-pixel compact ear),
     * as {@link #ear(int, int, int, boolean)}.
     */
    public void ear(int x, int y, int width, int height, boolean leftSide) {
        style.ear(this, x, y, width, height, leftSide);
    }

    /** The Steelframe metal ear (what {@link #ear} draws in the Steelframe style). */
    public void steelframeEar(int x, int y, int height, boolean leftSide) {
        steelframeEar(x, y, EAR, height, leftSide);
    }

    /** The Steelframe metal ear {@code width} wide. */
    public void steelframeEar(int x, int y, int width, int height, boolean leftSide) {
        Accent split = theme.split();
        bandAccent = split != null && !leftSide ? split : theme.accent();
        earWidth = width;
        batched(() -> earRects(x, y, height, leftSide));
        earWidth = EAR;
        bandAccent = theme.accent();
    }

    private void earRects(int x, int y, int height, boolean leftSide) {
        Metal m = theme.metal();
        int last = height - 1;
        int open = earWidth - BAND;
        int outline = band(m.outline());
        earColumn(x, leftSide, 0, y + 2, y + last - 1, outline);
        earRow(x, leftSide, 2, open, y, outline);
        earRow(x, leftSide, 2, open, y + last, outline);
        earColumn(x, leftSide, 1, y + 1, y + 2, outline);
        earColumn(x, leftSide, 1, y + last - 1, y + last, outline);
        earColumn(x, leftSide, 1, y + 2, y + last - 1, leftSide ? band(m.lightSide()) : band(m.shade()));
        earRow(x, leftSide, 2, open + 1, y + 1, band(m.lightTop()));
        earRow(x, leftSide, 2, open + 1, y + last - 1, band(m.shade()));
        // the body rows all share one color and one span: a single rectangle
        earBlock(x, leftSide, 2, open + 1, y + 2, y + last - 1, band(m.body()));
    }

    /**
     * A navy glass display sunk into the panel: an inset edge (shaded top-left corner, lit bottom-right), a dark rim,
     * and glass that gets lighter toward the bottom with a faint diagonal reflection. The glass takes the accent hue
     * (the main accent, also on the right half of a split window).
     */
    public void glass(int x, int y, int width, int height) {
        style.display(this, x, y, width, height);
    }

    /** The Steelframe navy glass (what {@link #glass} draws in the Steelframe style). */
    public void steelframeGlass(int x, int y, int width, int height) {
        glassEdge(x, y, width, height, theme.chrome(EDGE_SHADE), theme.chrome(EDGE_LIGHT), theme.chrome(EDGE_CORNER));
        glassBody(x, y, width, height);
    }

    /**
     * A glass display whose edge is drawn in shades of the glass itself, for glass that does not sit on the panel (a
     * HUD made only of glass).
     */
    public void glassInOwnHue(int x, int y, int width, int height) {
        Accent a = theme.accent();
        int shade = 0xFF000000 | ColorMath.mix(a.glassRim(), 0x000000, 0.35f);
        int light = 0xFF000000 | ColorMath.mix(a.glassBottom(), 0xFFFFFF, 0.3f);
        glassEdge(x, y, width, height, shade, light, 0xFF000000 | ColorMath.mix(shade, light, 0.5f));
        glassBody(x, y, width, height);
    }

    private void glassEdge(int x, int y, int w, int h, int shade, int light, int corner) {
        batched(() -> glassEdgeRects(x, y, w, h, shade, light, corner));
    }

    private void glassEdgeRects(int x, int y, int w, int h, int shade, int light, int corner) {
        fill(x + 1, y, x + w - 1, y + 1, shade);
        fill(x, y + 1, x + 1, y + h - 1, shade);
        fill(x + 1, y + h - 1, x + w - 1, y + h, light);
        fill(x + w - 1, y + 1, x + w, y + h - 1, light);
        pixel(x + w - 1, y, corner);
        pixel(x, y + h - 1, corner);
        pixel(x, y, shade);
        pixel(x + w - 1, y + h - 1, light);
    }

    private void glassBody(int x, int y, int w, int h) {
        // the glass keeps the main accent on both halves of a split window, as in Dimensional Flux
        Accent a = theme.accent();
        int top = a.glassTop(), bottom = a.glassBottom(), rim = a.glassRim();
        // a display tall enough for the diagonal shine is hundreds of one-pixel rectangles: draw its cached texture
        if (h - 4 >= 10) {
            //? if >=26.1 {
            Identifier cached = steelframe.impl.paint.GlassCache.body(w - 2, h - 2, top, bottom, rim);
            //?} else {
            /*ResourceLocation cached = steelframe.impl.paint.GlassCache.body(w - 2, h - 2, top, bottom, rim);
            *///?}
            if (cached != null) {
                texture(cached, x + 1, y + 1, w - 2, h - 2, w - 2, h - 2, 0xFFFFFFFF);
                return;
            }
        }
        batched(() -> glassBodyRects(x, y, w, h, top, bottom, rim));
    }

    private void glassBodyRects(int x, int y, int w, int h, int top, int bottom, int rim) {
        fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF000000 | rim);
        int gx = x + 2, gy = y + 2, gw = w - 4, gh = h - 4;
        if (gw <= 0 || gh <= 0) return;
        for (int row = 0; row < gh; row++) {
            int color = ColorMath.mix(top, bottom, gh <= 1 ? 0 : row / (float) (gh - 1));
            if (row == 0) color = ColorMath.mix(rim, color, 0.7f);
            fill(gx, gy + row, gx + gw, gy + row + 1, 0xFF000000 | color);
        }
        if (gh >= 10) {
            int start = gh * 3 / 5;
            for (int col = 0; col < gw; col++) {
                int first = start - col / 2;
                for (int step = 0; step < 2; step++) {
                    int row = first + step;
                    if (row >= 1 && row < gh) {
                        int base = ColorMath.mix(top, bottom, row / (float) (gh - 1));
                        pixel(gx + col, gy + row, 0xFF000000 | ColorMath.add(base, step == 0 ? 0x07090B : 0x05070A));
                    }
                }
            }
        }
        int cornerTop = ColorMath.mix(rim, top, 0.55f), cornerBottom = ColorMath.mix(rim, bottom, 0.7f);
        pixel(gx, gy, 0xFF000000 | cornerTop);
        pixel(gx + gw - 1, gy, 0xFF000000 | cornerTop);
        pixel(gx, gy + gh - 1, 0xFF000000 | cornerBottom);
        pixel(gx + gw - 1, gy + gh - 1, 0xFF000000 | cornerBottom);
    }

    /** Text inside a glass display, in the display text color of the accent, scrolling inside {@code width}. */
    public void displayText(String text, int x, int y, int width) {
        scrollingText(text, x, y, width, style.displayText(this));
    }

    /** A label inside a glass display, in the display label color of the accent, scrolling inside {@code width}. */
    public void displayLabel(String text, int x, int y, int width) {
        scrollingText(text, x, y, width, style.displayLabel(this));
    }

    /** A sunken inventory-style slot or well. */
    public void slot(int x, int y, int width, int height) {
        fillChrome(x, y, x + width, y + height, SLOT_FILL);
        fillChrome(x, y, x + width - 1, y + 1, SLOT_SHADOW);
        fillChrome(x, y, x + 1, y + height - 1, SLOT_SHADOW);
        fillChrome(x + 1, y + height - 1, x + width, y + height, 0xFFFFFFFF);
        fillChrome(x + width - 1, y + 1, x + width, y + height, 0xFFFFFFFF);
    }

    /**
     * A slot well with a background icon in it (the outline of what the slot takes, as the armor slots of the game
     * show): the icon is centered in the slot at native size, in its own colors, under the item.
     */
    public void slot(int x, int y, int width, int height, Icon background) {
        slot(x, y, width, height);
        iconCentered(background, x + 1, y + 1, width - 2, height - 2, theme.chrome(0xFFFFFFFF));
    }

    /** A sunken dark field, with light edges at the bottom and right like a vanilla text box; accent edge when focused. */
    public void field(int x, int y, int width, int height, boolean focused) {
        int edge = focused ? hoverAt(x) : FIELD_LIGHT;
        if (focused && edge != accentAt(x).hover()) fill(x - 1, y - 1, x + width + 1, y + height + 1, edge);
        else fillChrome(x - 1, y - 1, x + width + 1, y + height + 1, edge);
        fillChrome(x - 1, y - 1, x + width, y, FIELD_SHADOW);
        fillChrome(x - 1, y - 1, x, y + height, FIELD_SHADOW);
        fillChrome(x, y, x + width, y + height, FIELD_FILL);
    }

    // ---- helpers ---------------------------------------------------------------------------------------------------

    /**
     * Runs a block made only of {@link #fill} rectangles. On 1.21.1 the game sends each rectangle as its own draw call;
     * there the block goes out as one batch, in the same order. On 26.x the render state already batches them.
     */
    private void batched(Runnable rectangles) {
        //? if >=26.1 {
        rectangles.run();
        //?} else {
        /*graphics.drawManaged(rectangles);
        *///?}
    }

    private int band(int tone) {
        return theme.metal().followsAccent() ? bandAccent.band(tone) : tone;
    }

    private void metalPixel(int x, int y, int argb) {
        fillMetal(x, y, x + 1, y + 1, argb);
    }

    private void rivet(int x, int y) {
        Metal m = theme.metal();
        metalPixel(x, y, band(m.rivetLight()));
        metalPixel(x + 1, y, band(m.rivetMid()));
        metalPixel(x, y + 1, band(m.rivetMid()));
        metalPixel(x + 1, y + 1, band(m.rivetDark()));
    }

    private void earRow(int x, boolean leftSide, int from, int to, int y, int argb) {
        int a = leftSide ? x + from : x + earWidth - 1 - to;
        int b = leftSide ? x + to : x + earWidth - 1 - from;
        fillMetal(a, y, b + 1, y + 1, argb);
    }

    private void earBlock(int x, boolean leftSide, int from, int to, int fromY, int toY, int argb) {
        if (toY <= fromY) return;
        int a = leftSide ? x + from : x + earWidth - 1 - to;
        int b = leftSide ? x + to : x + earWidth - 1 - from;
        fillMetal(a, fromY, b + 1, toY, argb);
    }

    private void earColumn(int x, boolean leftSide, int col, int fromY, int toY, int argb) {
        int c = leftSide ? x + col : x + earWidth - 1 - col;
        fillMetal(c, fromY, c + 1, toY, argb);
    }
}
