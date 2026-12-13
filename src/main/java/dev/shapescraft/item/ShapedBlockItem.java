package dev.shapescraft.item;

//? if <1.21.1 {
/*import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.geom.Shape;
import dev.shapescraft.registry.ModRegistry;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class ShapedBlockItem extends BlockItem {
    private static final int MAX_CACHE = 1024;
    /^* Parsed stack data, so rendering and tinting don't read the NBT every frame. ^/
    private static final Map<CompoundTag, ShapeData> PARSED = new ConcurrentHashMap<>();

*///?} elif neoforge {
import dev.shapescraft.geom.Shape;
import dev.shapescraft.registry.ModRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ShapedBlockItem extends BlockItem {
//?} elif <1.21.4 {
/*import dev.shapescraft.geom.Shape;
import dev.shapescraft.registry.ModRegistry;
import dev.shapescraft.block.ShapedBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ShapedBlockItem extends BlockItem {
*///?} elif <1.21.11 {
/*import dev.shapescraft.geom.Shape;
import dev.shapescraft.registry.ModRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import dev.shapescraft.block.ShapedBlock;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ShapedBlockItem extends BlockItem {
*///?} else {
/*import dev.shapescraft.geom.Shape;
import dev.shapescraft.registry.ModRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import dev.shapescraft.block.ShapedBlock;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ShapedBlockItem extends BlockItem {
*///?}
    public ShapedBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static ItemStack create(Shape shape, BlockState material, int count) {
        return create(new ShapeData(shape.id(), material), count);
    }

    public static ItemStack create(ShapeData data, int count) {
        //? if forge {
        /*ItemStack stack = new ItemStack(ModRegistry.SHAPED_BLOCK_ITEM.get(), count);
        stack.getOrCreateTag().put(ShapeData.TAG, data.save());
        *///?} elif <1.21.1 {
        /*ItemStack stack = new ItemStack(ModRegistry.SHAPED_BLOCK_ITEM, count);
        stack.getOrCreateTag().put(ShapeData.TAG, data.save());
        *///?} elif fabric {
        /*ItemStack stack = new ItemStack(ModRegistry.SHAPED_BLOCK_ITEM, count);
        stack.set(ModRegistry.SHAPE_DATA, data);
        *///?} else {
        ItemStack stack = new ItemStack(ModRegistry.SHAPED_BLOCK_ITEM.get(), count);
        stack.set(ModRegistry.SHAPE_DATA.get(), data);
        //?}
        return stack;
    }

    public static ShapeData data(ItemStack stack) {
        //? if <1.21.1 {
        /*ShapeData data = stored(stack);
        return data != null ? data : ShapeData.DEFAULT;
    }

    /^* The data in a stack's tag, or {@code null} if it has none. ^/
    public static @Nullable ShapeData stored(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(ShapeData.TAG)) return null;
        CompoundTag inner = tag.getCompound(ShapeData.TAG);
        ShapeData cached = PARSED.get(inner);
        if (cached != null) return cached;
        if (PARSED.size() > MAX_CACHE) PARSED.clear();
        ShapeData parsed = ShapeData.load(inner);
        PARSED.put(inner.copy(), parsed);
        return parsed;
    }

    @Override
    protected @Nullable BlockState getPlacementState(BlockPlaceContext context) {
        BlockState state = super.getPlacementState(context);
        // the light is part of the block state, so the light engine can read it on any thread
        return state == null ? null : ShapedBlock.withLight(state, data(context.getItemInHand()).light());
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, @Nullable Player player, ItemStack stack, BlockState state) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ShapedBlockEntity be) {
            be.setData(data(stack));
            return true;
        }
        return super.updateCustomBlockEntityTag(pos, level, player, stack, state);
        *///?} elif fabric {
        /*return stack.getOrDefault(ModRegistry.SHAPE_DATA, ShapeData.DEFAULT);
    }

    @Override
    protected @Nullable BlockState getPlacementState(BlockPlaceContext context) {
        BlockState state = super.getPlacementState(context);
        // the light is part of the block state, so the light engine can read it on any thread
        return state == null ? null : ShapedBlock.withLight(state, data(context.getItemInHand()).material().getLightEmission());
        *///?} else {
        return stack.getOrDefault(ModRegistry.SHAPE_DATA.get(), ShapeData.DEFAULT);
        //?}
    }

    @Override
    public Component getName(ItemStack stack) {
        ShapeData data = data(stack);
        return Component.translatable("item.shapescraft.shaped_block.named",
                data.material().getBlock().getName(), Component.translatable(data.shape().translationKey()));
    }
}
