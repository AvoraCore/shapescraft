package dev.shapescraft.client;

import dev.shapescraft.ShapesCraft;
import dev.shapescraft.registry.ModRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import dev.shapescraft.geom.ShapeLibrary;
import dev.shapescraft.item.ShapedBlockItem;

@Mod(value = ShapesCraft.MOD_ID, dist = Dist.CLIENT)
public final class ShapesCraftClient {
    public ShapesCraftClient(IEventBus modBus) {
        modBus.addListener(ModelEvent.RegisterGeometryLoaders.class,
                e -> e.register(ShapesCraft.id("shaped"), ShapedBlockModel.Loader.INSTANCE));
        modBus.addListener(RegisterColorHandlersEvent.Item.class,
                e -> e.register((stack, tintIndex) -> tintIndex < 0 ? -1
                        : ShapeTint.itemColor(ShapedBlockItem.data(stack).material(), tintIndex), ModRegistry.SHAPED_BLOCK_ITEM.get()));
        modBus.addListener(RegisterColorHandlersEvent.Block.class,
                e -> e.register(ShapeTint.INSTANCE, ModRegistry.SHAPED_BLOCK.get()));
        modBus.addListener(RegisterMenuScreensEvent.class,
                e -> e.register(ModRegistry.SHAPING_TABLE_MENU.get(), ShapingTableScreen::new));
        modBus.addListener(ModelEvent.BakingCompleted.class, e -> {
            MaterialFaces.clearCache();
            ShapeQuads.clearCache();
        });
        modBus.addListener(RegisterClientExtensionsEvent.class,
                e -> e.registerBlock(ShapedBlockParticles.INSTANCE, ModRegistry.SHAPED_BLOCK.get()));
        NeoForge.EVENT_BUS.addListener(RenderHighlightEvent.Block.class, ShapeOutlineRenderer::onHighlight);
        ShapeLibrary.warmUpOutlines();
    }
}
