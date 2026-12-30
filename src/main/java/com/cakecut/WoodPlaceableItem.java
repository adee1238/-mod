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
import java.util.function.Supplier;

/**
 * 白瓷器（碗/杯/瓶）：对着一块木板上表面右键，就能把它摆到木板上当装饰。
 * 只能放木板和木台阶，泥土等别的方块不行。
 */
public class WoodPlaceableItem extends Item {
    private final Supplier<? extends Block> placedBlock;

    public WoodPlaceableItem(Properties properties, Supplier<? extends Block> placedBlock) {
        super(properties);
        this.placedBlock = placedBlock;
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

        if (!PorcelainSupport.canSupport(supportState)) {
            if (!level.isClientSide() && player != null) {
                player.displayClientMessage(Component.translatable("message.cakecut.need_wood"), true);
            }
            return InteractionResult.FAIL;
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
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cakecut.place_on_wood").withStyle(ChatFormatting.GRAY));
        if (placedBlock.get() instanceof PlacedPorcelainVaseBlock) {
            tooltip.add(Component.translatable("tooltip.cakecut.vase_flower").withStyle(ChatFormatting.GRAY));
        }
        if (placedBlock.get() instanceof PlacedPorcelainBlock porcelain && porcelain.isFlowerPot()) {
            tooltip.add(Component.translatable("tooltip.cakecut.flower_pot_flower").withStyle(ChatFormatting.GRAY));
        }
        if (placedBlock.get() instanceof PlacedPorcelainBlock porcelain && porcelain.getContainerSlots() > 0) {
            tooltip.add(Component.translatable("tooltip.cakecut.container_slots", porcelain.getContainerSlots())
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
