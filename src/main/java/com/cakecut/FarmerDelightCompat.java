package com.cakecut;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.event.EventHooks;

import java.util.ArrayList;
import java.util.List;

/**
 * 农夫乐事（Farmer's Delight）可选联动。
 * 不直接依赖 farmersdelight 的类，没装农夫乐事时也能正常加载。
 */
public final class FarmerDelightCompat {
    public static final String MOD_ID = "farmersdelight";

    /** 适合装进瓷杯的瓶装饮品/甜品：三种饮料、奶瓶和发光浆果蛋奶沙司 */
    private static final List<String> CUP_DRINK_PATHS = List.of(
            "milk_bottle",
            "apple_cider",
            "melon_juice",
            "hot_cocoa",
            "glow_berry_custard"
    );
    public static final int CUP_DRINK_COUNT = CUP_DRINK_PATHS.size();

    /** 汤汤水水、米饭、沙拉这类适合装进瓷碗的农夫乐事料理 */
    private static final List<String> BOWL_DISH_PATHS = List.of(
            "cooked_rice", "fried_rice", "mushroom_rice",
            "bone_broth", "beef_stew", "vegetable_soup", "fish_stew", "chicken_soup",
            "pumpkin_soup", "baked_cod_stew", "noodle_soup", "onion_soup",
            "mixed_salad", "fruit_salad", "nether_salad", "vegetable_noodles",
            "stuffed_pumpkin", "gleaming_salad"
    );

    /** 适合摆在瓷盘上的农夫乐事正餐、小吃和点心 */
    private static final List<String> PLATE_DISH_PATHS = List.of(
            "bacon_and_eggs", "ratatouille", "steak_and_potatoes",
            "pasta_with_meatballs", "pasta_with_mutton_chop", "roasted_mutton_chops",
            "squid_ink_pasta", "grilled_salmon", "roast_chicken", "honey_glazed_ham", "shepherds_pie",
            "barbecue_stick", "egg_sandwich", "chicken_sandwich", "hamburger", "bacon_sandwich",
            "mutton_wrap", "dumplings", "stuffed_potato", "cabbage_rolls",
            "salmon_roll", "cod_roll", "kelp_roll", "kelp_roll_slice",
            "cake_slice", "apple_pie_slice", "sweet_berry_cheesecake_slice",
            "chocolate_pie_slice", "pumpkin_pie_slice", "sweet_berry_cookie", "honey_cookie",
            "melon_popsicle"
    );

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    private static String pathOf(ItemStack stack) {
        if (stack.isEmpty()) {
            return "";
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return MOD_ID.equals(id.getNamespace()) ? id.getPath() : "";
    }

    /** 是否是适合装进瓷杯的农夫乐事饮品/甜品 */
    public static boolean isCupDrink(ItemStack stack) {
        return CUP_DRINK_PATHS.contains(pathOf(stack));
    }

    /** 是否是农夫乐事里的汤、炖菜、米饭、面条、沙拉等碗装料理 */
    public static boolean isBowlDish(ItemStack stack) {
        return BOWL_DISH_PATHS.contains(pathOf(stack));
    }

    /** 饮品在摆放方块里的口味编号（0..CUP_DRINK_COUNT-1） */
    public static int cupDrinkFlavor(ItemStack stack) {
        int index = CUP_DRINK_PATHS.indexOf(pathOf(stack));
        return index < 0 ? 0 : index;
    }

    /** 根据口味编号取回对应的农夫乐事饮品物品 */
    public static ItemStack cupDrinkForFlavor(int flavor) {
        if (flavor < 0 || flavor >= CUP_DRINK_PATHS.size()) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.getOptional(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, CUP_DRINK_PATHS.get(flavor))).orElse(null);
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    /** 生成“瓷碗装农夫乐事米饭”的展示物品；没装农夫乐事时返回空列表 */
    public static List<ItemStack> creativeRiceBowls() {
        List<ItemStack> result = new ArrayList<>();
        if (!isLoaded()) {
            return result;
        }
        for (ResourceLocation id : List.of(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "cooked_rice"),
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "fried_rice"),
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "mushroom_rice"))) {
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

    /** 生成“瓷盘装农夫乐事菜点”的展示物品；没装农夫乐事时返回空列表 */
    public static List<ItemStack> creativePlateDishes() {
        List<ItemStack> result = new ArrayList<>();
        if (!isLoaded()) {
            return result;
        }
        for (String path : PLATE_DISH_PATHS) {
            Item item = BuiltInRegistries.ITEM.getOptional(
                    ResourceLocation.fromNamespaceAndPath(MOD_ID, path)).orElse(null);
            if (item == null) {
                continue;
            }
            ItemStack plate = PlateFillRecipe.createFilledPlate(new ItemStack(item));
            if (!plate.isEmpty()) {
                result.add(plate);
            }
        }
        return result;
    }

    /** 生成“瓷杯装农夫乐事饮品”的展示物品；没装农夫乐事时返回空列表 */
    public static List<ItemStack> creativeCupDrinks() {
        List<ItemStack> result = new ArrayList<>();
        if (!isLoaded()) {
            return result;
        }
        for (String path : CUP_DRINK_PATHS) {
            Item item = BuiltInRegistries.ITEM.getOptional(
                    ResourceLocation.fromNamespaceAndPath(MOD_ID, path)).orElse(null);
            if (item == null) {
                continue;
            }
            ItemStack cup = CupFillRecipe.createFilledCupDrink(new ItemStack(item));
            if (!cup.isEmpty()) {
                result.add(cup);
            }
        }
        return result;
    }

    /**
     * 还原农夫乐事饮品喝完后的特殊效果（不反射调用 FD 的类）：
     * 西瓜汁回复 2 点生命；热可可清除一个可被牛奶清除的有害效果；奶瓶清除一个可被牛奶清除的效果。
     */
    public static void applyDrinkEffects(ItemStack content, Level level, LivingEntity living) {
        if (content.isEmpty()) {
            return;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(content.getItem());
        if (!MOD_ID.equals(id.getNamespace())) {
            return;
        }
        switch (id.getPath()) {
            case "melon_juice" -> living.heal(2.0F);
            case "hot_cocoa" -> removeOneMilkCurable(living, level, true);
            case "milk_bottle" -> removeOneMilkCurable(living, level, false);
            default -> {
            }
        }
    }

    private static void removeOneMilkCurable(LivingEntity living, Level level, boolean harmfulOnly) {
        List<Holder<MobEffect>> candidates = new ArrayList<>();
        for (MobEffectInstance instance : living.getActiveEffects()) {
            if (harmfulOnly && !instance.getEffect().value().getCategory().equals(MobEffectCategory.HARMFUL)) {
                continue;
            }
            if (instance.getCures().contains(EffectCures.MILK)) {
                candidates.add(instance.getEffect());
            }
        }
        if (candidates.isEmpty()) {
            return;
        }
        Holder<MobEffect> effect = candidates.get(level.random.nextInt(candidates.size()));
        MobEffectInstance instance = living.getEffect(effect);
        if (instance != null && !EventHooks.onEffectRemoved(living, instance, EffectCures.MILK)) {
            living.removeEffect(effect);
        }
    }

    private FarmerDelightCompat() {
    }
}