//? if >=26.1.2 <26.3 {
/*package dev.shapescraft.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

/^* Item model for shaped pieces; geometry and tint come from the stack's shape data. ^/
public final class ShapedItemModel implements ItemModel {
    private static final int TINT_LAYERS = 4;

    private final ModelRenderProperties properties;
    private final Matrix4fc transformation;

    private ShapedItemModel(ModelRenderProperties properties, Matrix4fc transformation) {
        this.properties = properties;
        this.transformation = transformation;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext,
                       @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        ShapeData data = ShapedBlockItem.data(item);
        ShapeQuads.ItemGeometry geometry = ShapeQuads.item(data);
        output.appendModelIdentityElement(this);
        output.appendModelIdentityElement(data);
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        for (int i = 0; i < TINT_LAYERS; i++) {
            layer.tintLayers().add(ShapeTint.itemColor(data.material(), i));
        }
        layer.setExtents(geometry::extents);
        layer.setLocalTransform(transformation);
        properties.applyToLayer(layer, displayContext);
        layer.prepareQuadList().addAll(geometry.quads());
    }

    public record Unbaked(Identifier base) implements ItemModel.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Identifier.CODEC.fieldOf("base").forGetter(Unbaked::base)
        ).apply(i, Unbaked::new));

        @Override
        public MapCodec<? extends ItemModel.Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(base);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel resolved = baker.getModel(base);
            ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.getTopTextureSlots());
            return new ShapedItemModel(properties, transformation);
        }
    }
}
*///?} elif >=1.21.3 <1.21.4 {
/*package dev.shapescraft.client;

import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BakedOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/^* Item model for shaped pieces; geometry comes from the stack's shape data, tint from {@link ShapeTint}. ^/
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
    public List<RenderType> getRenderTypes(ItemStack stack) {
        return List.of(geometry.translucent() ? Sheets.translucentItemSheet() : Sheets.cutoutBlockSheet());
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
    public BakedOverrides overrides() {
        return BakedOverrides.EMPTY;
    }

    /^* Picks the model for a stack's shape data; cached until the next resource reload. ^/
    static final class Overrides extends BakedOverrides {
        private final ItemTransforms transforms;
        private final Map<ShapeData, ShapedItemModel> cache = new ConcurrentHashMap<>();

        Overrides(ItemTransforms transforms) {
            this.transforms = transforms;
        }

        @Override
        public BakedModel findOverride(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
            if (cache.size() > MAX_CACHE) cache.clear();
            return cache.computeIfAbsent(ShapedBlockItem.data(stack), d -> new ShapedItemModel(d, transforms));
        }
    }
}
*///?} elif >=1.21.6 <1.21.9 {
/*package dev.shapescraft.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/^* Item model for shaped pieces; geometry and tint come from the stack's shape data. ^/
public final class ShapedItemModel implements ItemModel {
    private final ModelRenderProperties properties;

    private ShapedItemModel(ModelRenderProperties properties) {
        this.properties = properties;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext,
                       @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed) {
        ShapeData data = ShapedBlockItem.data(item);
        ShapeQuads.ItemGeometry geometry = ShapeQuads.item(data);
        output.appendModelIdentityElement(this);
        output.appendModelIdentityElement(data);
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        int[] tints = layer.prepareTintLayers(ShapeTint.LAYERS);
        for (int i = 0; i < ShapeTint.LAYERS; i++) {
            tints[i] = ShapeTint.itemColor(data.material(), i);
        }
        layer.setExtents(geometry::extents);
        layer.setRenderType(geometry.translucent() ? Sheets.translucentItemSheet() : Sheets.cutoutBlockSheet());
        properties.applyToLayer(layer, displayContext);
        layer.prepareQuadList().addAll(geometry.quads());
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
            resolver.markDependency(base);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context) {
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel resolved = baker.getModel(base);
            ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.getTopTextureSlots());
            return new ShapedItemModel(properties);
        }
    }
}
*///?} elif fabric && >=26.3 {
/*package dev.shapescraft.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

/^* Item model for shaped pieces; geometry and tint come from the stack's shape data. ^/
public final class ShapedItemModel implements ItemModel {
    private static final int TINT_LAYERS = 4;

    private final ModelRenderProperties properties;
    private final Matrix4fc transformation;

    private ShapedItemModel(ModelRenderProperties properties, Matrix4fc transformation) {
        this.properties = properties;
        this.transformation = transformation;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext,
                       @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        ShapeData data = ShapedBlockItem.data(item);
        ShapeQuads.Geometry geometry = ShapeQuads.item(data);
        output.appendModelIdentityElement(this);
        output.appendModelIdentityElement(data);
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        for (int i = 0; i < TINT_LAYERS; i++) {
            layer.tintLayers().add(ShapeTint.itemColor(data.material(), i));
        }
        layer.setExtents(geometry::extents);
        layer.setLocalTransform(transformation);
        properties.applyToLayer(layer, displayContext);
        geometry.mesh().outputTo(layer.emitter());
    }

    public record Unbaked(Identifier base) implements ItemModel.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Identifier.CODEC.fieldOf("base").forGetter(Unbaked::base)
        ).apply(i, Unbaked::new));

        @Override
        public MapCodec<? extends ItemModel.Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(base);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel resolved = baker.getModel(base);
            ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.getTopTextureSlots());
            return new ShapedItemModel(properties, transformation);
        }
    }
}
*///?} elif >=26.3 {
package dev.shapescraft.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

/** Item model for shaped pieces; geometry and tint come from the stack's shape data. */
public final class ShapedItemModel implements ItemModel {
    private static final int TINT_LAYERS = 4;

    private final ModelRenderProperties properties;
    private final Matrix4fc transformation;

    private ShapedItemModel(ModelRenderProperties properties, Matrix4fc transformation) {
        this.properties = properties;
        this.transformation = transformation;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext,
                       @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        ShapeData data = ShapedBlockItem.data(item);
        ShapeQuads.ItemGeometry geometry = ShapeQuads.item(data);
        output.appendModelIdentityElement(this);
        output.appendModelIdentityElement(data);
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        for (int i = 0; i < TINT_LAYERS; i++) {
            layer.tintLayers().add(ShapeTint.itemColor(data.material(), i));
        }
        layer.setExtents(geometry::extents);
        layer.setLocalTransform(transformation);
        properties.applyToLayer(layer, displayContext);
        layer.setQuads(geometry.quads());
    }

    public record Unbaked(Identifier base) implements ItemModel.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Identifier.CODEC.fieldOf("base").forGetter(Unbaked::base)
        ).apply(i, Unbaked::new));

        @Override
        public MapCodec<? extends ItemModel.Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(base);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel resolved = baker.getModel(base);
            ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.getTopTextureSlots());
            return new ShapedItemModel(properties, transformation);
        }
    }
}
//?} elif >=1.21.9 <1.21.11 {
/*package dev.shapescraft.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/^* Item model for shaped pieces; geometry and tint come from the stack's shape data. ^/
public final class ShapedItemModel implements ItemModel {
    private final ModelRenderProperties properties;

    private ShapedItemModel(ModelRenderProperties properties) {
        this.properties = properties;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext,
                       @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        ShapeData data = ShapedBlockItem.data(item);
        ShapeQuads.ItemGeometry geometry = ShapeQuads.item(data);
        output.appendModelIdentityElement(this);
        output.appendModelIdentityElement(data);
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        int[] tints = layer.prepareTintLayers(ShapeTint.LAYERS);
        for (int i = 0; i < ShapeTint.LAYERS; i++) {
            tints[i] = ShapeTint.itemColor(data.material(), i);
        }
        layer.setExtents(geometry::extents);
        layer.setRenderType(geometry.translucent() ? Sheets.translucentItemSheet() : Sheets.cutoutBlockSheet());
        properties.applyToLayer(layer, displayContext);
        layer.prepareQuadList().addAll(geometry.quads());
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
            resolver.markDependency(base);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context) {
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel resolved = baker.getModel(base);
            ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.getTopTextureSlots());
            return new ShapedItemModel(properties);
        }
    }
}
*///?} elif fabric && <1.21.4 {
//?} elif <1.21.4 {
/*package dev.shapescraft.client;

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

/^* Item model for shaped pieces; geometry comes from the stack's shape data, tint from {@link ShapeTint}. ^/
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

    /^* Picks the model for a stack's shape data; cached until the next resource reload. ^/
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
*///?} elif fabric && <1.21.5 {
/*package dev.shapescraft.client;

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

/^* Item model for shaped pieces; geometry and tint come from the stack's shape data. ^/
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

    /^* The mesh of one stack's shape and material, drawn with the transforms of the base model. ^/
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
*///?} elif <1.21.5 {
/*package dev.shapescraft.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import java.util.List;
import java.util.Map;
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

/^* Item model for shaped pieces; geometry and tint come from the stack's shape data. ^/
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

    /^* The quads of one stack's shape and material, drawn with the transforms of the base model. ^/
    private static final class Baked implements BakedModel {
        private final List<BakedQuad> quads;
        private final RenderType renderType;
        private final TextureAtlasSprite particle;
        private final ItemTransforms transforms;

        Baked(ShapeData data, ItemTransforms transforms) {
            ShapeQuads.ItemGeometry geometry = ShapeQuads.item(data);
            this.quads = geometry.quads();
            this.renderType = geometry.translucent() ? Sheets.translucentItemSheet() : Sheets.cutoutBlockSheet();
            this.particle = MaterialFaces.of(data.material()).particle();
            this.transforms = transforms;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
            return side == null ? quads : List.of();
        }

        @Override
        public RenderType getRenderType(ItemStack stack) {
            return renderType;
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
*///?} elif fabric && <1.21.11 {
/*package dev.shapescraft.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/^* Item model for shaped pieces; geometry and tint come from the stack's shape data. ^/
public final class ShapedItemModel implements ItemModel {
    private final ModelRenderProperties properties;

    private ShapedItemModel(ModelRenderProperties properties) {
        this.properties = properties;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext,
                       @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed) {
        ShapeData data = ShapedBlockItem.data(item);
        ShapeQuads.Geometry geometry = ShapeQuads.item(data);
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        int[] tints = layer.prepareTintLayers(ShapeTint.LAYERS);
        for (int i = 0; i < ShapeTint.LAYERS; i++) {
            tints[i] = ShapeTint.itemColor(data.material(), i);
        }
        layer.setExtents(geometry::extents);
        layer.setRenderType(geometry.translucent() ? Sheets.translucentItemSheet() : Sheets.cutoutBlockSheet());
        properties.applyToLayer(layer, displayContext);
        geometry.mesh().outputTo(layer.emitter());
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
            resolver.markDependency(base);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context) {
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel resolved = baker.getModel(base);
            ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.getTopTextureSlots());
            return new ShapedItemModel(properties);
        }
    }
}
*///?} elif fabric {
/*package dev.shapescraft.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/^* Item model for shaped pieces; geometry and tint come from the stack's shape data. ^/
public final class ShapedItemModel implements ItemModel {
    private final ModelRenderProperties properties;

    private ShapedItemModel(ModelRenderProperties properties) {
        this.properties = properties;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext,
                       @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        ShapeData data = ShapedBlockItem.data(item);
        ShapeQuads.Geometry geometry = ShapeQuads.item(data);
        output.appendModelIdentityElement(this);
        output.appendModelIdentityElement(data);
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        int[] tints = layer.prepareTintLayers(ShapeTint.LAYERS);
        for (int i = 0; i < ShapeTint.LAYERS; i++) {
            tints[i] = ShapeTint.itemColor(data.material(), i);
        }
        layer.setExtents(geometry::extents);
        layer.setRenderType(geometry.translucent() ? Sheets.translucentBlockItemSheet() : Sheets.cutoutBlockSheet());
        properties.applyToLayer(layer, displayContext);
        geometry.mesh().outputTo(layer.emitter());
    }

    public record Unbaked(Identifier base) implements ItemModel.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Identifier.CODEC.fieldOf("base").forGetter(Unbaked::base)
        ).apply(i, Unbaked::new));

        @Override
        public MapCodec<? extends ItemModel.Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(base);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context) {
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel resolved = baker.getModel(base);
            ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.getTopTextureSlots());
            return new ShapedItemModel(properties);
        }
    }
}
*///?} elif <1.21.11 {
/*package dev.shapescraft.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/^* Item model for shaped pieces; geometry and tint come from the stack's shape data. ^/
public final class ShapedItemModel implements ItemModel {
    private final ModelRenderProperties properties;

    private ShapedItemModel(ModelRenderProperties properties) {
        this.properties = properties;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext,
                       @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed) {
        ShapeData data = ShapedBlockItem.data(item);
        ShapeQuads.ItemGeometry geometry = ShapeQuads.item(data);
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        int[] tints = layer.prepareTintLayers(ShapeTint.LAYERS);
        for (int i = 0; i < ShapeTint.LAYERS; i++) {
            tints[i] = ShapeTint.itemColor(data.material(), i);
        }
        layer.setExtents(geometry::extents);
        layer.setRenderType(geometry.translucent() ? Sheets.translucentItemSheet() : Sheets.cutoutBlockSheet());
        properties.applyToLayer(layer, displayContext);
        layer.prepareQuadList().addAll(geometry.quads());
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
            resolver.markDependency(base);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context) {
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel resolved = baker.getModel(base);
            ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.getTopTextureSlots());
            return new ShapedItemModel(properties);
        }
    }
}
*///?} else {
/*package dev.shapescraft.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/^* Item model for shaped pieces; geometry and tint come from the stack's shape data. ^/
public final class ShapedItemModel implements ItemModel {
    private final ModelRenderProperties properties;

    private ShapedItemModel(ModelRenderProperties properties) {
        this.properties = properties;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext,
                       @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        ShapeData data = ShapedBlockItem.data(item);
        ShapeQuads.ItemGeometry geometry = ShapeQuads.item(data);
        output.appendModelIdentityElement(this);
        output.appendModelIdentityElement(data);
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        int[] tints = layer.prepareTintLayers(ShapeTint.LAYERS);
        for (int i = 0; i < ShapeTint.LAYERS; i++) {
            tints[i] = ShapeTint.itemColor(data.material(), i);
        }
        layer.setExtents(geometry::extents);
        layer.setRenderType(geometry.translucent() ? Sheets.translucentBlockItemSheet() : Sheets.cutoutBlockSheet());
        properties.applyToLayer(layer, displayContext);
        layer.prepareQuadList().addAll(geometry.quads());
    }

    public record Unbaked(Identifier base) implements ItemModel.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Identifier.CODEC.fieldOf("base").forGetter(Unbaked::base)
        ).apply(i, Unbaked::new));

        @Override
        public MapCodec<? extends ItemModel.Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(base);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context) {
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel resolved = baker.getModel(base);
            ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolved, resolved.getTopTextureSlots());
            return new ShapedItemModel(properties);
        }
    }
}
*///?}
