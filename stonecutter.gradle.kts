plugins {
    id("dev.kikugie.stonecutter")
    id("net.neoforged.moddev") version "2.0.150" apply false
    id("net.neoforged.moddev.legacyforge") version "2.0.150" apply false
    id("net.fabricmc.fabric-loom") version "1.20.2" apply false
    id("net.fabricmc.fabric-loom-remap") version "1.20.2" apply false
}

stonecutter active "26.3-neoforge"

stonecutter parameters {
    // `//? if fabric {`, `//? if neoforge {`, `//? if forge {`
    constants.match(current.project.substringAfterLast('-'), "fabric", "neoforge", "forge")

    // Plain renames in Minecraft 26.4. Applied both ways, so the right side must not occur in the source otherwise.
    replacements.string(current.parsed >= "26.4") {
        replace("import net.minecraft.client.renderer.RenderPipelines;", "import net.minecraft.client.gui.GuiPipeline;")
        replace("RenderPipelines.GUI_TEXTURED", "GuiPipeline.TEXTURED")
        replace("RenderTypes.secondaryBlockOutline()", "RenderTypes./*secondary*/lines()")
        replace("rendering.v1.level.LevelRenderContext;", "rendering.v1.level.LevelSubmitContext;")
        replace("beforeOutline(LevelRenderContext ", "beforeOutline(LevelSubmitContext ")
        replace("getUpdateTag(HolderLookup.Provider registries)", "getUpdateTag(net.minecraft.core.HolderGetter.Provider registries)")
        // SoundType became the data-driven BlockSoundSet
        replace("import net.minecraft.world.level.block.SoundType;", "import net.minecraft.world.level.block.sounds.BlockSoundSet;")
        replace(".sound(SoundType.WOOD)", ".sound(net.minecraft.world.level.block.sounds.BlockSoundSets.WOOD)")
        replace("SoundType soundAt(BlockGetter level, BlockPos pos, SoundType fallback)", "BlockSoundSet soundAt(LevelReader level, BlockPos pos, BlockSoundSet fallback)")
        replace("material.getSoundType() : fallback", "material.getSounds(level) : fallback")
        replace("public SoundType getSoundType(BlockState state, LevelReader level,", "public java.util.Optional<net.minecraft.resources.ResourceKey<BlockSoundSet>> getSounds(BlockState state, LevelReader level,")
        replace("material.getSoundType(level, pos, entity)", "material.getSoundsKey(level, pos, entity)")
        replace("super.getSoundType(state, level, pos, entity)", "super.getSounds(state, level, pos, entity)")
        replace("private SoundType shapescraft\$", "private BlockSoundSet shapescraft\$")
        replace("(SoundType original,", "(BlockSoundSet original,")
        replace("BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;", "BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;")
    }
}
