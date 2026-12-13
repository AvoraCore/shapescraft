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

## Branches

Each Minecraft version and loader is its own branch. A fix usually has to be carried into every affected branch, for example by cherry-picking it.

| Branch | Loader | Minecraft | Java |
|---|---|---|---|
| `main` | NeoForge | 26.3 | 25 |
| `neoforge/26.2`, `neoforge/26.1` | NeoForge | 26.2, 26.1.x | 25 |
| `neoforge/1.21.1`, `neoforge/1.21.3` … `neoforge/1.21.11` | NeoForge | 1.21.x | 21 |
| `forge/1.20.1` | Forge | 1.20.1 | 17 |
| `fabric/26.3` | Fabric | 26.3 | 25 |
| `fabric/1.21.11`, `fabric/1.21.5`, `fabric/1.21.4`, `fabric/1.21.1` | Fabric | 1.21.x | 21 |
| `fabric/1.20.1` | Fabric | 1.20.1 | 17 (bytecode) |

The versions live in `gradle.properties`. The toolchain lives in `build.gradle`.
On Windows, a separate worktree per branch works well, for example `git worktree add ../sc_ports/fabric-1.21.5 fabric/1.21.5`.

## Build

```
./gradlew build
```

The jar ends up in `build/libs/`:
- NeoForge: `shapescraft-<mod>+<mc>.jar`
- Fabric: `shapescraft-<mod>+<mc>-fabric.jar`
- Forge: `shapescraft-<mod>+<mc>-forge.jar`

Fabric builds use Loom. For versions with obfuscated Minecraft (everything except 26.x) that is the `net.fabricmc.fabric-loom-remap` plugin with Mojang mappings.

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
- `ClientLevelMixin` provides the break particles.

## Status

- Every branch builds.
- Only Forge 1.20.1 has been tested in-game. All other ports still need an in-game test: shape, place, rotate, break, light, item view.

Known gaps on Fabric:
- The material's sound, explosion resistance and mining speed are not applied.
- The correct-tool check only happens when drops are calculated.

## Next steps (proposal)

1. Merge all loaders and versions into one multi-loader project: shared code plus thin loader-specific parts.
2. GitHub Actions that build every version and keep the jars.
3. Close the Fabric gaps above.
4. Test in-game, including with Sodium and Iris on Fabric.
5. Publish on Modrinth and CurseForge.
