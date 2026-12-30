package com.cakecut;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/**
 * 陶瓷工艺（CakeCut）
 * 白瓷与十二彩釉瓷器的拉坯、上釉、烧制、摆放与图鉴收集，也可以把原版蛋糕切片装盘分着吃。
 */
@Mod(CakeCutMod.MODID)
public class CakeCutMod {
    public static final String MODID = "cakecut";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CakeCutMod(IEventBus modEventBus, ModContainer modContainer) {
        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModBlocks.BLOCK_ENTITIES.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModComponents.DATA_COMPONENTS.register(modEventBus);
        ModRecipes.SERIALIZERS.register(modEventBus);
        ModFeatures.FEATURES.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        LOGGER.info("[陶瓷工艺] 模组已加载（机械动力兼容：{}；农夫乐事兼容：{}）",
                ModList.get().isLoaded("create") ? "已启用，风箱可接传动轴" : "未安装机械动力，使用普通风箱",
                FarmerDelightCompat.isLoaded() ? "已启用，瓷碗可装米饭/汤炖/沙拉，瓷盘可装菜点，瓷杯可装饮品" : "未安装农夫乐事");
    }
}