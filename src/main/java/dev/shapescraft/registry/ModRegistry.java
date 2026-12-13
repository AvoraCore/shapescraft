package dev.shapescraft.registry;

import dev.shapescraft.ShapesCraft;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.block.ShapingTableBlock;
import dev.shapescraft.geom.Shape;
import dev.shapescraft.geom.ShapeLibrary;
import dev.shapescraft.item.PatternCopierItem;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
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

    // every shape is shown once, all in the same material
    private static final Block SHOWCASE_MATERIAL = Blocks.OAK_PLANKS;

    public static final CreativeModeTab TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ShapesCraft.id("main"),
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

    private ModRegistry() {
    }

    /** Loads the class, which registers everything above. */
    public static void register() {
    }
}
