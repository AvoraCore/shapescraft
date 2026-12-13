package dev.shapescraft.client;

import dev.shapescraft.ShapesCraft;
import dev.shapescraft.geom.ShapeLibrary;
import dev.shapescraft.item.ShapedBlockItem;
import dev.shapescraft.registry.ModRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.resources.ResourceLocation;

public final class ShapesCraftClient implements ClientModInitializer {
    private static final ResourceLocation BLOCK_MODEL = ShapesCraft.id("block/shaped");
    private static final ResourceLocation ITEM_MODEL = ShapesCraft.id("item/shaped_block");

    @Override
    public void onInitializeClient() {
        ModelLoadingPlugin.register(context -> context.resolveModel().register(c -> {
            ResourceLocation id = c.id();
            return id.equals(BLOCK_MODEL) || id.equals(ITEM_MODEL) ? new ShapedBlockModel.Unbaked() : null;
        }));
        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex < 0 ? -1
                : ShapeTint.itemColor(ShapedBlockItem.data(stack).material(), tintIndex), ModRegistry.SHAPED_BLOCK_ITEM);
        ColorProviderRegistry.BLOCK.register(ShapeTint.INSTANCE, ModRegistry.SHAPED_BLOCK);
        MenuScreens.register(ModRegistry.SHAPING_TABLE_MENU, ShapingTableScreen::new);
        WorldRenderEvents.BLOCK_OUTLINE.register(ShapeOutlineRenderer::onOutline);
        ShapeLibrary.warmUpOutlines();
    }
}
