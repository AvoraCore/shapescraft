package dev.shapescraft.registry;

import dev.shapescraft.ShapesCraft;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.block.ShapingTableBlock;
import dev.shapescraft.geom.Shape;
import dev.shapescraft.geom.ShapeLibrary;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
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

    // every shape is shown once, all in the same material
    private static final Block SHOWCASE_MATERIAL = Blocks.OAK_PLANKS;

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

    private ModRegistry() {
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        MENUS.register(bus);
        COMPONENTS.register(bus);
        TABS.register(bus);
    }

}
