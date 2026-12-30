package com.cakecut;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** 只在客户端跑的注册：把瓷窑菜单和它的界面绑在一起 */
@EventBusSubscriber(modid = CakeCutMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.KILN.get(), KilnScreen::new);
        event.register(ModMenus.ANCIENT_KILN.get(), AncientKilnScreen::new);
        event.register(ModMenus.RESEARCH_TABLE.get(), ResearchTableScreen::new);
        event.register(ModMenus.PORCELAIN_CONTAINER.get(), PorcelainContainerScreen::new);
        event.register(ModMenus.PORCELAIN_CODEX.get(), PorcelainCodexScreen::new);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SEAT.get(), NoopRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.PLACED_VASE_BE.get(), VaseBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.PLACED_BOWL_FOOD_BE.get(), FoodBowlBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.PLACED_PLATE_FOOD_BE.get(), FoodPlateBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private BowlWithFoodRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new BowlWithFoodRenderer();
                }
                return renderer;
            }
        }, ModItems.PORCELAIN_BOWL_FOOD.get());
        event.registerItem(new IClientItemExtensions() {
            private PlateWithFoodRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new PlateWithFoodRenderer();
                }
                return renderer;
            }
        }, ModItems.PORCELAIN_PLATE_FOOD.get());
        event.registerItem(new IClientItemExtensions() {
            private CupWithDrinkRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new CupWithDrinkRenderer();
                }
                return renderer;
            }
        }, ModItems.PORCELAIN_CUP_DRINK.get());
    }
}
