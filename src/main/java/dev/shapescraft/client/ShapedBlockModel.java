package dev.shapescraft.client;

import com.mojang.serialization.MapCodec;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.item.ShapeData;
import java.util.List;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

/** Block model that builds its geometry from the block entity's shape and material. */
public final class ShapedBlockModel implements DynamicBlockStateModel {
    private static final Object NO_DATA = new Object();

    private record GeometryKey(ShapeData data, int orientation) {
    }

    private final Material.Baked fallbackParticle;

    private ShapedBlockModel(Material.Baked fallbackParticle) {
        this.fallbackParticle = fallbackParticle;
    }

    private static ShapeData data(BlockAndTintGetter level, BlockPos pos) {
        return level.getModelData(pos).get(ShapedBlockEntity.SHAPE_PROPERTY);
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
        ShapeData data = data(level, pos);
        if (data != null && state.getBlock() instanceof ShapedBlock) {
            parts.add(ShapeQuads.part(data, ShapedBlock.orientation(state)));
        }
    }

    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        ShapeData data = data(level, pos);
        if (data == null || !(state.getBlock() instanceof ShapedBlock)) {
            return NO_DATA;
        }
        return new GeometryKey(data, ShapedBlock.orientation(state).index());
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        ShapeData data = data(level, pos);
        return data != null ? MaterialFaces.of(data.material()).particle() : fallbackParticle;
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        ShapeData data = data(level, pos);
        if (data == null || !(state.getBlock() instanceof ShapedBlock)) {
            return 0;
        }
        return ShapeQuads.part(data, ShapedBlock.orientation(state)).materialFlags();
    }

    @Override
    @Deprecated
    public Material.Baked particleMaterial() {
        return fallbackParticle;
    }

    @Override
    @Deprecated
    public int materialFlags() {
        return 0;
    }

    public record Unbaked() implements CustomUnbakedBlockStateModel {
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
            return CODEC;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            return new ShapedBlockModel(baker.missingBlockModelPart().particleMaterial());
        }
    }
}
