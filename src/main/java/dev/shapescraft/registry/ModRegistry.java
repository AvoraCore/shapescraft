package dev.shapescraft.registry;

import dev.shapescraft.ShapesCraft;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.block.ShapingTableBlock;
import dev.shapescraft.geom.Shape;
import dev.shapescraft.geom.ShapeLibrary;
import dev.shapescraft.item.PatternCopierItem;
import dev.shapescraft.item.ShapedBlockItem;
import dev.shapescraft.item.TurningKeyItem;
import dev.shapescraft.menu.ShapingTableMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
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

    // every shape is shown once, all in the same material
    private static final Block SHOWCASE_MATERIAL = Blocks.OAK_PLANKS;

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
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
        TABS.register(bus);
    }
}
