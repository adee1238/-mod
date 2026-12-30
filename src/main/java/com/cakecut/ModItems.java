package com.cakecut;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CakeCutMod.MODID);

    /** 和原版蛋糕每一口相同的饱食度：2 点饥饿、0.4 饱和度 */
    public static final FoodProperties CAKE_SLICE_FOOD = new FoodProperties.Builder()
            .nutrition(2)
            .saturationModifier(0.4F)
            .build();

    /** 蛋糕刀：右键放置的蛋糕可以切下一片 */
    public static final DeferredItem<CakeKnifeItem> CAKE_KNIFE = ITEMS.register("cake_knife",
            () -> new CakeKnifeItem(new Item.Properties().attributes(CakeKnifeItem.createAttributes()).stacksTo(1)));

    /** 蛋糕切片：直接吃的食物，可堆叠 16 */
    public static final DeferredItem<Item> CAKE_SLICE = ITEMS.register("cake_slice",
            () -> new Item(new Item.Properties().food(CAKE_SLICE_FOOD).stacksTo(16)));

    /** 瓷盘：能把蛋糕切片摆上去装盘，也可以对木板顶面右键空盘摆上桌 */
    public static final DeferredItem<WoodPlaceableItem> CERAMIC_PLATE = ITEMS.register("ceramic_plate",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_PLATE.get()));

    /** 盘装蛋糕切片：吃完返还瓷盘 */
    public static final DeferredItem<PlateCakeSliceItem> PLATE_CAKE_SLICE = ITEMS.register("plate_cake_slice",
            () -> new PlateCakeSliceItem(new Item.Properties().food(CAKE_SLICE_FOOD).stacksTo(16)));

    /** 窑砖 / 窑炉核心 的方块物品 */
    public static final DeferredItem<BlockItem> KILN_BRICK = ITEMS.register("kiln_brick",
            () -> new BlockItem(ModBlocks.KILN_BRICK.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> KILN_CORE = ITEMS.register("kiln_core",
            () -> new BlockItem(ModBlocks.KILN_CORE.get(), new Item.Properties()));

    /** 瓷盘模具：和黏土球一起压出湿坯 */
    public static final DeferredItem<Item> PLATE_MOLD = ITEMS.register("plate_mold",
            () -> new Item(new Item.Properties()));

    /** 湿瓷盘坯：放进窑炉烧成瓷盘 */
    public static final DeferredItem<Item> WET_PLATE_BLANK = ITEMS.register("wet_plate_blank",
            () -> new WetBlankItem(new Item.Properties()));

    /** 破损瓷片：烧窑烧坏的次品，不能用 */
    public static final DeferredItem<Item> DEFECTIVE_PLATE = ITEMS.register("defective_plate",
            () -> new Item(new Item.Properties()));


    /** ---- 新器型：瓷碗 ---- */
    public static final DeferredItem<Item> BOWL_MOLD = ITEMS.register("bowl_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_BOWL_BLANK = ITEMS.register("wet_bowl_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_BOWL = ITEMS.register("porcelain_bowl",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_BOWL.get()));

    /** ---- 新器型：瓷杯 ---- */
    public static final DeferredItem<Item> CUP_MOLD = ITEMS.register("cup_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_CUP_BLANK = ITEMS.register("wet_cup_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<PorcelainCupItem> PORCELAIN_CUP = ITEMS.register("porcelain_cup",
            () -> new PorcelainCupItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_CUP.get()));

    /** ---- 新器型：瓷瓶 ---- */
    public static final DeferredItem<Item> VASE_MOLD = ITEMS.register("vase_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_VASE_BLANK = ITEMS.register("wet_vase_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_VASE = ITEMS.register("porcelain_vase",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_VASE.get()));

    /** ---- 新器型：瓷碟（小碟） ---- */
    public static final DeferredItem<Item> DISH_MOLD = ITEMS.register("dish_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_DISH_BLANK = ITEMS.register("wet_dish_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_DISH = ITEMS.register("porcelain_dish",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_DISH.get()));

    /** ---- 新器型：瓷壶（可装水倒水；彩瓷壶为装饰摆件） ---- */
    public static final DeferredItem<Item> TEAPOT_MOLD = ITEMS.register("teapot_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_TEAPOT_BLANK = ITEMS.register("wet_teapot_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<PorcelainTeapotItem> PORCELAIN_TEAPOT = ITEMS.register("porcelain_teapot",
            () -> new PorcelainTeapotItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_TEAPOT.get()));
    public static final DeferredItem<Item> PORCELAIN_TEAPOT_WATER = ITEMS.register("porcelain_teapot_water",
            () -> new Item(new Item.Properties().stacksTo(16)) {
                @Override
                public void appendHoverText(net.minecraft.world.item.ItemStack stack, net.minecraft.world.item.Item.TooltipContext context,
                                            java.util.List<net.minecraft.network.chat.Component> tooltip,
                                            net.minecraft.world.item.TooltipFlag flag) {
                    tooltip.add(net.minecraft.network.chat.Component.translatable("tooltip.cakecut.porcelain_teapot_water")
                            .withStyle(net.minecraft.ChatFormatting.GRAY));
                }
            });

    /** ---- 新器型：瓷罐（带盖摆件） ---- */
    public static final DeferredItem<Item> JAR_MOLD = ITEMS.register("jar_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_JAR_BLANK = ITEMS.register("wet_jar_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_JAR = ITEMS.register("porcelain_jar",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_JAR.get()));

    /** ---- 新器型：瓷盒（带盖粉盒/盖盒） ---- */
    public static final DeferredItem<Item> BOX_MOLD = ITEMS.register("box_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_BOX_BLANK = ITEMS.register("wet_box_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_BOX = ITEMS.register("porcelain_box",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_BOX.get()));

    /** ---- 新器型：瓷枕 ---- */
    public static final DeferredItem<Item> PILLOW_MOLD = ITEMS.register("pillow_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_PILLOW_BLANK = ITEMS.register("wet_pillow_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_PILLOW = ITEMS.register("porcelain_pillow",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_PILLOW.get()));

    /** ---- 新器型：瓷尊（敞口高脚尊） ---- */
    public static final DeferredItem<Item> ZUN_MOLD = ITEMS.register("zun_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_ZUN_BLANK = ITEMS.register("wet_zun_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_ZUN = ITEMS.register("porcelain_zun",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_ZUN.get()));

    /** ---- 新器型：瓷香炉（双耳三足，摆着会冒香烟） ---- */
    public static final DeferredItem<Item> CENSER_MOLD = ITEMS.register("censer_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_CENSER_BLANK = ITEMS.register("wet_censer_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_CENSER = ITEMS.register("porcelain_censer",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_CENSER.get()));

    /** ---- 新器型：瓷灯（摆在木板上会照明） ---- */
    public static final DeferredItem<Item> LAMP_MOLD = ITEMS.register("lamp_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_LAMP_BLANK = ITEMS.register("wet_lamp_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_LAMP = ITEMS.register("porcelain_lamp",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_LAMP.get()));

    /** ---- 新器型：瓷缸（敞口大缸） ---- */
    public static final DeferredItem<Item> VAT_MOLD = ITEMS.register("vat_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_VAT_BLANK = ITEMS.register("wet_vat_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_VAT = ITEMS.register("porcelain_vat",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_VAT.get()));

    /** ---- 扩展器型：瓷花盆（摆件） ---- */
    public static final DeferredItem<Item> FLOWER_POT_MOLD = ITEMS.register("flower_pot_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_FLOWER_POT_BLANK = ITEMS.register("wet_flower_pot_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_FLOWER_POT = ITEMS.register("porcelain_flower_pot",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_FLOWER_POT.get()));

    /** ---- 扩展器型：瓷勺（摆件） ---- */
    public static final DeferredItem<Item> SPOON_MOLD = ITEMS.register("spoon_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_SPOON_BLANK = ITEMS.register("wet_spoon_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_SPOON = ITEMS.register("porcelain_spoon",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_SPOON.get()));

    /** ---- 扩展器型：笔筒（摆件） ---- */
    public static final DeferredItem<Item> BRUSH_POT_MOLD = ITEMS.register("brush_pot_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_BRUSH_POT_BLANK = ITEMS.register("wet_brush_pot_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_BRUSH_POT = ITEMS.register("porcelain_brush_pot",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_BRUSH_POT.get()));

    /** ---- 扩展器型：水注（摆件） ---- */
    public static final DeferredItem<Item> WATER_DROPPER_MOLD = ITEMS.register("water_dropper_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_WATER_DROPPER_BLANK = ITEMS.register("wet_water_dropper_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_WATER_DROPPER = ITEMS.register("porcelain_water_dropper",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_WATER_DROPPER.get()));

    /** ---- 扩展器型：瓷绣墩（摆件） ---- */
    public static final DeferredItem<Item> GARDEN_STOOL_MOLD = ITEMS.register("garden_stool_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_GARDEN_STOOL_BLANK = ITEMS.register("wet_garden_stool_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_GARDEN_STOOL = ITEMS.register("porcelain_garden_stool",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_GARDEN_STOOL.get()));

    /** ---- 扩展器型：筷枕（摆件） ---- */
    public static final DeferredItem<Item> CHOPSTICK_REST_MOLD = ITEMS.register("chopstick_rest_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_CHOPSTICK_REST_BLANK = ITEMS.register("wet_chopstick_rest_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_CHOPSTICK_REST = ITEMS.register("porcelain_chopstick_rest",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_CHOPSTICK_REST.get()));

    /** ---- 扩展器型：砚台（摆件） ---- */
    public static final DeferredItem<Item> INKSTONE_MOLD = ITEMS.register("inkstone_mold",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> WET_INKSTONE_BLANK = ITEMS.register("wet_inkstone_blank",
            () -> new WetBlankItem(new Item.Properties()));
    public static final DeferredItem<WoodPlaceableItem> PORCELAIN_INKSTONE = ITEMS.register("porcelain_inkstone",
            () -> new WoodPlaceableItem(new Item.Properties(), () -> ModBlocks.PLACED_PORCELAIN_INKSTONE.get()));

    /** 研究台：放入破损瓷器进行研究，解锁对应的瓷器烧制配方 */
    public static final DeferredItem<Item> RESEARCH_TABLE = ITEMS.register("research_table",
            () -> new net.minecraft.world.item.BlockItem(ModBlocks.RESEARCH_TABLE.get(), new Item.Properties()));

    /** 瓷盘装食物：原版食物放到瓷盘上，吃完返还空瓷盘 */
    public static final DeferredItem<Item> PORCELAIN_PLATE_FOOD = ITEMS.register("porcelain_plate_food",
            () -> new PlateWithFoodItem(new Item.Properties().stacksTo(1)));

    /** 瓷碗装食物：原版食物放进瓷碗，吃完返还空瓷碗 */
    public static final DeferredItem<Item> PORCELAIN_BOWL_FOOD = ITEMS.register("porcelain_bowl_food",
            () -> new BowlWithFoodItem(new Item.Properties().stacksTo(1)));

    /** 瓷杯装水 / 装牛奶 */
    public static final DeferredItem<Item> PORCELAIN_CUP_WATER = ITEMS.register("porcelain_cup_water",
            () -> new CupDrinkItem(new Item.Properties().stacksTo(16), false, () -> ModBlocks.PLACED_CUP_WATER.get()));
    public static final DeferredItem<Item> PORCELAIN_CUP_MILK = ITEMS.register("porcelain_cup_milk",
            () -> new CupDrinkItem(new Item.Properties().stacksTo(16), true, () -> ModBlocks.PLACED_CUP_MILK.get()));

    /** 瓷杯装农夫乐事饮品：奶瓶/苹果酒/西瓜汁/热可可/发光浆果蛋奶沙司，喝完返还空瓷杯 */
    public static final DeferredItem<CupWithDrinkItem> PORCELAIN_CUP_DRINK = ITEMS.register("porcelain_cup_drink",
            () -> new CupWithDrinkItem(new Item.Properties().stacksTo(16)));


    /** ---- 古代窑炉：古代窑砖 / 古代窑炉核心 / 风箱 ---- */
    public static final DeferredItem<BlockItem> ANCIENT_KILN_BRICK = ITEMS.register("ancient_kiln_brick",
            () -> new BlockItem(ModBlocks.ANCIENT_KILN_BRICK.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> ANCIENT_KILN_CORE = ITEMS.register("ancient_kiln_core",
            () -> new BlockItem(ModBlocks.ANCIENT_KILN_CORE.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> BELLOWS = ITEMS.register("bellows",
            () -> new BlockItem(ModBlocks.BELLOWS.get(), new Item.Properties()));

    /** ---- 特殊地形泥料：高岭土 / 红壤土 / 紫金土 / 青灰瓷土 / 黄砂土 ---- */
    public static final Map<ClayKind, DeferredItem<ClayMaterialItem>> CLAY_BALLS = new EnumMap<>(ClayKind.class);
    public static final Map<ClayKind, DeferredItem<ClayBlockItem>> CLAY_BLOCKS = new EnumMap<>(ClayKind.class);
    static {
        for (ClayKind kind : ClayKind.values()) {
            CLAY_BALLS.put(kind, ITEMS.register(kind.ballId(),
                    () -> new ClayMaterialItem(new Item.Properties(), kind)));
            CLAY_BLOCKS.put(kind, ITEMS.register(kind.blockId(),
                    () -> new ClayBlockItem(ModBlocks.rawClay(kind).get(), new Item.Properties(), kind)));
        }
    }

    /** 各器型对应的模具 / 湿坯 / 白瓷成品，顺序与 PorcelainType.SHAPE_* 一致 */
    public static final List<DeferredItem<? extends Item>> MOLDS = new ArrayList<>();
    public static final List<DeferredItem<? extends Item>> WET_BLANKS = new ArrayList<>();
    public static final List<DeferredItem<? extends Item>> WHITE = new ArrayList<>();
    static {
        MOLDS.add(PLATE_MOLD);
        MOLDS.add(BOWL_MOLD);
        MOLDS.add(CUP_MOLD);
        MOLDS.add(VASE_MOLD);
        MOLDS.add(DISH_MOLD);
        MOLDS.add(TEAPOT_MOLD);
        MOLDS.add(JAR_MOLD);
        MOLDS.add(BOX_MOLD);
        MOLDS.add(PILLOW_MOLD);
        MOLDS.add(ZUN_MOLD);
        MOLDS.add(CENSER_MOLD);
        MOLDS.add(LAMP_MOLD);
        MOLDS.add(VAT_MOLD);
        MOLDS.add(FLOWER_POT_MOLD);
        MOLDS.add(SPOON_MOLD);
        MOLDS.add(BRUSH_POT_MOLD);
        MOLDS.add(WATER_DROPPER_MOLD);
        MOLDS.add(GARDEN_STOOL_MOLD);
        MOLDS.add(CHOPSTICK_REST_MOLD);
        MOLDS.add(INKSTONE_MOLD);

        WET_BLANKS.add(WET_PLATE_BLANK);
        WET_BLANKS.add(WET_BOWL_BLANK);
        WET_BLANKS.add(WET_CUP_BLANK);
        WET_BLANKS.add(WET_VASE_BLANK);
        WET_BLANKS.add(WET_DISH_BLANK);
        WET_BLANKS.add(WET_TEAPOT_BLANK);
        WET_BLANKS.add(WET_JAR_BLANK);
        WET_BLANKS.add(WET_BOX_BLANK);
        WET_BLANKS.add(WET_PILLOW_BLANK);
        WET_BLANKS.add(WET_ZUN_BLANK);
        WET_BLANKS.add(WET_CENSER_BLANK);
        WET_BLANKS.add(WET_LAMP_BLANK);
        WET_BLANKS.add(WET_VAT_BLANK);
        WET_BLANKS.add(WET_FLOWER_POT_BLANK);
        WET_BLANKS.add(WET_SPOON_BLANK);
        WET_BLANKS.add(WET_BRUSH_POT_BLANK);
        WET_BLANKS.add(WET_WATER_DROPPER_BLANK);
        WET_BLANKS.add(WET_GARDEN_STOOL_BLANK);
        WET_BLANKS.add(WET_CHOPSTICK_REST_BLANK);
        WET_BLANKS.add(WET_INKSTONE_BLANK);

        WHITE.add(CERAMIC_PLATE);
        WHITE.add(PORCELAIN_BOWL);
        WHITE.add(PORCELAIN_CUP);
        WHITE.add(PORCELAIN_VASE);
        WHITE.add(PORCELAIN_DISH);
        WHITE.add(PORCELAIN_TEAPOT);
        WHITE.add(PORCELAIN_JAR);
        WHITE.add(PORCELAIN_BOX);
        WHITE.add(PORCELAIN_PILLOW);
        WHITE.add(PORCELAIN_ZUN);
        WHITE.add(PORCELAIN_CENSER);
        WHITE.add(PORCELAIN_LAMP);
        WHITE.add(PORCELAIN_VAT);
        WHITE.add(PORCELAIN_FLOWER_POT);
        WHITE.add(PORCELAIN_SPOON);
        WHITE.add(PORCELAIN_BRUSH_POT);
        WHITE.add(PORCELAIN_WATER_DROPPER);
        WHITE.add(PORCELAIN_GARDEN_STOOL);
        WHITE.add(PORCELAIN_CHOPSTICK_REST);
        WHITE.add(PORCELAIN_INKSTONE);
    }

    public static DeferredItem<? extends Item> whiteItem(int shape) {
        return WHITE.get(shape);
    }

    public static DeferredItem<? extends Item> moldItem(int shape) {
        return MOLDS.get(shape);
    }

    public static DeferredItem<? extends Item> wetBlankItem(int shape) {
        return WET_BLANKS.get(shape);
    }

    /** 湿坯对应器型，不是湿坯返回 -1 */
    public static int wetBlankShape(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return -1;
        for (int i = 0; i < WET_BLANKS.size(); i++) {
            if (stack.is(WET_BLANKS.get(i).get())) return i;
        }
        return -1;
    }

    /** 模具对应器型，不是模具返回 -1 */
    public static int moldShape(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return -1;
        for (int i = 0; i < MOLDS.size(); i++) {
            if (stack.is(MOLDS.get(i).get())) return i;
        }
        return -1;
    }

    /** ---- 古代彩瓷：12 瓷种 × 20 器型 + 各瓷种釉料 + 各瓷种残片 + 破损瓷器研究样本 ---- */
    public static final EnumMap<PorcelainType, DeferredItem<Item>> SHARDS = new EnumMap<>(PorcelainType.class);
    public static final EnumMap<PorcelainType, DeferredItem<Item>> GLAZES = new EnumMap<>(PorcelainType.class);
    public static final List<EnumMap<PorcelainType, DeferredItem<Item>>> COLORED = new ArrayList<>();
    public static final List<EnumMap<PorcelainType, DeferredItem<BrokenPorcelainItem>>> BROKEN_COLORED = new ArrayList<>();
    public static final Map<Integer, DeferredItem<BrokenPorcelainItem>> BROKEN_WHITE = new HashMap<>();

    static {
        for (int shape = 0; shape < PorcelainType.SHAPE_IDS.length; shape++) {
            EnumMap<PorcelainType, DeferredItem<Item>> map = new EnumMap<>(PorcelainType.class);
            EnumMap<PorcelainType, DeferredItem<BrokenPorcelainItem>> brokenMap = new EnumMap<>(PorcelainType.class);
            final int sh = shape;
            for (PorcelainType t : PorcelainType.values()) {
                map.put(t, ITEMS.register(t.itemId(sh),
                        () -> new ColoredPorcelainItem(new Item.Properties(), t, sh)));
                brokenMap.put(t, ITEMS.register("broken_" + t.itemId(sh),
                        () -> new BrokenPorcelainItem(new Item.Properties(), t, sh)));
            }
            COLORED.add(map);
            BROKEN_COLORED.add(brokenMap);
            if (!PorcelainType.isStarterShape(shape)) {
                BROKEN_WHITE.put(shape, ITEMS.register("broken_porcelain_" + PorcelainType.SHAPE_IDS[shape],
                        () -> new BrokenPorcelainItem(new Item.Properties(), null, sh)));
            }
        }
        for (PorcelainType t : PorcelainType.values()) {
            SHARDS.put(t, ITEMS.register(t.shardId(), () -> new Item(new Item.Properties())));
            GLAZES.put(t, ITEMS.register(t.glazeId(), () -> new Item(new Item.Properties())));
        }
    }

    public static DeferredItem<Item> coloredItem(PorcelainType type, int shape) {
        return COLORED.get(shape).get(type);
    }

    private ModItems() {
    }
}
