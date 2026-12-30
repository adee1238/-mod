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

/**
 * 瓷碗 + 任意原版食物（可食用物品）→ 瓷碗装食物。
 * 吃的时候营养/效果和原来一样，吃完自动返还空瓷碗。
 */
public class BowlFillRecipe extends CustomRecipe {
    public BowlFillRecipe(CraftingBookCategory category) {
        super(category);
    }

    /** 能不能装进瓷碗：有食物属性、不是汤煲类、不是已经装好的瓷碗 */
    public static boolean isFillable(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(ModItems.PORCELAIN_BOWL_FOOD.get())) {
            return false;
        }
        if (stack.is(Items.MUSHROOM_STEW) || stack.is(Items.RABBIT_STEW)
                || stack.is(Items.BEETROOT_SOUP) || stack.is(Items.SUSPICIOUS_STEW)) {
            return false;
        }
        // 农夫乐事的瓶装饮品/蛋奶沙司更适合装进瓷杯，不往瓷碗里放
        if (FarmerDelightCompat.isCupDrink(stack)) {
            return false;
        }
        return stack.get(DataComponents.FOOD) != null;
    }

    private static ItemStack findFood(CraftingInput input) {
        ItemStack bowl = ItemStack.EMPTY;
        ItemStack food = ItemStack.EMPTY;
        int count = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack s = input.getItem(i);
            if (s.isEmpty()) {
                continue;
            }
            count++;
            if (s.is(ModItems.PORCELAIN_BOWL.get())) {
                if (!bowl.isEmpty()) {
                    return null;
                }
                bowl = s;
            } else if (isFillable(s)) {
                if (!food.isEmpty()) {
                    return null;
                }
                food = s;
            } else {
                return null;
            }
        }
        return count == 2 && !bowl.isEmpty() && !food.isEmpty() ? food : null;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return findFood(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack food = findFood(input);
        if (food == null) {
            return ItemStack.EMPTY;
        }
        return createFilledBowl(food);
    }

    /** 把一份食物装进瓷碗里，生成“瓷碗装食物”物品 */
    public static ItemStack createFilledBowl(ItemStack food) {
        FoodProperties base = food.get(DataComponents.FOOD);
        if (base == null) {
            return ItemStack.EMPTY;
        }
        ItemStack out = new ItemStack(ModItems.PORCELAIN_BOWL_FOOD.get());
        out.set(ModComponents.BOWL_CONTENT.get(), food.copyWithCount(1));
        out.set(DataComponents.FOOD, new FoodProperties(
                base.nutrition(), base.saturation(), base.canAlwaysEat(), base.eatSeconds(),
                Optional.of(new ItemStack(ModItems.PORCELAIN_BOWL.get())), base.effects()));
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.BOWL_FILL.get();
    }
}
