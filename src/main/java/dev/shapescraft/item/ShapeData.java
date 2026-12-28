package dev.shapescraft.item;

//? if <1.21.1 {
/*import dev.shapescraft.geom.Shape;
import dev.shapescraft.geom.ShapeLibrary;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
*///?} else {
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shapescraft.geom.Shape;
import dev.shapescraft.geom.ShapeLibrary;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
//?}

/** Which shape a piece has and which block it was cut from. */
public record ShapeData(String shapeId, BlockState material) {
    public static final ShapeData DEFAULT = new ShapeData(ShapeLibrary.ROOF_TILE.id(), Blocks.OAK_PLANKS.defaultBlockState());
//? if <1.21.1 {
    /*public static final String TAG = "shape_data";

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("shape", shapeId);
        tag.put("material", NbtUtils.writeBlockState(material));
        return tag;
    }
*///?} else {
//?}

    /**
     * Materials are stored by block id and properties, so blocks from any mod work. If the mod
     * is gone when the world loads, the piece keeps its shape and falls back to oak planks.
     */
    //? if <1.21.1 {
    /*public static ShapeData load(CompoundTag tag) {
        String shape = tag.getString("shape");
        BlockState material = tag.contains("material", Tag.TAG_COMPOUND)
                ? NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("material"))
                : DEFAULT.material();
        if (material.isAir()) material = DEFAULT.material();
        if (ShapeLibrary.byId(shape) == null) shape = DEFAULT.shapeId();
        return new ShapeData(shape, material);
    }

    public static @Nullable ShapeData read(@Nullable CompoundTag parent) {
        return parent != null && parent.contains(TAG, Tag.TAG_COMPOUND) ? load(parent.getCompound(TAG)) : null;
    }
    *///?} else {
    private static final Codec<BlockState> MATERIAL_CODEC = BlockState.CODEC.xmap(
            s -> s.isAir() ? DEFAULT.material() : s, s -> s);

    public static final Codec<ShapeData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("shape").forGetter(ShapeData::shapeId),
            MATERIAL_CODEC.lenientOptionalFieldOf("material", Blocks.OAK_PLANKS.defaultBlockState()).forGetter(ShapeData::material)
    ).apply(i, ShapeData::new));

    public static final StreamCodec<ByteBuf, ShapeData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ShapeData::shapeId,
            ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY::byIdOrThrow, Block.BLOCK_STATE_REGISTRY::getIdOrThrow), ShapeData::material,
            ShapeData::new);
    //?}

    public Shape shape() {
        return ShapeLibrary.byIdOrDefault(shapeId);
    }
//? if <1.21.1 {
/*
    /^* The light the piece gives, taken from its material. ^/
    public int light() {
        return material.getLightEmission();
    }
*///?} else {
//?}
}
