# Configuration screen

`ConfigScreen` builds the configuration screen of the author's mods from your `ModConfigSpec`s: one tab per group of
options, one row per option, a side panel that explains the option under the mouse or the keyboard, Done, Defaults
and Undo. Edits stay in a draft until Done, which checks them against the spec and saves them.

![Configuration screen](images/config-machine.png)

## Register it

In your client entry point:

```java
container.registerExtensionPoint(IConfigScreenFactory.class, ConfigScreen.factory("yourmod", screen -> screen
        .accent(0x3FA7D6)
        .tab("client", YourConfig.CLIENT_SPEC, false)               // every option of the client spec
        .tab("machines", YourConfig.SERVER_SPEC, true, "machines")  // the options under [machines]
        .tab("world", YourConfig.SERVER_SPEC, true, "worldgen")));
```

The Config button of your mod in the mod list now opens it. `ConfigScreen.builder(parent, "yourmod")...build()`
makes one to open from your own screens.

## Controls

| Value in the spec | Control |
| --- | --- |
| `define(name, boolean)` | on/off switch |
| `defineInRange`, numbers, text | a field; a value the spec refuses (out of range, not a number) is marked red and Done stays off |
| `defineEnum` | a button that cycles the choices |
| `defineList`, `defineListAllowEmpty` | a button that opens a list editor, one field per entry |

Every row has a reset button (back to the spec's default). Defaults and Undo apply to the open tab.
Escape discards the draft. The option sidebar shows the default alongside the description. Scroll long tabs with the
wheel or scrollbar.

**Server options** (a `SERVER` config, `SYNCED` on 26.3) can be changed only in a single-player world: they are
saved on the world's server thread. On a multiplayer server they are shown read-only with the reason.

## Texts

From your language files:

| Key | Text |
| --- | --- |
| `config.<modid>.title` | the title (or `.title(Component)`) |
| `config.<modid>.intro` | the side panel when no option is chosen |
| `config.<modid>.tab.<tab>` | each tab |
| `config.<modid>.option.<path>` | each option (`<path>` is the spec path with dots: `machines.speed`); a translation key set in the spec wins |
| `config.<modid>.description.<path>` | the description in the side panel; without it, the spec's comment |

## More

- `.toggle(tab, key, default, getter, setter)`: an on/off option your mod keeps itself (a device setting), saved on
  Done.
- `.choice(tab, key, default, List.of("blue", "purple", "custom"), getter, setter)`: a choice your mod keeps itself,
  shown as a button that moves to the next choice on each click. Each choice is named by
  `config.<modid>.choice.<value>` (the value itself without a translation).
- `.string(tab, key, default, getter, setter)`: a text option your mod keeps itself. Pair it with
  `.validator(key, ...)` to check it while the player types; the error shows in the row and the side panel.
- `.preview(key, value -> "yourmod:textures/gui/config/" + value + ".png", width, height)`: a picture that follows the
  value being edited, before Done (a `Boolean` for a switch, the `String` of a choice or text, the spec's own type
  otherwise). Return null to fall back to the fixed pictures. `.previewWhen(key, (value, language) -> ..., w, h)`
  also receives the game language, for pictures with text in them.
- Choices, text options and switches kept by the mod work with the reset button, Defaults and Undo like spec options.
- `.preview(key, "yourmod:textures/gui/config/x.png", width, height)`: a picture of the option's effect under its description, drawn at half the
  image size (sharp at GUI scale 2) and shrunk to the panel.
- `.previewFor("pt_br", key, texture, width, height)` adds a variant for the current Minecraft language. Other
  languages use the regular preview.
- `.readOnly(keys, reason)`: options locked by a script or a pack, shown with the reason.
- `.readOnly(key -> reasonOrNull)`: resolve a different lock reason for each option. It is checked live for the row
  and the sidebar. A custom lock takes precedence, followed by the server-side and unavailable reasons.
- `.editable(key -> boolean)`: add a condition to the built-in loaded-config and single-player checks.
- `.values(() -> Map<String, Object>)`: supply effective values when the screen opens. Keys omitted from the map
  use their regular values. Supply each value in its option's own type.
- `.validator(key, text -> ...)`: parse and validate a specific text field using your own rules. Return the typed value
  or throw `IllegalArgumentException` with the message to show. Use `Long.parseLong(text.trim())` to keep the full
  precision of a `long`.
- `.listValidator(key, strings -> ...)`: apply a custom validation rule to the list editor's draft entries.
- `.onSave((server, changed) -> ...)`: replace spec writes for changed spec options. The map contains typed values
  and only the changed keys of that side. The client side runs on the client thread and the server side on the
  integrated server thread. Throw to keep the screen open and show the save error. Custom toggles use their own setters.
- `.tabRemaining("other", spec, true, "energy", "worldgen", "blacklist")`: include root options and the other
  top-level sections after assigning the named sections to explicit tabs.
