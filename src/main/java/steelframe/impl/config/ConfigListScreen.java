package steelframe.impl.config;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import steelframe.impl.client.ClientScreens;
import steelframe.impl.paint.SteelframePaint;

/** The editor of a list option (ids, tags, names): one field per entry. Changes go back to the parent's draft. */
public final class ConfigListScreen extends Screen {

    private final Screen parent;
    private final List<String> entries = new ArrayList<>();
    private final Predicate<List<String>> valid;
    private final Consumer<List<String>> apply;
    private final int accent;
    private int scroll, pageSize;
    private boolean rebuild;
    private Component error = Component.empty();

    public ConfigListScreen(Screen parent, Component title, List<?> values, Predicate<List<String>> valid,
                            Consumer<List<String>> apply, int accent) {
        super(title);
        this.parent = parent;
        this.valid = valid;
        this.apply = apply;
        this.accent = accent;
        values.forEach(value -> entries.add(value.toString()));
    }

    private static Component t(String key) {
        return Component.translatable("steelframe.config." + key);
    }

    @Override
    protected void init() {
        int rowWidth = Math.min(380, width - 24), left = (width - rowWidth) / 2;
        pageSize = Math.max(1, (height - 100) / 24);
        scroll = Math.clamp(scroll, 0, Math.max(0, entries.size() - pageSize));
        for (int i = scroll; i < Math.min(entries.size(), scroll + pageSize); i++) {
            int index = i, y = 42 + (i - scroll) * 24;
            EditBox input = new EditBox(font, left, y, rowWidth - 26, 20, title);
            input.setMaxLength(256);
            input.setValue(entries.get(i));
            input.setResponder(value -> {
                entries.set(index, value);
                error = Component.empty();
            });
            addRenderableWidget(input);
            addRenderableWidget(ConfigWidgets.button(Component.literal("×"), left + rowWidth - 20, y, 20, 20, button -> {
                entries.remove(index);
                rebuild = true;
            }, accent));
        }
        Button add = addRenderableWidget(ConfigWidgets.button(t("add_entry"), left, height - 50, rowWidth, 20, button -> {
            entries.add("");
            scroll = Math.max(0, entries.size() - pageSize);
            rebuild = true;
        }, accent));
        add.active = entries.size() < 1024;
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), button -> onClose())
                .bounds(left, height - 26, (rowWidth - 4) / 2, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> {
            List<String> values = entries.stream().map(String::trim).filter(value -> !value.isEmpty()).toList();
            if (valid.test(values)) {
                apply.accept(values);
                onClose();
            } else {
                error = t("invalid_entry");
            }
        }).bounds(left + (rowWidth + 4) / 2, height - 26, rowWidth / 2 - 2, 20).build());
    }

    @Override
    //? if >=26.4 {
    /*public void extractRenderState(GuiGraphicsExtractor g) {
        if (rebuild) {
            rebuild = false;
            rebuildWidgets();
        }
        super.extractRenderState(g);
    *///?} else if >=26.1 {
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        if (rebuild) {
            rebuild = false;
            rebuildWidgets();
        }
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    //?} else {
    /*public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (rebuild) {
            rebuild = false;
            rebuildWidgets();
        }
        super.render(g, mouseX, mouseY, partialTick);
    *///?}
        SteelframePaint.text(g, font, title, (width - font.width(title)) / 2, 10, accent, false);
        boolean ok = error.getString().isEmpty();
        SteelframePaint.text(g, font, ok ? t("list_hint") : error, 12, 27, ok ? ConfigWidgets.TEXT : ConfigWidgets.ERROR, false);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (vertical != 0) {
            scroll -= (int) Math.signum(vertical);
            rebuild = true;
            return true;
        }
        return super.mouseScrolled(x, y, horizontal, vertical);
    }

    @Override
    public void onClose() {
        ClientScreens.set(parent);
    }
}
