# Getting started

## Add the library

Steelframe Lib is a separate required dependency. Declare it in NeoForge metadata and as a required relation on
each store where you distribute your mod. The library registers shared blocks and items, so installations need
the matching JAR on both client and server.

For development, use Modrinth Maven once the beta is published. Replace `<project-id-or-slug>` with the exact
project ID or slug from the published page, and select the version number for your Minecraft target.

```kotlin
repositories {
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") }
        filter { includeGroup("maven.modrinth") }
    }
}

dependencies {
    implementation("maven.modrinth:<project-id-or-slug>:v0.1.0-beta.1+26.1.2")
    // For Minecraft 26.3, use v0.1.0-beta.1+26.3 instead.
}
```

To test a local beta build on 26.1.2 before it is available on Maven,
run `./gradlew :26.1.2:build "-Prelease_version=0.1.0-beta.1"`. Copy the distribution JAR into your development
JAR directory and use `implementation(files("libs/steelframe-26.1.2-0.1.0-beta.1.jar"))`.
Use `:26.3:build` and the corresponding JAR for 26.3.

Declare the dependency in your `neoforge.mods.toml`:

```toml
[[dependencies.yourmodid]]
modId = "steelframe"
type = "required"
versionRange = "[0.1.0-beta.1]"
ordering = "NONE"
side = "BOTH"
```

During beta, pin the version you tested. The JAR metadata uses `0.1.0-beta.1`. The published Maven version
adds `v` and the Minecraft suffix.

## Register your mod (optional)

In your client entry point:

```java
// keep Dark Mode and Dark Mode Everywhere off your Steelframe screens
Steelframe.protectScreens("yourmod.client.screen");
// load these textures straight from your jar, whatever resource packs do
Steelframe.protectTextures(Identifier.fromNamespaceAndPath("yourmod", "textures/gui/icons/fuel.png"));
```

Screens built with the library are always protected; `protectScreens` is for your own screen classes.

## A first screen

A screen for a menu (a machine with an inventory):

```java
public final class GrinderScreen extends SteelframeContainerScreen<GrinderMenu> {

    public GrinderScreen(GrinderMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 196); // panel size; menu slots are placed in panel coordinates
    }

    @Override
    protected void build(ScreenBuilder screen) {
        Bind<Boolean> running = Bind.of(menu::isRunning, value -> menu.clickButton(0));
        screen.theme(() -> Theme.LIGHT.withAccent(0x3FA7D6))
              .home(panel -> {
                  panel.add(Toggle.of(running).tooltip(Component.translatable("screen.grinder.running")), 8, 18);
                  panel.add(Gauge.segmented(menu::progress).size(160, 5), 8, 40);
                  panel.add(Button.text(Component.translatable("screen.grinder.eject"), () -> menu.clickButton(1))
                          .disabledWhen(menu::isEmpty, Component.translatable("screen.grinder.nothing")), 8, 52);
              })
              .tab(Tab.left(Icons.STATISTICS, Component.translatable("tab.statistics"))
                      .opens(Window.of("grinder.stats", Component.translatable("tab.statistics"), 150, 60)
                              .content(panel -> panel.paint(c -> c.glass(6, 4, 138, 30)))));
    }
}
```

What the library does for you: the panel in its metal band and its title; a slot well under every slot of the menu;
the components with their states, tooltips and click sound; the side tab and its window; the light or dark look and
the accent; the JEI and REI areas; Escape, Tab and the arrow keys.

A screen without a menu (settings, a guide) extends `SteelframeScreen` instead and passes its parent screen.

Register your screen as usual (`RegisterMenuScreensEvent`).
