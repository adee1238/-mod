package com.cakecut;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 破损瓷器：从古代窑炉遗迹的箱子里获得，放入研究台研究后解锁对应“器型 + 釉色”的烧制配方。
 * type == null 表示白瓷，否则为一种彩瓷。
 */
public class BrokenPorcelainItem extends Item {
    private final PorcelainType type;
    private final int shape;

    public BrokenPorcelainItem(Properties properties, PorcelainType type, int shape) {
        super(properties);
        this.type = type;
        this.shape = shape;
    }

    public PorcelainType getType() {
        return type;
    }

    public int getShape() {
        return shape;
    }

    public String recipeKey() {
        return ResearchData.key(type, shape);
    }

    /** 研究完成后会解锁并允许烧制的瓷器成品 */
    public ItemStack resultStack() {
        if (type == null) {
            return new ItemStack(ModItems.whiteItem(shape).get());
        }
        return new ItemStack(ModItems.coloredItem(type, shape).get());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cakecut.broken_porcelain").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.cakecut.broken_porcelain_target", resultStack().getHoverName())
                .withStyle(ChatFormatting.GOLD));
    }
}
