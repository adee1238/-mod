package com.cakecut;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * 满水瓷壶：可以直接倒水，不必放进工作台无序合成。
 * 1. 对着摆在木板上的空瓷杯右键：空杯方块变成“瓷杯（水）”，瓷壶变回空瓷壶；
 * 2. 快捷栏/背包/副手里有空瓷杯时，直接右键：自动把其中一只空瓷杯倒成“瓷杯（水）”，瓷壶变回空瓷壶。
 */
public class PorcelainTeapotWaterItem extends Item {
    public PorcelainTeapotWaterItem(Properties properties) {
        super(properties);
    }

    /** 把手里的一只满水瓷壶换成空瓷壶；整组时消耗 1 只并把空壶放回背包 */
    private static ItemStack emptyOneTeapot(Player player, ItemStack held) {
        ItemStack empty = new ItemStack(ModItems.PORCELAIN_TEAPOT.get());
        if (held.getCount() <= 1) {
            return empty;
        }
        held.shrink(1);
        if (!player.getInventory().add(empty)) {
            player.drop(empty, false);
        }
        return held;
    }

    /** 把玩家身上（优先副手，其次快捷栏/背包）的一只空瓷杯变成瓷杯（水） */
    private static boolean fillOneEmptyCup(Player player) {
        ItemStack waterCup = new ItemStack(ModItems.PORCELAIN_CUP_WATER.get());
        ItemStack off = player.getOffhandItem();
        if (off.is(ModItems.PORCELAIN_CUP.get())) {
            if (off.getCount() <= 1) {
                player.setItemInHand(InteractionHand.OFF_HAND, waterCup);
            } else {
                off.shrink(1);
                if (!player.getInventory().add(waterCup)) {
                    player.drop(waterCup, false);
                }
            }
            return true;
        }
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            ItemStack cup = player.getInventory().items.get(i);
            if (cup.is(ModItems.PORCELAIN_CUP.get())) {
                if (cup.getCount() <= 1) {
                    player.getInventory().setItem(i, waterCup);
                } else {
                    cup.shrink(1);
                    if (!player.getInventory().add(waterCup)) {
                        player.drop(waterCup, false);
                    }
                }
                return true;
            }
        }
        return false;
    }

    private static boolean hasEmptyCup(Player player) {
        if (player.getOffhandItem().is(ModItems.PORCELAIN_CUP.get())) {
            return true;
        }
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            if (player.getInventory().items.get(i).is(ModItems.PORCELAIN_CUP.get())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();

        // 1) 对着桌上摆好的空瓷杯倒水：空杯直接变成一杯水
        if (state.is(ModBlocks.PLACED_PORCELAIN_CUP.get())) {
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            level.setBlock(pos, ModBlocks.PLACED_CUP_WATER.get().defaultBlockState(), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.9F, 0.7F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5,
                        6, 0.15, 0.1, 0.15, 0.02);
            }
            if (player != null) {
                player.setItemInHand(context.getHand(), emptyOneTeapot(player, context.getItemInHand()));
                player.swing(context.getHand(), true);
            }
            return InteractionResult.CONSUME;
        }

        // 2) 没对准桌上的杯子时，自动倒进副手或背包里的空瓷杯
        if (player != null) {
            if (level.isClientSide()) {
                return hasEmptyCup(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
            }
            if (fillOneEmptyCup(player)) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.8F, 0.75F);
                player.setItemInHand(context.getHand(), emptyOneTeapot(player, context.getItemInHand()));
                player.swing(context.getHand(), true);
                return InteractionResult.CONSUME;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!hasEmptyCup(player)) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide()) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        fillOneEmptyCup(player);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.8F, 0.75F);
        ItemStack emptied = emptyOneTeapot(player, stack);
        player.swing(hand, true);
        return InteractionResultHolder.sidedSuccess(emptied, false);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cakecut.porcelain_teapot_water").withStyle(ChatFormatting.GRAY));
    }
}
