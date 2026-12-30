package com.cakecut;

import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.stats.Stats;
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
import net.neoforged.neoforge.common.EffectCures;

import java.util.List;
import java.util.function.Supplier;

/** 瓷杯里的饮品（水 / 牛奶）：右键喝，喝完返还空瓷杯；牛奶还能清除身上效果 */
public class CupDrinkItem extends Item {
    private final boolean milk;
    private final Supplier<? extends Block> placedBlock;

    public CupDrinkItem(Properties properties, boolean milk, Supplier<? extends Block> placedBlock) {
        super(properties);
        this.milk = milk;
        this.placedBlock = placedBlock;
    }

    /** 对准木板顶面右键：把这杯水/牛奶摆到木板上当装饰；其它情况右键照常喝 */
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
        if (!level.isClientSide()) {
            level.setBlock(placePos, placedBlock.get().defaultBlockState(), Block.UPDATE_ALL);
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
    public SoundEvent getDrinkingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entityLiving) {
        if (entityLiving instanceof ServerPlayer serverplayer) {
            CriteriaTriggers.CONSUME_ITEM.trigger(serverplayer, stack);
            serverplayer.awardStat(Stats.ITEM_USED.get(this));
        }
        if (milk && !level.isClientSide) {
            entityLiving.removeEffectsCuredBy(EffectCures.MILK);
        }
        if (entityLiving instanceof Player player) {
            return ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.PORCELAIN_CUP.get()), false);
        }
        stack.consume(1, entityLiving);
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(milk ? "tooltip.cakecut.cup_milk" : "tooltip.cakecut.cup_water").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.cakecut.place_on_wood").withStyle(ChatFormatting.GRAY));
    }
}
