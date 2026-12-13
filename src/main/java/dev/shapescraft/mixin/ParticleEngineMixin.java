//? if fabric && <1.21.4 {
/*package dev.shapescraft.mixin;

import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.client.ShapedBlockParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/^* One break-particle burst over the whole shaped block instead of one per collision box. ^/
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Shadow
    protected ClientLevel level;

    @Inject(method = "destroy", at = @At("HEAD"), cancellable = true)
    private void shapescraft$destroy(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (state.getBlock() instanceof ShapedBlock
                && ShapedBlockParticles.destroy(state, level, pos, (ParticleEngine) (Object) this)) {
            ci.cancel();
        }
    }
}
*///?} else {
//?}
