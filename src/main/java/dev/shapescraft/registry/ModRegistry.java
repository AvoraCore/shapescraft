package dev.shapescraft.registry;

import dev.shapescraft.ShapesCraft;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.block.ShapingTableBlock;
import dev.shapescraft.geom.Shape;
import dev.shapescraft.geom.ShapeLibrary;
//? if forge {
/*import dev.shapescraft.item.PatternCopierItem;
import dev.shapescraft.item.ShapedBlockItem;
import dev.shapescraft.item.TurningKeyItem;
import dev.shapescraft.menu.ShapingTableMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
*///?} elif <1.21.1 {
/*import dev.shapescraft.item.PatternCopierItem;
import dev.shapescraft.item.ShapedBlockItem;
import dev.shapescraft.item.TurningKeyItem;
import dev.shapescraft.menu.ShapingTableMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
*///?} elif fabric && <1.21.4 {
/*import dev.shapescraft.item.PatternCopierItem;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import dev.shapescraft.item.TurningKeyItem;
import dev.shapescraft.menu.ShapingTableMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
*///?} elif fabric && <1.21.11 {
/*import dev.shapescraft.item.PatternCopierItem;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import dev.shapescraft.item.TurningKeyItem;
import dev.shapescraft.menu.ShapingTableMenu;
import java.util.function.Function;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
*///?} elif fabric {
/*import dev.shapescraft.item.PatternCopierItem;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import dev.shapescraft.item.TurningKeyItem;
import dev.shapescraft.menu.ShapingTableMenu;
import java.util.function.Function;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
*///?} elif <1.21.10 {
/*import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import dev.shapescraft.item.PatternCopierItem;
import dev.shapescraft.item.TurningKeyItem;
import dev.shapescraft.menu.ShapingTableMenu;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab;
*///?} else {
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.item.ShapedBlockItem;
import dev.shapescraft.item.PatternCopierItem;
import dev.shapescraft.item.TurningKeyItem;
import dev.shapescraft.menu.ShapingTableMenu;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
//? if forge {
/*import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRegistry {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ShapesCraft.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ShapesCraft.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ShapesCraft.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ShapesCraft.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ShapesCraft.MOD_ID);

    public static final RegistryObject<ShapedBlock> SHAPED_BLOCK = BLOCKS.register("shaped_block", () -> new ShapedBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion().dynamicShape()
                    .isSuffocating((s, l, pos) -> false)
                    .lightLevel(s -> s.getValue(ShapedBlock.LIGHT))));
    public static final RegistryObject<ShapingTableBlock> SHAPING_TABLE = BLOCKS.register("shaping_table", () -> new ShapingTableBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).noOcclusion()));

    public static final RegistryObject<ShapedBlockItem> SHAPED_BLOCK_ITEM = ITEMS.register("shaped_block",
            () -> new ShapedBlockItem(SHAPED_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> SHAPING_TABLE_ITEM = ITEMS.register("shaping_table",
            () -> new BlockItem(SHAPING_TABLE.get(), new Item.Properties()));
    public static final RegistryObject<TurningKeyItem> TURNING_KEY = ITEMS.register("turning_key",
            () -> new TurningKeyItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<PatternCopierItem> PATTERN_COPIER = ITEMS.register("pattern_copier",
            () -> new PatternCopierItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<BlockEntityType<ShapedBlockEntity>> SHAPED_BLOCK_ENTITY = BLOCK_ENTITIES.register("shaped_block",
            () -> BlockEntityType.Builder.of(ShapedBlockEntity::new, SHAPED_BLOCK.get()).build(null));

    public static final RegistryObject<MenuType<ShapingTableMenu>> SHAPING_TABLE_MENU = MENUS.register("shaping_table",
            () -> IForgeMenuType.create((id, inv, buf) -> new ShapingTableMenu(id, inv)));
*///?} elif <1.21.1 {
/*import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModRegistry {
    public static final ShapedBlock SHAPED_BLOCK = Registry.register(BuiltInRegistries.BLOCK, ShapesCraft.id("shaped_block"),
            new ShapedBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD)
                    .noOcclusion().dynamicShape().isSuffocating((s, l, pos) -> false)
                    .lightLevel(s -> s.getValue(ShapedBlock.LIGHT))));
    public static final ShapingTableBlock SHAPING_TABLE = Registry.register(BuiltInRegistries.BLOCK, ShapesCraft.id("shaping_table"),
            new ShapingTableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).noOcclusion()));

    public static final ShapedBlockItem SHAPED_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM, ShapesCraft.id("shaped_block"),
            new ShapedBlockItem(SHAPED_BLOCK, new Item.Properties()));
    public static final BlockItem SHAPING_TABLE_ITEM = Registry.register(BuiltInRegistries.ITEM, ShapesCraft.id("shaping_table"),
            new BlockItem(SHAPING_TABLE, new Item.Properties()));
    public static final TurningKeyItem TURNING_KEY = Registry.register(BuiltInRegistries.ITEM, ShapesCraft.id("turning_key"),
            new TurningKeyItem(new Item.Properties().stacksTo(1)));
    public static final PatternCopierItem PATTERN_COPIER = Registry.register(BuiltInRegistries.ITEM, ShapesCraft.id("pattern_copier"),
            new PatternCopierItem(new Item.Properties().stacksTo(1)));

    public static final BlockEntityType<ShapedBlockEntity> SHAPED_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            ShapesCraft.id("shaped_block"), BlockEntityType.Builder.of(ShapedBlockEntity::new, SHAPED_BLOCK).build(null));

    public static final MenuType<ShapingTableMenu> SHAPING_TABLE_MENU = Registry.register(BuiltInRegistries.MENU,
            ShapesCraft.id("shaping_table"), new MenuType<>(ShapingTableMenu::new, FeatureFlags.VANILLA_SET));
*///?} elif fabric && <1.21.4 {
/*import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModRegistry {
    public static final DataComponentType<ShapeData> SHAPE_DATA = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
            ShapesCraft.id("shape"), DataComponentType.<ShapeData>builder()
                    .persistent(ShapeData.CODEC).networkSynchronized(ShapeData.STREAM_CODEC).build());

    public static final ShapedBlock SHAPED_BLOCK = Registry.register(BuiltInRegistries.BLOCK, ShapesCraft.id("shaped_block"),
            new ShapedBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD)
                    .noOcclusion().dynamicShape().isSuffocating((s, l, pos) -> false)
                    .lightLevel(s -> s.getValue(ShapedBlock.LIGHT))));
    public static final ShapingTableBlock SHAPING_TABLE = Registry.register(BuiltInRegistries.BLOCK, ShapesCraft.id("shaping_table"),
            new ShapingTableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).noOcclusion()));

    public static final ShapedBlockItem SHAPED_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM, ShapesCraft.id("shaped_block"),
            new ShapedBlockItem(SHAPED_BLOCK, new Item.Properties().component(SHAPE_DATA, ShapeData.DEFAULT)));
    public static final BlockItem SHAPING_TABLE_ITEM = Registry.register(BuiltInRegistries.ITEM, ShapesCraft.id("shaping_table"),
            new BlockItem(SHAPING_TABLE, new Item.Properties()));
    public static final TurningKeyItem TURNING_KEY = Registry.register(BuiltInRegistries.ITEM, ShapesCraft.id("turning_key"),
            new TurningKeyItem(new Item.Properties().stacksTo(1)));
    public static final PatternCopierItem PATTERN_COPIER = Registry.register(BuiltInRegistries.ITEM, ShapesCraft.id("pattern_copier"),
            new PatternCopierItem(new Item.Properties().stacksTo(1)));

    public static final BlockEntityType<ShapedBlockEntity> SHAPED_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            ShapesCraft.id("shaped_block"), BlockEntityType.Builder.of(ShapedBlockEntity::new, SHAPED_BLOCK).build(null));

    public static final MenuType<ShapingTableMenu> SHAPING_TABLE_MENU = Registry.register(BuiltInRegistries.MENU,
            ShapesCraft.id("shaping_table"), new MenuType<>(ShapingTableMenu::new, FeatureFlags.VANILLA_SET));
*///?} elif fabric {
/*import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModRegistry {
    public static final DataComponentType<ShapeData> SHAPE_DATA = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
            ShapesCraft.id("shape"), DataComponentType.<ShapeData>builder()
                    .persistent(ShapeData.CODEC).networkSynchronized(ShapeData.STREAM_CODEC).build());

    public static final ShapedBlock SHAPED_BLOCK = block("shaped_block", ShapedBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD)
                    .noOcclusion().dynamicShape().isSuffocating((s, l, pos) -> false)
                    .lightLevel(s -> s.getValue(ShapedBlock.LIGHT)));
    public static final ShapingTableBlock SHAPING_TABLE = block("shaping_table", ShapingTableBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).noOcclusion());

    public static final ShapedBlockItem SHAPED_BLOCK_ITEM = item("shaped_block", p -> new ShapedBlockItem(SHAPED_BLOCK, p),
            new Item.Properties().component(SHAPE_DATA, ShapeData.DEFAULT).useBlockDescriptionPrefix());
    public static final BlockItem SHAPING_TABLE_ITEM = item("shaping_table", p -> new BlockItem(SHAPING_TABLE, p),
            new Item.Properties().useBlockDescriptionPrefix());
    public static final TurningKeyItem TURNING_KEY = item("turning_key", TurningKeyItem::new, new Item.Properties().stacksTo(1));
    public static final PatternCopierItem PATTERN_COPIER = item("pattern_copier", PatternCopierItem::new, new Item.Properties().stacksTo(1));

    public static final BlockEntityType<ShapedBlockEntity> SHAPED_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            ShapesCraft.id("shaped_block"), FabricBlockEntityTypeBuilder.create(ShapedBlockEntity::new, SHAPED_BLOCK).build());

    public static final MenuType<ShapingTableMenu> SHAPING_TABLE_MENU = Registry.register(BuiltInRegistries.MENU,
            ShapesCraft.id("shaping_table"), new MenuType<>(ShapingTableMenu::new, FeatureFlags.VANILLA_SET));
*///?} elif <1.21.3 {
/*import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRegistry {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ShapesCraft.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ShapesCraft.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ShapesCraft.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ShapesCraft.MOD_ID);
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ShapesCraft.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ShapesCraft.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ShapeData>> SHAPE_DATA =
            COMPONENTS.registerComponentType("shape", b -> b.persistent(ShapeData.CODEC).networkSynchronized(ShapeData.STREAM_CODEC));

    public static final DeferredBlock<ShapedBlock> SHAPED_BLOCK = BLOCKS.registerBlock("shaped_block", ShapedBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion().dynamicShape()
                    .isSuffocating((s, l, pos) -> false));
    public static final DeferredBlock<ShapingTableBlock> SHAPING_TABLE = BLOCKS.registerBlock("shaping_table", ShapingTableBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).noOcclusion());

    public static final DeferredItem<ShapedBlockItem> SHAPED_BLOCK_ITEM = ITEMS.registerItem("shaped_block",
            p -> new ShapedBlockItem(SHAPED_BLOCK.get(), p.component(SHAPE_DATA.get(), ShapeData.DEFAULT)));
    public static final DeferredItem<BlockItem> SHAPING_TABLE_ITEM = ITEMS.registerSimpleBlockItem(SHAPING_TABLE);
    public static final DeferredItem<TurningKeyItem> TURNING_KEY = ITEMS.registerItem("turning_key", TurningKeyItem::new,
            new Item.Properties().stacksTo(1));
    public static final DeferredItem<PatternCopierItem> PATTERN_COPIER = ITEMS.registerItem("pattern_copier", PatternCopierItem::new,
            new Item.Properties().stacksTo(1));

    public static final Supplier<BlockEntityType<ShapedBlockEntity>> SHAPED_BLOCK_ENTITY = BLOCK_ENTITIES.register("shaped_block",
            () -> BlockEntityType.Builder.of(ShapedBlockEntity::new, SHAPED_BLOCK.get()).build(null));

    public static final Supplier<MenuType<ShapingTableMenu>> SHAPING_TABLE_MENU = MENUS.register("shaping_table",
            () -> IMenuTypeExtension.create((id, inv, buf) -> new ShapingTableMenu(id, inv)));
*///?} elif <1.21.10 {
/*import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRegistry {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ShapesCraft.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ShapesCraft.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ShapesCraft.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ShapesCraft.MOD_ID);
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ShapesCraft.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ShapesCraft.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ShapeData>> SHAPE_DATA =
            COMPONENTS.registerComponentType("shape", b -> b.persistent(ShapeData.CODEC).networkSynchronized(ShapeData.STREAM_CODEC));

    public static final DeferredBlock<ShapedBlock> SHAPED_BLOCK = BLOCKS.registerBlock("shaped_block", ShapedBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion().dynamicShape()
                    .isSuffocating((s, l, pos) -> false));
    public static final DeferredBlock<ShapingTableBlock> SHAPING_TABLE = BLOCKS.registerBlock("shaping_table", ShapingTableBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).noOcclusion());

    public static final DeferredItem<ShapedBlockItem> SHAPED_BLOCK_ITEM = ITEMS.registerItem("shaped_block",
            p -> new ShapedBlockItem(SHAPED_BLOCK.get(), p.component(SHAPE_DATA.get(), ShapeData.DEFAULT)));
    public static final DeferredItem<BlockItem> SHAPING_TABLE_ITEM = ITEMS.registerSimpleBlockItem(SHAPING_TABLE);
    public static final DeferredItem<TurningKeyItem> TURNING_KEY = ITEMS.registerItem("turning_key", TurningKeyItem::new,
            new Item.Properties().stacksTo(1));
    public static final DeferredItem<PatternCopierItem> PATTERN_COPIER = ITEMS.registerItem("pattern_copier", PatternCopierItem::new,
            new Item.Properties().stacksTo(1));

    public static final Supplier<BlockEntityType<ShapedBlockEntity>> SHAPED_BLOCK_ENTITY = BLOCK_ENTITIES.register("shaped_block",
            () -> new BlockEntityType<>(ShapedBlockEntity::new, SHAPED_BLOCK.get()));

    public static final Supplier<MenuType<ShapingTableMenu>> SHAPING_TABLE_MENU = MENUS.register("shaping_table",
            () -> IMenuTypeExtension.create((id, inv, buf) -> new ShapingTableMenu(id, inv)));
*///?} else {
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRegistry {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ShapesCraft.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ShapesCraft.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ShapesCraft.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ShapesCraft.MOD_ID);
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ShapesCraft.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ShapesCraft.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ShapeData>> SHAPE_DATA =
            COMPONENTS.registerComponentType("shape", b -> b.persistent(ShapeData.CODEC).networkSynchronized(ShapeData.STREAM_CODEC));

    public static final DeferredBlock<ShapedBlock> SHAPED_BLOCK = BLOCKS.registerBlock("shaped_block", ShapedBlock::new,
            p -> p.mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion().dynamicShape()
                    .isSuffocating((s, l, pos) -> false));
    public static final DeferredBlock<ShapingTableBlock> SHAPING_TABLE = BLOCKS.registerBlock("shaping_table", ShapingTableBlock::new,
            p -> p.mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).noOcclusion());

    public static final DeferredItem<ShapedBlockItem> SHAPED_BLOCK_ITEM = ITEMS.registerItem("shaped_block",
            p -> new ShapedBlockItem(SHAPED_BLOCK.get(), p), p -> p.component(SHAPE_DATA.get(), ShapeData.DEFAULT));
    public static final DeferredItem<BlockItem> SHAPING_TABLE_ITEM = ITEMS.registerSimpleBlockItem(SHAPING_TABLE);
    public static final DeferredItem<TurningKeyItem> TURNING_KEY = ITEMS.registerItem("turning_key", TurningKeyItem::new,
            p -> p.stacksTo(1));
    public static final DeferredItem<PatternCopierItem> PATTERN_COPIER = ITEMS.registerItem("pattern_copier", PatternCopierItem::new,
            p -> p.stacksTo(1));

    public static final Supplier<BlockEntityType<ShapedBlockEntity>> SHAPED_BLOCK_ENTITY = BLOCK_ENTITIES.register("shaped_block",
            () -> new BlockEntityType<>(ShapedBlockEntity::new, SHAPED_BLOCK.get()));

    public static final Supplier<MenuType<ShapingTableMenu>> SHAPING_TABLE_MENU = MENUS.register("shaping_table",
            () -> IMenuTypeExtension.create((id, inv, buf) -> new ShapingTableMenu(id, inv)));
//?}

    // every shape is shown once, all in the same material
    private static final Block SHOWCASE_MATERIAL = Blocks.OAK_PLANKS;

    //? if forge {
    /*public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.shapescraft"))
            .icon(() -> new ItemStack(SHAPING_TABLE_ITEM.get()))
            .displayItems((params, out) -> {
                out.accept(SHAPING_TABLE_ITEM.get());
                out.accept(TURNING_KEY.get());
                out.accept(PATTERN_COPIER.get());
                for (Shape shape : ShapeLibrary.all()) {
                    out.accept(ShapedBlockItem.create(shape, SHOWCASE_MATERIAL.defaultBlockState(), 1));
                }
            })
            .build());
    *///?} elif fabric {
    /*public static final CreativeModeTab TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ShapesCraft.id("main"),
            CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                    .title(Component.translatable("itemGroup.shapescraft"))
                    .icon(() -> new ItemStack(SHAPING_TABLE_ITEM))
                    .displayItems((params, out) -> {
                        out.accept(SHAPING_TABLE_ITEM);
                        out.accept(TURNING_KEY);
                        out.accept(PATTERN_COPIER);
                        for (Shape shape : ShapeLibrary.all()) {
                            out.accept(ShapedBlockItem.create(shape, SHOWCASE_MATERIAL.defaultBlockState(), 1));
                        }
                    })
                    .build());
    *///?} else {
    public static final Supplier<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.shapescraft"))
            .icon(() -> new ItemStack(SHAPING_TABLE_ITEM.get()))
            .displayItems((params, out) -> {
                out.accept(SHAPING_TABLE_ITEM.get());
                out.accept(TURNING_KEY.get());
                out.accept(PATTERN_COPIER.get());
                for (Shape shape : ShapeLibrary.all()) {
                    out.accept(ShapedBlockItem.create(shape, SHOWCASE_MATERIAL.defaultBlockState(), 1));
                }
            })
            .build());
    //?}

    private ModRegistry() {
    }

    //? if forge {
    /*public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        MENUS.register(bus);
        TABS.register(bus);
    }
    *///?} elif neoforge {
    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        MENUS.register(bus);
        COMPONENTS.register(bus);
        TABS.register(bus);
    }

    //?} elif <1.21.4 {
    /*/^* Loads the class, which registers everything above. ^/
    public static void register() {
    }
    *///?} else {
    /*private static <T extends Block> T block(String name, Function<BlockBehaviour.Properties, T> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, ShapesCraft.id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }

    private static <T extends Item> T item(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ShapesCraft.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    /^* Loads the class, which registers everything above. ^/
    public static void register() {
    }
    *///?}
}
