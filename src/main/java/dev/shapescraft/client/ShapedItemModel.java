package dev.shapescraft.client;

import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Item model for shaped pieces; geometry comes from the stack's shape data, tint from {@link ShapeTint}. */
public final class ShapedItemModel implements BakedModel {
    private static final int MAX_CACHE = 2048;

    private final ShapeQuads.ItemGeometry geometry;
    private final TextureAtlasSprite particle;
    private final ItemTransforms transforms;

    private ShapedItemModel(ShapeData data, ItemTransforms transforms) {
        this.geometry = ShapeQuads.item(data);
        this.particle = MaterialFaces.of(data.material()).particle();
        this.transforms = transforms;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
        return side == null ? geometry.quads() : List.of();
    }

    @Override
    public List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) {
        return List.of(geometry.translucent() ? Sheets.translucentCullBlockSheet() : Sheets.cutoutBlockSheet());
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
        return particle;
    }

    @Override
    public ItemTransforms getTransforms() {
        return transforms;
    }

    @Override
    public ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }

    /** Picks the model for a stack's shape data; cached until the next resource reload. */
    static final class Overrides extends ItemOverrides {
        private final ItemTransforms transforms;
        private final Map<ShapeData, ShapedItemModel> cache = new ConcurrentHashMap<>();

        Overrides(ItemTransforms transforms) {
            this.transforms = transforms;
        }

        @Override
        public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
            if (cache.size() > MAX_CACHE) cache.clear();
            return cache.computeIfAbsent(ShapedBlockItem.data(stack), d -> new ShapedItemModel(d, transforms));
        }
    }
}
