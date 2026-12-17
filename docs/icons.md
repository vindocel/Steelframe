# Icons

The library ships flat, one-color (white) pixel-art button icons on a 16, 8 or 6 pixel grid, without shading. Widgets
tint them (grey when disabled), so one file serves every state. They are drawn at native size or whole multiples,
never smoothed, and they are protected from resource packs.

```java
Button.icon(Icons.SETTINGS, this::openSettings);            // 20×20 button (16-pixel icon)
Button.icon(Icons.EDIT, () -> edit(row));                   // 14×14 action button (8-pixel icon)
Button.icon(Icons.STAR_16, this::favorite).iconColor(0xFFFFD04A); // recolored icon
canvas.icon(Icons.LOCK, x, y, 0xFFFFFFFF);                  // drawn by hand
```

## Slot backgrounds

`SLOT_HELMET`, `SLOT_CHESTPLATE`, `SLOT_LEGGINGS`, `SLOT_BOOTS` and `SLOT_SHIELD` are not button icons: they are the
grey outlines drawn behind an empty slot to show what it takes, as the game's armor slots do.
`canvas.slot(x, y, 18, 18, Icons.SLOT_HELMET)`.

## Your own icons and pictures

Illustrated icons (shaded, several colors) belong to your mod. Use them as pictures in the interface or on buttons
and tabs:

```java
Icon fuel = Icon.mod("yourmod", "textures/gui/icons/fuel.png", 15, 16).protect();
Button.icon(fuel, this::openFuel);
Tab.left(fuel, Component.translatable("tab.fuel")).opens(fuelWindow);
panel.paint(c -> c.icon(fuel, 10, 10, 0xFFFFFFFF));
```

`protect()` loads the texture straight from your jar after every resource reload.

## The library set

When the same name exists on two grids, the constant ends with the grid (`Icons.STAR_16`, `Icons.STAR_8`).

`Icons.SETTINGS_LARGE` and `Icons.SIDE_CONFIG_LARGE` are optional alternatives to `Icons.SETTINGS` and
`Icons.SIDE_CONFIG` whose drawing fills the whole 14×14 area a 20×20 tab button leaves inside its frame, so they match
tab icons that use all of it. The original icons stay as they are.

```java
Tab.left(Icons.SETTINGS_LARGE, Component.translatable("tab.settings")).opens(settings);
Tab.right(Icons.SIDE_CONFIG_LARGE, Component.translatable("tab.sides")).opens(sides);
```

`Icons.SETTINGS_COMPACT`, `Icons.SIDE_CONFIG_COMPACT` and `Icons.STATISTICS_COMPACT` are drawn in at most 12×12 for
compact 18×18 tab buttons (`TabSize.COMPACT`), which keep a pixel of fill around a 12×12 drawing. They are also
16×16 files, so they can be swapped in without other changes.

| Constant | Size | Texture |
| --- | --- | --- |
| `Icons.AREA` | 16×16 | `steelframe:textures/gui/icon/16/area.png` |
| `Icons.ARROW_LEFT_16` | 16×16 | `steelframe:textures/gui/icon/16/arrow_left.png` |
| `Icons.ARROW_RIGHT_16` | 16×16 | `steelframe:textures/gui/icon/16/arrow_right.png` |
| `Icons.BELL` | 16×16 | `steelframe:textures/gui/icon/16/bell.png` |
| `Icons.CHECK_16` | 16×16 | `steelframe:textures/gui/icon/16/check.png` |
| `Icons.CLEAR_SIDES` | 16×16 | `steelframe:textures/gui/icon/16/clear_sides.png` |
| `Icons.CLOCK` | 16×16 | `steelframe:textures/gui/icon/16/clock.png` |
| `Icons.CONNECTIONS` | 16×16 | `steelframe:textures/gui/icon/16/connections.png` |
| `Icons.COPY_16` | 16×16 | `steelframe:textures/gui/icon/16/copy.png` |
| `Icons.CREATE` | 16×16 | `steelframe:textures/gui/icon/16/create.png` |
| `Icons.CROSS` | 16×16 | `steelframe:textures/gui/icon/16/cross.png` |
| `Icons.CROWN` | 16×16 | `steelframe:textures/gui/icon/16/crown.png` |
| `Icons.DOCUMENT` | 16×16 | `steelframe:textures/gui/icon/16/document.png` |
| `Icons.DOWNLOAD` | 16×16 | `steelframe:textures/gui/icon/16/download.png` |
| `Icons.ENERGY` | 16×16 | `steelframe:textures/gui/icon/16/energy.png` |
| `Icons.EYE` | 16×16 | `steelframe:textures/gui/icon/16/eye.png` |
| `Icons.EYE_OFF` | 16×16 | `steelframe:textures/gui/icon/16/eye_off.png` |
| `Icons.FILTER` | 16×16 | `steelframe:textures/gui/icon/16/filter.png` |
| `Icons.FLUIDS` | 16×16 | `steelframe:textures/gui/icon/16/fluids.png` |
| `Icons.FOLDER` | 16×16 | `steelframe:textures/gui/icon/16/folder.png` |
| `Icons.GRID` | 16×16 | `steelframe:textures/gui/icon/16/grid.png` |
| `Icons.HELP` | 16×16 | `steelframe:textures/gui/icon/16/help.png` |
| `Icons.HOME` | 16×16 | `steelframe:textures/gui/icon/16/home.png` |
| `Icons.INFO_16` | 16×16 | `steelframe:textures/gui/icon/16/info.png` |
| `Icons.ITEMS` | 16×16 | `steelframe:textures/gui/icon/16/items.png` |
| `Icons.KEY_16` | 16×16 | `steelframe:textures/gui/icon/16/key.png` |
| `Icons.LIST_SELECT` | 16×16 | `steelframe:textures/gui/icon/16/list_select.png` |
| `Icons.MACHINES` | 16×16 | `steelframe:textures/gui/icon/16/machines.png` |
| `Icons.MEMBERS` | 16×16 | `steelframe:textures/gui/icon/16/members.png` |
| `Icons.MENU_16` | 16×16 | `steelframe:textures/gui/icon/16/menu.png` |
| `Icons.MORE_16` | 16×16 | `steelframe:textures/gui/icon/16/more.png` |
| `Icons.PAUSE_16` | 16×16 | `steelframe:textures/gui/icon/16/pause.png` |
| `Icons.PIN_16` | 16×16 | `steelframe:textures/gui/icon/16/pin.png` |
| `Icons.PLAY_16` | 16×16 | `steelframe:textures/gui/icon/16/play.png` |
| `Icons.POWER_OFF` | 16×16 | `steelframe:textures/gui/icon/16/power_off.png` |
| `Icons.POWER_ON` | 16×16 | `steelframe:textures/gui/icon/16/power_on.png` |
| `Icons.REDO` | 16×16 | `steelframe:textures/gui/icon/16/redo.png` |
| `Icons.REDSTONE_ABOVE` | 16×16 | `steelframe:textures/gui/icon/16/redstone_above.png` |
| `Icons.REDSTONE_BELOW` | 16×16 | `steelframe:textures/gui/icon/16/redstone_below.png` |
| `Icons.REDSTONE_DISABLED` | 16×16 | `steelframe:textures/gui/icon/16/redstone_disabled.png` |
| `Icons.REDSTONE_IGNORE` | 16×16 | `steelframe:textures/gui/icon/16/redstone_ignore.png` |
| `Icons.REDSTONE_WITH_SIGNAL` | 16×16 | `steelframe:textures/gui/icon/16/redstone_with_signal.png` |
| `Icons.REDSTONE_WITHOUT_SIGNAL` | 16×16 | `steelframe:textures/gui/icon/16/redstone_without_signal.png` |
| `Icons.REFRESH_16` | 16×16 | `steelframe:textures/gui/icon/16/refresh.png` |
| `Icons.SAVE` | 16×16 | `steelframe:textures/gui/icon/16/save.png` |
| `Icons.SEARCH_16` | 16×16 | `steelframe:textures/gui/icon/16/search.png` |
| `Icons.SETTINGS` | 16×16 | `steelframe:textures/gui/icon/16/settings.png` |
| `Icons.SETTINGS_COMPACT` | 16×16 | `steelframe:textures/gui/icon/16/settings_compact.png` |
| `Icons.SETTINGS_LARGE` | 16×16 | `steelframe:textures/gui/icon/16/settings_large.png` |
| `Icons.SETTINGS_SLIDERS` | 16×16 | `steelframe:textures/gui/icon/16/settings_sliders.png` |
| `Icons.SHIELD` | 16×16 | `steelframe:textures/gui/icon/16/shield.png` |
| `Icons.SIDE_CONFIG` | 16×16 | `steelframe:textures/gui/icon/16/side_config.png` |
| `Icons.SIDE_CONFIG_COMPACT` | 16×16 | `steelframe:textures/gui/icon/16/side_config_compact.png` |
| `Icons.SIDE_CONFIG_LARGE` | 16×16 | `steelframe:textures/gui/icon/16/side_config_large.png` |
| `Icons.SLOT_BOOTS` | 16×16 | `steelframe:textures/gui/icon/16/slot_boots.png` |
| `Icons.SLOT_CHESTPLATE` | 16×16 | `steelframe:textures/gui/icon/16/slot_chestplate.png` |
| `Icons.SLOT_HELMET` | 16×16 | `steelframe:textures/gui/icon/16/slot_helmet.png` |
| `Icons.SLOT_LEGGINGS` | 16×16 | `steelframe:textures/gui/icon/16/slot_leggings.png` |
| `Icons.SLOT_SHIELD` | 16×16 | `steelframe:textures/gui/icon/16/slot_shield.png` |
| `Icons.SORTING` | 16×16 | `steelframe:textures/gui/icon/16/sorting.png` |
| `Icons.STAR_16` | 16×16 | `steelframe:textures/gui/icon/16/star.png` |
| `Icons.STATISTICS` | 16×16 | `steelframe:textures/gui/icon/16/statistics.png` |
| `Icons.STATISTICS_COMPACT` | 16×16 | `steelframe:textures/gui/icon/16/statistics_compact.png` |
| `Icons.STOP_16` | 16×16 | `steelframe:textures/gui/icon/16/stop.png` |
| `Icons.UNDO` | 16×16 | `steelframe:textures/gui/icon/16/undo.png` |
| `Icons.UPGRADE` | 16×16 | `steelframe:textures/gui/icon/16/upgrade.png` |
| `Icons.UPLOAD` | 16×16 | `steelframe:textures/gui/icon/16/upload.png` |
| `Icons.WARNING_16` | 16×16 | `steelframe:textures/gui/icon/16/warning.png` |
| `Icons.WIRELESS` | 16×16 | `steelframe:textures/gui/icon/16/wireless.png` |
| `Icons.ARROW_DOWN` | 8×8 | `steelframe:textures/gui/icon/8/arrow_down.png` |
| `Icons.ARROW_LEFT_8` | 8×8 | `steelframe:textures/gui/icon/8/arrow_left.png` |
| `Icons.ARROW_RIGHT_8` | 8×8 | `steelframe:textures/gui/icon/8/arrow_right.png` |
| `Icons.ARROW_UP` | 8×8 | `steelframe:textures/gui/icon/8/arrow_up.png` |
| `Icons.CHEVRON_DOWN_8` | 8×8 | `steelframe:textures/gui/icon/8/chevron_down.png` |
| `Icons.CHEVRON_LEFT_8` | 8×8 | `steelframe:textures/gui/icon/8/chevron_left.png` |
| `Icons.CHEVRON_RIGHT_8` | 8×8 | `steelframe:textures/gui/icon/8/chevron_right.png` |
| `Icons.CHEVRON_UP_8` | 8×8 | `steelframe:textures/gui/icon/8/chevron_up.png` |
| `Icons.COLLAPSE` | 8×8 | `steelframe:textures/gui/icon/8/collapse.png` |
| `Icons.CONFIRM` | 8×8 | `steelframe:textures/gui/icon/8/confirm.png` |
| `Icons.COPY_8` | 8×8 | `steelframe:textures/gui/icon/8/copy.png` |
| `Icons.DISCONNECT` | 8×8 | `steelframe:textures/gui/icon/8/disconnect.png` |
| `Icons.EDIT` | 8×8 | `steelframe:textures/gui/icon/8/edit.png` |
| `Icons.EJECT` | 8×8 | `steelframe:textures/gui/icon/8/eject.png` |
| `Icons.ENTER` | 8×8 | `steelframe:textures/gui/icon/8/enter.png` |
| `Icons.EXPAND` | 8×8 | `steelframe:textures/gui/icon/8/expand.png` |
| `Icons.GEAR` | 8×8 | `steelframe:textures/gui/icon/8/gear.png` |
| `Icons.GRIP` | 8×8 | `steelframe:textures/gui/icon/8/grip.png` |
| `Icons.HIGHLIGHT` | 8×8 | `steelframe:textures/gui/icon/8/highlight.png` |
| `Icons.INFINITY` | 8×8 | `steelframe:textures/gui/icon/8/infinity.png` |
| `Icons.INFO_8` | 8×8 | `steelframe:textures/gui/icon/8/info.png` |
| `Icons.KEY_8` | 8×8 | `steelframe:textures/gui/icon/8/key.png` |
| `Icons.LOCK` | 8×8 | `steelframe:textures/gui/icon/8/lock.png` |
| `Icons.LOCK_OPEN` | 8×8 | `steelframe:textures/gui/icon/8/lock_open.png` |
| `Icons.MENU_8` | 8×8 | `steelframe:textures/gui/icon/8/menu.png` |
| `Icons.MINUS_8` | 8×8 | `steelframe:textures/gui/icon/8/minus.png` |
| `Icons.MORE_8` | 8×8 | `steelframe:textures/gui/icon/8/more.png` |
| `Icons.PAUSE_8` | 8×8 | `steelframe:textures/gui/icon/8/pause.png` |
| `Icons.PIN_8` | 8×8 | `steelframe:textures/gui/icon/8/pin.png` |
| `Icons.PINNED` | 8×8 | `steelframe:textures/gui/icon/8/pinned.png` |
| `Icons.PIN_SMALL` | 6×6 | `steelframe:textures/gui/icon/6/pin_small.png` |
| `Icons.PINNED_SMALL` | 6×6 | `steelframe:textures/gui/icon/6/pinned_small.png` |
| `Icons.PLAY_8` | 8×8 | `steelframe:textures/gui/icon/8/play.png` |
| `Icons.PLUS_8` | 8×8 | `steelframe:textures/gui/icon/8/plus.png` |
| `Icons.QUESTION` | 8×8 | `steelframe:textures/gui/icon/8/question.png` |
| `Icons.REFRESH_8` | 8×8 | `steelframe:textures/gui/icon/8/refresh.png` |
| `Icons.REVERT` | 8×8 | `steelframe:textures/gui/icon/8/revert.png` |
| `Icons.SEARCH_8` | 8×8 | `steelframe:textures/gui/icon/8/search.png` |
| `Icons.SELECT_OFF` | 8×8 | `steelframe:textures/gui/icon/8/select_off.png` |
| `Icons.SELECT_ON` | 8×8 | `steelframe:textures/gui/icon/8/select_on.png` |
| `Icons.STAR_8` | 8×8 | `steelframe:textures/gui/icon/8/star.png` |
| `Icons.STOP_8` | 8×8 | `steelframe:textures/gui/icon/8/stop.png` |
| `Icons.TRASH` | 8×8 | `steelframe:textures/gui/icon/8/trash.png` |
| `Icons.USER` | 8×8 | `steelframe:textures/gui/icon/8/user.png` |
| `Icons.WARNING_8` | 8×8 | `steelframe:textures/gui/icon/8/warning.png` |
| `Icons.AUTO_EJECT` | 6×6 | `steelframe:textures/gui/icon/6/auto_eject.png` |
| `Icons.AUTO_INPUT` | 6×6 | `steelframe:textures/gui/icon/6/auto_input.png` |
| `Icons.BACKUP_LINK` | 6×6 | `steelframe:textures/gui/icon/6/backup_link.png` |
| `Icons.CHECK_6` | 6×6 | `steelframe:textures/gui/icon/6/check.png` |
| `Icons.CHEVRON_DOWN_6` | 6×6 | `steelframe:textures/gui/icon/6/chevron_down.png` |
| `Icons.CHEVRON_LEFT_6` | 6×6 | `steelframe:textures/gui/icon/6/chevron_left.png` |
| `Icons.CHEVRON_RIGHT_6` | 6×6 | `steelframe:textures/gui/icon/6/chevron_right.png` |
| `Icons.CHEVRON_UP_6` | 6×6 | `steelframe:textures/gui/icon/6/chevron_up.png` |
| `Icons.CLOSE` | 6×6 | `steelframe:textures/gui/icon/6/close.png` |
| `Icons.DOT` | 6×6 | `steelframe:textures/gui/icon/6/dot.png` |
| `Icons.MINUS_6` | 6×6 | `steelframe:textures/gui/icon/6/minus.png` |
| `Icons.PLUS_6` | 6×6 | `steelframe:textures/gui/icon/6/plus.png` |
