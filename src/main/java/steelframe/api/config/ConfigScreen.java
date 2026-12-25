package steelframe.api.config;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jspecify.annotations.Nullable;
import steelframe.api.paint.Canvas;
import steelframe.api.theme.Theme;
import steelframe.impl.SteelframeMod;
import steelframe.impl.client.ClientScreens;
import steelframe.impl.config.ConfigListScreen;
import steelframe.impl.config.ConfigWidgets;
import steelframe.impl.paint.SteelframePaint;

/**
 * The configuration screen of Dimensional Flux, built from a mod's {@link ModConfigSpec}s: a full screen with one tab
 * per group of options, a row per option (a switch for on/off values, a field for numbers and text, a cycle for
 * choices, an editor for lists, each with a reset button), and a side panel describing the option under the mouse or
 * the keyboard, with its default value and an optional picture of its effect. Edits stay in a draft until Done, which
 * checks and saves them; server options can be edited only in a single-player world and are read-only on a server.
 *
 * <p>Register it in the mod's client entry point:
 *
 * <pre>{@code
 * container.registerExtensionPoint(IConfigScreenFactory.class, ConfigScreen.factory("yourmod", screen -> screen
 *         .tab("client", YourConfig.CLIENT_SPEC, false)
 *         .tab("machines", YourConfig.SERVER_SPEC, true, "machines")
 *         .tab("world", YourConfig.SERVER_SPEC, true, "worldgen")
 *         .preview("worldgen.enableOres", "yourmod:textures/gui/config/ores.png", 416, 234)));
 * }</pre>
 *
 * <p>Texts come from the mod's language files: the title {@code config.<modid>.title}, the tabs
 * {@code config.<modid>.tab.<tab>}, each option {@code config.<modid>.option.<path>} (or the translation key given in
 * the spec), its description {@code config.<modid>.description.<path>} (or the spec's comment) and the panel's text
 * when no option is chosen {@code config.<modid>.intro}.
 */
public final class ConfigScreen extends Screen {

    private static final int ROW = 24, RESET = 20, PREVIEW_MAX = 208;

    /** One option of the screen: a spec value, or a value the mod keeps itself. */
    private record Option(String key, int tab, ModConfigSpec.@Nullable ConfigValue<?> value,
                          @Nullable ModConfigSpec spec, boolean server, Object fallback,
                          java.util.function.@Nullable Supplier<Object> getter, @Nullable Consumer<Object> setter,
                          @Nullable List<String> choices) {
    }

    /** A picture chosen from the option's draft value and the game language; null shows the fixed picture, if any. */
    private record DynamicPreview(BiFunction<Object, String, @Nullable String> texture, int width, int height) {
    }

    private record Row(Option option, int y, AbstractWidget control, Button reset) {
    }

    //? if >=26.1 {
    private record Preview(Identifier texture, int width, int height) {
    }
    //?} else {
    /*private record Preview(ResourceLocation texture, int width, int height) {
    }
    *///?}

    private final Screen parent;
    private final String modId;
    private final int accent;
    private final List<String> tabs;
    private final List<Option> options;
    private final Map<String, Preview> previews;
    private final Map<String, Map<String, Preview>> localizedPreviews;
    private final Map<String, DynamicPreview> dynamicPreviews;
    private final Function<String, @Nullable Component> readOnly;
    private final Predicate<String> editableOption;
    private final Map<String, Function<String, Object>> parsers;
    private final Map<String, Predicate<List<String>>> listChecks;
    @Nullable private final BiConsumer<Boolean, Map<String, Object>> customSave;
    private final Map<String, Object> opened = new LinkedHashMap<>(), draft = new LinkedHashMap<>();
    private final Map<String, String> errors = new LinkedHashMap<>();
    private final List<Row> rows = new ArrayList<>();
    private int tab, scroll, panelX, panelWidth, contentTop, visibleRows, controlWidth, barRight;
    @Nullable
    private String inspected;
    private boolean rebuild, saving;
    private Component saveError = Component.empty();
    @Nullable
    private Button done;

    private ConfigScreen(Screen parent, Builder builder) {
        super(builder.title != null ? builder.title : Component.translatable("config." + builder.modId + ".title"));
        this.parent = parent;
        this.modId = builder.modId;
        this.accent = 0xFF000000 | builder.accent;
        this.tabs = List.copyOf(builder.tabs);
        this.options = List.copyOf(builder.options);
        this.previews = Map.copyOf(builder.previews);
        this.localizedPreviews = new HashMap<>();
        builder.localizedPreviews.forEach((language, values) -> localizedPreviews.put(language, Map.copyOf(values)));
        this.dynamicPreviews = Map.copyOf(builder.dynamicPreviews);
        this.readOnly = builder.readOnly;
        this.editableOption = builder.editableOption;
        this.parsers = Map.copyOf(builder.parsers);
        this.listChecks = Map.copyOf(builder.listChecks);
        this.customSave = builder.customSave;
        Map<String, Object> effective = builder.values.get();
        for (Option option : options) {
            opened.put(option.key, effective.containsKey(option.key) ? effective.get(option.key) : current(option));
        }
        draft.putAll(opened);
    }

    /** A builder for the screen of mod {@code modId}, opened over {@code parent}. */
    public static Builder builder(Screen parent, String modId) {
        return new Builder(parent, modId);
    }

    /** The factory to register with {@link IConfigScreenFactory}: each opening builds the screen with {@code setup}. */
    public static IConfigScreenFactory factory(String modId, Consumer<Builder> setup) {
        return (container, parent) -> {
            Builder builder = builder(parent, modId);
            setup.accept(builder);
            return builder.build();
        };
    }

    private static Object current(Option option) {
        if (option.getter != null) return option.getter.get();
        Object value = option.value.getRaw();
        return value != null ? value : option.fallback;
    }

    private static Component t(String key, Object... args) {
        return Component.translatable("steelframe.config." + key, args);
    }

    private Component name(Option option) {
        String specKey = option.value != null ? option.value.getSpec().getTranslationKey() : null;
        return Component.translatable(specKey != null ? specKey : "config." + modId + ".option." + option.key);
    }

    private Component description(Option option) {
        String key = "config." + modId + ".description." + option.key;
        if (Language.getInstance().has(key)) return Component.translatable(key);
        String comment = option.value != null ? option.value.getSpec().getComment() : null;
        return comment != null ? Component.literal(comment) : Component.empty();
    }

    private @Nullable Component lockReason(Option option) {
        Component reason = readOnly.apply(option.key);
        if (reason != null) return reason;
        if (option.server && minecraft.getSingleplayerServer() == null) return t("server_read_only");
        if (!editableOption.test(option.key) || option.spec != null && !option.spec.isLoaded()) return t("unavailable");
        return null;
    }

    private boolean editable(Option option) {
        return !saving && lockReason(option) == null;
    }

    // ---- layout ----------------------------------------------------------------------------------------------------

    @Override
    protected void init() {
        rows.clear();
        panelWidth = Math.clamp((width - 18) * 36 / 100, 110, 224);
        panelX = width - 6 - panelWidth;
        int listWidth = panelX - 12;
        contentTop = 30;
        visibleRows = Math.max(1, (height - contentTop - 6) / ROW);
        barRight = 6 + listWidth - RESET - 12;
        controlWidth = Math.clamp((barRight - 6) * 42 / 100, 52, 110);
        int count = Math.max(1, tabs.size());
        int tabWidth = (width - 12 - 2 * (count - 1)) / count;
        for (int i = 0; i < tabs.size(); i++) {
            int selected = i, x = 6 + i * (tabWidth + 2), w = i == count - 1 ? width - 6 - x : tabWidth;
            addRenderableWidget(ConfigWidgets.button(Component.translatable("config." + modId + ".tab." + tabs.get(i)),
                    x, 6, w, 20, button -> {
                        tab = selected;
                        scroll = 0;
                        inspected = null;
                        rebuild = true;
                    }, () -> tab == selected, accent));
        }
        List<Option> current = inTab();
        scroll = Math.clamp(scroll, 0, Math.max(0, current.size() - visibleRows));
        for (int i = scroll; i < Math.min(current.size(), scroll + visibleRows); i++) {
            Option option = current.get(i);
            int y = contentTop + (i - scroll) * ROW;
            AbstractWidget control = control(option, y);
            control.active = editable(option);
            addRenderableWidget(control);
            Button reset = addRenderableWidget(ConfigWidgets.iconButton(steelframe.api.icon.Icons.UNDO, t("reset_option"), barRight + 4, y + 1, 20, 20,
                    button -> {
                        draft.put(option.key, option.fallback);
                        errors.remove(option.key);
                        rebuild = true;
                    }, accent));
            reset.setTooltip(Tooltip.create(t("reset_option")));
            rows.add(new Row(option, y, control, reset));
        }
        int footerX = panelX + 8, footerWidth = panelWidth - 16, half = (footerWidth - 4) / 2;
        Button defaults = addRenderableWidget(ConfigWidgets.button(t("defaults"), footerX, height - 52, half, 20,
                button -> restoreTab(false), accent));
        defaults.setTooltip(Tooltip.create(t("tab_actions")));
        Button undo = addRenderableWidget(ConfigWidgets.button(t("undo"), footerX + half + 4, height - 52,
                footerWidth - half - 4, 20, button -> restoreTab(true), accent));
        undo.setTooltip(Tooltip.create(t("tab_actions")));
        done = addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> saveAndClose())
                .bounds(footerX, height - 28, footerWidth, 20).build());
        updateControls();
    }

    private List<Option> inTab() {
        return options.stream().filter(option -> option.tab == tab).toList();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private AbstractWidget control(Option option, int y) {
        Object fallback = option.fallback;
        if (option.choices != null) {
            List<String> choices = option.choices;
            return ConfigWidgets.button(choiceName(String.valueOf(draft.get(option.key))), barRight - controlWidth - 6, y + 1,
                    controlWidth, 20, button -> {
                        int at = choices.indexOf(String.valueOf(draft.get(option.key)));
                        draft.put(option.key, choices.get((at + 1) % choices.size()));
                        rebuild = true;
                    }, accent);
        }
        if (fallback instanceof Boolean) {
            return new ConfigWidgets.Toggle(barRight - 34, y + 4, name(option),
                    () -> Boolean.TRUE.equals(draft.get(option.key)),
                    () -> draft.put(option.key, !Boolean.TRUE.equals(draft.get(option.key))));
        }
        int x = barRight - controlWidth - 6;
        if (fallback instanceof Enum<?> first) {
            Enum<?>[] values = first.getDeclaringClass().getEnumConstants();
            Enum<?> chosen = (Enum<?>) draft.get(option.key);
            return ConfigWidgets.button(Component.literal(chosen.name()), x, y + 1, controlWidth, 20, button -> {
                Enum<?> now = (Enum<?>) draft.get(option.key);
                Enum<?> next = values[(now.ordinal() + 1) % values.length];
                if (option.value != null && !option.value.getSpec().test(next)) next = values[0];
                draft.put(option.key, next);
                rebuild = true;
            }, accent);
        }
        if (fallback instanceof List<?>) {
            return ConfigWidgets.button(t("edit_list", ((List<?>) draft.get(option.key)).size()), x, y + 1, controlWidth, 20,
                    button -> ClientScreens.set(new ConfigListScreen(this, name(option), (List<?>) draft.get(option.key),
                            values -> listChecks.containsKey(option.key) ? listChecks.get(option.key).test(values)
                                    : option.value == null || option.value.getSpec().test(values), values -> {
                                draft.put(option.key, new ArrayList<>(values));
                                rebuild = true;
                            }, accent)), accent);
        }
        EditBox field = new EditBox(font, x, y + 2, controlWidth, 18, name(option));
        field.setMaxLength(256);
        field.setValue(String.valueOf(draft.get(option.key)));
        field.setResponder(raw -> {
            draft.put(option.key, raw);
            try {
                checked(option);
                errors.remove(option.key);
            } catch (IllegalArgumentException error) {
                errors.put(option.key, Objects.toString(error.getMessage(), t("invalid_value").getString()));
            }
        });
        return field;
    }

    /** The name of a choice: {@code config.<modid>.choice.<value>}, or the value itself without a translation. */
    private Component choiceName(String value) {
        String key = "config." + modId + ".choice." + value;
        return Language.getInstance().has(key) ? Component.translatable(key) : Component.literal(value);
    }

    /** The draft value of the option in its own type, checked against its spec. */
    private Object checked(Option option) {
        Object raw = draft.get(option.key), fallback = option.fallback;
        Object value;
        Function<String, Object> parser = parsers.get(option.key);
        if (raw instanceof String text && parser != null) {
            return Objects.requireNonNull(parser.apply(text), "A parser must return a config value");
        } else if (raw instanceof String text && !(fallback instanceof String)) {
            try {
                value = switch (fallback) {
                    case Integer ignored -> Integer.parseInt(text.trim());
                    case Long ignored -> Long.parseLong(text.trim());
                    case Double ignored -> Double.parseDouble(text.trim());
                    case Float ignored -> Float.parseFloat(text.trim());
                    default -> text;
                };
            } catch (NumberFormatException error) {
                throw new IllegalArgumentException("not a number: " + text);
            }
        } else {
            value = raw;
        }
        if (option.value != null && !option.value.getSpec().test(value)) {
            throw new IllegalArgumentException("out of range: " + value);
        }
        if (option.choices != null && !option.choices.contains(String.valueOf(value))) {
            throw new IllegalArgumentException("not a choice: " + value);
        }
        return value;
    }

    private boolean changed(Option option) {
        try {
            return !Objects.equals(checked(option), opened.get(option.key));
        } catch (IllegalArgumentException error) {
            return true;
        }
    }

    private void restoreTab(boolean undo) {
        for (Option option : inTab()) {
            if (!editable(option)) continue;
            draft.put(option.key, undo ? opened.get(option.key) : option.fallback);
            errors.remove(option.key);
        }
        saveError = Component.empty();
        rebuild = true;
    }

    private void updateControls() {
        for (Row row : rows) {
            Component reason = lockReason(row.option);
            row.control.active = !saving && reason == null;
            String error = errors.get(row.option.key);
            row.control.setTooltip(reason != null ? Tooltip.create(reason)
                    : error == null ? null : Tooltip.create(Component.literal(error)));
            row.reset.active = row.control.active && !Objects.equals(String.valueOf(draft.get(row.option.key)),
                    String.valueOf(row.option.fallback));
        }
        if (done != null) {
            done.active = !saving && options.stream().noneMatch(option -> editable(option) && errors.containsKey(option.key));
        }
    }

    // ---- drawing ---------------------------------------------------------------------------------------------------

    //? if >=26.4 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int mouseX = g.mouseX(), mouseY = g.mouseY();
        if (rebuild) {
            rebuild = false;
            rebuildWidgets();
        }
        updateControls();
        for (Row row : rows) {
            if (mouseX >= 6 && mouseX < panelX - 6 && mouseY >= row.y && mouseY < row.y + ROW
                    || row.control.isFocused() || row.reset.isFocused()) {
                inspected = row.option.key;
            }
        }
        super.extractRenderState(g);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g) {
        super.extractBackground(g);
    *///?} else if >=26.1 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        if (rebuild) {
            rebuild = false;
            rebuildWidgets();
        }
        updateControls();
        for (Row row : rows) {
            if (mouseX >= 6 && mouseX < panelX - 6 && mouseY >= row.y && mouseY < row.y + ROW
                    || row.control.isFocused() || row.reset.isFocused()) {
                inspected = row.option.key;
            }
        }
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
    //?} else {
    /*@Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (rebuild) {
            rebuild = false;
            rebuildWidgets();
        }
        updateControls();
        for (Row row : rows) {
            if (mouseX >= 6 && mouseX < panelX - 6 && mouseY >= row.y && mouseY < row.y + ROW
                    || row.control.isFocused() || row.reset.isFocused()) {
                inspected = row.option.key;
            }
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
    *///?}
        Canvas c = Canvas.of(g, font, Theme.DARK);
        for (Row row : rows) {
            boolean focused = Objects.equals(inspected, row.option.key);
            SteelframePaint.fill(g, 6, row.y, barRight, row.y + 22, focused ? 0x99000000 : 0x66000000);
            if (focused && editable(row.option)) SteelframePaint.fill(g, 6, row.y, 8, row.y + 22, accent);
            if (errors.containsKey(row.option.key)) {
                SteelframePaint.fill(g, row.control.getX() - 1, row.y + 1, row.control.getX() + row.control.getWidth() + 1,
                        row.y + 22, 0xFF8B3333);
            }
            c.scrollingText(name(row.option).getString(), 14, row.y + 7, Math.max(1, row.control.getX() - 20),
                    editable(row.option) ? ConfigWidgets.TEXT : ConfigWidgets.MUTED);
        }
        SteelframePaint.fill(g, panelX, contentTop, panelX + panelWidth, height - 6, 0xB4101014);
        SteelframePaint.fill(g, panelX, contentTop, panelX + panelWidth, contentTop + 1, accent);
        Option selected = inTab().stream().filter(option -> option.key.equals(inspected)).findFirst().orElse(null);
        int y = contentTop + 8;
        Component intro = Language.getInstance().has("config." + modId + ".intro") ? Component.translatable("config." + modId + ".intro")
                : Component.empty();
        y = paragraph(g, selected == null ? title : name(selected), y, accent);
        y = paragraph(g, selected == null ? intro : description(selected), y + 4, ConfigWidgets.TEXT);
        if (selected != null) {
            y = paragraph(g, t("default_value", fallbackText(selected.fallback)), y + 6, ConfigWidgets.MUTED);
            Component reason = lockReason(selected);
            if (reason != null) y = paragraph(g, reason, y + 4, accent);
            String error = errors.get(selected.key);
            if (error != null) y = paragraph(g, Component.literal(error), y + 4, ConfigWidgets.ERROR);
            preview(c, selected.key, y + 8);
        }
        if (!saveError.getString().isEmpty()) paragraph(g, saveError, contentTop + 8, ConfigWidgets.ERROR);
        List<Option> current = inTab();
        if (current.size() > visibleRows) {
            int track = visibleRows * ROW, thumb = Math.max(12, track * visibleRows / current.size());
            int top = contentTop + (track - thumb) * scroll / Math.max(1, current.size() - visibleRows);
            SteelframePaint.fill(g, panelX - 9, top, panelX - 7, top + thumb, 0xFFBFBFBF);
        }
    }

    private static String fallbackText(Object fallback) {
        if (fallback instanceof Boolean on) return I18n.get(on ? "options.on" : "options.off");
        return String.valueOf(fallback);
    }

    //? if >=26.1 {
    private int paragraph(GuiGraphicsExtractor g, Component value, int y, int color) {
    //?} else {
    /*private int paragraph(GuiGraphics g, Component value, int y, int color) {
    *///?}
        for (var line : font.split(value, panelWidth - 16)) {
            if (y + 9 > height - 60) break;
            SteelframePaint.text(g, font, line, panelX + 8, y, color, false);
            y += 10;
        }
        return y;
    }

    /** The option's picture: drawn at half its size (sharp at GUI scale 2), shrunk to fit, hidden when too small. */
    private void preview(Canvas c, String key, int y) {
        String language = minecraft.getLanguageManager().getSelected();
        Preview preview = null;
        DynamicPreview dynamic = dynamicPreviews.get(key);
        if (dynamic != null) {
            String texture = dynamic.texture.apply(draft.get(key), language);
            if (texture != null) preview = new Preview(steelframe.impl.Ids.parse(texture), dynamic.width, dynamic.height);
        }
        if (preview == null) preview = localizedPreviews.getOrDefault(language, Map.of()).get(key);
        if (preview == null) preview = previews.get(key);
        if (preview == null) return;
        int w = Math.min(Math.min(PREVIEW_MAX, preview.width / 2), panelWidth - 16);
        int h = w * preview.height / preview.width, room = height - 57 - y;
        if (room < 40) return;
        if (h > room) {
            h = room;
            w = h * preview.width / preview.height;
        }
        int x = panelX + (panelWidth - w) / 2;
        c.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF3C5A60);
        c.texture(preview.texture, x, y, w, h, 0, 0, preview.width, preview.height, preview.width, preview.height, 0xFFFFFFFF);
    }

    // ---- input and saving --------------------------------------------------------------------------------------------

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (x < panelX && y >= contentTop && vertical != 0) {
            scroll -= (int) Math.signum(vertical);
            rebuild = true;
            return true;
        }
        return super.mouseScrolled(x, y, horizontal, vertical);
    }

    @SuppressWarnings("unchecked")
    private void saveAndClose() {
        if (options.stream().anyMatch(option -> editable(option) && errors.containsKey(option.key))) {
            saveError = t("invalid_value");
            return;
        }
        List<Runnable> client = new ArrayList<>(), server = new ArrayList<>();
        Map<String, Object> clientChanges = new LinkedHashMap<>(), serverChanges = new LinkedHashMap<>();
        Set<ModConfigSpec> clientSpecs = new LinkedHashSet<>(), serverSpecs = new LinkedHashSet<>();
        try {
            for (Option option : options) {
                if (!editable(option) || !changed(option)) continue;
                Object value = checked(option);
                if (option.setter != null) {
                    client.add(() -> option.setter.accept(value));
                } else if (customSave != null) {
                    (option.server ? serverChanges : clientChanges).put(option.key, value);
                } else if (option.server) {
                    server.add(() -> ((ModConfigSpec.ConfigValue<Object>) option.value).set(value));
                    serverSpecs.add(option.spec);
                } else {
                    client.add(() -> ((ModConfigSpec.ConfigValue<Object>) option.value).set(value));
                    clientSpecs.add(option.spec);
                }
            }
            if (!clientChanges.isEmpty()) customSave.accept(false, Map.copyOf(clientChanges));
            client.forEach(Runnable::run);
            clientSpecs.forEach(ModConfigSpec::save);
            for (Option option : options) {
                if (!option.server && editable(option) && changed(option)) opened.put(option.key, checked(option));
            }
            if (server.isEmpty() && serverChanges.isEmpty()) {
                onClose();
                return;
            }
            var localServer = minecraft.getSingleplayerServer();
            if (localServer == null) throw new IllegalStateException("Server options are read-only");
            saving = true;
            localServer.execute(() -> {
                try {
                    if (!serverChanges.isEmpty()) customSave.accept(true, Map.copyOf(serverChanges));
                    server.forEach(Runnable::run);
                    serverSpecs.forEach(ModConfigSpec::save);
                    minecraft.execute(() -> {
                        saving = false;
                        onClose();
                    });
                } catch (RuntimeException error) {
                    SteelframeMod.LOGGER.error("Could not save the server configuration of {}", modId, error);
                    minecraft.execute(() -> {
                        saving = false;
                        saveError = t("save_failed");
                    });
                }
            });
        } catch (RuntimeException error) {
            SteelframeMod.LOGGER.error("Could not save the configuration of {}", modId, error);
            saveError = t("save_failed");
        }
    }

    @Override
    public void onClose() {
        if (!saving) ClientScreens.set(parent);
    }

    /** Describes a configuration screen: its tabs, options, pictures and read-only options. */
    public static final class Builder {
        private final Screen parent;
        private final String modId;
        @Nullable
        private Component title;
        private int accent = 0x6FD9E8;
        private final List<String> tabs = new ArrayList<>();
        private final List<Option> options = new ArrayList<>();
        private final Map<String, Preview> previews = new HashMap<>();
        private final Map<String, Map<String, Preview>> localizedPreviews = new HashMap<>();
        private final Map<String, DynamicPreview> dynamicPreviews = new HashMap<>();
        private final Map<String, Function<String, Object>> parsers = new HashMap<>();
        private final Map<String, Predicate<List<String>>> listChecks = new HashMap<>();
        private Function<String, @Nullable Component> readOnly = key -> null;
        private Predicate<String> editableOption = key -> true;
        private Supplier<Map<String, Object>> values = Map::of;
        @Nullable private BiConsumer<Boolean, Map<String, Object>> customSave;

        private Builder(Screen parent, String modId) {
            this.parent = parent;
            this.modId = modId;
        }

        /** The title; {@code config.<modid>.title} by default. */
        public Builder title(Component value) {
            title = value;
            return this;
        }

        /** The accent of the screen ({@code 0xRRGGBB}): the chosen tab, the focused row, the headings. */
        public Builder accent(int rgb) {
            accent = rgb & 0xFFFFFF;
            return this;
        }

        private int tabIndex(String id) {
            int index = tabs.indexOf(id);
            if (index >= 0) return index;
            tabs.add(id);
            return tabs.size() - 1;
        }

        /**
         * Adds the options of {@code spec} to the tab {@code id} (created on first use), in the order of the spec.
         *
         * @param spec     the config spec
         * @param server   whether it is a server (or common) config: editable only in a single-player world
         * @param sections only the options under these top-level sections; none means every option of the spec
         */
        public Builder tab(String id, ModConfigSpec spec, boolean server, String... sections) {
            int index = tabIndex(id);
            Set<String> wanted = Set.of(sections);
            collect(spec, spec.getValues(), server, index, key -> wanted.isEmpty() || wanted.contains(key));
            return this;
        }

        /** Adds options outside the named top-level sections, including root options. */
        public Builder tabRemaining(String id, ModConfigSpec spec, boolean server, String... excludedSections) {
            Set<String> excluded = Set.of(excludedSections);
            collect(spec, spec.getValues(), server, tabIndex(id), key -> !excluded.contains(key));
            return this;
        }

        private void collect(ModConfigSpec spec, UnmodifiableConfig level, boolean server, int index, Predicate<String> wanted) {
            for (Object entry : level.valueMap().values()) {
                if (entry instanceof UnmodifiableConfig child) {
                    collect(spec, child, server, index, wanted);
                } else if (entry instanceof ModConfigSpec.ConfigValue<?> value) {
                    List<String> path = value.getPath();
                    if (!wanted.test(path.getFirst())) continue;
                    options.add(new Option(String.join(".", path), index, value, spec, server, value.getDefault(),
                            null, null, null));
                }
            }
        }

        /**
         * An on/off option the mod keeps itself (a device setting, not in a config file), saved through {@code set}
         * on Done. Its name and description use the option key {@code key}.
         */
        public Builder toggle(String tab, String key, boolean fallback, BooleanSupplier get, Consumer<Boolean> set) {
            options.add(new Option(key, tabIndex(tab), null, null, false, fallback, get::getAsBoolean,
                    value -> set.accept((Boolean) value), null));
            return this;
        }

        /**
         * A choice among {@code choices} that the mod keeps itself, shown as a button that moves to the next choice on
         * each click, saved through {@code set} on Done. Each choice is named by {@code config.<modid>.choice.<value>}
         * (the value itself without a translation). Reset, Defaults and Undo work as for every option.
         *
         * @param fallback the default choice, one of {@code choices}
         */
        public Builder choice(String tab, String key, String fallback, List<String> choices, Supplier<String> get,
                              Consumer<String> set) {
            if (choices.isEmpty()) throw new IllegalArgumentException("A choice option needs at least one choice: " + key);
            if (!choices.contains(fallback)) throw new IllegalArgumentException("The default of " + key + " is not a choice: " + fallback);
            List<String> values = List.copyOf(choices);
            options.add(new Option(key, tabIndex(tab), null, null, false, fallback, () -> {
                String now = get.get();
                return values.contains(now) ? now : fallback;
            }, value -> set.accept((String) value), values));
            return this;
        }

        /**
         * A text option the mod keeps itself, shown as a text field and saved through {@code set} on Done. A
         * {@link #validator} for {@code key} checks it while the player types, with the error shown in the screen; the
         * value saved is the text (or what the validator returns, as text). Reset, Defaults and Undo work as for every
         * option.
         */
        public Builder string(String tab, String key, String fallback, Supplier<String> get, Consumer<String> set) {
            options.add(new Option(key, tabIndex(tab), null, null, false, fallback, () -> get.get(),
                    value -> set.accept(String.valueOf(value)), null));
            return this;
        }

        /**
         * A picture of the option's effect that follows the value being edited: {@code texture} receives the option's
         * draft value (as edited, before Done: a {@code Boolean} for a switch, the {@code String} of a choice or text,
         * the spec's own type otherwise) and returns the picture as {@code "namespace:path"}, or null for none. Fixed
         * pictures of the same key ({@link #previewFor}, {@code preview}) are used when it returns null.
         */
        public Builder preview(String key, Function<Object, @Nullable String> texture, int width, int height) {
            return previewWhen(key, (value, language) -> texture.apply(value), width, height);
        }

        /**
         * As {@link #preview(String, Function, int, int)}, with the game's language code (such as {@code "pt_br"}) as the
         * second argument, for pictures with text in them.
         */
        public Builder previewWhen(String key, BiFunction<Object, String, @Nullable String> texture, int width, int height) {
            dynamicPreviews.put(key, new DynamicPreview(texture, width, height));
            return this;
        }

        /**
         * A picture of the option's effect, shown under its description: {@code width}×{@code height} is the size of
         * the image file, drawn at half size (so it is sharp at GUI scale 2) and shrunk to the panel when needed.
         */
        //? if >=26.1 {
        public Builder preview(String key, Identifier texture, int width, int height) {
        //?} else {
        /*public Builder preview(String key, ResourceLocation texture, int width, int height) {
        *///?}
            previews.put(key, new Preview(texture, width, height));
            return this;
        }

        /**
         * A picture of the option's effect from the texture {@code "namespace:path"}, as the other {@code preview}.
         * The same call works on every supported Minecraft version.
         *
         * @throws IllegalArgumentException when {@code texture} is not a valid {@code "namespace:path"}
         */
        public Builder preview(String key, String texture, int width, int height) {
            previews.put(key, new Preview(steelframe.impl.Ids.parse(texture), width, height));
            return this;
        }

        /** Options shown but locked (set by a script or a pack), with the reason in their tooltip and description. */
        public Builder readOnly(Predicate<String> keys, Component reason) {
            return readOnly(key -> keys.test(key) ? reason : null);
        }

        /** Supplies the current lock reason for an option, or null when there is no custom lock. */
        public Builder readOnly(Function<String, @Nullable Component> reason) {
            readOnly = reason;
            return this;
        }

        /** Further limits which options can be edited, in addition to the config-side and read-only checks. */
        public Builder editable(Predicate<String> rule) {
            editableOption = rule;
            return this;
        }

        /** Supplies effective values when this screen is created. Omitted keys use their usual values. */
        public Builder values(Supplier<Map<String, Object>> effective) {
            values = effective;
            return this;
        }

        /** Parses and validates this text field. Throw IllegalArgumentException with the error shown in the screen. */
        public Builder validator(String key, Function<String, Object> parser) {
            parsers.put(key, parser);
            return this;
        }

        /**
         * Checks the entries of a list option when its editor's Done is pressed, instead of the spec's own test. A
         * refused list keeps the editor open with an error, so the player can correct it.
         */
        public Builder listValidator(String key, Predicate<List<String>> valid) {
            listChecks.put(key, valid);
            return this;
        }

        /** Replaces spec writes. Called per changed side; server changes run on the integrated server thread. */
        public Builder onSave(BiConsumer<Boolean, Map<String, Object>> save) {
            customSave = save;
            return this;
        }

        /** Adds a localized preview. Falls back to the regular preview for other languages. */
        //? if >=26.1 {
        public Builder previewFor(String language, String key, Identifier texture, int width, int height) {
        //?} else {
        /*public Builder previewFor(String language, String key, ResourceLocation texture, int width, int height) {
        *///?}
            localizedPreviews.computeIfAbsent(language, unused -> new HashMap<>())
                    .put(key, new Preview(texture, width, height));
            return this;
        }

        /**
         * Adds a localized preview from the texture {@code "namespace:path"}; other languages fall back to the regular
         * preview. The same call works on every supported Minecraft version.
         */
        public Builder previewFor(String language, String key, String texture, int width, int height) {
            localizedPreviews.computeIfAbsent(language, unused -> new HashMap<>())
                    .put(key, new Preview(steelframe.impl.Ids.parse(texture), width, height));
            return this;
        }

        /** The screen. */
        public ConfigScreen build() {
            return new ConfigScreen(parent, this);
        }
    }
}
