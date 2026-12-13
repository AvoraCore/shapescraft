package dev.shapescraft.item;

import dev.shapescraft.block.ShapedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;

/**
 * Turns shaped pieces: right click spins them clockwise, sneak + right click points their top
 * at the clicked face (floor, ceiling or any wall); doing that again on the same face flips them.
 */
public class TurningKeyItem extends Item {
    public TurningKeyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ShapedBlock)) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        BlockState turned;
        if (player != null && player.isSecondaryUseActive()) {
            // point the top of the piece at the clicked face; if it already points there, flip it round
            Direction target = context.getClickedFace();
            if (ShapedBlock.orientation(state).equals(ShapedBlock.orientation(ShapedBlock.pointing(state, target)))) {
                target = target.getOpposite();
            }
            turned = ShapedBlock.pointing(state, target);
        } else {
            turned = state.setValue(ShapedBlock.FACING, state.getValue(ShapedBlock.FACING).getClockWise());
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, turned, Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.SPYGLASS_USE, SoundSource.BLOCKS, 0.8f,
                    player != null && player.isSecondaryUseActive() ? 1.3f : 1.1f);
        }
        return InteractionResult.SUCCESS;
    }
}
