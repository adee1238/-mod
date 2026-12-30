package com.cakecut;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** 特殊黏土块物品：提示适合的釉系和捏坯方法 */
public class ClayBlockItem extends BlockItem {
    private final ClayKind kind;

    public ClayBlockItem(Block block, Properties properties, ClayKind kind) {
        super(block, properties);
        this.kind = kind;
    }

    public ClayKind getKind() {
        return kind;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cakecut.clay_block_drop", 4)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.cakecut.clay_affinity", kind.affinityText())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.cakecut.clay_molding")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}