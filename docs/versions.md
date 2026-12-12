# Versions

Steelframe Lib is built for Minecraft **26.1.2** (NeoForge 26.1.2.126) and **26.3** (NeoForge 26.3.0.115), one jar
per version (`steelframe-<minecraft>-<version>.jar`). The API is the same on both.

| Area | 26.1.2 | 26.3 |
| --- | --- | --- |
| Opening screens | `Minecraft.setScreen` | `Minecraft.gui.setScreen` (use `ClientScreens` inside the library) |
| Render pipelines | `com.mojang.blaze3d.pipeline` | `com.mojang.renderpearl.api.pipeline`; shaders declare inputs and outputs by location |
| Key codes | GLFW (Escape 256, Tab 258) | SDL (Escape 41, Tab 43) |
| Text field filter | `EditBox.setFilter` exists | it does not; the library filters in `insertText` |

**Key codes:** always compare with `InputConstants.KEY_*`. The constants are compiled into each version's jar with
that version's values; a number written in code is right on one version and wrong on the other.
