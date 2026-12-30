package com.cakecut;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CakeCutMod.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CAKECUT_TAB = TABS.register("cakecut",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.cakecut"))
                    .withTabsBefore(CreativeModeTabs.FOOD_AND_DRINKS)
                    .icon(() -> new ItemStack(ModItems.PLATE_CAKE_SLICE.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.CAKE_KNIFE.get());
                        output.accept(ModItems.CAKE_SLICE.get());
                        output.accept(ModItems.CERAMIC_PLATE.get());
                        output.accept(ModItems.PLATE_CAKE_SLICE.get());
                        output.accept(PlateFillRecipe.createFilledPlate(new ItemStack(net.minecraft.world.item.Items.COOKED_BEEF)));
                        for (ItemStack plateDish : FarmerDelightCompat.creativePlateDishes()) {
                            output.accept(plateDish);
                        }
                        output.accept(ModItems.KILN_BRICK.get());
                        output.accept(ModItems.KILN_CORE.get());
                        output.accept(ModItems.RESEARCH_TABLE.get());
                        for (ClayKind kind : ClayKind.values()) {
                            output.accept(ModItems.CLAY_BLOCKS.get(kind).get());
                            output.accept(ModItems.CLAY_BALLS.get(kind).get());
                        }
                        output.accept(ModItems.PLATE_MOLD.get());
                        output.accept(ModItems.WET_PLATE_BLANK.get());
                        output.accept(ModItems.DEFECTIVE_PLATE.get());
                        output.accept(ModItems.BOWL_MOLD.get());
                        output.accept(ModItems.WET_BOWL_BLANK.get());
                        output.accept(ModItems.PORCELAIN_BOWL.get());
                        for (ItemStack riceBowl : FarmerDelightCompat.creativeRiceBowls()) {
                            output.accept(riceBowl);
                        }
                        output.accept(ModItems.CUP_MOLD.get());
                        output.accept(ModItems.WET_CUP_BLANK.get());
                        output.accept(ModItems.PORCELAIN_CUP.get());
                        output.accept(ModItems.PORCELAIN_CUP_WATER.get());
                        output.accept(ModItems.PORCELAIN_CUP_MILK.get());
                        for (ItemStack cupDrink : FarmerDelightCompat.creativeCupDrinks()) {
                            output.accept(cupDrink);
                        }
                        output.accept(ModItems.VASE_MOLD.get());
                        output.accept(ModItems.WET_VASE_BLANK.get());
                        output.accept(ModItems.PORCELAIN_VASE.get());
                        output.accept(ModItems.DISH_MOLD.get());
                        output.accept(ModItems.WET_DISH_BLANK.get());
                        output.accept(ModItems.PORCELAIN_DISH.get());
                        output.accept(ModItems.TEAPOT_MOLD.get());
                        output.accept(ModItems.WET_TEAPOT_BLANK.get());
                        output.accept(ModItems.PORCELAIN_TEAPOT.get());
                        output.accept(ModItems.PORCELAIN_TEAPOT_WATER.get());
                        output.accept(ModItems.JAR_MOLD.get());
                        output.accept(ModItems.WET_JAR_BLANK.get());
                        output.accept(ModItems.PORCELAIN_JAR.get());
                        output.accept(ModItems.BOX_MOLD.get());
                        output.accept(ModItems.WET_BOX_BLANK.get());
                        output.accept(ModItems.PORCELAIN_BOX.get());
                        output.accept(ModItems.PILLOW_MOLD.get());
                        output.accept(ModItems.WET_PILLOW_BLANK.get());
                        output.accept(ModItems.PORCELAIN_PILLOW.get());
                        output.accept(ModItems.ZUN_MOLD.get());
                        output.accept(ModItems.WET_ZUN_BLANK.get());
                        output.accept(ModItems.PORCELAIN_ZUN.get());
                        output.accept(ModItems.CENSER_MOLD.get());
                        output.accept(ModItems.WET_CENSER_BLANK.get());
                        output.accept(ModItems.PORCELAIN_CENSER.get());
                        output.accept(ModItems.LAMP_MOLD.get());
                        output.accept(ModItems.WET_LAMP_BLANK.get());
                        output.accept(ModItems.PORCELAIN_LAMP.get());
                        output.accept(ModItems.VAT_MOLD.get());
                        output.accept(ModItems.WET_VAT_BLANK.get());
                        output.accept(ModItems.PORCELAIN_VAT.get());
                        output.accept(ModItems.FLOWER_POT_MOLD.get());
                        output.accept(ModItems.WET_FLOWER_POT_BLANK.get());
                        output.accept(ModItems.PORCELAIN_FLOWER_POT.get());
                        output.accept(ModItems.SPOON_MOLD.get());
                        output.accept(ModItems.WET_SPOON_BLANK.get());
                        output.accept(ModItems.PORCELAIN_SPOON.get());
                        output.accept(ModItems.BRUSH_POT_MOLD.get());
                        output.accept(ModItems.WET_BRUSH_POT_BLANK.get());
                        output.accept(ModItems.PORCELAIN_BRUSH_POT.get());
                        output.accept(ModItems.WATER_DROPPER_MOLD.get());
                        output.accept(ModItems.WET_WATER_DROPPER_BLANK.get());
                        output.accept(ModItems.PORCELAIN_WATER_DROPPER.get());
                        output.accept(ModItems.GARDEN_STOOL_MOLD.get());
                        output.accept(ModItems.WET_GARDEN_STOOL_BLANK.get());
                        output.accept(ModItems.PORCELAIN_GARDEN_STOOL.get());
                        output.accept(ModItems.CHOPSTICK_REST_MOLD.get());
                        output.accept(ModItems.WET_CHOPSTICK_REST_BLANK.get());
                        output.accept(ModItems.PORCELAIN_CHOPSTICK_REST.get());
                        output.accept(ModItems.INKSTONE_MOLD.get());
                        output.accept(ModItems.WET_INKSTONE_BLANK.get());
                        output.accept(ModItems.PORCELAIN_INKSTONE.get());
                        for (ClayKind kind : ClayKind.values()) {
                            ItemStack sample = new ItemStack(ModItems.WET_BOWL_BLANK.get());
                            sample.set(ModComponents.CLAY_KIND.get(), kind.getId());
                            output.accept(sample);
                        }
                        output.accept(ModItems.ANCIENT_KILN_BRICK.get());
                        output.accept(ModItems.ANCIENT_KILN_CORE.get());
                        output.accept(ModItems.BELLOWS.get());
                        for (PorcelainType t : PorcelainType.values()) {
                            output.accept(ModItems.GLAZES.get(t).get());
                        }
                        for (PorcelainType t : PorcelainType.values()) {
                            output.accept(ModItems.SHARDS.get(t).get());
                        }
                        for (int sh = 0; sh < PorcelainType.SHAPE_IDS.length; sh++) {
                            for (PorcelainType t : PorcelainType.values()) {
                                output.accept(ModItems.coloredItem(t, sh).get());
                            }
                        }
                        for (int sh = 0; sh < PorcelainType.SHAPE_IDS.length; sh++) {
                            if (ModItems.BROKEN_WHITE.containsKey(sh)) {
                                output.accept(ModItems.BROKEN_WHITE.get(sh).get());
                            }
                        }
                        for (int sh = 0; sh < PorcelainType.SHAPE_IDS.length; sh++) {
                            for (PorcelainType t : PorcelainType.values()) {
                                output.accept(ModItems.BROKEN_COLORED.get(sh).get(t).get());
                            }
                        }
                    })
                    .build());

    private ModCreativeTabs() {
    }
}