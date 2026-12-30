package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.function.Supplier;

/**
 * 空瓷壶：既能摆到木板上，也能对着水源右键装满水，变成“满水瓷壶”。
 * 满水瓷壶可以直接右键空瓷杯（桌上的或背包里的）倒出一杯水。
 */
public class PorcelainTeapotItem extends WoodPlaceableItem {
    public PorcelainTeapotItem(Properties properties, Supplier<? extends Block> placedBlock) {
        super(properties, placedBlock);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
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
            level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 0.9F);
            level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
            ItemStack filled = ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.PORCELAIN_TEAPOT_WATER.get()));
            player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(this));
            return InteractionResultHolder.sidedSuccess(filled, level.isClientSide());
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.cakecut.porcelain_teapot").withStyle(ChatFormatting.GRAY));
    }
}
