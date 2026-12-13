package dev.shapescraft.block;

//? if >=1.21.1 <26.3 {
/*import com.mojang.serialization.MapCodec;
*///?} else {
//?}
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
//? if <1.21.3 {
/*import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
*///?} elif <1.21.4 {
/*import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Block;
*///?} else {
import net.minecraft.world.level.block.Block;
//?}
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
//? if forge {
/*import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.HitResult;
*///?} elif <1.21.1 {
/*import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
*///?} elif neoforge {
import net.minecraft.world.level.block.state.properties.EnumProperty;
//?} elif <1.21.4 {
/*import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
*///?} else {
/*import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
*///?}
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if fabric && >=1.21.11 {
/*import org.jspecify.annotations.Nullable;
*///?} elif >=1.21.11 {
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import org.jspecify.annotations.Nullable;
//?} elif neoforge {
/*import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import org.jetbrains.annotations.Nullable;
*///?} else {
/*import org.jetbrains.annotations.Nullable;
*///?}

/**
 * The single block behind every shaped piece. Orientation lives in the block state,
 * material and shape live in the block entity.
 */
public class ShapedBlock extends BaseEntityBlock {
    //? if <1.21.1 {
    /*public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    *///?} else {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    //?}
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    /** Floor/ceiling (then {@link #HALF} decides), or lying on the side with the top towards a wall direction. */
    public static final EnumProperty<Mount> MOUNT = EnumProperty.create("mount", Mount.class);
//? if <1.21.1 {
    /*/^* The light of the material, kept in the block state so the light engine can read it off-thread. ^/
    public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);
*///?} elif fabric && >=26.3 {
    /*/^* Light of the material, kept in the state so the light engine can read it on any thread. ^/
    public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);
*///?} elif >=26.3 {
//?} elif neoforge {
    /*public static final MapCodec<ShapedBlock> CODEC = simpleCodec(ShapedBlock::new);
*///?} elif <1.21.4 {
    /*/^* The light of the material, kept in the block state so the light engine can read it off-thread. ^/
    public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);
    public static final MapCodec<ShapedBlock> CODEC = simpleCodec(ShapedBlock::new);
*///?} else {
    /*public static final MapCodec<ShapedBlock> CODEC = simpleCodec(ShapedBlock::new);
    /^* Light of the material, kept in the state so the light engine can read it on any thread. ^/
    public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);
*///?}

    public ShapedBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALF, Half.BOTTOM)
                //? if neoforge {
                .setValue(MOUNT, Mount.FLOOR));
                //?} elif <1.21.4 {
                /*.setValue(MOUNT, Mount.FLOOR).setValue(LIGHT, 0));
                *///?} else {
                /*.setValue(MOUNT, Mount.FLOOR).setValue(LIGHT, 0));
    }

    public static BlockState withLight(BlockState state, int light) {
        int clamped = Math.max(0, Math.min(15, light));
        return state.hasProperty(LIGHT) && state.getValue(LIGHT) != clamped ? state.setValue(LIGHT, clamped) : state;
                *///?}
    }

    public static Orientation orientation(BlockState state) {
        Mount mount = state.getValue(MOUNT);
        return new Orientation(state.getValue(FACING), mount == Mount.FLOOR && state.getValue(HALF) == Half.TOP, mount.up());
    }

    /** The state that points the piece's top to {@code up}; up/down mean standing on the floor or hanging. */
    //? if (fabric && <1.21.4) || forge {
    /*/^* The state with the given light level, or the same state if it already has it. ^/
    public static BlockState withLight(BlockState state, int light) {
        int clamped = Math.max(0, Math.min(15, light));
        return state.hasProperty(LIGHT) && state.getValue(LIGHT) != clamped ? state.setValue(LIGHT, clamped) : state;
    }

    *///?} else {
    //?}
    public static BlockState pointing(BlockState state, Direction up) {
        return switch (up) {
            case UP -> state.setValue(MOUNT, Mount.FLOOR).setValue(HALF, Half.BOTTOM);
            case DOWN -> state.setValue(MOUNT, Mount.FLOOR).setValue(HALF, Half.TOP);
            default -> state.setValue(MOUNT, Mount.pointingTo(up)).setValue(HALF, Half.BOTTOM);
        };
    //? if >=1.21.3 <1.21.4 {
    /*}

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    *///?} elif neoforge && <1.21.4 {
    /*}

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    *///?} elif neoforge && <26.3 {
    /*}

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    *///?} else {
    //?}
    }

    @Override
    //? if <1.21.1 {
    /*public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, MOUNT, LIGHT);
    *///?} elif neoforge {
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, MOUNT);
    //?} elif >=26.3 {
    /*protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, MOUNT, LIGHT);
    *///?} elif <1.21.4 {
    /*protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, MOUNT, LIGHT);
    *///?} else {
    /*protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, MOUNT, LIGHT);
    *///?}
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
    //? if forge {
    /*public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientBlockExtensions> consumer) {
        consumer.accept(dev.shapescraft.client.ShapedBlockParticles.INSTANCE);
    }

    @Override
    *///?} else {
    //?}
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShapedBlockEntity(pos, state);
    }

    @Override
    //? if <1.21.1 {
    /*public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    *///?} else {
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    //?}
        if (level.getBlockEntity(pos) instanceof ShapedBlockEntity be) {
            return be.shape().collision(orientation(state));
        }
        return Shapes.block();
    }

    @Override
    //? if <1.21.1 {
    /*public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
    *///?} elif <1.21.3 {
    /*protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
    *///?} else {
    protected VoxelShape getOcclusionShape(BlockState state) {
    //?}
        return Shapes.empty();
    }

    @Override
    //? if <1.21.1 {
    /*public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
    *///?} elif <1.21.3 {
    /*protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
    *///?} else {
    protected boolean propagatesSkylightDown(BlockState state) {
    //?}
        return true;
    }

    @Override
    //? if <1.21.1 {
    /*public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
    *///?} else {
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
    //?}
        return 1.0f;
    }

    @Override
    //? if <1.21.1 {
    /*public BlockState rotate(BlockState state, Rotation rotation) {
    *///?} else {
    protected BlockState rotate(BlockState state, Rotation rotation) {
    //?}
        Mount mount = state.getValue(MOUNT);
        if (mount != Mount.FLOOR) {
            // on a wall the facing only spins the piece about its own axis; turn the wall instead
            return state.setValue(MOUNT, Mount.pointingTo(rotation.rotate(mount.up())));
        }
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    //? if <1.21.1 {
    /*public BlockState mirror(BlockState state, Mirror mirror) {
    *///?} else {
    protected BlockState mirror(BlockState state, Mirror mirror) {
    //?}
        Mount mount = state.getValue(MOUNT);
        Direction reference = mount != Mount.FLOOR ? mount.up() : state.getValue(FACING);
        return state.rotate(mirror.getRotation(reference));
    }

    @Override
    //? if forge {
    /*public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof ShapedBlockEntity shaped) {
    *///?} elif <1.21.1 {
    /*public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof ShapedBlockEntity shaped) {
            // a piece needs the same tool as its material to drop, like stone needs a pickaxe
            BlockState material = shaped.material();
            ItemStack tool = params.getOptionalParameter(LootContextParams.TOOL);
            if (material.requiresCorrectToolForDrops() && (tool == null || !tool.isCorrectToolForDrops(material))) {
                return List.of();
            }
    *///?} elif neoforge {
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof ShapedBlockEntity shaped) {
    //?} elif <1.21.4 {
    /*protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof ShapedBlockEntity shaped) {
            // a piece needs the same tool as its material to drop, like stone needs a pickaxe
            BlockState material = shaped.material();
            ItemStack tool = params.getOptionalParameter(LootContextParams.TOOL);
            if (material.requiresCorrectToolForDrops() && (tool == null || !tool.isCorrectToolForDrops(material))) {
                return List.of();
            }
    *///?} else {
    /*protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof ShapedBlockEntity shaped) {
            // a piece needs the same tool as its material to drop, like stone needs a pickaxe
            BlockState material = shaped.material();
            boolean rightTool = params.getOptionalParameter(LootContextParams.TOOL) instanceof ItemStack tool
                    && tool.isCorrectToolForDrops(material);
            if (material.requiresCorrectToolForDrops() && !rightTool) {
                return List.of();
            }
    *///?}
            return List.of(ShapedBlockItem.create(shaped.data(), 1));
        }
        return List.of();
    }

    @Override
    //? if forge {
    /*public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
    *///?} elif <1.21.1 {
    /*public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
    *///?} elif <1.21.4 {
    /*public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
    *///?} else {
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
    //?}
        if (level.getBlockEntity(pos) instanceof ShapedBlockEntity be) {
            return ShapedBlockItem.create(be.data(), 1);
        }
        return ShapedBlockItem.create(ShapeData.DEFAULT, 1);
    }

    // ---- borrow behaviour from the material ------------------------------------------

    public static BlockState materialAt(BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof ShapedBlockEntity be) {
            return be.material();
        }
        return null;
    }

    /** The material's sound for the shaped block at pos; used by the Fabric mixins, where vanilla asks only the block state. */
    public static SoundType soundAt(BlockGetter level, BlockPos pos, SoundType fallback) {
        BlockState material = materialAt(level, pos);
        return material != null && !material.isAir() ? material.getSoundType() : fallback;
    }

    @Override
    //? if forge {
    /*public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        BlockState material = materialAt(level, pos);
        return material != null ? material.getSoundType(level, pos, entity) : super.getSoundType(state, level, pos, entity);
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
    *///?} elif <1.21.1 {
    /*public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
    *///?} elif fabric {
    /*protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
    *///?} else {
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
    //?}
        BlockState material = materialAt(level, pos);
        if (material != null && !material.isAir()) {
            return material.getDestroyProgress(player, level, pos);
        }
        return super.getDestroyProgress(state, player, level, pos);
    }
    //? if neoforge || forge {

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
    //?} elif <1.21.4 {
/*
    *///?} else {
    //?}
}
