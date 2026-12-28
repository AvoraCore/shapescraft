package dev.shapescraft.client;

//? if fabric && >=26.3 {
/*import dev.shapescraft.item.ShapeData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/^* Passes tinting (grass, leaves, water...) through to the material block. ^/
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
*///?} elif >=26.1.2 {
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
//?} elif fabric && <1.21.11 {
/*import dev.shapescraft.item.ShapeData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/^* Passes tinting (grass, leaves, water...) through to the material block. ^/
public final class ShapeTint implements BlockColor {
    public static final int LAYERS = 4;
    public static final ShapeTint INSTANCE = new ShapeTint();

    private ShapeTint() {
*///?} elif fabric {
/*import dev.shapescraft.item.ShapeData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/^* Passes tinting (grass, leaves, water...) through to the material block. ^/
public final class ShapeTint implements BlockColor {
    public static final int LAYERS = 4;
    public static final ShapeTint INSTANCE = new ShapeTint();

    private ShapeTint() {
*///?} elif <1.21.11 {
/*import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.item.ShapeData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/^* Passes tinting (grass, leaves, water...) through to the material block. ^/
public final class ShapeTint implements BlockColor {
    public static final int LAYERS = 4;
    public static final ShapeTint INSTANCE = new ShapeTint();

    private ShapeTint() {
*///?} else {
/*import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.item.ShapeData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/^* Passes tinting (grass, leaves, water...) through to the material block. ^/
public final class ShapeTint implements BlockColor {
    public static final int LAYERS = 4;
    public static final ShapeTint INSTANCE = new ShapeTint();

    private ShapeTint() {
*///?}
    }

    @Override
    //? if forge {
    /*public int getColor(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tintIndex) {
        if (level == null || pos == null) return -1;
        if (!(level.getBlockEntity(pos) instanceof ShapedBlockEntity be)) return -1;
        ShapeData data = be.data();
        return Minecraft.getInstance().getBlockColors().getColor(data.material(), level, pos, tintIndex);
    *///?} elif fabric && <26.3 {
    /*public int getColor(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tintIndex) {
        if (level == null || pos == null) return -1;
        if (!(level.getBlockEntityRenderData(pos) instanceof ShapeData data)) return -1;
        return Minecraft.getInstance().getBlockColors().getColor(data.material(), level, pos, tintIndex);
    *///?} elif fabric {
    /*public int color(BlockState state) {
        return -1;
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        if (!(level.getBlockEntityRenderData(pos) instanceof ShapeData data)) return -1;
        BlockTintSource source = Minecraft.getInstance().getBlockColors().getTintSource(data.material(), layer);
        return source == null ? -1 : source.colorInWorld(data.material(), level, pos);
    *///?} elif <26.1.2 {
    /*public int getColor(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tintIndex) {
        if (level == null || pos == null) return -1;
        ShapeData data = level.getModelData(pos).get(ShapedBlockEntity.SHAPE_PROPERTY);
        if (data == null) return -1;
        return Minecraft.getInstance().getBlockColors().getColor(data.material(), level, pos, tintIndex);
    *///?} else {
    public int color(BlockState state) {
        return -1;
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        ShapeData data = level.getModelData(pos).get(ShapedBlockEntity.SHAPE_PROPERTY);
        if (data == null) return -1;
        BlockTintSource source = Minecraft.getInstance().getBlockColors().getTintSource(data.material(), layer);
        return source == null ? -1 : source.colorInWorld(data.material(), level, pos);
    //?}
    }

    public static int itemColor(BlockState material, int layer) {
        //? if <1.21.5 {
        /*int color = Minecraft.getInstance().getBlockColors().getColor(material, null, null, layer);
        return color == -1 ? -1 : 0xFF000000 | color; // item rendering reads the alpha channel
        *///?} elif <26.1.2 {
        /*return Minecraft.getInstance().getBlockColors().getColor(material, null, null, layer);
        *///?} else {
        BlockTintSource source = Minecraft.getInstance().getBlockColors().getTintSource(material, layer);
        return source == null ? -1 : source.color(material);
        //?}
    }
}
