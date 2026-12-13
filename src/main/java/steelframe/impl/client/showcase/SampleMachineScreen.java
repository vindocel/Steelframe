package steelframe.impl.client.showcase;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import steelframe.api.bind.Bind;
import steelframe.api.icon.Icons;
import steelframe.api.paint.Canvas;
import steelframe.api.screen.ColorPicker;
import steelframe.api.screen.Panel;
import steelframe.api.screen.ScreenBuilder;
import steelframe.api.screen.SteelframeContainerScreen;
import steelframe.api.screen.Tab;
import steelframe.api.screen.Window;
import steelframe.api.theme.Theme;
import steelframe.api.widget.Button;
import steelframe.api.widget.ColorButton;
import steelframe.api.widget.ColorSwatches;
import steelframe.api.widget.Cycle;
import steelframe.api.widget.Field;
import steelframe.api.widget.Gauge;
import steelframe.api.widget.Label;
import steelframe.api.widget.PagedList;
import steelframe.api.widget.ScrollingList;
import steelframe.api.widget.Slider;
import steelframe.api.widget.Toggle;

/**
 * The Showcase sample machine: a container screen built only with the screen builder, as a mod would build one. Home
 * with a switch, a cycle, a gauge, a glass read-out and a paged list whose rows open one edit window each; three side
 * tabs that open movable windows (several at once); the player inventory in its wells. Client only: the data is local
 * and changes over time, nothing is sent to a server, slot clicks are ignored.
 */
public final class SampleMachineScreen extends SteelframeContainerScreen<SampleMenu> {

    /** A row of the sample list: a control rod with a name and an insertion. */
    private record Rod(int id, Bind<String> name, Bind<Integer> insertion) {
    }

    private static final Bind<Boolean> RUNNING = Bind.holder(true);
    private static final Bind<Integer> MODE = Bind.holder(0);
    private static final Bind<Integer> CHANNEL = Bind.holder(1);
    private static final List<Rod> RODS = new ArrayList<>();

    static {
        for (int i = 1; i <= 11; i++) {
            RODS.add(new Rod(i, Bind.holder("Rod " + i), Bind.holder(i * 9 % 100)));
        }
    }

    public SampleMachineScreen(Inventory inventory) {
        super(new SampleMenu(inventory), inventory, Component.translatable("steelframe.sample.title"), 176, 196);
    }

    /** Opens the sample machine over the current screen. */
    public static void open() {
        var player = Minecraft.getInstance().player;
        if (player != null) {
            steelframe.impl.client.ClientScreens.set(new SampleMachineScreen(player.getInventory()));
        }
    }

    private static Component t(String key, Object... args) {
        return Component.translatable("steelframe.sample." + key, args);
    }

    private static double progress() {
        return RUNNING.get() ? (System.currentTimeMillis() % 6000) / 6000.0 : 0;
    }

    @Override
    protected void build(ScreenBuilder screen) {
        screen.theme(ShowcaseScreen::theme).style(ShowcaseScreen.style())
                .home(this::home)
                .tab(Tab.left(Icons.STATISTICS, t("tab.statistics")).opens(statistics()))
                .tab(Tab.left(Icons.SETTINGS, t("tab.settings")).opens(settings()))
                .tab(Tab.right(Icons.CONNECTIONS, t("tab.rods")).opens(rods()))
                .tab(Tab.right(Icons.LIST_SELECT, t("tab.scrolling")).opens(scrollingRods()));
    }

    private void home(Panel p) {
        p.paint(c -> {
            c.glass(8, 18, 92, 40);
            c.displayLabel(t("progress").getString(), 14, 24, 46);
            c.displayText((int) Math.round(progress() * 100) + "%", 62, 24, 34);
            c.displayLabel(t("mode").getString(), 14, 36, 46);
            c.displayText(t("mode." + MODE.get()).getString(), 62, 36, 34);
        });
        p.add(Toggle.of(RUNNING).tooltip(t("running.tip")), 108, 18);
        p.add(Cycle.of(MODE, t("mode.0"), t("mode.1"), t("mode.2")).tooltip(t("cycle.tip")).size(44, 20), 106, 38);
        p.add(Gauge.segmented(SampleMachineScreen::progress).size(160, 5), 8, 62);
        p.add(steelframe.api.widget.EnergyGauge.of(SampleMachineScreen::progress).inAccent().size(14, 40)
                .tooltip(() -> List.of(t("energy", (int) Math.round(progress() * 100)))), 154, 18);
        p.add(Label.of(() -> t("hint")).size(160, 9).color(0xFF6B6B6B), 8, 70);
        p.add(Button.text(t("edit_first"), () -> openWindow(editor(RODS.get(0)))).withIcon(Icons.EDIT).size(86, 20), 8, 84);
        p.add(Button.text(t("edit_second"), () -> openWindow(editor(RODS.get(1)))).withIcon(Icons.EDIT).size(56, 20), 96, 84);
    }

    private Window statistics() {
        return Window.of("sample.statistics", t("tab.statistics"), 150, 140).pinnable().content(p -> {
            p.add(steelframe.api.widget.FluidGauge.of(() -> new net.neoforged.neoforge.fluids.FluidStack(
                    net.minecraft.world.level.material.Fluids.WATER, (int) (progress() * 8000)), () -> 8000), 6, 70);
            p.add(steelframe.api.widget.FluidGauge.of(() -> new net.neoforged.neoforge.fluids.FluidStack(
                    net.minecraft.world.level.material.Fluids.LAVA, (int) ((1 - progress()) * 4000)), () -> 4000).width(18), 42, 70);
            p.add(steelframe.api.widget.EnergyGauge.of(SampleMachineScreen::progress).size(14, 64), 66, 70);
            p.paint(c -> {
            Theme theme = c.theme();
            c.glass(6, 4, 138, 34);
            c.displayLabel(t("stat.input").getString(), 12, 10, 60);
            c.scrollingText("2,048 FE/t", 76, 10, 62, theme.inputColor() | 0xFF000000);
            c.displayLabel(t("stat.output").getString(), 12, 22, 60);
            c.scrollingText("1,536 FE/t", 76, 22, 62, theme.outputColor() | 0xFF000000);
            c.panelText(t("stat.hint").getString(), 6, 46, theme.textMuted());
            });
        });
    }

    private Window settings() {
        Bind<Boolean> dark = Bind.of(() -> ShowcaseScreen.dark(), ShowcaseScreen::setDark);
        return Window.of("sample.settings", t("tab.settings"), 231, 104).pinnable().content(p -> {
            p.add(Label.of(t("settings.dark")).size(100, 14), 6, 6);
            p.add(Toggle.of(dark), 112, 6);
            p.add(Label.of(t("settings.channel")).size(40, 16), 6, 28);
            // five cells, each lit in its own color, at a taller height: the selector sizes itself
            p.add(steelframe.api.widget.Selector.of(CHANNEL, 5).height(16)
                    .cellColors(0x3A7BD5, 0x4CAF50, 0xE53935, 0xF2C21B, 0x9366DE)
                    .cellTips(t("settings.channel.blue"), t("settings.channel.green"), t("settings.channel.red"),
                            t("settings.channel.yellow"), t("settings.channel.purple")), 48, 28);
            // the machine color: a palette, a right click or Customize opens the picker, the color becomes the accent
            p.add(Label.of(t("settings.color")).size(219, 9), 6, 52);
            p.add(ColorSwatches.of(MACHINE_COLOR).onRightClick(rgb -> p.open(colorPicker())), 6, 64);
            p.add(ColorButton.of(() -> MACHINE_COLOR.get() >= 0 ? MACHINE_COLOR.get() : 0x52D9DB, () -> p.open(colorPicker()))
                    .label(t("settings.customize")).size(86, 17), 139, 72);
        });
    }

    private static final Bind<Integer> MACHINE_COLOR = Bind.of(ShowcaseScreen::accentColor, ShowcaseScreen::setAccentColor);

    private static Window colorPicker() {
        return ColorPicker.window("sample.color", () -> {
            int rgb = MACHINE_COLOR.get();
            return rgb >= 0 ? rgb : 0x52D9DB;
        }, MACHINE_COLOR::set);
    }

    private Window rods() {
        return Window.of("sample.rods", t("tab.rods"), 160, 92).pinnable().content(p -> p.add(PagedList.of(() -> RODS, 12)
                .rows(SampleMachineScreen::paintRod)
                .onClick(rod -> openWindow(editor(rod))).size(148, 84), 6, 4));
    }

    private Window scrollingRods() {
        return Window.of("sample.scrolling", t("tab.scrolling"), 160, 92).pinnable().content(p ->
                p.add(ScrollingList.of(() -> RODS, 12)
                        .rows(SampleMachineScreen::paintRod)
                        .rowTooltip(rod -> List.of(t("rod.insertion", rod.insertion().get())))
                        .onClick(rod -> openWindow(editor(rod))).size(148, 84), 6, 4));
    }

    private static void paintRod(Canvas canvas, Rod rod, int x, int y, int width, int height, boolean hovered) {
        canvas.scrollingPanelText(rod.name().get(), x + 4, y + 2, width - 8, canvas.theme().text());
    }

    /** One edit window per rod; several can be open at once, each with its own key. */
    private Window editor(Rod rod) {
        return Window.of("sample.rod." + rod.id(), t("edit", rod.name().get()), 150, 56).content(p -> {
            p.add(Field.text(rod.name()).label(t("edit.name")).maxLength(24).size(138, 14), 6, 4);
            p.add(Slider.of(rod.insertion(), 0, 100).step(5)
                    .tooltip(() -> List.of(Component.literal(rod.insertion().get() + "%"))).size(138, 12), 6, 24);
            p.add(Button.icon(Icons.TRASH, () -> rod.insertion().set(0))
                    .tooltip(t("edit.reset")), 132, 40);
        });
    }

    @Override
    protected void slotClicked(@Nullable Slot slot, int slotId, int buttonNum, ContainerInput input) {
        // the sample menu is client only: slot clicks never reach a server
    }
}
