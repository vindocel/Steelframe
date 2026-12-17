package steelframe.example.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import steelframe.api.bind.Bind;
import steelframe.api.icon.Icons;
import steelframe.api.screen.ColorPicker;
import steelframe.api.screen.ScreenBuilder;
import steelframe.api.screen.SteelframeContainerScreen;
import steelframe.api.screen.Tab;
import steelframe.api.screen.Window;
import steelframe.api.theme.Theme;
import steelframe.api.widget.Button;
import steelframe.api.widget.ColorSwatches;
import steelframe.api.widget.Cycle;
import steelframe.api.widget.EnergyGauge;
import steelframe.api.widget.Label;
import steelframe.api.widget.Toggle;
import steelframe.example.ExampleConfig;
import steelframe.example.ExampleMachineBlockEntity;
import steelframe.example.ExampleMachineMenu;

/**
 * The example machine's screen, built only from Steelframe Lib: a switch, a mode cycle, the energy bar and a button on
 * the home panel, a statistics tab, a color tab whose palette and picker recolor the whole screen, an upgrade tab whose
 * window holds a real slot of the menu, and a glass problems tab shown while the machine is empty. Every value is read
 * from the menu (synced by the server) and every change is a menu button the server applies.
 */
public final class ExampleMachineScreen extends SteelframeContainerScreen<ExampleMachineMenu> {

    public ExampleMachineScreen(ExampleMachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 196);
    }

    private static Component t(String key, Object... args) {
        return Component.translatable("screen.steelframe_example." + key, args);
    }

    /** Sends a menu button to the server, which changes the machine. */
    private void press(int id) {
        Minecraft.getInstance().gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    private double charge() {
        return menu.energy() / (double) menu.capacity();
    }

    /** Energy in the units chosen in the client config. */
    private static String energy(int fe) {
        return ExampleConfig.UNITS.get() == ExampleConfig.Units.KFE ? String.format("%.1f kFE", fe / 1000.0)
                : String.format("%,d FE", fe);
    }

    @Override
    protected void build(ScreenBuilder screen) {
        Bind<Boolean> running = Bind.of(menu::running, value -> press(ExampleMachineBlockEntity.TOGGLE));
        Bind<Integer> mode = Bind.of(menu::mode, value -> press(ExampleMachineBlockEntity.MODE + value));
        Bind<Integer> color = Bind.of(menu::color, value -> press(ExampleMachineBlockEntity.COLOR_BUTTON | value & 0xFFFFFF));

        screen.theme(() -> Theme.LIGHT.withAccent(menu.color()))
                .home(p -> {
                    p.paint(c -> {
                        c.glass(8, 18, 98, 40);
                        c.displayLabel(t("energy").getString(), 14, 24, 36);
                        c.displayText(energy(menu.energy()), 56, 24, 48);
                        c.displayLabel(t("gain").getString(), 14, 36, 36);
                        c.displayText(menu.running() ? "+" + energy(menu.gain()) + "/t" : "-",
                                56, 36, 48);
                    });
                    p.add(Toggle.of(running).tooltip(t("running")), 114, 18);
                    p.add(Cycle.of(mode, t("mode.0"), t("mode.1"), t("mode.2")).tooltip(t("mode")).size(40, 20), 110, 38);
                    p.add(EnergyGauge.of(this::charge).inAccent().size(14, 40)
                            .tooltip(() -> List.of(t("energy.tip", energy(menu.energy()), energy(menu.capacity())))), 154, 18);
                    p.add(Label.of(t("hint")).size(160, 9).color(Theme.TEXT_MUTED).visible(ExampleConfig.SHOW_HINT.get()), 8, 64);
                    p.add(Button.text(t("drain"), () -> press(ExampleMachineBlockEntity.DRAIN)).withIcon(Icons.TRASH)
                            .disabledWhen(() -> menu.energy() == 0, t("drain.empty")).size(62, 20), 8, 80);
                })
                .tab(Tab.left(Icons.STATISTICS, t("tab.statistics")).opens(
                        Window.of("example.statistics", t("tab.statistics"), 140, 50).pinnable().content(p -> p.paint(c -> {
                            c.glass(6, 4, 128, 40);
                            c.displayLabel(t("charge").getString(), 12, 10, 60);
                            c.displayText(Math.round(charge() * 100) + "%", 80, 10, 48);
                            c.displayLabel(t("mode").getString(), 12, 22, 60);
                            c.displayText(t("mode." + menu.mode()).getString(), 80, 22, 48);
                        }))))
                .tab(Tab.right(Icons.UPGRADE, t("tab.upgrade")).ring(0xC0392B).opens(
                        // a real menu slot inside a window: it moves with the window and hides while it is closed
                        Window.of("example.upgrade", t("tab.upgrade"), 120, 30).pinnable()
                                .slot(menu.upgradeSlot(), 6, 6, new ItemStack(Items.REDSTONE))
                                .content(p -> p.add(Label.of(t("upgrade.hint")).size(84, 9), 30, 11))))
                .tab(Tab.left(Icons.WARNING_16, t("tab.problems")).atY(height -> height - 58).glass()
                        .visibleWhen(() -> menu.energy() == 0)
                        .tooltipWhen(() -> List.of(t("tab.problems"), t("problem.empty"))))
                .tab(Tab.left(Icons.SETTINGS, t("tab.color")).opens(
                        Window.of("example.color", t("tab.color"), 232, 46).pinnable().content(p -> {
                            // a palette of the mod's choice and a button that opens the picker for any color
                            p.add(ColorSwatches.of(color).onRightClick(rgb -> p.open(ColorPicker.window("example.picker", color))), 6, 6);
                            p.add(ColorPicker.button(p, "example.picker", color).label(t("customize")).size(86, 17), 140, 14);
                        })));
    }
}
