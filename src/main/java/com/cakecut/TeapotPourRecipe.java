package com.cakecut;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** 满水瓷壶 + 空瓷杯（无序）→ 瓷杯（水），并把空瓷壶留在合成格返还给玩家 */
public class TeapotPourRecipe extends CustomRecipe {
    public TeapotPourRecipe(CraftingBookCategory category) {
        super(category);
    }

    private static boolean matchesInput(CraftingInput input) {
        boolean pot = false;
        boolean cup = false;
        int count = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            count++;
            if (stack.is(ModItems.PORCELAIN_TEAPOT_WATER.get()) && !pot) {
                pot = true;
            } else if (stack.is(ModItems.PORCELAIN_CUP.get()) && !cup) {
                cup = true;
            } else {
                return false;
            }
        }
        return count == 2 && pot && cup;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return matchesInput(input);
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return matchesInput(input) ? new ItemStack(ModItems.PORCELAIN_CUP_WATER.get()) : ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < input.size(); i++) {
            if (input.getItem(i).is(ModItems.PORCELAIN_TEAPOT_WATER.get())) {
                remaining.set(i, new ItemStack(ModItems.PORCELAIN_TEAPOT.get()));
            }
        }
        return remaining;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.TEAPOT_POUR.get();
    }
}
