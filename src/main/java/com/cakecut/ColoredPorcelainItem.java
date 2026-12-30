package com.cakecut;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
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

/** 古代彩瓷：和现有白瓷一样，对木板/木台阶顶面右键可以摆上桌 */
public class ColoredPorcelainItem extends Item {
    private final PorcelainType type;
    private final int shape;

    public ColoredPorcelainItem(Item.Properties properties, PorcelainType type, int shape) {
        super(properties);
        this.type = type;
        this.shape = shape;
    }

    public PorcelainType getType() { return type; }
    public int getShape() { return shape; }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (context.getClickedFace() != Direction.UP) return InteractionResult.PASS;
        BlockPos supportPos = context.getClickedPos();
        BlockState supportState = level.getBlockState(supportPos);
        BlockPos placePos = supportPos.above();
        if (!level.isEmptyBlock(placePos)) return InteractionResult.PASS;
        if (!PorcelainSupport.canSupport(supportState)) {
            if (!level.isClientSide() && player != null) {
                player.displayClientMessage(Component.translatable("message.cakecut.need_wood"), true);
            }
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide()) {
            Block block = ModBlocks.coloredPlaced(shape).get();
            level.setBlock(placePos, block.defaultBlockState().setValue(ColoredPlacedPorcelainBlock.TYPE, type.ordinal()), Block.UPDATE_ALL);
            level.playSound(null, placePos, SoundEvents.DECORATED_POT_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.BLOCK_PLACE, placePos);
            if (player != null) {
                if (!player.getAbilities().instabuild) context.getItemInHand().shrink(1);
                player.swing(context.getHand(), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cakecut.place_on_wood").withStyle(ChatFormatting.GRAY));
        if (shape == PorcelainType.SHAPE_VASE) {
            tooltip.add(Component.translatable("tooltip.cakecut.vase_flower").withStyle(ChatFormatting.GRAY));
        }
        if (shape == PorcelainType.SHAPE_FLOWER_POT) {
            tooltip.add(Component.translatable("tooltip.cakecut.flower_pot_flower").withStyle(ChatFormatting.GRAY));
        }
        if (PorcelainType.isContainerShape(shape)) {
            tooltip.add(Component.translatable("tooltip.cakecut.container_slots", PorcelainType.containerSlots(shape))
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
