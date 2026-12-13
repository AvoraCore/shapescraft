package dev.shapescraft.client;

import dev.shapescraft.ShapesCraft;
import dev.shapescraft.geom.ShapeLibrary;
import dev.shapescraft.item.ShapedBlockItem;
import dev.shapescraft.registry.ModRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class ShapesCraftClient {
    private ShapesCraftClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((ModelEvent.RegisterGeometryLoaders e) ->
                e.register("shaped", ShapedBlockModel.Loader.INSTANCE));
        modBus.addListener((RegisterColorHandlersEvent.Item e) ->
                e.register((stack, tintIndex) -> tintIndex < 0 ? -1
                        : ShapeTint.itemColor(ShapedBlockItem.data(stack).material(), tintIndex), ModRegistry.SHAPED_BLOCK_ITEM.get()));
        modBus.addListener((RegisterColorHandlersEvent.Block e) ->
                e.register(ShapeTint.INSTANCE, ModRegistry.SHAPED_BLOCK.get()));
        modBus.addListener((FMLClientSetupEvent e) ->
                e.enqueueWork(() -> MenuScreens.register(ModRegistry.SHAPING_TABLE_MENU.get(), ShapingTableScreen::new)));
        modBus.addListener((ModelEvent.BakingCompleted e) -> {
            MaterialFaces.clearCache();
            ShapeQuads.clearCache();
        });
        MinecraftForge.EVENT_BUS.addListener(ShapeOutlineRenderer::onHighlight);
        ShapeLibrary.warmUpOutlines();
    }
}
