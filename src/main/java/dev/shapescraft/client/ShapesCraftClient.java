package dev.shapescraft.client;

import dev.shapescraft.ShapesCraft;
import dev.shapescraft.registry.ModRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterBlockStateModels;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import dev.shapescraft.geom.ShapeLibrary;

@Mod(value = ShapesCraft.MOD_ID, dist = Dist.CLIENT)
public final class ShapesCraftClient {
    public ShapesCraftClient(IEventBus modBus) {
        modBus.addListener(RegisterBlockStateModels.class,
                e -> e.registerModel(ShapesCraft.id("shaped"), ShapedBlockModel.Unbaked.CODEC));
        modBus.addListener(RegisterItemModelsEvent.class,
                e -> e.register(ShapesCraft.id("shaped"), ShapedItemModel.Unbaked.MAP_CODEC));
        modBus.addListener(RegisterColorHandlersEvent.BlockTintSources.class,
                e -> e.register(ShapeTint.sources(), ModRegistry.SHAPED_BLOCK.get()));
        modBus.addListener(RegisterMenuScreensEvent.class,
                e -> e.register(ModRegistry.SHAPING_TABLE_MENU.get(), ShapingTableScreen::new));
        modBus.addListener(ModelEvent.BakingCompleted.class, e -> {
            MaterialFaces.clearCache();
            ShapeQuads.clearCache();
        });
        modBus.addListener(RegisterClientExtensionsEvent.class,
                e -> e.registerBlock(ShapedBlockParticles.INSTANCE, ModRegistry.SHAPED_BLOCK.get()));
        NeoForge.EVENT_BUS.addListener(ExtractBlockOutlineRenderStateEvent.class, ShapeOutlineRenderer::onExtract);
        ShapeLibrary.warmUpOutlines();
    }
}
