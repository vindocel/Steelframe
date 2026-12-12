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
- `.preview(key, texture, width, height)`: a picture of the option's effect under its description, drawn at half the
  image size (sharp at GUI scale 2) and shrunk to the panel.
- `.readOnly(keys, reason)`: options locked by a script or a pack, shown with the reason.
