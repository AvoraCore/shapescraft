//? if fabric && >=1.21.4 {
/*package dev.shapescraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.shapescraft.block.ShapedBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.SoundType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Breaking a shaped block sounds like its material. The block entity is still there when the break event arrives.
@Mixin(net.minecraft.client.renderer.LevelEventHandler.class)
public abstract class BlockBreakSoundMixin {
    @ModifyExpressionValue(method = "levelEvent", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
    private SoundType shapescraft$material(SoundType original, @Local(argsOnly = true) BlockPos pos) {
        return ShapedBlock.soundAt(Minecraft.getInstance().level, pos, original);
    }
}
*///?} elif fabric {
/*package dev.shapescraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.shapescraft.block.ShapedBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.SoundType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Breaking a shaped block sounds like its material. The block entity is still there when the break event arrives.
@Mixin(net.minecraft.client.renderer.LevelRenderer.class)
public abstract class BlockBreakSoundMixin {
    @ModifyExpressionValue(method = "levelEvent", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
    private SoundType shapescraft$material(SoundType original, @Local(argsOnly = true) BlockPos pos) {
        return ShapedBlock.soundAt(Minecraft.getInstance().level, pos, original);
    }
}
*///?} else {
//?}
