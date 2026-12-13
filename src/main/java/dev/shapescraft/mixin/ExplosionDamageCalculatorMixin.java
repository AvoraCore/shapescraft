//? if fabric {
/*package dev.shapescraft.mixin;

import dev.shapescraft.block.ShapedBlock;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// A shaped block resists explosions like its material (NeoForge and Forge do this in ShapedBlock).
@Mixin(ExplosionDamageCalculator.class)
public abstract class ExplosionDamageCalculatorMixin {
    @Inject(method = "getBlockExplosionResistance", at = @At("HEAD"), cancellable = true)
    private void shapescraft$material(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state, FluidState fluid,
                                      CallbackInfoReturnable<Optional<Float>> cir) {
        if (!(state.getBlock() instanceof ShapedBlock)) return;
        BlockState material = ShapedBlock.materialAt(level, pos);
        if (material != null) {
            cir.setReturnValue(Optional.of(Math.max(material.getBlock().getExplosionResistance(), fluid.getExplosionResistance())));
        }
    }
}
*///?} else {
//?}
