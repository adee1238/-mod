package com.cakecut;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.List;

/**
 * 蛋糕刀：主手拿刀、副手拿着瓷盘，对着放置的蛋糕右键，
 * 切下的一片蛋糕会直接落到盘子里，得到「盘装蛋糕切片」（副手的瓷盘会被用掉）。
 * 没有拿瓷盘时切不了。和原版吃蛋糕一样，整块蛋糕一共 7 片，切完最后一片后蛋糕方块消失。
 */
public class CakeKnifeItem extends Item {
    public CakeKnifeItem(Properties properties) {
        super(properties);
    }

    /** 拿在手上像把小刀：近战伤害 3 点（基础 1 + 2） */
    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 2.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        if (!(state.getBlock() instanceof CakeBlock)) {
            return InteractionResult.PASS;
        }

        Player player = context.getPlayer();

        // 必须副手拿着瓷盘，主手拿刀才能切
        if (player == null || !player.getOffhandItem().is(ModItems.CERAMIC_PLATE.get())) {
            if (!level.isClientSide() && player != null) {
                player.displayClientMessage(Component.translatable("message.cakecut.need_plate"), true);
            }
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide()) {
            int bites = state.getValue(CakeBlock.BITES);

            // 蛋糕切进盘子里
            ItemStack plateSlice = new ItemStack(ModItems.PLATE_CAKE_SLICE.get());
            if (!player.getInventory().add(plateSlice)) {
                player.drop(plateSlice, false);
            }

            // 用掉副手的一个瓷盘（创造模式不消耗）
            if (!player.getAbilities().instabuild) {
                player.getOffhandItem().shrink(1);
            }

            level.playSound(null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0F, 1.0F);

            if (bites < CakeBlock.MAX_BITES) {
                // 蛋糕少一口，还剩
                level.setBlock(pos, state.setValue(CakeBlock.BITES, bites + 1), Block.UPDATE_ALL);
            } else {
                // 最后一口也切走了，蛋糕消失
                level.removeBlock(pos, false);
                level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
            }

            player.swing(context.getHand(), true);
        }

        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cakecut.cake_knife").withStyle(ChatFormatting.GRAY));
    }
}