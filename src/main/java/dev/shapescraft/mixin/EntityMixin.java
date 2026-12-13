//? if fabric {
/*package dev.shapescraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.shapescraft.block.ShapedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.SoundType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Footsteps on a shaped block sound like its material.
@Mixin(Entity.class)
public abstract class EntityMixin {
    @ModifyExpressionValue(method = "playStepSound", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
    private SoundType shapescraft$material(SoundType original, @Local(argsOnly = true) BlockPos pos) {
        return ShapedBlock.soundAt(((Entity) (Object) this).level(), pos, original);
    }
}
*///?} else {
//?}
