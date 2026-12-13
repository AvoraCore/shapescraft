package dev.shapescraft.block;

import dev.shapescraft.menu.ShapingTableMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
//? if <1.21.1 {
/*import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.InteractionHand;
*///?} else {
import net.minecraft.world.level.block.state.properties.EnumProperty;
//?}
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class ShapingTableBlock extends Block {
    //? if <1.21.1 {
    /*public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    *///?} else {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    //?}
    private static final Component TITLE = Component.translatable("container.shapescraft.shaping_table");
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            SHAPES.put(facing, Shapes.or(
                    box(facing, 0, 12, 0, 16, 14, 16),
                    box(facing, 1, 0, 1, 2.5, 12, 2.5), box(facing, 1, 0, 13.5, 2.5, 12, 15),
                    box(facing, 13.5, 0, 1, 15, 12, 2.5), box(facing, 13.5, 0, 13.5, 15, 12, 15),
                    box(facing, 1, 0, 1, 2.5, 1.5, 15), box(facing, 13.5, 0, 1, 15, 1.5, 15),
                    box(facing, 1, 10.5, 1, 15, 12, 15),
                    box(facing, 1.25, 3, 1.25, 14.75, 4, 14.75),
                    box(facing, 11.5, 14, 4, 12.5, 16, 12),
                    box(facing, 2.5, 14, 5, 9.5, 16, 11)));
        }
    }

    public ShapingTableBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    /** A box in the north facing model, turned like the blockstate turns the model. */
    private static VoxelShape box(Direction facing, double x0, double y0, double z0, double x1, double y1, double z1) {
        double[] a = turn(facing, x0, z0), b = turn(facing, x1, z1);
        return Block.box(Math.min(a[0], b[0]), y0, Math.min(a[1], b[1]), Math.max(a[0], b[0]), y1, Math.max(a[1], b[1]));
    }

    private static double[] turn(Direction facing, double x, double z) {
        return switch (facing) {
            case EAST -> new double[]{16 - z, x};
            case SOUTH -> new double[]{16 - x, 16 - z};
            case WEST -> new double[]{z, 16 - x};
            default -> new double[]{x, z};
        };
    }

    @Override
    //? if <1.21.1 {
    /*public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    *///?} else {
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    //?}
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    //? if <1.21.1 {
    /*public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
    *///?} else {
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    //?}
        if (!level.isClientSide()) {
            player.openMenu(state.getMenuProvider(level, pos));
        }
        //? if <1.21.1 {
        /*return InteractionResult.sidedSuccess(level.isClientSide());
        *///?} else {
        return InteractionResult.SUCCESS;
        //?}
    }

    @Override
    //? if <1.21.1 {
    /*public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
    *///?} else {
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
    //?}
        return new SimpleMenuProvider((id, inventory, player) ->
                new ShapingTableMenu(id, inventory, ContainerLevelAccess.create(level, pos)), TITLE);
    }
}
