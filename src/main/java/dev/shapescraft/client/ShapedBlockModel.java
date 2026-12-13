package dev.shapescraft.client;

import com.mojang.serialization.MapCodec;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.item.ShapeData;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/** Block model that builds its geometry from the block entity's shape and material. */
public final class ShapedBlockModel implements BlockStateModel {
    private static final Object NO_DATA = new Object();

    private record GeometryKey(ShapeData data, int orientation) {
    }

    private final Material.Baked fallbackParticle;

    private ShapedBlockModel(Material.Baked fallbackParticle) {
        this.fallbackParticle = fallbackParticle;
    }

    private static ShapeData data(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof ShapedBlock)) return null;
        return level.getBlockEntityRenderData(pos) instanceof ShapeData data ? data : null;
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state,
                          RandomSource random, Predicate<Direction> cullTest) {
        ShapeData data = data(level, pos, state);
        if (data != null) ShapeQuads.part(data, ShapedBlock.orientation(state)).mesh().outputTo(emitter);
    }

    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        ShapeData data = data(level, pos, state);
        return data == null ? NO_DATA : new GeometryKey(data, ShapedBlock.orientation(state).index());
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        ShapeData data = data(level, pos, state);
        return data != null ? MaterialFaces.of(data.material()).particle() : fallbackParticle;
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        ShapeData data = data(level, pos, state);
        return data == null ? 0 : ShapeQuads.part(data, ShapedBlock.orientation(state)).materialFlags();
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
    }

    @Override
    public Material.Baked particleMaterial() {
        return fallbackParticle;
    }

    @Override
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
            MaterialFaces.clearCache();
            ShapeQuads.clearCache();
            return new ShapedBlockModel(baker.missingBlockModelPart().particleMaterial());
        }
    }
}
