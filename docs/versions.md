# Versions

Steelframe Lib is built for Minecraft **26.1.2** (NeoForge 26.1.2.126) and **26.3** (NeoForge 26.3.0.115), one jar
per version (`steelframe-<minecraft>-<version>.jar`). The API is the same on both.

Both targets use Java 25. For the first beta, use the JAR for your exact Minecraft version.

| Minecraft | Distribution JAR | Published version number |
| --- | --- | --- |
| 26.1.2 | `steelframe-26.1.2-0.1.0-beta.1.jar` | `v0.1.0-beta.1+26.1.2` |
| 26.3 | `steelframe-26.3-0.1.0-beta.1.jar` | `v0.1.0-beta.1+26.3` |

| Area | 26.1.2 | 26.3 |
| --- | --- | --- |
| Opening screens | `Minecraft.setScreen` | `Minecraft.gui.setScreen` (use `ClientScreens` inside the library) |
| Render pipelines | `com.mojang.blaze3d.pipeline` | `com.mojang.renderpearl.api.pipeline`; shaders declare inputs and outputs by location |
| Key codes | GLFW (Escape 256, Tab 258) | SDL (Escape 41, Tab 43) |
| Mouse button codes | GLFW | SDL |
| Text field filter | `EditBox.setFilter` exists | it does not; the library filters in `insertText` |

Use `InputConstants.KEY_*` and `InputConstants.MOUSE_BUTTON_*` to route input. Each target compiles the constants
for its own Minecraft version.
