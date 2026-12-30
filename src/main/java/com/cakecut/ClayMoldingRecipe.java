package com.cakecut;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * 泥料捏坯：任意瓷模具（1 个）+ 2 个同种特殊黏土球（无序）→ 带泥料属性的湿坯。
 * 原版黏土球仍走原来的 shapeless 配方，产出不带泥料属性的普通湿坯。
 */
public class ClayMoldingRecipe extends CustomRecipe {
    public ClayMoldingRecipe(CraftingBookCategory category) {
        super(category);
    }

    private static ItemStack blankForMold(ItemStack mold) {
        if (mold.is(ModItems.PLATE_MOLD.get())) return new ItemStack(ModItems.WET_PLATE_BLANK.get());
        if (mold.is(ModItems.BOWL_MOLD.get())) return new ItemStack(ModItems.WET_BOWL_BLANK.get());
        if (mold.is(ModItems.CUP_MOLD.get())) return new ItemStack(ModItems.WET_CUP_BLANK.get());
        if (mold.is(ModItems.VASE_MOLD.get())) return new ItemStack(ModItems.WET_VASE_BLANK.get());
        if (mold.is(ModItems.DISH_MOLD.get())) return new ItemStack(ModItems.WET_DISH_BLANK.get());
        if (mold.is(ModItems.TEAPOT_MOLD.get())) return new ItemStack(ModItems.WET_TEAPOT_BLANK.get());
        if (mold.is(ModItems.JAR_MOLD.get())) return new ItemStack(ModItems.WET_JAR_BLANK.get());
        if (mold.is(ModItems.BOX_MOLD.get())) return new ItemStack(ModItems.WET_BOX_BLANK.get());
        if (mold.is(ModItems.PILLOW_MOLD.get())) return new ItemStack(ModItems.WET_PILLOW_BLANK.get());
        if (mold.is(ModItems.ZUN_MOLD.get())) return new ItemStack(ModItems.WET_ZUN_BLANK.get());
        if (mold.is(ModItems.CENSER_MOLD.get())) return new ItemStack(ModItems.WET_CENSER_BLANK.get());
        if (mold.is(ModItems.LAMP_MOLD.get())) return new ItemStack(ModItems.WET_LAMP_BLANK.get());
        if (mold.is(ModItems.VAT_MOLD.get())) return new ItemStack(ModItems.WET_VAT_BLANK.get());
        return ItemStack.EMPTY;
    }

    private record Match(ItemStack mold, ClayKind kind) {
    }

    private static Match findMatch(CraftingInput input) {
        ItemStack mold = ItemStack.EMPTY;
        ClayKind kind = null;
        int clayCount = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack blank = blankForMold(stack);
            if (!blank.isEmpty()) {
                if (!mold.isEmpty() || stack.getCount() != 1) {
                    return null; // 只能有一个模具，且模具必须单个放，避免一次吞多格/多个模具
                }
                mold = stack;
                continue;
            }
            ClayKind ballKind = ClayKind.fromBall(stack);
            if (ballKind == null) {
                return null;
            }
            if (kind == null) {
                kind = ballKind;
            } else if (kind != ballKind) {
                return null; // 两种不同泥料不能混着捏一个坯
            }
            clayCount += stack.getCount();
        }
        if (mold.isEmpty() || kind == null || clayCount != 2) {
            return null;
        }
        return new Match(mold, kind);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return findMatch(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        Match match = findMatch(input);
        if (match == null) {
            return ItemStack.EMPTY;
        }
        ItemStack blank = blankForMold(match.mold());
        if (blank.isEmpty()) {
            return ItemStack.EMPTY;
        }
        blank.set(ModComponents.CLAY_KIND.get(), match.kind().getId());
        return blank;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CLAY_MOLDING.get();
    }
}