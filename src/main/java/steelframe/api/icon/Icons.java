package steelframe.api.icon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import steelframe.api.Steelframe;

/**
 * The icons Steelframe Lib ships: flat, one-color (white) pixel-art button icons on a 16, 8 or 6 pixel grid, without
 * shading, under {@code steelframe:textures/gui/icon/<grid>/<id>.png}. Widgets tint them (grey when disabled), so one
 * file serves every state. A mod's own pictures and illustrated icons are made with {@link Icon#mod}.
 * The list follows {@code CATALOGUE-ICONS.csv} of the library's design.
 */
public final class Icons {

    private static final List<Icon> ALL = new ArrayList<>();

    /** Area, 16×16. */
    public static final Icon AREA = library("16/area", 16);
    /** Arrow left, 16×16. */
    public static final Icon ARROW_LEFT_16 = library("16/arrow_left", 16);
    /** Arrow right, 16×16. */
    public static final Icon ARROW_RIGHT_16 = library("16/arrow_right", 16);
    /** Bell, 16×16. */
    public static final Icon BELL = library("16/bell", 16);
    /** Check, 16×16. */
    public static final Icon CHECK_16 = library("16/check", 16);
    /** Clear sides, 16×16. */
    public static final Icon CLEAR_SIDES = library("16/clear_sides", 16);
    /** Clock, 16×16. */
    public static final Icon CLOCK = library("16/clock", 16);
    /** Connections, 16×16. */
    public static final Icon CONNECTIONS = library("16/connections", 16);
    /** Copy, 16×16. */
    public static final Icon COPY_16 = library("16/copy", 16);
    /** Create, 16×16. */
    public static final Icon CREATE = library("16/create", 16);
    /** Cross, 16×16. */
    public static final Icon CROSS = library("16/cross", 16);
    /** Crown, 16×16. */
    public static final Icon CROWN = library("16/crown", 16);
    /** Document, 16×16. */
    public static final Icon DOCUMENT = library("16/document", 16);
    /** Download, 16×16. */
    public static final Icon DOWNLOAD = library("16/download", 16);
    /** Energy, 16×16. */
    public static final Icon ENERGY = library("16/energy", 16);
    /** Eye, 16×16. */
    public static final Icon EYE = library("16/eye", 16);
    /** Eye off, 16×16. */
    public static final Icon EYE_OFF = library("16/eye_off", 16);
    /** Filter, 16×16. */
    public static final Icon FILTER = library("16/filter", 16);
    /** Fluids, 16×16. */
    public static final Icon FLUIDS = library("16/fluids", 16);
    /** Folder, 16×16. */
    public static final Icon FOLDER = library("16/folder", 16);
    /** Grid, 16×16. */
    public static final Icon GRID = library("16/grid", 16);
    /** Help, 16×16. */
    public static final Icon HELP = library("16/help", 16);
    /** Home, 16×16. */
    public static final Icon HOME = library("16/home", 16);
    /** Info, 16×16. */
    public static final Icon INFO_16 = library("16/info", 16);
    /** Items, 16×16. */
    public static final Icon ITEMS = library("16/items", 16);
    /** Key, 16×16. */
    public static final Icon KEY_16 = library("16/key", 16);
    /** List select, 16×16. */
    public static final Icon LIST_SELECT = library("16/list_select", 16);
    /** Machines, 16×16. */
    public static final Icon MACHINES = library("16/machines", 16);
    /** Members, 16×16. */
    public static final Icon MEMBERS = library("16/members", 16);
    /** Menu, 16×16. */
    public static final Icon MENU_16 = library("16/menu", 16);
    /** More, 16×16. */
    public static final Icon MORE_16 = library("16/more", 16);
    /** Pause, 16×16. */
    public static final Icon PAUSE_16 = library("16/pause", 16);
    /** Pin, 16×16. */
    public static final Icon PIN_16 = library("16/pin", 16);
    /** Play, 16×16. */
    public static final Icon PLAY_16 = library("16/play", 16);
    /** Power off, 16×16. */
    public static final Icon POWER_OFF = library("16/power_off", 16);
    /** Power on, 16×16. */
    public static final Icon POWER_ON = library("16/power_on", 16);
    /** Redo, 16×16. */
    public static final Icon REDO = library("16/redo", 16);
    /** Redstone above, 16×16. */
    public static final Icon REDSTONE_ABOVE = library("16/redstone_above", 16);
    /** Redstone below, 16×16. */
    public static final Icon REDSTONE_BELOW = library("16/redstone_below", 16);
    /** Redstone disabled, 16×16. */
    public static final Icon REDSTONE_DISABLED = library("16/redstone_disabled", 16);
    /** Redstone ignore, 16×16. */
    public static final Icon REDSTONE_IGNORE = library("16/redstone_ignore", 16);
    /** Redstone with signal, 16×16. */
    public static final Icon REDSTONE_WITH_SIGNAL = library("16/redstone_with_signal", 16);
    /** Redstone without signal, 16×16. */
    public static final Icon REDSTONE_WITHOUT_SIGNAL = library("16/redstone_without_signal", 16);
    /** Refresh, 16×16. */
    public static final Icon REFRESH_16 = library("16/refresh", 16);
    /** Save, 16×16. */
    public static final Icon SAVE = library("16/save", 16);
    /** Search, 16×16. */
    public static final Icon SEARCH_16 = library("16/search", 16);
    /** Settings, 16×16. */
    public static final Icon SETTINGS = library("16/settings", 16);
    /**
     * Settings, compact: an eight-tooth gear drawn in 12×12, so a compact 18×18 tab button keeps a pixel of fill around
     * it, 16×16. An optional alternative to {@link #SETTINGS} for compact tabs.
     */
    public static final Icon SETTINGS_COMPACT = library("16/settings_compact", 16);
    /**
     * Settings, large: an eight-tooth gear that fills the 14×14 drawing area of a 20×20 tab button, 16×16. An optional
     * alternative to {@link #SETTINGS} for screens whose other tab icons use the whole area.
     */
    public static final Icon SETTINGS_LARGE = library("16/settings_large", 16);
    /** Settings sliders, 16×16. */
    public static final Icon SETTINGS_SLIDERS = library("16/settings_sliders", 16);
    /** Shield, 16×16. */
    public static final Icon SHIELD = library("16/shield", 16);
    /** Side config, 16×16. */
    public static final Icon SIDE_CONFIG = library("16/side_config", 16);
    /**
     * Side config, compact: an unfolded cube with a solid centre face, drawn in 11×11 for compact 18×18 tab buttons,
     * 16×16. An optional alternative to {@link #SIDE_CONFIG} for compact tabs.
     */
    public static final Icon SIDE_CONFIG_COMPACT = library("16/side_config_compact", 16);
    /**
     * Side config, large: an unfolded cube of six faces with a solid front face, filling the 14×14 drawing area of a
     * 20×20 tab button, 16×16. An optional alternative to {@link #SIDE_CONFIG} for screens whose other tab icons use
     * the whole area.
     */
    public static final Icon SIDE_CONFIG_LARGE = library("16/side_config_large", 16);
    /** Slot background: boots outline, drawn behind an empty slot (not a button icon), 16×16. */
    public static final Icon SLOT_BOOTS = library("16/slot_boots", 16);
    /** Slot background: chestplate outline, drawn behind an empty slot (not a button icon), 16×16. */
    public static final Icon SLOT_CHESTPLATE = library("16/slot_chestplate", 16);
    /** Slot background: helmet outline, drawn behind an empty slot (not a button icon), 16×16. */
    public static final Icon SLOT_HELMET = library("16/slot_helmet", 16);
    /** Slot background: leggings outline, drawn behind an empty slot (not a button icon), 16×16. */
    public static final Icon SLOT_LEGGINGS = library("16/slot_leggings", 16);
    /** Slot background: shield outline, drawn behind an empty slot (not a button icon), 16×16. */
    public static final Icon SLOT_SHIELD = library("16/slot_shield", 16);
    /** Sorting, 16×16. */
    public static final Icon SORTING = library("16/sorting", 16);
    /** Star, 16×16. */
    public static final Icon STAR_16 = library("16/star", 16);
    /** Statistics, 16×16. */
    public static final Icon STATISTICS = library("16/statistics", 16);
    /**
     * Statistics, compact: a line chart on L-shaped axes drawn in 12×10 for compact 18×18 tab buttons, 16×16. An
     * optional alternative to {@link #STATISTICS} for compact tabs.
     */
    public static final Icon STATISTICS_COMPACT = library("16/statistics_compact", 16);
    /** Stop, 16×16. */
    public static final Icon STOP_16 = library("16/stop", 16);
    /** Undo, 16×16. */
    public static final Icon UNDO = library("16/undo", 16);
    /** Upgrade, 16×16. */
    public static final Icon UPGRADE = library("16/upgrade", 16);
    /** Upload, 16×16. */
    public static final Icon UPLOAD = library("16/upload", 16);
    /** Warning, 16×16. */
    public static final Icon WARNING_16 = library("16/warning", 16);
    /** Wireless, 16×16. */
    public static final Icon WIRELESS = library("16/wireless", 16);
    /** Arrow down, 8×8. */
    public static final Icon ARROW_DOWN = library("8/arrow_down", 8);
    /** Arrow left, 8×8. */
    public static final Icon ARROW_LEFT_8 = library("8/arrow_left", 8);
    /** Arrow right, 8×8. */
    public static final Icon ARROW_RIGHT_8 = library("8/arrow_right", 8);
    /** Arrow up, 8×8. */
    public static final Icon ARROW_UP = library("8/arrow_up", 8);
    /** Chevron down, 8×8. */
    public static final Icon CHEVRON_DOWN_8 = library("8/chevron_down", 8);
    /** Chevron left, 8×8. */
    public static final Icon CHEVRON_LEFT_8 = library("8/chevron_left", 8);
    /** Chevron right, 8×8. */
    public static final Icon CHEVRON_RIGHT_8 = library("8/chevron_right", 8);
    /** Chevron up, 8×8. */
    public static final Icon CHEVRON_UP_8 = library("8/chevron_up", 8);
    /** Collapse, 8×8. */
    public static final Icon COLLAPSE = library("8/collapse", 8);
    /** Confirm, 8×8. */
    public static final Icon CONFIRM = library("8/confirm", 8);
    /** Copy, 8×8. */
    public static final Icon COPY_8 = library("8/copy", 8);
    /** Disconnect, 8×8. */
    public static final Icon DISCONNECT = library("8/disconnect", 8);
    /** Edit, 8×8. */
    public static final Icon EDIT = library("8/edit", 8);
    /** Eject, 8×8. */
    public static final Icon EJECT = library("8/eject", 8);
    /** Enter, 8×8. */
    public static final Icon ENTER = library("8/enter", 8);
    /** Expand, 8×8. */
    public static final Icon EXPAND = library("8/expand", 8);
    /** Gear, 8×8. */
    public static final Icon GEAR = library("8/gear", 8);
    /** Grip, 8×8. */
    public static final Icon GRIP = library("8/grip", 8);
    /** Highlight, 8×8. */
    public static final Icon HIGHLIGHT = library("8/highlight", 8);
    /** Infinity, 8×8. */
    public static final Icon INFINITY = library("8/infinity", 8);
    /** Info, 8×8. */
    public static final Icon INFO_8 = library("8/info", 8);
    /** Key, 8×8. */
    public static final Icon KEY_8 = library("8/key", 8);
    /** Lock, 8×8. */
    public static final Icon LOCK = library("8/lock", 8);
    /** Lock open, 8×8. */
    public static final Icon LOCK_OPEN = library("8/lock_open", 8);
    /** Menu, 8×8. */
    public static final Icon MENU_8 = library("8/menu", 8);
    /** Minus, 8×8. */
    public static final Icon MINUS_8 = library("8/minus", 8);
    /** More, 8×8. */
    public static final Icon MORE_8 = library("8/more", 8);
    /** Pause, 8×8. */
    public static final Icon PAUSE_8 = library("8/pause", 8);
    /** Pin, 8×8. */
    public static final Icon PIN_8 = library("8/pin", 8);
    /** Pinned (the pin pushed in: the active state of {@link #PIN_8}), 8×8. */
    public static final Icon PINNED = library("8/pinned", 8);
    /** Play, 8×8. */
    public static final Icon PLAY_8 = library("8/play", 8);
    /** Plus, 8×8. */
    public static final Icon PLUS_8 = library("8/plus", 8);
    /** Question, 8×8. */
    public static final Icon QUESTION = library("8/question", 8);
    /** Refresh, 8×8. */
    public static final Icon REFRESH_8 = library("8/refresh", 8);
    /** Revert, 8×8. */
    public static final Icon REVERT = library("8/revert", 8);
    /** Search, 8×8. */
    public static final Icon SEARCH_8 = library("8/search", 8);
    /** Select off, 8×8. */
    public static final Icon SELECT_OFF = library("8/select_off", 8);
    /** Select on, 8×8. */
    public static final Icon SELECT_ON = library("8/select_on", 8);
    /** Star, 8×8. */
    public static final Icon STAR_8 = library("8/star", 8);
    /** Stop, 8×8. */
    public static final Icon STOP_8 = library("8/stop", 8);
    /** Trash, 8×8. */
    public static final Icon TRASH = library("8/trash", 8);
    /** User, 8×8. */
    public static final Icon USER = library("8/user", 8);
    /** Warning, 8×8. */
    public static final Icon WARNING_8 = library("8/warning", 8);
    /** Auto eject, 6×6. */
    public static final Icon AUTO_EJECT = library("6/auto_eject", 6);
    /** Auto input, 6×6. */
    public static final Icon AUTO_INPUT = library("6/auto_input", 6);
    /** Backup link, 6×6. */
    public static final Icon BACKUP_LINK = library("6/backup_link", 6);
    /** Check, 6×6. */
    public static final Icon CHECK_6 = library("6/check", 6);
    /** Chevron down, 6×6. */
    public static final Icon CHEVRON_DOWN_6 = library("6/chevron_down", 6);
    /** Chevron left, 6×6. */
    public static final Icon CHEVRON_LEFT_6 = library("6/chevron_left", 6);
    /** Chevron right, 6×6. */
    public static final Icon CHEVRON_RIGHT_6 = library("6/chevron_right", 6);
    /** Chevron up, 6×6. */
    public static final Icon CHEVRON_UP_6 = library("6/chevron_up", 6);
    /** Close, 6×6. */
    public static final Icon CLOSE = library("6/close", 6);
    /** Dot, 6×6. */
    public static final Icon DOT = library("6/dot", 6);
    /** Minus, 6×6. */
    public static final Icon MINUS_6 = library("6/minus", 6);
    /** Compact pin for a window title-bar button, on a 6×6 texture. */
    public static final Icon PIN_SMALL = library("6/pin_small", 6);
    /** Compact pushed-in pin, the active state of {@link #PIN_SMALL}. */
    public static final Icon PINNED_SMALL = library("6/pinned_small", 6);
    /** Plus, 6×6. */
    public static final Icon PLUS_6 = library("6/plus", 6);

    private Icons() {
    }

    private static Icon library(String id, int grid) {
        Icon icon = new Icon(Steelframe.id("textures/gui/icon/" + id + ".png"), grid, grid);
        ALL.add(icon);
        return icon;
    }

    /** Every library icon, in grid order. */
    public static List<Icon> all() {
        return Collections.unmodifiableList(ALL);
    }
}
