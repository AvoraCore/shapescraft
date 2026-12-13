package dev.shapescraft.client;

import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Block and item model that builds its geometry from the shape and material: for blocks
 * from the block entity's render data, for items from the stack.
 */
public final class ShapedBlockModel implements BakedModel, FabricBakedModel {
    private final TextureAtlasSprite fallbackParticle;
    private final ItemTransforms transforms;

    private ShapedBlockModel(TextureAtlasSprite fallbackParticle, ItemTransforms transforms) {
        this.fallbackParticle = fallbackParticle;
        this.transforms = transforms;
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos,
                               Supplier<RandomSource> random, RenderContext context) {
        if (!(state.getBlock() instanceof ShapedBlock)) return;
        if (!(level.getBlockEntityRenderData(pos) instanceof ShapeData data)) return;
        ShapeQuads.block(data, ShapedBlock.orientation(state)).outputTo(context.getEmitter());
    }

    @Override
    public void emitItemQuads(ItemStack stack, Supplier<RandomSource> random, RenderContext context) {
        ShapeQuads.item(ShapedBlockItem.data(stack)).outputTo(context.getEmitter());
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
        return List.of();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return true;
    }

    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public boolean usesBlockLight() {
        return true;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return fallbackParticle;
    }

    @Override
    public ItemTransforms getTransforms() {
        return transforms;
    }

    @Override
    public ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }

    /** Unbaked form; takes the item transforms of {@code minecraft:block/block}. */
    public static final class Unbaked implements UnbakedModel {
        private static final ResourceLocation BLOCK = ResourceLocation.withDefaultNamespace("block/block");
        private static final Material PARTICLE = new Material(TextureAtlas.LOCATION_BLOCKS,
                ResourceLocation.withDefaultNamespace("block/oak_planks"));
        private ItemTransforms transforms = ItemTransforms.NO_TRANSFORMS;

        @Override
        public Collection<ResourceLocation> getDependencies() {
            return List.of(BLOCK);
        }

        @Override
        public void resolveParents(Function<ResourceLocation, UnbakedModel> resolver) {
            if (resolver.apply(BLOCK) instanceof BlockModel block) {
                block.resolveParents(resolver);
                transforms = block.getTransforms();
            }
        }

        @Override
        public BakedModel bake(ModelBaker baker, Function<Material, TextureAtlasSprite> sprites, ModelState state) {
            MaterialFaces.clearCache();
            ShapeQuads.clearCache();
            return new ShapedBlockModel(sprites.apply(PARTICLE), transforms);
        }
    }
}
