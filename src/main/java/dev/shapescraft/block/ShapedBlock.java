package dev.shapescraft.block;

import com.mojang.serialization.MapCodec;
import dev.shapescraft.geom.Orientation;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import org.jetbrains.annotations.Nullable;

/**
 * The single block behind every shaped piece. Orientation lives in the block state,
 * material and shape live in the block entity.
 */
public class ShapedBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    /** Floor/ceiling (then {@link #HALF} decides), or lying on the side with the top towards a wall direction. */
    public static final EnumProperty<Mount> MOUNT = EnumProperty.create("mount", Mount.class);
    public static final MapCodec<ShapedBlock> CODEC = simpleCodec(ShapedBlock::new);

    public ShapedBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALF, Half.BOTTOM)
                .setValue(MOUNT, Mount.FLOOR));
    }

    public static Orientation orientation(BlockState state) {
        Mount mount = state.getValue(MOUNT);
        return new Orientation(state.getValue(FACING), mount == Mount.FLOOR && state.getValue(HALF) == Half.TOP, mount.up());
    }

    /** The state that points the piece's top to {@code up}; up/down mean standing on the floor or hanging. */
    public static BlockState pointing(BlockState state, Direction up) {
        return switch (up) {
            case UP -> state.setValue(MOUNT, Mount.FLOOR).setValue(HALF, Half.BOTTOM);
            case DOWN -> state.setValue(MOUNT, Mount.FLOOR).setValue(HALF, Half.TOP);
            default -> state.setValue(MOUNT, Mount.pointingTo(up)).setValue(HALF, Half.BOTTOM);
        };
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, MOUNT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clicked = context.getClickedFace();
        Player player = context.getPlayer();
        if (player != null && player.isSecondaryUseActive() && clicked.getAxis().isHorizontal()) {
            // sneaking against a wall: lay the piece on its side, its top pointing away from the wall
            return pointing(defaultBlockState(), clicked);
        }
        double hitY = context.getClickLocation().y - context.getClickedPos().getY();
        boolean top = clicked == Direction.DOWN || (clicked != Direction.UP && hitY > 0.5);
        return defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection())
                .setValue(HALF, top ? Half.TOP : Half.BOTTOM);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShapedBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (level.getBlockEntity(pos) instanceof ShapedBlockEntity be) {
            return be.shape().collision(orientation(state));
        }
        return Shapes.block();
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0f;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        Mount mount = state.getValue(MOUNT);
        if (mount != Mount.FLOOR) {
            // on a wall the facing only spins the piece about its own axis; turn the wall instead
            return state.setValue(MOUNT, Mount.pointingTo(rotation.rotate(mount.up())));
        }
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        Mount mount = state.getValue(MOUNT);
        Direction reference = mount != Mount.FLOOR ? mount.up() : state.getValue(FACING);
        return state.rotate(mirror.getRotation(reference));
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof ShapedBlockEntity shaped) {
            return List.of(ShapedBlockItem.create(shaped.data(), 1));
        }
        return List.of();
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        if (level.getBlockEntity(pos) instanceof ShapedBlockEntity be) {
            return ShapedBlockItem.create(be.data(), 1);
        }
        return ShapedBlockItem.create(ShapeData.DEFAULT, 1);
    }

    // ---- borrow behaviour from the material ------------------------------------------

    private static BlockState materialAt(BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof ShapedBlockEntity be) {
            return be.material();
        }
        return null;
    }

    @Override
    public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        BlockState material = materialAt(level, pos);
        return material != null ? material.getSoundType(level, pos, entity) : super.getSoundType(state, level, pos, entity);
    }

    /** The light comes from the material in the block entity, not from the block state. */
    @Override
    public boolean hasDynamicLightEmission(BlockState state) {
        return true;
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        // set by the block entity, readable from the server's light thread
        AuxiliaryLightManager lights = level.getAuxLightManager(pos);
        return lights != null ? lights.getLightAt(pos) : 0;
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        BlockState material = materialAt(level, pos);
        if (material != null && !material.isAir()) {
            return material.getDestroyProgress(player, level, pos);
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        BlockState material = materialAt(level, pos);
        return material != null ? material.getExplosionResistance(level, pos, explosion) : super.getExplosionResistance(state, level, pos, explosion);
    }

    /** A piece needs the same tool as its material to drop, like stone needs a pickaxe. */
    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
        BlockState material = materialAt(level, pos);
        return material != null ? material.canHarvestBlock(level, pos, player) : super.canHarvestBlock(state, level, pos, player);
    }
}
