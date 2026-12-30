package com.cakecut;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

/**
 * 空瓷杯 + 农夫乐事瓶装饮品（奶瓶/苹果酒/西瓜汁/热可可/发光浆果蛋奶沙司）
 * → 瓷杯装饮品；合成时返还玻璃瓶，喝完返还空瓷杯并保留原饮品效果。
 */
public class CupFillRecipe extends CustomRecipe {
    public CupFillRecipe(CraftingBookCategory category) {
        super(category);
    }

    public static boolean isFillable(ItemStack stack) {
        if (stack.is(ModItems.PORCELAIN_CUP_DRINK.get())) {
            return false;
        }
        return FarmerDelightCompat.isCupDrink(stack);
    }

    private static ItemStack findDrink(CraftingInput input) {
        ItemStack cup = ItemStack.EMPTY;
        ItemStack drink = ItemStack.EMPTY;
        int count = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack s = input.getItem(i);
            if (s.isEmpty()) {
                continue;
            }
            count++;
            if (s.is(ModItems.PORCELAIN_CUP.get())) {
                if (!cup.isEmpty()) {
                    return null;
                }
                cup = s;
            } else if (isFillable(s)) {
                if (!drink.isEmpty()) {
                    return null;
                }
                drink = s;
            } else {
                return null;
            }
        }
        return count == 2 && !cup.isEmpty() && !drink.isEmpty() ? drink : null;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return findDrink(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack drink = findDrink(input);
        return drink == null ? ItemStack.EMPTY : createFilledCupDrink(drink);
    }

    /** 把一份农夫乐事饮品倒进瓷杯里，生成“瓷杯装饮品”物品 */
    public static ItemStack createFilledCupDrink(ItemStack drink) {
        if (drink.isEmpty()) {
            return ItemStack.EMPTY;
        }
        FoodProperties base = drink.get(DataComponents.FOOD);
        FoodProperties cupFood;
        if (base != null) {
            cupFood = new FoodProperties(
                    base.nutrition(), base.saturation(), base.canAlwaysEat(), base.eatSeconds(),
                    Optional.of(new ItemStack(ModItems.PORCELAIN_CUP.get())), base.effects());
        } else {
            // 农夫乐事的奶瓶、热可可、西瓜汁本身没有 FOOD 组件，用 Item.finishUsingItem 特殊饮用。
            // 装进瓷杯后给一个“0 饱食、可随时喝、32 tick”的食物属性，让原版饮用流程负责返还空瓷杯。
            cupFood = new FoodProperties(
                    0, 0.0F, true, 1.6F,
                    Optional.of(new ItemStack(ModItems.PORCELAIN_CUP.get())), List.of());
        }
        ItemStack out = new ItemStack(ModItems.PORCELAIN_CUP_DRINK.get());
        out.set(ModComponents.BOWL_CONTENT.get(), drink.copyWithCount(1));
        out.set(DataComponents.FOOD, cupFood);
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CUP_FILL.get();
    }
}