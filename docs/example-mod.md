# The example mod

The repository holds a small mod that uses the library the way your mod would: `src/example`, mod id
`steelframe_example`. It is built and run from the repository but never released; read it next to these pages.

```
./gradlew :26.1.2:runExampleClient
```

starts the game with the library and the example mod (`:26.3:runExampleClient` for the other version). Find the
**Example Machine** in the Functional Blocks tab of the creative inventory, place it and right-click it.

![The Example Machine](images/example-machine.png)

## What it shows

| File | What to look at |
| --- | --- |
| `SteelframeExample` | Ordinary NeoForge registration: block, item, block entity, menu. Nothing library-specific. |
| `ExampleMachineBlockEntity` | The machine's state on the server (running, energy, mode, color), saved with the world, synced through a `ContainerData`, changed by menu buttons. |
| `ExampleMachineMenu` | The menu: the player's inventory in panel coordinates, the synced values as getters, `clickMenuButton`. |
| `client/ExampleClient` | Registers the screen with `RegisterMenuScreensEvent`, as for any container screen. |
| `ExampleConfig`, `client/ExampleClient` | NeoForge client and server specs with an exact long field, side-aware custom saving, and a preview with an English fallback. Enable the client override preview and reopen the configuration to see an effective server value with its own lock reason. |
| `client/ExampleGuide` | The example guide book: three chapters with references, a recipe, notes, items and a table; the `example_guide` item opens it. |
| `client/ExampleMachineScreen` | The whole screen in one `build` method: a switch, a mode cycle, the energy bar and a button bound to the menu; a statistics tab; a color tab with a palette and the color picker that recolors the screen. |

The pattern to copy: every component reads the menu through a `Bind`, and every change goes to the server as a menu
button.

```java
Bind<Boolean> running = Bind.of(menu::running, value -> press(ExampleMachineBlockEntity.TOGGLE));
Bind<Integer> color = Bind.of(menu::color, value -> press(ExampleMachineBlockEntity.COLOR_BUTTON | value));

screen.theme(() -> Theme.LIGHT.withAccent(menu.color()))
      .home(p -> p.add(Toggle.of(running), 112, 18))
      .tab(Tab.left(Icons.SETTINGS, t("tab.color")).opens(
              Window.of("example.color", t("tab.color"), 232, 46).content(p -> {
                  p.add(ColorSwatches.of(color), 6, 6);
                  p.add(ColorPicker.button(p, "example.picker", color).label(t("customize")).size(86, 17), 140, 14);
              })));
```

where `press` sends the button to the server:

```java
Minecraft.getInstance().gameMode.handleInventoryButtonClick(menu.containerId, id);
```
