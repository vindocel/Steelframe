package steelframe.api.guide;

import net.minecraft.client.gui.Font;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.item.ItemStack;
import steelframe.api.paint.Canvas;
import steelframe.impl.Ids;

/** What an element can use while it is drawn or clicked: the open guide screen. */
public interface GuideContext {

    /** The font. */
    Font font();

    /** The guide's colors and inks. */
    GuidePalette palette();

    /** The guide screen (to open a link confirmation over it, for instance). */
    Screen screen();

    /** True while a page turns: elements are drawn without interaction. */
    boolean turning();

    /**
     * One line of text at its size, sliding inside {@code maxWidth} when longer (shrunk while a page turns). The same
     * call works on every supported Minecraft version.
     */
    default void fittedText(Canvas canvas, Component text, int x, int y, int maxWidth, int color, boolean center) {
        fittedText(canvas.graphics(), text, x, y, maxWidth, color, center);
    }

    /**
     * A sunken slot with an item; hovering it shows the item's tooltip. The same call works on every supported
     * Minecraft version.
     */
    default void itemSlot(Canvas canvas, ItemStack stack, int x, int y, int mouseX, int mouseY) {
        itemSlot(canvas.graphics(), stack, x, y, mouseX, mouseY);
    }

    /**
     * Shows the item {@code "namespace:path"} large with its name as the tooltip this frame. The same call works on
     * every supported Minecraft version.
     */
    default void hoverReference(String id) {
        hoverReference(Ids.parse(id));
    }

    //? if >=26.1 {
    /**
     * One line of text with the game's own graphics type.
     *
     * @deprecated use {@link #fittedText(Canvas, Component, int, int, int, int, boolean)}, the same on every version
     */
    @Deprecated(since = "0.1.0")
    void fittedText(GuiGraphicsExtractor g, Component text, int x, int y, int maxWidth, int color, boolean center);

    /**
     * A sunken slot with the game's own graphics type.
     *
     * @deprecated use {@link #itemSlot(Canvas, ItemStack, int, int, int, int)}, the same on every version
     */
    @Deprecated(since = "0.1.0")
    void itemSlot(GuiGraphicsExtractor g, ItemStack stack, int x, int y, int mouseX, int mouseY);

    /** Shows {@code text} as the tooltip this frame. */
    void hoverText(Component text);

    /** Shows the item {@code id} large with its name as the tooltip this frame. */
    void hoverReference(Identifier id);
    //?} else {
    /*@Deprecated(since = "0.1.0")
    void fittedText(GuiGraphics g, Component text, int x, int y, int maxWidth, int color, boolean center);

    @Deprecated(since = "0.1.0")
    void itemSlot(GuiGraphics g, ItemStack stack, int x, int y, int mouseX, int mouseY);

    /^* Shows {@code text} as the tooltip this frame. ^/
    void hoverText(Component text);

    /^* Shows the item {@code id} large with its name as the tooltip this frame. ^/
    void hoverReference(ResourceLocation id);
    *///?}

    /** Plays the button click. */
    void playClick();

    /** Turns the book to the spread (two pages) {@code spread}. */
    void turnTo(int spread);
}
