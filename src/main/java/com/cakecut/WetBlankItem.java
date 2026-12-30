package com.cakecut;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** 湿坯：用特殊泥料捏出来的湿坯会带 CLAY_KIND 组件，显示泥料和契合釉系 */
public class WetBlankItem extends Item {
    public WetBlankItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        ClayKind kind = ClayKind.fromStack(stack);
        if (kind != null) {
            return Component.translatable("item.cakecut.wet_blank.named", super.getName(stack), kind.displayName());
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ClayKind kind = ClayKind.fromStack(stack);
        if (kind == null) {
            tooltip.add(Component.translatable("tooltip.cakecut.wet_blank_universal").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.cakecut.wet_blank_clay", kind.displayName())
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.cakecut.wet_blank_affinity", kind.affinityText())
                    .withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.translatable("tooltip.cakecut.wet_blank_mismatch", 30)
                    .withStyle(ChatFormatting.DARK_RED));
        }
        tooltip.add(Component.translatable("tooltip.cakecut.wet_blank_normal_kiln")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}