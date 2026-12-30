package com.cakecut;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.List;

/**
 * 瓷杯装农夫乐事饮品：右键喝（和原饮品一样的效果），喝完返还空瓷杯；
 * 对准木板顶面右键可以摆到木板上当装饰。
 */
public class CupWithDrinkItem extends Item {
    public CupWithDrinkItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        ItemStack content = stack.get(ModComponents.BOWL_CONTENT.get());
        if (content != null && !content.isEmpty()) {
            return Component.translatable("item.cakecut.porcelain_cup_drink.named", content.getHoverName());
        }
        return super.getName(stack);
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
            return InteractionResult.PASS;
        }
        ItemStack content = context.getItemInHand().get(ModComponents.BOWL_CONTENT.get());
        if (content == null || content.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            BlockState placed = ModBlocks.PLACED_CUP_DRINK.get().defaultBlockState()
                    .setValue(PlacedCupDrinkBlock.FLAVOR, FarmerDelightCompat.cupDrinkFlavor(content));
            level.setBlock(placePos, placed, Block.UPDATE_ALL);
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
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public net.minecraft.sounds.SoundEvent getDrinkingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entityLiving) {
        ItemStack content = stack.get(ModComponents.BOWL_CONTENT.get());
        if (!level.isClientSide && content != null && !content.isEmpty()) {
            FarmerDelightCompat.applyDrinkEffects(content, level, entityLiving);
        }
        // 有 FOOD 组件，交给原版处理饱食度/效果，并返还 usedConvertsTo 里设置的空瓷杯
        return super.finishUsingItem(stack, level, entityLiving);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ItemStack content = stack.get(ModComponents.BOWL_CONTENT.get());
        if (content != null && !content.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.cakecut.cup_drink", content.getHoverName()).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("tooltip.cakecut.place_on_wood").withStyle(ChatFormatting.GRAY));
    }
}