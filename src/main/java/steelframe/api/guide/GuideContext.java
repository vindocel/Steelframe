package steelframe.api.guide;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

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

    /** One line of text at its size, sliding inside {@code maxWidth} when longer (shrunk while a page turns). */
    void fittedText(GuiGraphicsExtractor g, Component text, int x, int y, int maxWidth, int color, boolean center);

    /** A sunken slot with an item; hovering it shows the item's tooltip. */
    void itemSlot(GuiGraphicsExtractor g, ItemStack stack, int x, int y, int mouseX, int mouseY);

    /** Shows {@code text} as the tooltip this frame. */
    void hoverText(Component text);

    /** Shows the item {@code id} large with its name as the tooltip this frame. */
    void hoverReference(Identifier id);

    /** Plays the button click. */
    void playClick();

    /** Turns the book to the spread (two pages) {@code spread}. */
    void turnTo(int spread);
}
