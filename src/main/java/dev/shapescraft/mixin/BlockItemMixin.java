//? if fabric && >=26.4 {
/*package dev.shapescraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.shapescraft.block.ShapedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.SoundType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Placing a shaped block sounds like its material; the block entity holds the material by then.
// The place sound itself comes out of the sound set, so this one hook covers it.
@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
    @ModifyExpressionValue(method = "place", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
    private SoundType shapescraft$sound(SoundType original, @Local(argsOnly = true) BlockPlaceContext context, @Local BlockPos pos) {
        return ShapedBlock.soundAt(context.getLevel(), pos, original);
    }
}
*///?} elif fabric {
/*package dev.shapescraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.shapescraft.block.ShapedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.SoundType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Placing a shaped block sounds like its material; the block entity holds the material by then.
@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
    @ModifyExpressionValue(method = "place", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
    private SoundType shapescraft$sound(SoundType original, @Local(argsOnly = true) BlockPlaceContext context, @Local BlockPos pos) {
        return ShapedBlock.soundAt(context.getLevel(), pos, original);
    }

    @ModifyExpressionValue(method = "place", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/BlockItem;getPlaceSound(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/sounds/SoundEvent;"))
    private SoundEvent shapescraft$placeSound(SoundEvent original, @Local(argsOnly = true) BlockPlaceContext context, @Local BlockPos pos) {
        SoundType sound = ShapedBlock.soundAt(context.getLevel(), pos, null);
        return sound != null ? sound.getPlaceSound() : original;
    }
}
*///?} else {
//?}
