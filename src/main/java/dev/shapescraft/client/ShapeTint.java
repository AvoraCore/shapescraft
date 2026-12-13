package dev.shapescraft.client;

import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.item.ShapeData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Passes tinting (grass, leaves, water...) through to the material block. */
public final class ShapeTint implements BlockColor {
    public static final int LAYERS = 4;
    public static final ShapeTint INSTANCE = new ShapeTint();

    private ShapeTint() {
    }

    @Override
    public int getColor(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tintIndex) {
        if (level == null || pos == null) return -1;
        ShapeData data = level.getModelData(pos).get(ShapedBlockEntity.SHAPE_PROPERTY);
        if (data == null) return -1;
        return Minecraft.getInstance().getBlockColors().getColor(data.material(), level, pos, tintIndex);
    }

    public static int itemColor(BlockState material, int layer) {
        int color = Minecraft.getInstance().getBlockColors().getColor(material, null, null, layer);
        return color == -1 ? -1 : 0xFF000000 | color; // item rendering reads the alpha channel
    }
}
