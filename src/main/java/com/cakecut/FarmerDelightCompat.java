package com.cakecut;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.List;

/**
 * 农夫乐事（Farmer's Delight）可选联动。
 * 不直接依赖 farmersdelight 的类，没装农夫乐事时也能正常加载。
 */
public final class FarmerDelightCompat {
    public static final String MOD_ID = "farmersdelight";

    /** 农夫乐事里的三种米饭料理：普通米饭、炒饭、蘑菇饭 */
    private static final List<ResourceLocation> RICE_DISHES = List.of(
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "cooked_rice"),
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "fried_rice"),
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "mushroom_rice")
    );

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    /** 生成“瓷碗装农夫乐事米饭”的展示物品；没装农夫乐事时返回空列表 */
    public static List<ItemStack> creativeRiceBowls() {
        List<ItemStack> result = new ArrayList<>();
        if (!isLoaded()) {
            return result;
        }
        for (ResourceLocation id : RICE_DISHES) {
            Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
            if (item == null) {
                continue;
            }
            ItemStack bowl = BowlFillRecipe.createFilledBowl(new ItemStack(item));
            if (!bowl.isEmpty()) {
                result.add(bowl);
            }
        }
        return result;
    }

    private FarmerDelightCompat() {
    }
}