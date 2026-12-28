package dev.shapescraft.client;

//? if forge {
/*import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.item.ShapeData;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.IDynamicBakedModel;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;
import org.jetbrains.annotations.Nullable;

/^*
 * Block and item model that builds its geometry from the shape and material: for blocks
 * from the block entity's model data, for items from the stack (through the item overrides).
 ^/
public final class ShapedBlockModel implements IDynamicBakedModel {
    private final TextureAtlasSprite fallbackParticle;
    private final ItemTransforms transforms;
    private final ItemOverrides overrides;

    private ShapedBlockModel(TextureAtlasSprite fallbackParticle, ItemTransforms transforms) {
        this.fallbackParticle = fallbackParticle;
        this.transforms = transforms;
        this.overrides = new ShapedItemModel.Overrides(transforms);
    }

    private static Map<RenderType, ShapeQuads.LayerQuads> geometry(@Nullable BlockState state, ModelData extraData) {
        ShapeData data = extraData.get(ShapedBlockEntity.SHAPE_PROPERTY);
        if (data == null || state == null || !(state.getBlock() instanceof ShapedBlock)) return Map.of();
        return ShapeQuads.block(data, ShapedBlock.orientation(state));
*///?} elif >=1.21.3 <1.21.4 {
/*import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.item.ShapeData;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BakedOverrides;
import net.minecraft.client.renderer.block.model.ItemOverride;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import org.jetbrains.annotations.Nullable;

/^*
 * Block and item model that builds its geometry from the shape and material: for blocks
 * from the block entity's model data, for items from the stack (through the item overrides).
 ^/
public final class ShapedBlockModel implements IDynamicBakedModel {
    private final TextureAtlasSprite fallbackParticle;
    private final ItemTransforms transforms;
    private final BakedOverrides overrides;

    private ShapedBlockModel(TextureAtlasSprite fallbackParticle, ItemTransforms transforms) {
        this.fallbackParticle = fallbackParticle;
        this.transforms = transforms;
        this.overrides = new ShapedItemModel.Overrides(transforms);
    }

    private static Map<RenderType, ShapeQuads.LayerQuads> geometry(@Nullable BlockState state, ModelData extraData) {
        ShapeData data = extraData.get(ShapedBlockEntity.SHAPE_PROPERTY);
        if (data == null || state == null || !(state.getBlock() instanceof ShapedBlock)) return Map.of();
        return ShapeQuads.block(data, ShapedBlock.orientation(state));
*///?} elif fabric && >=26.3 {
/*import com.mojang.serialization.MapCodec;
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

/^* Block model that builds its geometry from the block entity's shape and material. ^/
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
*///?} elif >=26.1.2 {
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
//?} elif fabric && <1.21.4 {
/*import dev.shapescraft.block.ShapedBlock;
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

/^*
 * Block and item model that builds its geometry from the shape and material: for blocks
 * from the block entity's render data, for items from the stack.
 ^/
public final class ShapedBlockModel implements BakedModel, FabricBakedModel {
    private final TextureAtlasSprite fallbackParticle;
    private final ItemTransforms transforms;

    private ShapedBlockModel(TextureAtlasSprite fallbackParticle, ItemTransforms transforms) {
        this.fallbackParticle = fallbackParticle;
        this.transforms = transforms;
*///?} elif <1.21.4 {
/*import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.item.ShapeData;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import org.jetbrains.annotations.Nullable;

/^*
 * Block and item model that builds its geometry from the shape and material: for blocks
 * from the block entity's model data, for items from the stack (through the item overrides).
 ^/
public final class ShapedBlockModel implements IDynamicBakedModel {
    private final TextureAtlasSprite fallbackParticle;
    private final ItemTransforms transforms;
    private final ItemOverrides overrides;

    private ShapedBlockModel(TextureAtlasSprite fallbackParticle, ItemTransforms transforms) {
        this.fallbackParticle = fallbackParticle;
        this.transforms = transforms;
        this.overrides = new ShapedItemModel.Overrides(transforms);
    }

    private static Map<RenderType, ShapeQuads.LayerQuads> geometry(@Nullable BlockState state, ModelData extraData) {
        ShapeData data = extraData.get(ShapedBlockEntity.SHAPE_PROPERTY);
        if (data == null || state == null || !(state.getBlock() instanceof ShapedBlock)) return Map.of();
        return ShapeQuads.block(data, ShapedBlock.orientation(state));
*///?} elif fabric && <1.21.5 {
/*import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.item.ShapeData;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedModelDeserializer;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.TextureSlots;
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
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/^* Block model that builds its geometry from the block entity's shape and material. ^/
public final class ShapedBlockModel implements BakedModel {
    private final TextureAtlasSprite particle;

    private ShapedBlockModel(TextureAtlasSprite particle) {
        this.particle = particle;
*///?} elif <1.21.5 {
/*import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.item.ShapeData;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.UnbakedModelLoader;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

/^* Block model that builds its geometry from the block entity's shape and material. ^/
public final class ShapedBlockModel implements IDynamicBakedModel {
    private final TextureAtlasSprite fallbackParticle;

    private ShapedBlockModel(TextureAtlasSprite fallbackParticle) {
        this.fallbackParticle = fallbackParticle;
    }

    private static Map<RenderType, ShapeQuads.LayerQuads> geometry(@Nullable BlockState state, ModelData extraData) {
        ShapeData data = extraData.get(ShapedBlockEntity.SHAPE_PROPERTY);
        if (data == null || state == null || !(state.getBlock() instanceof ShapedBlock)) return Map.of();
        return ShapeQuads.block(data, ShapedBlock.orientation(state));
*///?} elif fabric && <1.21.11 {
/*import com.mojang.serialization.MapCodec;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.item.ShapeData;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/^* Block model that builds its geometry from the block entity's shape and material. ^/
public final class ShapedBlockModel implements BlockStateModel {
    private static final Object NO_DATA = new Object();

    private record GeometryKey(ShapeData data, int orientation) {
    }

    private final TextureAtlasSprite fallbackParticle;

    private ShapedBlockModel(TextureAtlasSprite fallbackParticle) {
        this.fallbackParticle = fallbackParticle;
    }

    private static @Nullable ShapeData data(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof ShapedBlock)) return null;
        return level.getBlockEntityRenderData(pos) instanceof ShapeData data ? data : null;
*///?} elif fabric {
/*import com.mojang.serialization.MapCodec;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.item.ShapeData;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/^* Block model that builds its geometry from the block entity's shape and material. ^/
public final class ShapedBlockModel implements BlockStateModel {
    private static final Object NO_DATA = new Object();

    private record GeometryKey(ShapeData data, int orientation) {
    }

    private final TextureAtlasSprite fallbackParticle;

    private ShapedBlockModel(TextureAtlasSprite fallbackParticle) {
        this.fallbackParticle = fallbackParticle;
    }

    private static @Nullable ShapeData data(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof ShapedBlock)) return null;
        return level.getBlockEntityRenderData(pos) instanceof ShapeData data ? data : null;
*///?} elif <1.21.11 {
/*import com.mojang.serialization.MapCodec;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.item.ShapeData;
import java.util.List;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

/^* Block model that builds its geometry from the block entity's shape and material. ^/
public final class ShapedBlockModel implements DynamicBlockStateModel {
    private static final Object NO_DATA = new Object();

    private record GeometryKey(ShapeData data, int orientation) {
    }

    private final TextureAtlasSprite fallbackParticle;

    private ShapedBlockModel(TextureAtlasSprite fallbackParticle) {
        this.fallbackParticle = fallbackParticle;
    }

    private static ShapeData data(BlockAndTintGetter level, BlockPos pos) {
        return level.getModelData(pos).get(ShapedBlockEntity.SHAPE_PROPERTY);
*///?} else {
/*import com.mojang.serialization.MapCodec;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.item.ShapeData;
import java.util.List;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

/^* Block model that builds its geometry from the block entity's shape and material. ^/
public final class ShapedBlockModel implements DynamicBlockStateModel {
    private static final Object NO_DATA = new Object();

    private record GeometryKey(ShapeData data, int orientation) {
    }

    private final TextureAtlasSprite fallbackParticle;

    private ShapedBlockModel(TextureAtlasSprite fallbackParticle) {
        this.fallbackParticle = fallbackParticle;
    }

    private static ShapeData data(BlockAndTintGetter level, BlockPos pos) {
        return level.getModelData(pos).get(ShapedBlockEntity.SHAPE_PROPERTY);
*///?}
    }

    @Override
    //? if forge {
    /*public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
                                    ModelData extraData, @Nullable RenderType renderType) {
        Map<RenderType, ShapeQuads.LayerQuads> geometry = geometry(state, extraData);
        if (geometry.isEmpty()) return List.of();
        if (renderType != null) {
            ShapeQuads.LayerQuads layer = geometry.get(renderType);
            return layer == null ? List.of() : layer.get(side);
        }
        List<BakedQuad> all = new ArrayList<>();
        geometry.values().forEach(layer -> all.addAll(layer.get(side)));
        return all;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        Map<RenderType, ShapeQuads.LayerQuads> geometry = geometry(state, data);
        return geometry.isEmpty() ? ChunkRenderTypeSet.none() : ChunkRenderTypeSet.of(geometry.keySet());
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        ShapeData shape = data.get(ShapedBlockEntity.SHAPE_PROPERTY);
        return shape != null ? MaterialFaces.of(shape.material()).particle() : fallbackParticle;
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
        return overrides;
    }

    public static final class Geometry implements IUnbakedGeometry<Geometry> {
        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter,
                               ModelState modelState, ItemOverrides overrides, net.minecraft.resources.ResourceLocation modelLocation) {
            TextureAtlasSprite particle = spriteGetter.apply(context.getMaterial("particle"));
            return new ShapedBlockModel(particle, context.getTransforms());
        }
    }

    public static final class Loader implements IGeometryLoader<Geometry> {
        public static final Loader INSTANCE = new Loader();

        private Loader() {
    *///?} elif <1.21.1 {
    /*public boolean isVanillaAdapter() {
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

    /^* Unbaked form; takes the item transforms of {@code minecraft:block/block}. ^/
    public static final class Unbaked implements UnbakedModel {
        private static final ResourceLocation BLOCK = new ResourceLocation("block/block");
        private static final Material PARTICLE = new Material(TextureAtlas.LOCATION_BLOCKS,
                new ResourceLocation("block/oak_planks"));
        private ItemTransforms transforms = ItemTransforms.NO_TRANSFORMS;

        @Override
        public Collection<ResourceLocation> getDependencies() {
            return List.of(BLOCK);
    *///?} elif >=1.21.3 <1.21.4 {
    /*public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
                                    ModelData extraData, @Nullable RenderType renderType) {
        Map<RenderType, ShapeQuads.LayerQuads> geometry = geometry(state, extraData);
        if (geometry.isEmpty()) return List.of();
        if (renderType != null) {
            ShapeQuads.LayerQuads layer = geometry.get(renderType);
            return layer == null ? List.of() : layer.get(side);
        }
        List<BakedQuad> all = new ArrayList<>();
        geometry.values().forEach(layer -> all.addAll(layer.get(side)));
        return all;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        Map<RenderType, ShapeQuads.LayerQuads> geometry = geometry(state, data);
        return geometry.isEmpty() ? ChunkRenderTypeSet.none() : ChunkRenderTypeSet.of(geometry.keySet());
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        ShapeData shape = data.get(ShapedBlockEntity.SHAPE_PROPERTY);
        return shape != null ? MaterialFaces.of(shape.material()).particle() : fallbackParticle;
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
    public BakedOverrides overrides() {
        return overrides;
    }

    public static final class Geometry implements IUnbakedGeometry<Geometry> {
        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter,
                               ModelState modelState, List<ItemOverride> overrides) {
            TextureAtlasSprite particle = spriteGetter.apply(context.getMaterial("particle"));
            return new ShapedBlockModel(particle, context.getTransforms());
        }
    }

    public static final class Loader implements IGeometryLoader<Geometry> {
        public static final Loader INSTANCE = new Loader();

        private Loader() {
    *///?} elif fabric && >=26.3 {
    /*public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state,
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
    *///?} elif >=26.1.2 {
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
    //?} elif fabric && <1.21.4 {
    /*public boolean isVanillaAdapter() {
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

    /^* Unbaked form; takes the item transforms of {@code minecraft:block/block}. ^/
    public static final class Unbaked implements UnbakedModel {
        private static final ResourceLocation BLOCK = ResourceLocation.withDefaultNamespace("block/block");
        private static final Material PARTICLE = new Material(TextureAtlas.LOCATION_BLOCKS,
                ResourceLocation.withDefaultNamespace("block/oak_planks"));
        private ItemTransforms transforms = ItemTransforms.NO_TRANSFORMS;

        @Override
        public Collection<ResourceLocation> getDependencies() {
            return List.of(BLOCK);
    *///?} elif <1.21.4 {
    /*public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
                                    ModelData extraData, @Nullable RenderType renderType) {
        Map<RenderType, ShapeQuads.LayerQuads> geometry = geometry(state, extraData);
        if (geometry.isEmpty()) return List.of();
        if (renderType != null) {
            ShapeQuads.LayerQuads layer = geometry.get(renderType);
            return layer == null ? List.of() : layer.get(side);
        }
        List<BakedQuad> all = new ArrayList<>();
        geometry.values().forEach(layer -> all.addAll(layer.get(side)));
        return all;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        Map<RenderType, ShapeQuads.LayerQuads> geometry = geometry(state, data);
        return geometry.isEmpty() ? ChunkRenderTypeSet.none() : ChunkRenderTypeSet.of(geometry.keySet());
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        ShapeData shape = data.get(ShapedBlockEntity.SHAPE_PROPERTY);
        return shape != null ? MaterialFaces.of(shape.material()).particle() : fallbackParticle;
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
        return overrides;
    }

    public static final class Geometry implements IUnbakedGeometry<Geometry> {
        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter,
                               ModelState modelState, ItemOverrides overrides) {
            TextureAtlasSprite particle = spriteGetter.apply(context.getMaterial("particle"));
            return new ShapedBlockModel(particle, context.getTransforms());
        }
    }

    public static final class Loader implements IGeometryLoader<Geometry> {
        public static final Loader INSTANCE = new Loader();

        private Loader() {
    *///?} elif fabric && <1.21.5 {
    /*public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockState state, BlockPos pos,
                               Supplier<RandomSource> random, Predicate<@Nullable Direction> cullTest) {
        if (!(state.getBlock() instanceof ShapedBlock)) return;
        if (!(level.getBlockEntityRenderData(pos) instanceof ShapeData data)) return;
        ShapeQuads.part(data, ShapedBlock.orientation(state)).mesh().outputTo(emitter);
    }

    @Override
    public void emitItemQuads(QuadEmitter emitter, Supplier<RandomSource> random) {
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
        return ItemTransforms.NO_TRANSFORMS;
    }

    public static final class Geometry implements UnbakedModel {
        @Override
        public void resolveDependencies(Resolver resolver) {
        }

        @Override
        public BakedModel bake(TextureSlots slots, ModelBaker baker, ModelState state, boolean ambientOcclusion,
                               boolean blockLight, ItemTransforms transforms) {
            MaterialFaces.clearCache();
            ShapeQuads.clearCache();
            return new ShapedBlockModel(baker.sprites().get(new Material(TextureAtlas.LOCATION_BLOCKS,
                    ResourceLocation.withDefaultNamespace("block/oak_planks"))));
        }
    }

    public static final class Deserializer implements UnbakedModelDeserializer {
        public static final Deserializer INSTANCE = new Deserializer();

        private Deserializer() {
    *///?} elif fabric {
    /*public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state,
                          RandomSource random, Predicate<@Nullable Direction> cullTest) {
        ShapeData data = data(level, pos, state);
        if (data != null) ShapeQuads.part(data, ShapedBlock.orientation(state)).mesh().outputTo(emitter);
    }

    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        ShapeData data = data(level, pos, state);
        return data == null ? NO_DATA : new GeometryKey(data, ShapedBlock.orientation(state).index());
    }

    @Override
    public TextureAtlasSprite particleSprite(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        ShapeData data = data(level, pos, state);
        return data != null ? MaterialFaces.of(data.material()).particle() : fallbackParticle;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockModelPart> parts) {
    }

    @Override
    public TextureAtlasSprite particleIcon() {
        return fallbackParticle;
    }

    public record Unbaked() implements CustomUnbakedBlockStateModel {
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
            return CODEC;
    *///?} elif <1.21.5 {
    /*public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
                                    ModelData extraData, @Nullable RenderType renderType) {
        Map<RenderType, ShapeQuads.LayerQuads> geometry = geometry(state, extraData);
        if (geometry.isEmpty()) return List.of();
        if (renderType != null) {
            ShapeQuads.LayerQuads layer = geometry.get(renderType);
            return layer == null ? List.of() : layer.get(side);
        }
        List<BakedQuad> all = new ArrayList<>();
        geometry.values().forEach(layer -> all.addAll(layer.get(side)));
        return all;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        Map<RenderType, ShapeQuads.LayerQuads> geometry = geometry(state, data);
        return geometry.isEmpty() ? ChunkRenderTypeSet.none() : ChunkRenderTypeSet.of(geometry.keySet());
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        ShapeData shape = data.get(ShapedBlockEntity.SHAPE_PROPERTY);
        return shape != null ? MaterialFaces.of(shape.material()).particle() : fallbackParticle;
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
        return fallbackParticle;
    }

    @Override
    public ItemTransforms getTransforms() {
        return ItemTransforms.NO_TRANSFORMS;
    }

    public static final class Geometry implements UnbakedModel {
        @Override
        public void resolveDependencies(Resolver resolver) {
    *///?} else {
    /*public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockModelPart> parts) {
        ShapeData data = data(level, pos);
        if (data != null && state.getBlock() instanceof ShapedBlock) {
            parts.addAll(ShapeQuads.parts(data, ShapedBlock.orientation(state)));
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
    public TextureAtlasSprite particleIcon(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        ShapeData data = data(level, pos);
        return data != null ? MaterialFaces.of(data.material()).particle() : fallbackParticle;
    }

    @Override
    @Deprecated
    public TextureAtlasSprite particleIcon() {
        return fallbackParticle;
    }

    public record Unbaked() implements CustomUnbakedBlockStateModel {
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
            return CODEC;
    *///?}
        }

        @Override
        //? if fabric && >=26.3 {
        /*public void resolveDependencies(ResolvableModel.Resolver resolver) {
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            MaterialFaces.clearCache();
            ShapeQuads.clearCache();
            return new ShapedBlockModel(baker.missingBlockModelPart().particleMaterial());
        *///?} elif >=26.1.2 {
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            return new ShapedBlockModel(baker.missingBlockModelPart().particleMaterial());
        //?} elif fabric && <1.21.1 {
        /*public void resolveParents(Function<ResourceLocation, UnbakedModel> resolver) {
            if (resolver.apply(BLOCK) instanceof BlockModel block) {
                block.resolveParents(resolver);
                transforms = block.getTransforms();
            }
        }

        @Override
        public BakedModel bake(ModelBaker baker, Function<Material, TextureAtlasSprite> sprites, ModelState state, ResourceLocation location) {
            MaterialFaces.clearCache();
            ShapeQuads.clearCache();
            return new ShapedBlockModel(sprites.apply(PARTICLE), transforms);
        *///?} elif fabric && <1.21.4 {
        /*public void resolveParents(Function<ResourceLocation, UnbakedModel> resolver) {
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
        *///?} elif <1.21.4 {
        /*public Geometry read(JsonObject json, JsonDeserializationContext context) {
            return new Geometry();
        *///?} elif fabric && <1.21.5 {
        /*public UnbakedModel deserialize(JsonObject json, JsonDeserializationContext context) {
            return new Geometry();
        *///?} elif <1.21.5 {
        /*public BakedModel bake(TextureSlots slots, ModelBaker baker, ModelState state, boolean ambientOcclusion,
                               boolean blockLight, ItemTransforms transforms) {
            return new ShapedBlockModel(baker.sprites().get(new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("block/oak_planks"))));
        }
    }

    public static final class Loader implements UnbakedModelLoader<Geometry> {
        public static final Loader INSTANCE = new Loader();

        private Loader() {
        }

        @Override
        public Geometry read(JsonObject json, JsonDeserializationContext context) {
            return new Geometry();
        *///?} elif fabric && <1.21.11 {
        /*public void resolveDependencies(ResolvableModel.Resolver resolver) {
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            MaterialFaces.clearCache();
            ShapeQuads.clearCache();
            return new ShapedBlockModel(baker.sprites().get(new Material(TextureAtlas.LOCATION_BLOCKS, MissingTextureAtlasSprite.getLocation()), () -> "shapescraft:shaped"));
        *///?} elif fabric {
        /*public void resolveDependencies(ResolvableModel.Resolver resolver) {
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            MaterialFaces.clearCache();
            ShapeQuads.clearCache();
            return new ShapedBlockModel(baker.missingBlockModelPart().particleIcon());
        *///?} elif <1.21.11 {
        /*public void resolveDependencies(ResolvableModel.Resolver resolver) {
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            return new ShapedBlockModel(baker.sprites().get(new Material(TextureAtlas.LOCATION_BLOCKS, MissingTextureAtlasSprite.getLocation()), () -> "shapescraft:shaped"));
        *///?} else {
        /*public void resolveDependencies(ResolvableModel.Resolver resolver) {
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            return new ShapedBlockModel(baker.missingBlockModelPart().particleIcon());
        *///?}
        }
    }
}
