package dev.shapescraft.menu;

import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.geom.Shape;
import dev.shapescraft.geom.ShapeLibrary;
import dev.shapescraft.item.ShapedBlockItem;
import dev.shapescraft.registry.ModRegistry;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One material slot, one result slot and a shape picker. Picking a shape is sent with the
 * vanilla "menu button" packet, the button id being the shape index.
 */
public class ShapingTableMenu extends AbstractContainerMenu {
    public static final int INPUT_SLOT = 0;
    public static final int RESULT_SLOT = 1;
    private static final int INV_START = 2;
    private static final int INV_END = INV_START + 36;

    private final ContainerLevelAccess access;
    private final DataSlot selected = DataSlot.standalone();
    private final Slot inputSlot;
    private final Slot resultSlot;
    private final SimpleContainer result = new SimpleContainer(1);
    private Runnable listener = () -> { };
    private long lastSound;

    public final SimpleContainer input = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            ShapingTableMenu.this.slotsChanged(this);
            listener.run();
        }
    };

    public ShapingTableMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public ShapingTableMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        //? if fabric {
        /*super(ModRegistry.SHAPING_TABLE_MENU, id);
        *///?} else {
        super(ModRegistry.SHAPING_TABLE_MENU.get(), id);
        //?}
        this.access = access;
        this.selected.set(-1);
        //? if <26.4 {
        this.inputSlot = addSlot(new Slot(input, 0, 13, 25) {
        //?} else {
        /*this.inputSlot = addSlot(new Slot(input, 0, 13, 25, Slot.Section.INPUT) {
        *///?}
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isMaterial(stack);
            }
        });
        //? if <26.4 {
        this.resultSlot = addSlot(new Slot(result, 0, 13, 69) {
        //?} else {
        /*this.resultSlot = addSlot(new Slot(result, 0, 13, 69, Slot.Section.RESULT) {
        *///?}
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack taken) {
                //? if <1.21.5 {
                /*taken.onCraftedBy(player.level(), player, taken.getCount());
                *///?} else {
                taken.onCraftedBy(player, taken.getCount());
                //?}
                inputSlot.remove(1);
                setupResult();
                access.execute((level, pos) -> {
                    long time = level.getGameTime();
                    if (lastSound != time) {
                        level.playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1.0f, 1.2f);
                        lastSound = time;
                    }
                });
                super.onTake(player, taken);
            }
        });
        //? if <1.21.3 {
        /*for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 55 + col * 18, 132 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 55 + col * 18, 132 + 58));
        }
        *///?} else {
        addStandardInventorySlots(inventory, 55, 132);
        //?}
        addDataSlot(selected);
    }

    public static boolean isMaterial(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return false;
        }
        Block block = blockItem.getBlock();
        return !(block instanceof ShapedBlock) && !block.defaultBlockState().isAir();
    }

    public static BlockState materialOf(ItemStack stack) {
        return ((BlockItem) stack.getItem()).getBlock().defaultBlockState();
    }

    public void setListener(Runnable listener) {
        this.listener = listener;
    }

    public int selectedIndex() {
        return selected.get();
    }

    public boolean hasMaterial() {
        return isMaterial(inputSlot.getItem());
    }

    public ItemStack inputStack() {
        return inputSlot.getItem();
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId >= 0 && buttonId < ShapeLibrary.all().size()) {
            selected.set(buttonId);
            setupResult();
            return true;
        }
        return false;
    }

    @Override
    public void slotsChanged(Container container) {
        if (container == input) {
            setupResult();
        }
        super.slotsChanged(container);
    }

    private void setupResult() {
        int index = selected.get();
        ItemStack stack = inputSlot.getItem();
        if (index >= 0 && index < ShapeLibrary.all().size() && isMaterial(stack)) {
            Shape shape = ShapeLibrary.all().get(index);
            resultSlot.set(ShapedBlockItem.create(shape, materialOf(stack), shape.yield()));
        } else {
            resultSlot.set(ItemStack.EMPTY);
        }
        broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player) {
        //? if fabric {
        /*return stillValid(access, player, ModRegistry.SHAPING_TABLE);
        *///?} else {
        return stillValid(access, player, ModRegistry.SHAPING_TABLE.get());
        //?}
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack carried, Slot target) {
        return target.container != result && super.canTakeItemForPickAll(carried, target);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index == RESULT_SLOT) {
            if (!moveItemStackTo(stack, INV_START, INV_END, true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, original);
        } else if (index == INPUT_SLOT) {
            if (!moveItemStackTo(stack, INV_START, INV_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (isMaterial(stack)) {
            if (!moveItemStackTo(stack, INPUT_SLOT, INPUT_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < INV_START + 27) {
            if (!moveItemStackTo(stack, INV_START + 27, INV_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, INV_START, INV_START + 27, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        }
        slot.setChanged();
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        if (index == RESULT_SLOT) {
            broadcastChanges();
        }
        return original;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        result.removeItemNoUpdate(0);
        access.execute((level, pos) -> clearContainer(player, input));
    }
}
