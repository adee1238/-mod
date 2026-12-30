package com.cakecut;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.List;

/**
 * 盘装蛋糕切片：
 * - 直接吃：吃完以后把瓷盘还给玩家（创造模式不返还，和原版汤碗逻辑一致）。
 * - 对着一块木板上表面右键：可以把盘子摆到木板上（只能放木板和木台阶，泥土等不行）。
 */
public class PlateCakeSliceItem extends Item {
    public PlateCakeSliceItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();

        if (context.getClickedFace() != Direction.UP) {
            return InteractionResult.PASS;
        }

        BlockPos supportPos = context.getClickedPos();
        BlockState supportState = level.getBlockState(supportPos);
        BlockPos placePos = supportPos.above();

        if (!level.isEmptyBlock(placePos)) {
            return InteractionResult.PASS;
        }

        if (!supportState.is(BlockTags.PLANKS) && !supportState.is(BlockTags.WOODEN_SLABS)) {
            if (!level.isClientSide() && player != null) {
                player.displayClientMessage(Component.translatable("message.cakecut.need_wood"), true);
            }
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide()) {
            level.setBlock(placePos, ModBlocks.PLACED_PLATE_CAKE_SLICE.get().defaultBlockState(), Block.UPDATE_ALL);
            level.playSound(null, placePos, SoundEvents.DECORATED_POT_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.BLOCK_PLACE, placePos);

            if (player != null) {
                if (!player.getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
                player.swing(context.getHand(), true);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);

        if (entity instanceof Player player && !player.getAbilities().instabuild) {
            ItemStack plate = new ItemStack(ModItems.CERAMIC_PLATE.get());
            if (!player.getInventory().add(plate)) {
                player.drop(plate, false);
            }
        }

        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cakecut.plate_cake_slice").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.cakecut.plate_cake_slice_place").withStyle(ChatFormatting.GRAY));
    }
}