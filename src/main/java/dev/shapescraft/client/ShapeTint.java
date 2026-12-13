package dev.shapescraft.client;

import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.item.ShapeData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Passes tinting (grass, leaves, water...) through to the material block. */
public final class ShapeTint implements BlockTintSource {
    public static final int LAYERS = 4;
    private final int layer;

    private ShapeTint(int layer) {
        this.layer = layer;
    }

    public static List<BlockTintSource> sources() {
        List<BlockTintSource> list = new ArrayList<>();
        for (int i = 0; i < LAYERS; i++) list.add(new ShapeTint(i));
        return list;
    }

    @Override
    public int color(BlockState state) {
        return -1;
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        ShapeData data = level.getModelData(pos).get(ShapedBlockEntity.SHAPE_PROPERTY);
        if (data == null) return -1;
        BlockTintSource source = Minecraft.getInstance().getBlockColors().getTintSource(data.material(), layer);
        return source == null ? -1 : source.colorInWorld(data.material(), level, pos);
    }

    public static int itemColor(BlockState material, int layer) {
        BlockTintSource source = Minecraft.getInstance().getBlockColors().getTintSource(material, layer);
        return source == null ? -1 : source.color(material);
    }
}
