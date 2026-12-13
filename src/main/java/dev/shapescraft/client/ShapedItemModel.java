package dev.shapescraft.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Item model for shaped pieces; geometry and tint come from the stack's shape data. */
public final class ShapedItemModel implements ItemModel {
    private static final int MAX_CACHE = 2048;

    private final ItemTransforms transforms;
    private final Map<ShapeData, Baked> cache = new ConcurrentHashMap<>();

    private ShapedItemModel(ItemTransforms transforms) {
        this.transforms = transforms;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext,
                       @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed) {
        ShapeData data = ShapedBlockItem.data(item);
        if (cache.size() > MAX_CACHE) cache.clear();
        Baked model = cache.computeIfAbsent(data, d -> new Baked(d, transforms));
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        int[] tints = layer.prepareTintLayers(ShapeTint.LAYERS);
        for (int i = 0; i < ShapeTint.LAYERS; i++) {
            tints[i] = ShapeTint.itemColor(data.material(), i);
        }
        layer.setupBlockModel(model, model.renderType);
    }

    /** The mesh of one stack's shape and material, drawn with the transforms of the base model. */
    private static final class Baked implements BakedModel {
        private final Mesh mesh;
        private final RenderType renderType;
        private final TextureAtlasSprite particle;
        private final ItemTransforms transforms;

        Baked(ShapeData data, ItemTransforms transforms) {
            ShapeQuads.Geometry geometry = ShapeQuads.item(data);
            this.mesh = geometry.mesh();
            this.renderType = geometry.translucent() ? Sheets.translucentItemSheet() : Sheets.cutoutBlockSheet();
            this.particle = MaterialFaces.of(data.material()).particle();
            this.transforms = transforms;
        }

        @Override
        public boolean isVanillaAdapter() {
            return false;
        }

        @Override
        public void emitItemQuads(QuadEmitter emitter, Supplier<RandomSource> random) {
            mesh.outputTo(emitter);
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
        public TextureAtlasSprite getParticleIcon() {
            return particle;
        }

        @Override
        public ItemTransforms getTransforms() {
            return transforms;
        }
    }

    public record Unbaked(ResourceLocation base) implements ItemModel.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                ResourceLocation.CODEC.fieldOf("base").forGetter(Unbaked::base)
        ).apply(i, Unbaked::new));

        @Override
        public MapCodec<? extends ItemModel.Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.resolve(base);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context) {
            return new ShapedItemModel(context.bake(base).getTransforms());
        }
    }
}
