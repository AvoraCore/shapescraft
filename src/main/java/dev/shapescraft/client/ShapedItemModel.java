package dev.shapescraft.client;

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

/** Item model for shaped pieces; geometry and tint come from the stack's shape data. */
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
