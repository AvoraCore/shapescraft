package dev.shapescraft.item;

import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.registry.ModRegistry;
//? if <1.21.5 {
/*import java.util.List;
*///?} else {
import java.util.function.Consumer;
//?}
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//? if <1.21.5 {
//?} else {
import net.minecraft.world.item.component.TooltipDisplay;
//?}
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Sneak + use on a shaped piece remembers its shape and material. A normal use on another
 * shaped piece gives it that shape and material. Changing the material costs one block of
 * the remembered material, and the old material block is handed back.
 */
public class PatternCopierItem extends Item {
    public PatternCopierItem(Properties properties) {
        super(properties);
    }

    public static ShapeData stored(ItemStack stack) {
        //? if <1.21.1 {
        /*return ShapedBlockItem.stored(stack);
        *///?} elif fabric {
        /*return stack.get(ModRegistry.SHAPE_DATA);
        *///?} else {
        return stack.get(ModRegistry.SHAPE_DATA.get());
        //?}
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof ShapedBlockEntity shaped)) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        ItemStack copier = context.getItemInHand();
        ShapeData pattern = stored(copier);

        if (player == null || player.isSecondaryUseActive() || pattern == null) {
            if (!level.isClientSide()) {
                //? if <1.21.1 {
                /*copier.getOrCreateTag().put(ShapeData.TAG, shaped.data().save());
                level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1f, 1.2f);
                if (player != null) {
                    player.displayClientMessage(Component.translatable("message.shapescraft.pattern_copied", describe(shaped.data())), true);
                *///?} elif fabric && <26.3 {
                /*copier.set(ModRegistry.SHAPE_DATA, shaped.data());
                level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1f, 1.2f);
                if (player != null) {
                    player.displayClientMessage(Component.translatable("message.shapescraft.pattern_copied", describe(shaped.data())), true);
                *///?} elif fabric {
                /*copier.set(ModRegistry.SHAPE_DATA, shaped.data());
                level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1f, 1.2f);
                if (player != null) {
                    player.sendOverlayMessage(Component.translatable("message.shapescraft.pattern_copied", describe(shaped.data())));
                *///?} elif <26.1.2 {
                /*copier.set(ModRegistry.SHAPE_DATA.get(), shaped.data());
                level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1f, 1.2f);
                if (player != null) {
                    player.displayClientMessage(Component.translatable("message.shapescraft.pattern_copied", describe(shaped.data())), true);
                *///?} else {
                copier.set(ModRegistry.SHAPE_DATA.get(), shaped.data());
                level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1f, 1.2f);
                if (player != null) {
                    player.sendOverlayMessage(Component.translatable("message.shapescraft.pattern_copied", describe(shaped.data())));
                //?}
                }
            }
            return InteractionResult.SUCCESS;
        }

        ShapeData current = shaped.data();
        if (current.equals(pattern)) {
            return InteractionResult.PASS;
        }
        // A piece is worth 1/yield of a block. Charge a whole block of the pattern's material whenever
        // the result would be worth more than what is there, and only give the old material back for
        // a whole-block piece, so cutting small pieces and re-patterning them never makes blocks.
        boolean sameBlock = current.material().getBlock() == pattern.material().getBlock();
        boolean costlier = !sameBlock || pattern.shape().yield() < current.shape().yield();
        //? if <1.21.1 {
        /*if (costlier && !player.getAbilities().instabuild) {
        *///?} else {
        if (costlier && !player.hasInfiniteMaterials()) {
        //?}
            Inventory inventory = player.getInventory();
            ItemStack wanted = new ItemStack(pattern.material().getBlock().asItem());
            int slot = wanted.isEmpty() ? -1 : inventory.findSlotMatchingItem(wanted);
            if (slot < 0) {
                if (!level.isClientSide()) {
                    //? if <26.1.2 {
                    /*player.displayClientMessage(Component.translatable("message.shapescraft.pattern_missing_material",
                            pattern.material().getBlock().getName()).withStyle(ChatFormatting.RED), true);
                    *///?} else {
                    player.sendOverlayMessage(Component.translatable("message.shapescraft.pattern_missing_material",
                            pattern.material().getBlock().getName()).withStyle(ChatFormatting.RED));
                    //?}
                }
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide()) {
                inventory.getItem(slot).shrink(1);
                ItemStack refund = !sameBlock && current.shape().yield() == 1
                        ? new ItemStack(current.material().getBlock().asItem()) : ItemStack.EMPTY;
                if (!refund.isEmpty() && !inventory.add(refund)) {
                    Block.popResource(level, pos, refund);
                }
            }
        }
        if (!level.isClientSide()) {
            shaped.setData(pattern);
            level.playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 0.8f, 1.1f);
            //? if <26.1.2 {
            /*player.displayClientMessage(Component.translatable("message.shapescraft.pattern_applied"), true);
            *///?} else {
            player.sendOverlayMessage(Component.translatable("message.shapescraft.pattern_applied"));
            //?}
        }
        return InteractionResult.SUCCESS;
    }

    private static Component describe(ShapeData data) {
        return Component.translatable("item.shapescraft.shaped_block.named",
                data.material().getBlock().getName(), Component.translatable(data.shape().translationKey()));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stored(stack) != null;
    }

    @Override
    //? if <1.21.1 {
    /*public void appendHoverText(ItemStack stack, @org.jetbrains.annotations.Nullable Level context, List<Component> builder, TooltipFlag flag) {
        ShapeData pattern = stored(stack);
        if (pattern == null) {
            builder.add(Component.translatable("item.shapescraft.pattern_copier.empty").withStyle(ChatFormatting.GRAY));
        } else {
            builder.add(Component.translatable("item.shapescraft.pattern_copier.stored", describe(pattern)).withStyle(ChatFormatting.GRAY));
    *///?} elif <1.21.5 {
    /*public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> builder, TooltipFlag flag) {
        ShapeData pattern = stored(stack);
        if (pattern == null) {
            builder.add(Component.translatable("item.shapescraft.pattern_copier.empty").withStyle(ChatFormatting.GRAY));
        } else {
            builder.add(Component.translatable("item.shapescraft.pattern_copier.stored", describe(pattern)).withStyle(ChatFormatting.GRAY));
    *///?} else {
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        ShapeData pattern = stored(stack);
        if (pattern == null) {
            builder.accept(Component.translatable("item.shapescraft.pattern_copier.empty").withStyle(ChatFormatting.GRAY));
        } else {
            builder.accept(Component.translatable("item.shapescraft.pattern_copier.stored", describe(pattern)).withStyle(ChatFormatting.GRAY));
    //?}
        }
    }
}
