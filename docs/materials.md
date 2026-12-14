# Shared materials

Some materials are used by several mods. The library registers them once, so each mod uses the same blocks and
items instead of its own copies. Today: the **Dimensional Flux Shard** (`steelframe:dimensional_flux_shard`), its
stone and deepslate ores and their small veins, from Dimensional Flux. The ids Dimensional Flux used
(`dimensionalflux:...`) lead to the library's, so worlds and recipes made with it keep working.

The materials are always registered but **inert**: with only the library installed, no ore generates. A mod that uses
a material turns its generation on, in its constructor:

```java
Materials.requestGeneration(Materials.DIMENSIONAL_FLUX_SHARD);
```

The ore then generates when any installed mod asks for it. A mod that uses the library only for its screens never
deals with materials.

To follow a mod's own generation setting, pass a live condition such as
`Materials.requestGeneration(Materials.DIMENSIONAL_FLUX_SHARD, YourConfig::generateShardOre)`.
The library reads the condition during world generation.

| Use | Code |
| --- | --- |
| The items and blocks | `Materials.SHARD`, `Materials.SHARD_ORE`, `Materials.DEEPSLATE_SHARD_ORE`, `Materials.SHARD_ORE_ITEM`, `Materials.DEEPSLATE_SHARD_ORE_ITEM` |
| Tags | `c:gems/dimensional_flux_shard`, `c:ores/dimensional_flux_shard`, `c:ores_in_ground/stone`, `c:ores_in_ground/deepslate` |
| Whether it generates now | `Materials.generates(Materials.DIMENSIONAL_FLUX_SHARD)` |

Players and server owners can override the mods in the library's server config (`steelframe-server.toml`, per
world): `worldgen.dimensional_flux_shard = "AUTO"` (the default: generates when a mod asks), `"ALWAYS"` or
`"NEVER"`.

Because the library registers blocks and items, it must be installed on both the server and the client.
