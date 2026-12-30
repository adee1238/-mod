package com.cakecut;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.Optional;

/** 瓷盘 + 任意原版食物 → 瓷盘装食物；吃完返还空瓷盘 */
public class PlateFillRecipe extends CustomRecipe {
    public PlateFillRecipe(CraftingBookCategory category) {
        super(category);
    }

    public static boolean isFillable(ItemStack stack) {
        if (stack.is(ModItems.PORCELAIN_PLATE_FOOD.get())) {
            return false;
        }
        // 农夫乐事的汤、炖菜、米饭、面条、沙拉等碗装料理装瓷碗；瓶装饮品装瓷杯
        if (FarmerDelightCompat.isBowlDish(stack) || FarmerDelightCompat.isCupDrink(stack)) {
            return false;
        }
        return BowlFillRecipe.isFillable(stack);
    }

    private static ItemStack findFood(CraftingInput input) {
        ItemStack plate = ItemStack.EMPTY;
        ItemStack food = ItemStack.EMPTY;
        int count = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack s = input.getItem(i);
            if (s.isEmpty()) continue;
            count++;
            if (s.is(ModItems.CERAMIC_PLATE.get())) {
                if (!plate.isEmpty()) return null;
                plate = s;
            } else if (isFillable(s)) {
                if (!food.isEmpty()) return null;
                food = s;
            } else {
                return null;
            }
        }
        return count == 2 && !plate.isEmpty() && !food.isEmpty() ? food : null;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return findFood(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack food = findFood(input);
        return food == null ? ItemStack.EMPTY : createFilledPlate(food);
    }

    public static ItemStack createFilledPlate(ItemStack food) {
        FoodProperties base = food.get(DataComponents.FOOD);
        if (base == null) return ItemStack.EMPTY;
        ItemStack out = new ItemStack(ModItems.PORCELAIN_PLATE_FOOD.get());
        out.set(ModComponents.BOWL_CONTENT.get(), food.copyWithCount(1));
        out.set(DataComponents.FOOD, new FoodProperties(
                base.nutrition(), base.saturation(), base.canAlwaysEat(), base.eatSeconds(),
                Optional.of(new ItemStack(ModItems.CERAMIC_PLATE.get())), base.effects()));
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.PLATE_FILL.get();
    }
}
