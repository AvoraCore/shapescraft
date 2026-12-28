# ShapesCraft

ShapesCraft is an original Minecraft mod: id `shapescraft`, package `dev.shapescraft`, author jakova001.
Players cut any block into decorative shapes at the Shaping Table: slopes, stairs, round pillars, arches, domes, cornices, windows, railings and more.
Every piece keeps the look, sound and light of its material and can face any of 24 directions.
The Turning Key rotates placed pieces and the Pattern Copier copies shapes.

## Rules

- Talk to the user in German.
- The license is All Rights Reserved.
- This mod is our own work. Never copy code, assets or names from ArchitectureCraft or any other mod. Never push to TridentMC/ArchitectureCraft.
- Never add `Co-Authored-By: Claude` or any other AI attribution to commits or pull requests.
- Push, publish or upload only when the user asks.
- Builds take several minutes. Run them in the background or with a long timeout.

## Project layout (multi-loader)

One source tree builds every loader and Minecraft version with [Stonecutter](https://stonecutter.kikugie.dev).
Each target is a Stonecutter node named `<mc>-<loader>`:

| Loader | Minecraft | Java |
|---|---|---|
| NeoForge | 1.21.1, 1.21.3 … 1.21.11, 26.1 (26.1.2), 26.2, 26.3, 26.4 (26.4.1) | 21 / 25 |
| Fabric | 1.20.1, 1.21.1, 1.21.4, 1.21.5, 1.21.11, 26.3, 26.4 (26.4.1) | 17 / 21 / 25 |
| Forge | 1.20.1 | 17 |

- `settings.gradle.kts` lists the nodes. `stonecutter.gradle.kts` defines the constants `neoforge`, `fabric`, `forge`.
- `versions/<node>/gradle.properties` holds that node's Minecraft and loader versions. Only this file of `versions/` is in git.
- `build.neoforge.gradle`, `build.fabric.gradle`, `build.forge.gradle` are the per-loader build scripts; `gradle/common.gradle` is shared (Java version, resources, metadata).
- Gradle itself runs on Java 25 (Stonecutter needs it), set in `gradle/gradle-daemon-jvm.properties`. The toolchain for each node is picked from its Minecraft version.
- The old per-version branches (`neoforge/*`, `fabric/*`, `forge/1.20.1`) are frozen; fixes go into this tree once.

### Version-specific code

Java code differs with Stonecutter comments. The source in git is in the state of the active node `26.3-neoforge`:

```java
//? if fabric && >=1.21.5 {
/*fabricOnlyCode();
*///?} elif <1.21.4 {
/*oldCode();
*///?} else {
currentCode();
//?}
```

Conditions combine `neoforge`/`fabric`/`forge` with version predicates (`>=1.21.5`, `<26.1`). Inactive code is commented out; nested comments in it are written `/^ ^/`.
To edit code for another version, switch the tree with `./gradlew "Set active project to 1.21.5-fabric"`, edit, and switch back to `26.3-neoforge` before committing.

### Version-specific resources

- `src/main/resources/`: used by every node.
- `src/main/res/<condition>/`: used by the nodes the condition matches. A condition is tokens joined by `_`: a loader name, `from-<mc>` (at least) or `until-<mc>` (below), e.g. `fabric_from-1.21.5`, `until-1.21.4`.
- `fabric.mod.json`, `shapescraft.mixins.json`, `neoforge.mods.toml` and `mods.toml` are templates filled from the node's properties.

## Build

```
./gradlew build                      # every node
./gradlew :1.21.5-fabric:build       # one node
```

Builds take several minutes per node the first time. Run them in the background or with a long timeout.
The jar ends up in `versions/<node>/build/libs/`:
- NeoForge: `shapescraft-<mod>+<mc>.jar`
- Fabric: `shapescraft-<mod>+<mc>-fabric.jar`
- Forge: `shapescraft-<mod>+<mc>-forge.jar`

Fabric uses Loom: `net.fabricmc.fabric-loom-remap` with Mojang mappings for obfuscated Minecraft (before 26.1), `net.fabricmc.fabric-loom` from 26.1.

GitHub Actions (`.github/workflows/build.yml`) builds every node in its own job on each push and pull request and keeps each jar as an artifact `shapescraft-<node>`. A new node must be added to its matrix as well.

## Code layout

- `geom/`: shape library, meshes, outlines and collision voxels. Loader-independent.
- `block/`: `ShapedBlock` and `ShapedBlockEntity`. The block entity stores shape and material (`item/ShapeData`).
- `client/`: rendering of block and item models (`ShapeQuads`, `ShapedBlockModel`, `ShapedItemModel`, `MaterialFaces`), the selection outline (`ShapeOutlineRenderer`) and the Shaping Table screen.
- `item/`: shaped block item, Turning Key, Pattern Copier.
- `registry/ModRegistry`: all registrations.

### Loader differences

**NeoForge and Forge**
- Light, sound, explosion resistance and mining speed follow the material through block extension methods.
- Model data travels via ModelData.

**Fabric**
- Light is a blockstate property `ShapedBlock.LIGHT` (0–15) and is set by `syncLight()`.
- Render data travels via `RenderDataBlockEntity` and the Fabric Renderer API (meshes and QuadEmitter).
- The blockstate or model JSON uses `"fabric:type"`.
- `ClientLevelMixin` (from 1.21.4) or `ParticleEngineMixin` (before) provides the break particles.
- Mixins take the rest from the material, since vanilla asks only the block state: `ExplosionDamageCalculatorMixin` (explosion resistance), `BlockItemMixin` (place sound), `EntityMixin` (step sound), `BlockBreakSoundMixin` and `BlockHitSoundMixin` (break and hit sounds). They use `ShapedBlock.materialAt` and `soundAt`.
- Mining speed comes from `getDestroyProgress`, which asks the material. A piece without the right tool drops nothing (`getDrops`).

## Status

- Every node builds, and each jar up to 26.3 matches what its old branch built.
- Forge 1.20.1 has been tested in-game. 26.4 (both loaders) was checked with a scripted client run: placing, textures, light, sounds, Shaping Table, outline (Fabric). All other ports still need an in-game test: shape, place, rotate, break, light, item view.

Known gaps on Fabric:
- The fall sound and the step sound on a carpet-like block on top still use the wood sound.
- The break sound falls back to wood if the block entity is already gone when the break event arrives.

## Next steps (proposal)

1. Thin out the Stonecutter blocks in `client/`: several files still carry whole per-version copies of methods.
2. Close the remaining Fabric gaps above.
3. Test in-game, including with Sodium and Iris on Fabric.
4. Publish on Modrinth and CurseForge.
