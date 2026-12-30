package com.cakecut;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** 特殊黏土球（高岭土 / 红壤土 / 紫金土 / 青灰瓷土 / 黄砂土）：和模具捏成带泥料属性的湿坯 */
public class ClayMaterialItem extends Item {
    private final ClayKind kind;

    public ClayMaterialItem(Properties properties, ClayKind kind) {
        super(properties);
        this.kind = kind;
    }

    public ClayKind getKind() {
        return kind;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cakecut.clay_affinity", kind.affinityText())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.cakecut.clay_molding")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}