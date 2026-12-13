package dev.shapescraft.client;

import dev.shapescraft.ShapesCraft;
import dev.shapescraft.geom.ShapeLibrary;
import dev.shapescraft.registry.ModRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemModels;

public final class ShapesCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CustomUnbakedBlockStateModel.register(ShapesCraft.id("shaped"), ShapedBlockModel.Unbaked.CODEC);
        ItemModels.ID_MAPPER.put(ShapesCraft.id("shaped"), ShapedItemModel.Unbaked.MAP_CODEC);
        ColorProviderRegistry.BLOCK.register(ShapeTint.INSTANCE, ModRegistry.SHAPED_BLOCK);
        MenuScreens.register(ModRegistry.SHAPING_TABLE_MENU, ShapingTableScreen::new);
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register(ShapeOutlineRenderer::beforeOutline);
        ShapeLibrary.warmUpOutlines();
    }
}
