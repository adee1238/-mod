package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.function.Supplier;

/**
 * 空瓷杯：既能像别的瓷器那样摆到木板上，也能对着水源右键装一杯水。
 */
public class PorcelainCupItem extends WoodPlaceableItem {
    public PorcelainCupItem(Properties properties, Supplier<? extends Block> placedBlock) {
        super(properties, placedBlock);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        // 点在水面上时不要提示“需要木板”，交给 use() 去装水
        if (context.getLevel().getFluidState(context.getClickedPos().relative(context.getClickedFace())).is(FluidTags.WATER)) {
            return InteractionResult.PASS;
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, net.minecraft.world.level.ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        BlockPos pos = hit.getBlockPos();
        if (!level.mayInteract(player, pos)) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.getFluidState(pos).is(FluidTags.WATER)) {
            level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
            ItemStack filled = ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.PORCELAIN_CUP_WATER.get()));
            player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(this));
            return InteractionResultHolder.sidedSuccess(filled, level.isClientSide());
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        boolean cow = target instanceof Cow cowEntity && !cowEntity.isBaby();
        boolean goat = target instanceof Goat goatEntity && !goatEntity.isBaby();
        if (!cow && !goat) {
            return InteractionResult.PASS;
        }
        if (target.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        player.playSound(cow ? SoundEvents.COW_MILK : SoundEvents.GOAT_MILK, 1.0F, 1.0F);
        ItemStack filled = ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.PORCELAIN_CUP_MILK.get()));
        player.setItemInHand(hand, filled);
        return InteractionResult.CONSUME;
    }
}
