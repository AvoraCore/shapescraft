package dev.shapescraft.item;

import dev.shapescraft.geom.Shape;
import dev.shapescraft.registry.ModRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ShapedBlockItem extends BlockItem {
    public ShapedBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static ItemStack create(Shape shape, BlockState material, int count) {
        return create(new ShapeData(shape.id(), material), count);
    }

    public static ItemStack create(ShapeData data, int count) {
        ItemStack stack = new ItemStack(ModRegistry.SHAPED_BLOCK_ITEM.get(), count);
        stack.set(ModRegistry.SHAPE_DATA.get(), data);
        return stack;
    }

    public static ShapeData data(ItemStack stack) {
        return stack.getOrDefault(ModRegistry.SHAPE_DATA.get(), ShapeData.DEFAULT);
    }

    @Override
    public Component getName(ItemStack stack) {
        ShapeData data = data(stack);
        return Component.translatable("item.shapescraft.shaped_block.named",
                data.material().getBlock().getName(), Component.translatable(data.shape().translationKey()));
    }
}
