package com.cakecut;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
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

/** 瓷碗装食物：显示“瓷碗·食物名”，吃起来和原版食物一样，吃完返还空瓷碗 */
public class BowlWithFoodItem extends Item {
    public BowlWithFoodItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        ItemStack content = stack.get(ModComponents.BOWL_CONTENT.get());
        if (content != null && !content.isEmpty()) {
            return Component.translatable("item.cakecut.porcelain_bowl_food.named", content.getHoverName());
        }
        return super.getName(stack);
    }

    /** 对准木板顶面右键：把这碗饭摆到木板上当装饰；其它情况右键照常吃 */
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
            BlockState placed = ModBlocks.PLACED_BOWL_FOOD.get().defaultBlockState();
            level.setBlock(placePos, placed, Block.UPDATE_ALL);
            if (level.getBlockEntity(placePos) instanceof FoodBowlBlockEntity be) {
                be.setContent(content.copyWithCount(1));
                level.sendBlockUpdated(placePos, placed, placed, Block.UPDATE_ALL);
            }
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
        ItemStack content = stack.get(ModComponents.BOWL_CONTENT.get());
        if (content != null && !content.isEmpty() && content.get(DataComponents.FOOD) != null) {
            tooltip.add(Component.translatable("tooltip.cakecut.bowl_food", content.getHoverName()).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("tooltip.cakecut.place_on_wood").withStyle(ChatFormatting.GRAY));
    }
}
