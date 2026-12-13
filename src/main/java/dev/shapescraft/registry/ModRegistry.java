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

    private static <T extends Block> T block(String name, Function<BlockBehaviour.Properties, T> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, ShapesCraft.id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }

    private static <T extends Item> T item(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ShapesCraft.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    /** Loads the class, which registers everything above. */
    public static void register() {
    }
}
