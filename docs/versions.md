# Versions

Steelframe Lib is built for Minecraft **1.21.1** (NeoForge 21.1.264), **26.1.2** (NeoForge 26.1.2.126), **26.3**
(NeoForge 26.3.0.115), and **26.4.1** (NeoForge 26.4.1.5-beta), one jar per version (`steelframe-<minecraft>-<version>.jar`).

1.21.1 targets **Java 21**, while 26.1.2, 26.3, and 26.4.1 target **Java 25**. For the first beta, use the JAR for your exact
Minecraft version.

| Minecraft | Java | Distribution JAR | Published version number |
| --- | --- | --- | --- |
| 1.21.1 | 21 | `steelframe-1.21.1-0.1.0-beta.1.jar` | `v0.1.0-beta.1+1.21.1` |
| 26.1.2 | 25 | `steelframe-26.1.2-0.1.0-beta.1.jar` | `v0.1.0-beta.1+26.1.2` |
| 26.3 | 25 | `steelframe-26.3-0.1.0-beta.1.jar` | `v0.1.0-beta.1+26.3` |
| 26.4.1 | 25 | `steelframe-26.4.1-0.1.0-alpha.1.jar` | `v0.1.0-alpha.1+26.4.1` |

| Area | 1.21.1 | 26.1.2 | 26.3 | 26.4.1 |
| --- | --- | --- | --- | --- |
| Game identifiers & graphics (internal) | `ResourceLocation` and `GuiGraphics` | `Identifier` and `GuiGraphicsExtractor` | `Identifier` and `GuiGraphicsExtractor` | `Identifier` and `GuiGraphicsExtractor` |
| Opening screens | `Minecraft.setScreen` | `Minecraft.setScreen` | `Minecraft.gui.setScreen` (use `ClientScreens` inside the library) | `Minecraft.gui.setScreen` (use `ClientScreens` inside the library) |
| Game input events (internal) | primitive values | `MouseButtonEvent`, `KeyEvent`, `CharacterEvent` | `MouseButtonEvent`, `KeyEvent`, `CharacterEvent` | `MouseButtonEvent`, `KeyEvent` (with `repeat`), `CharacterEvent` |
| Paint rendering | Dedicated GLSL 150 `ShaderInstance`s (`RegisterShadersEvent`) | `com.mojang.blaze3d.pipeline` (`RenderPipeline`) | `com.mojang.renderpearl.api.pipeline`; shaders declare inputs and outputs by location | `com.mojang.blaze3d.pipeline.RenderPipeline` wrapped in `GuiPipeline`, registered via `registerStaticPipeline(..., RenderPassLayouts.COLOR_ONLY)` |
| Dynamic/protected textures | `DynamicTexture` | `DynamicTexture` | `DynamicTexture` | `TextureManager.registerProvider` + `TextureResources.from2dImage` |
| Recipe viewers | JEI, REI, EMI | JEI, REI | JEI, REI | JEI, REI |
| Guide book item model | `models/item/*.json` (`neoforge:separate_transforms` + `minecraft:builtin/entity`) | `items/*.json` (`minecraft:special` `steelframe:guide_book`) | `items/*.json` (`minecraft:special` `steelframe:guide_book`) | `items/*.json` (`minecraft:special` `steelframe:guide_book`) |
| Key codes | GLFW (Escape 256, Tab 258) | GLFW (Escape 256, Tab 258) | SDL (Escape 41, Tab 43) | SDL (Escape 41, Tab 43) |
| Mouse button codes | GLFW | GLFW | SDL | SDL |
| Text field filter | `EditBox.setFilter` exists | `EditBox.setFilter` exists | it does not; the library filters in `insertText` | it does not; the library filters in `insertText` |

Use `InputConstants.KEY_*` and `InputConstants.MOUSE_BUTTON_*` to route input. Each target compiles the constants
for its own Minecraft version, so the same source picks the right code everywhere.

## Write once for every version

The public API (`steelframe.api`) has the same signatures on 1.21.1, 26.1.2, 26.3 and 26.4.1. The differences in the table
above stay inside the library, so a screen, guide, configuration screen, viewport or component written against the
API compiles unchanged on every target, without Stonecutter comments or `#if` blocks:

| Instead of | Write |
| --- | --- |
| `Identifier` / `ResourceLocation` arguments | `"namespace:path"` strings: `Guide.builder("yourmod:guide")`, `.book("yourmod:textures/block/guide_book.png")`, `.crafting("yourmod:machine")`, `Guides.model("yourmod:block/machine_formed")`, `new GuideBookItem(props, "yourmod:guide")`, `ConfigScreen.Builder.preview(key, "yourmod:textures/gui/config/x.png", w, h)`, `Steelframe.protectTextures("yourmod:textures/gui/fuel.png")`, `canvas.texture("yourmod:...", ...)`, `Icon.mod(modId, path, w, h)` |
| `GuiGraphics` / `GuiGraphicsExtractor` | the `Canvas` you receive: `Widget.paint(Canvas, ...)`, `GuideElement.render(GuideContext, Canvas, ...)`, `GuideContext.fittedText(Canvas, ...)` and `itemSlot(Canvas, ...)`, `Canvas.item(stack, x, y)`, `Viewport.Frame.canvas()` |
| `MouseButtonEvent`, `KeyEvent`, `CharacterEvent` | plain values: `Widget.onPointerDown(x, y, button, doubleClick)`, `onPointerUp`, `onPointerDrag`, `onKeyDown(key, scanCode, modifiers)`, `onKeyUp`, `onCharInput(codePoint)`; `WidgetHost.pointerDown`, `pointerUp`, `pointerDrag`, `keyDown`, `keyUp`, `charInput`; `Viewport.onPointerPress`, `onPointerDragged`, `onPointerRelease`; `KeyInput.shiftDown(modifiers)`, `KeyInput.isCopy(...)` |

A malformed id string fails at once with an `IllegalArgumentException` that names it. Strings passed to
`Guide.Chapter#crafting` and `#cooking` may omit the namespace; the guide's own namespace is used.

The earlier signatures that use the game's own types still work on their target, so existing code keeps compiling,
but they are deprecated: `GuideElement.render(GuideContext, GuiGraphics…, …)`, `GuideContext.fittedText(GuiGraphics…, …)`
and `itemSlot(GuiGraphics…, …)`, `Widget.onPress`/`onRelease`/`onDrag`/`onKey`/`onChar`, and `Viewport.onPress`,
`onDrag`, `onRelease` with `Viewport.Press`/`Drag`/`Release`. Methods that only exist because Minecraft needs them stay
version-specific: `Canvas.of(graphics, font, theme)` and `Canvas.graphics()` for a hand-written screen, the native
`WidgetHost.mouseClicked`/`keyPressed`/… forwards of such a screen, and getters such as `Guide.id()` that return the
game's own id type.
