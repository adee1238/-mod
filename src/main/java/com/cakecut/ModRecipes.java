package com.cakecut;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, CakeCutMod.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BowlFillRecipe>> BOWL_FILL =
            SERIALIZERS.register("bowl_fill", () -> new SimpleCraftingRecipeSerializer<>(BowlFillRecipe::new));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PlateFillRecipe>> PLATE_FILL =
            SERIALIZERS.register("plate_fill", () -> new SimpleCraftingRecipeSerializer<>(PlateFillRecipe::new));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CupFillRecipe>> CUP_FILL =
            SERIALIZERS.register("cup_fill", () -> new SimpleCraftingRecipeSerializer<>(CupFillRecipe::new));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ClayMoldingRecipe>> CLAY_MOLDING =
            SERIALIZERS.register("clay_molding", () -> new SimpleCraftingRecipeSerializer<>(ClayMoldingRecipe::new));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<TeapotPourRecipe>> TEAPOT_POUR =
            SERIALIZERS.register("teapot_pour", () -> new SimpleCraftingRecipeSerializer<>(TeapotPourRecipe::new));

    private ModRecipes() {
    }
}
