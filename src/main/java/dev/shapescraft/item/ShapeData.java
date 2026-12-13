package dev.shapescraft.item;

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

/** Which shape a piece has and which block it was cut from. */
public record ShapeData(String shapeId, BlockState material) {
    public static final ShapeData DEFAULT = new ShapeData(ShapeLibrary.ROOF_TILE.id(), Blocks.OAK_PLANKS.defaultBlockState());

    /**
     * Materials are stored by block id and properties, so blocks from any mod work. If the mod
     * is gone when the world loads, the piece keeps its shape and falls back to oak planks.
     */
    private static final Codec<BlockState> MATERIAL_CODEC = BlockState.CODEC.xmap(
            s -> s.isAir() ? DEFAULT.material() : s, s -> s);

    public static final Codec<ShapeData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("shape").forGetter(ShapeData::shapeId),
            MATERIAL_CODEC.lenientOptionalFieldOf("material", Blocks.OAK_PLANKS.defaultBlockState()).forGetter(ShapeData::material)
    ).apply(i, ShapeData::new));

    public static final StreamCodec<ByteBuf, ShapeData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ShapeData::shapeId,
            ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY), ShapeData::material,
            ShapeData::new);

    public Shape shape() {
        return ShapeLibrary.byIdOrDefault(shapeId);
    }
}
