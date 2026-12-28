//? if fabric && >=26.3 {
/*package dev.shapescraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.shapescraft.block.ShapedBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.SoundType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Hitting a shaped block while mining it sounds like its material.
@Mixin(net.minecraft.client.multiplayer.ClientLevel.class)
public abstract class BlockHitSoundMixin {
    @ModifyExpressionValue(method = "playBreakingSound", at = @At(value = "INVOKE",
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

// Hitting a shaped block while mining it sounds like its material.
@Mixin(net.minecraft.client.multiplayer.MultiPlayerGameMode.class)
public abstract class BlockHitSoundMixin {
    @ModifyExpressionValue(method = "continueDestroyBlock", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
    private SoundType shapescraft$material(SoundType original, @Local(argsOnly = true) BlockPos pos) {
        return ShapedBlock.soundAt(Minecraft.getInstance().level, pos, original);
    }
}
*///?} else {
//?}
