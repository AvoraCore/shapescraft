package dev.shapescraft.client;

import dev.shapescraft.ShapesCraft;
//? if forge {
/*import dev.shapescraft.geom.ShapeLibrary;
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
*///?} elif fabric && >=26.4 {
/*import dev.shapescraft.geom.ShapeLibrary;
import dev.shapescraft.registry.ModRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import dev.shapescraft.menu.ShapingTableMenu;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Registry;

public final class ShapesCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CustomUnbakedBlockStateModel.register(ShapesCraft.id("shaped"), ShapedBlockModel.Unbaked.CODEC);
        Registry.register(BuiltInClientRegistries.ITEM_MODEL_TYPE, ShapesCraft.id("shaped"), ShapedItemModel.Unbaked.MAP_CODEC);
        BlockColorRegistry.register(ShapeTint.sources(), ModRegistry.SHAPED_BLOCK);
        // the screen is found under the id of its menu type
        Registry.register(BuiltInClientRegistries.MENU_SCREEN, ShapesCraft.id("shaping_table"),
                (MenuScreens.ScreenConstructor<ShapingTableMenu, ShapingTableScreen>) ShapingTableScreen::new);
        LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register(ShapeOutlineRenderer::beforeOutline);
*///?} elif fabric && >=26.3 {
/*import dev.shapescraft.geom.ShapeLibrary;
import dev.shapescraft.registry.ModRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemModels;

public final class ShapesCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CustomUnbakedBlockStateModel.register(ShapesCraft.id("shaped"), ShapedBlockModel.Unbaked.CODEC);
        ItemModels.ID_MAPPER.put(ShapesCraft.id("shaped"), ShapedItemModel.Unbaked.MAP_CODEC);
        BlockColorRegistry.register(ShapeTint.sources(), ModRegistry.SHAPED_BLOCK);
        MenuScreens.register(ModRegistry.SHAPING_TABLE_MENU, ShapingTableScreen::new);
        LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register(ShapeOutlineRenderer::beforeOutline);
*///?} elif >=26.4 {
/*import dev.shapescraft.menu.ShapingTableMenu;
import dev.shapescraft.registry.ModRegistry;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;
import dev.shapescraft.geom.ShapeLibrary;

@Mod(value = ShapesCraft.MOD_ID, dist = Dist.CLIENT)
public final class ShapesCraftClient {
    public ShapesCraftClient(IEventBus modBus) {
        modBus.addListener(RegisterEvent.class, e -> {
            e.register(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE, ShapesCraft.id("shaped"), () -> ShapedBlockModel.Unbaked.CODEC);
            e.register(ClientRegistries.ITEM_MODEL_TYPE, ShapesCraft.id("shaped"), () -> ShapedItemModel.Unbaked.MAP_CODEC);
            // the screen is found under the id of its menu type
            e.register(ClientRegistries.MENU_SCREEN, ShapesCraft.id("shaping_table"),
                    () -> (MenuScreens.ScreenConstructor<ShapingTableMenu, ShapingTableScreen>) ShapingTableScreen::new);
        });
        modBus.addListener(RegisterColorHandlersEvent.BlockTintSources.class,
                e -> e.register(ShapeTint.sources(), ModRegistry.SHAPED_BLOCK.get()));
        modBus.addListener(ModelEvent.BakingCompleted.class, e -> {
            MaterialFaces.clearCache();
            ShapeQuads.clearCache();
        });
        modBus.addListener(RegisterClientExtensionsEvent.class,
                e -> e.registerBlock(ShapedBlockParticles.INSTANCE, ModRegistry.SHAPED_BLOCK.get()));
        NeoForge.EVENT_BUS.addListener(ExtractBlockOutlineRenderStateEvent.class, ShapeOutlineRenderer::onExtract);
*///?} elif >=26.1.2 {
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
//?} elif fabric && <1.21.4 {
/*import dev.shapescraft.geom.ShapeLibrary;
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
*///?} elif <1.21.4 {
/*import dev.shapescraft.registry.ModRegistry;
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
*///?} elif fabric && <1.21.5 {
/*import dev.shapescraft.geom.ShapeLibrary;
import dev.shapescraft.registry.ModRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedModelDeserializer;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemModels;

public final class ShapesCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        UnbakedModelDeserializer.register(ShapesCraft.id("shaped"), ShapedBlockModel.Deserializer.INSTANCE);
        ItemModels.ID_MAPPER.put(ShapesCraft.id("shaped"), ShapedItemModel.Unbaked.MAP_CODEC);
        ColorProviderRegistry.BLOCK.register(ShapeTint.INSTANCE, ModRegistry.SHAPED_BLOCK);
        MenuScreens.register(ModRegistry.SHAPING_TABLE_MENU, ShapingTableScreen::new);
        WorldRenderEvents.BLOCK_OUTLINE.register(ShapeOutlineRenderer::onOutline);
*///?} elif <1.21.5 {
/*import dev.shapescraft.registry.ModRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;

import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import dev.shapescraft.geom.ShapeLibrary;

@Mod(value = ShapesCraft.MOD_ID, dist = Dist.CLIENT)
public final class ShapesCraftClient {
    public ShapesCraftClient(IEventBus modBus) {
        modBus.addListener(ModelEvent.RegisterLoaders.class,
                e -> e.register(ShapesCraft.id("shaped"), ShapedBlockModel.Loader.INSTANCE));
        modBus.addListener(RegisterItemModelsEvent.class,
                e -> e.register(ShapesCraft.id("shaped"), ShapedItemModel.Unbaked.MAP_CODEC));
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
*///?} elif fabric && <1.21.11 {
/*import dev.shapescraft.geom.ShapeLibrary;
import dev.shapescraft.registry.ModRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemModels;

public final class ShapesCraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CustomUnbakedBlockStateModel.register(ShapesCraft.id("shaped"), ShapedBlockModel.Unbaked.CODEC);
        ItemModels.ID_MAPPER.put(ShapesCraft.id("shaped"), ShapedItemModel.Unbaked.MAP_CODEC);
        ColorProviderRegistry.BLOCK.register(ShapeTint.INSTANCE, ModRegistry.SHAPED_BLOCK);
        MenuScreens.register(ModRegistry.SHAPING_TABLE_MENU, ShapingTableScreen::new);
        WorldRenderEvents.BLOCK_OUTLINE.register(ShapeOutlineRenderer::onOutline);
*///?} elif fabric {
/*import dev.shapescraft.geom.ShapeLibrary;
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
*///?} elif <1.21.9 {
/*import dev.shapescraft.registry.ModRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterBlockStateModels;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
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
*///?} else {
/*import dev.shapescraft.registry.ModRegistry;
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
        NeoForge.EVENT_BUS.addListener(ExtractBlockOutlineRenderStateEvent.class, ShapeOutlineRenderer::onExtract);
*///?}
        ShapeLibrary.warmUpOutlines();
    }
}
