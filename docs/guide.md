# Guide books

The library builds the guide book of the author's mods for your mod: an open book with a cover page and clickable
contents, chapters flowing page after page, animated page turns, item references in the text, crafting recipes,
notes, item rows and tables; and the book item itself, a 3D book that opens in the player's hand while the guide is
open and turns a leaf with every page. Steelframe Lib itself has no guide: its documentation is this folder.

![A guide built with the library](images/guide.png)

## 1. Build and register the guide

In your client entry point:

The same code compiles on Minecraft 1.21.1, 26.1.2 and 26.3: ids are `"namespace:path"` strings (see
[versions](versions.md#write-once-for-every-version)).

```java
Guides.register(Guide.builder("yourmod:guide")
        .palette(GuidePalette.LEATHER)                       // defaults to the palette of the library's book
        .icon("yourmod:textures/gui/guide_icon.png", 64)     // cover picture
        .chapter("start", () -> new ItemStack(YourItems.MACHINE.get()), chapter -> chapter
                .text("guide.yourmod.start.welcome", "machine", "minecraft:redstone")
                .crafting("yourmod:machine")                 // or "machine": the guide's namespace
                .tip("guide.yourmod.tip", "guide.yourmod.start.tip"))
        .chapter("modes", () -> new ItemStack(Items.CLOCK), chapter -> chapter
                .heading("guide.yourmod.modes.title")
                .table(headers, new float[]{2, 1}, rows))
        .build());
```

Chapter content, top to bottom:

| Method | What it shows |
| --- | --- |
| `text(key, references...)` | a paragraph; the first mention in the chapter of each listed item (an id, or a path in your namespace) is underlined and shows the item on hover. Highlight colors of the translation (§b, §e, §a, §c) print in darker inks on the paper |
| `heading(key)` | a section title with a rule |
| `tip(title, body)`, `warning(title, body)` | a boxed note in the tip or warning ink |
| `expandable(key, title, summary, details)` | a boxed note with a one-line summary and a button to show details that flow across pages; use a distinct key for each note in the guide |
| `link(title, body, url)` | a note whose title opens a web page after the game's confirmation |
| `item(stack, description)` | an item with its name and a description beside it |
| `items(stacks)` | a row of items with their tooltips |
| `crafting(recipeId)` | a crafting table recipe from the recipes the server sends (tag ingredients cycle) |
| `cooking(recipeId, alternatives...)` | a furnace, blast furnace, smoker or campfire recipe from the server, showing its station and cooking time; available alternatives and tag ingredients cycle |
| `process(title, input, station, output)` | an item flow for a process described by the mod, using item stack suppliers |
| `table(headers, columns, rows)` | a table; a long one continues on the next pages with its header |
| `structure(GuideStructure)` | a 3D viewer of a multiblock (drag to turn it, one layer at a time, the formed machine) and its parts list; hovering a part shows only that part |
| `space(pixels)` | empty space |
| `add(GuideElement)` | an element of your own (`GuideElement`: height, render through a `Canvas`, click); see below |
| `spread(GuideSpread)` | content with whole pages of its own, from a left page |

Texts from your language files, under `guide.<modid>.`: `cover.title`, `cover.subtitle`, `cover.version` (with the
version as `%s`; the version is the `guideVersion` property of your `neoforge.mods.toml`, or the mod version),
`cover.intro`, `index.title`, `index.howto`, `index.back`, `chapter.<chapter>`, and `alias.<namespace>.<path>` for other
words naming an item, separated by `|`. Bake a rounded backdrop into the cover PNG when the illustration calls for one.

Reference highlighting starts fresh in each chapter and searches only the references explicitly named for the
paragraph. Table row suppliers are read as the guide is laid out when opened. Keep them consistent while the guide
is open so pagination and row drawing agree. The `link` title uses the note's highlight color, is underlined,
and uses Minecraft's link confirmation when clicked.

### Your own elements

Implement `GuideElement` with `height` and `render(GuideContext, Canvas, ...)` for content the library does not have,
such as a diagram or a calculator. It never names the game's graphics type, so it is the same on every version:

```java
public final class Diagram implements GuideElement {
    @Override
    public int height(GuideContext guide, int width) {
        return 40;
    }

    @Override
    public void render(GuideContext guide, Canvas canvas, int x, int y, int width, int mouseX, int mouseY) {
        canvas.frame(x, y, width, 40, guide.palette().rule());
        canvas.texture("yourmod:textures/gui/guide/diagram.png", x + 2, y + 2, 64, 36, 64, 36, 0xFFFFFFFF);
        guide.fittedText(canvas, Component.translatable("guide.yourmod.diagram"), x + 70, y + 4, width - 72,
                guide.palette().body(), false);
        guide.itemSlot(canvas, new ItemStack(Items.REDSTONE), x + 70, y + 18, mouseX, mouseY);
    }

    @Override
    public boolean click(GuideContext guide, double mouseX, double mouseY, int x, int y, int width, int button) {
        guide.playClick();
        return true;
    }
}
```

Add it with `chapter.add(new Diagram())`. `guide.hoverReference("minecraft:redstone")` shows an item reference as the
tooltip. Elements written against the older `render(GuideContext, GuiGraphics…, ...)` keep working; that signature
is deprecated.

### 3D structures

```java
GuideStructure frame = GuideStructure.builder()
        .box(-1, -1, -1, 1, -1, 1, Blocks.IRON_BLOCK::defaultBlockState, "frame")  // a 3×3 floor; .block(x, y, z, state, part) for one
        .block(0, 0, 0, () -> YourBlocks.CORE.get().defaultBlockState(), "core") // on the floor
        .part("frame", Component.translatable("guide.yourmod.frame"), null)
        .part("core", Component.translatable("guide.yourmod.core"), null)
        .formed("yourmod:block/machine_formed", 0, 0, 0, 0) // optional
        .build();
chapter.structure(frame);
```

List each position once. The formed view's model must be loaded
as a standalone model: call `Guides.model("yourmod:block/machine_formed")` in your client entry point.

## 2. The book item

Register a `GuideBookItem` with the guide's id:

```java
public static final DeferredItem<GuideBookItem> GUIDE = ITEMS.registerItem("guide_book",
        props -> new GuideBookItem(props.stacksTo(1), "yourmod:guide"));
```

The item is common code, so this line is the same on the client and server and on every Minecraft version.
Give it the library's book as its item model (these resource files differ between versions):

- On **26.x**, place `assets/yourmod/items/guide_book.json`:

```json
{
  "model": {
    "type": "minecraft:select",
    "property": "minecraft:display_context",
    "cases": [
      { "when": "gui", "model": { "type": "minecraft:model", "model": "steelframe:item/guide_book_icon" } }
    ],
    "fallback": {
      "type": "minecraft:special",
      "base": "steelframe:item/guide_book",
      "model": { "type": "steelframe:guide_book" }
    }
  }
}
```

- On **1.21.1**, place `assets/yourmod/models/item/guide_book.json`:

```json
{
  "parent": "minecraft:builtin/entity",
  "loader": "neoforge:separate_transforms",
  "base": {
    "parent": "minecraft:builtin/entity"
  },
  "perspectives": {
    "gui": {
      "parent": "steelframe:item/guide_book_icon"
    },
    "fixed": {
      "parent": "steelframe:item/guide_book_icon"
    }
  }
}
```

In both versions, custom `Guide.Builder#book(texture)` block textures are applied automatically to Steelframe's
inherited 3D book parts and animations without copying the five part JSONs. The book's size and pose in the hand, on
the ground and in a frame also come from the library: on 26.x through `"base": "steelframe:item/guide_book"`, and on
1.21.1 automatically for every `GuideBookItem` whose model leaves those views untransformed. A mod that sets its own
`display` transforms keeps them.

Using the book opens the guide while the book opens in the hand. With a guide book registered, the server sends the
crafting and cooking recipes to the clients so the guide can show them.

## 3. Your own book (optional)

The library's default book has a brown leather cover, brass fittings, cream paper and a wine-colored ribbon.
Every guide built with the library inherits Steelframe's 3D book model and its opening/closing and page-turn
animations automatically — you do **not** need to copy any part model JSONs.

For a book in your own colors, place your 128×128 texture under `assets/<yourmod>/textures/block/` (laid out like
`steelframe:textures/block/guide_book.png`), pass it to `Guide.Builder#book(String)`, and keep the item model
pointing to `"type": "steelframe:guide_book"`:

```java
Guide.builder("yourmod:guide").book("yourmod:textures/block/guide_book.png")
```

If you ever need custom 3D book geometry instead of inheriting Steelframe's model, you can still add the five part
models (`back_cover`, `front_cover`, `leaf_1`, `leaf_2`, `spine`) in a folder of yours, register them with
`.book(texture, modelFolder)`, and set `"model": "yourmod:item/guide_book"` on `"type": "steelframe:guide_book"`.

Pick a `GuidePalette` with the colors of your texture. The palette also colors the page arrows: their textures
are neutral and take `arrow` (at rest) and `arrowHover` (under the mouse), so the arrows match any book.
The atlas includes the blank-page illustrations for left and right at `(64, 0, 32, 48)` and `(96, 0, 32, 48)`
respectively (x, y, width, height), so a custom atlas can supply those illustrations too.

Use `.pageArrows(Guide.PageArrows.of("yourmod:textures/gui/guide/forward.png", ...))` (forward, forward hovered,
backward, backward hovered) to use four
mod-provided 23×13 textures. Their original colors are used.
