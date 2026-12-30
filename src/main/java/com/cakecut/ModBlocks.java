package com.cakecut;

import com.cakecut.compat.create.CreateCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CakeCutMod.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CakeCutMod.MODID);

    /** 放在木板上的一盘蛋糕切片（装饰方块，右键可以吃掉并留下瓷盘，挖掉掉落盘装蛋糕切片） */
    public static final DeferredBlock<PlacedPlateCakeSliceBlock> PLACED_PLATE_CAKE_SLICE = BLOCKS.register(
            "placed_plate_cake_slice",
            () -> new PlacedPlateCakeSliceBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT)
                            .noOcclusion()
                            .strength(0.2F)
            ));

    /** 窑砖：垒 3×3×3 空心窑用 */
    public static final DeferredBlock<KilnBrickBlock> KILN_BRICK = BLOCKS.register(
            "kiln_brick",
            () -> new KilnBrickBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).strength(2.0F)));

    /** 窑炉核心：放在窑底正中间，右键交互 */
    public static final DeferredBlock<KilnCoreBlock> KILN_CORE = BLOCKS.register(
            "kiln_core",
            () -> new KilnCoreBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).strength(2.0F)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KilnCoreBlockEntity>> KILN_CORE_BE =
            BLOCK_ENTITIES.register("kiln_core",
                    () -> BlockEntityType.Builder.of(KilnCoreBlockEntity::new, KILN_CORE.get()).build(null));

    /** 摆在木板上的白瓷碗 / 白瓷杯 / 白瓷瓶（装饰方块） */
    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_PLATE = BLOCKS.register(
            "placed_porcelain_plate",
            () -> PlacedPorcelainBlock.foodPlate(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(1.5, 0.0, 3.5, 14.5, 1.5, 12.5),
                    () -> ModItems.CERAMIC_PLATE.get()));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_BOWL = BLOCKS.register(
            "placed_porcelain_bowl",
            () -> PlacedPorcelainBlock.foodBowl(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(4.0, 0.0, 4.0, 12.0, 5.0, 12.0),
                    () -> ModItems.PORCELAIN_BOWL.get()));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_CUP = BLOCKS.register(
            "placed_porcelain_cup",
            () -> new PlacedPorcelainBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(5.0, 0.0, 5.0, 11.0, 9.0, 11.0),
                    () -> ModItems.PORCELAIN_CUP.get()));

    public static final DeferredBlock<PlacedPorcelainVaseBlock> PLACED_PORCELAIN_VASE = BLOCKS.register(
            "placed_porcelain_vase",
            () -> new PlacedPorcelainVaseBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F)));

    /** 摆在木板上的白瓷碟 / 白瓷壶 / 白瓷罐（装饰方块） */
    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_DISH = BLOCKS.register(
            "placed_porcelain_dish",
            () -> new PlacedPorcelainBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(2.5, 0.0, 2.5, 13.5, 2.5, 13.5),
                    () -> ModItems.PORCELAIN_DISH.get()));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_TEAPOT = BLOCKS.register(
            "placed_porcelain_teapot",
            () -> new PlacedPorcelainBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(3.0, 0.0, 5.0, 14.0, 10.0, 11.0),
                    () -> ModItems.PORCELAIN_TEAPOT.get()));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_JAR = BLOCKS.register(
            "placed_porcelain_jar",
            () -> new PlacedPorcelainBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(4.0, 0.0, 5.0, 12.0, 12.0, 11.0),
                    () -> ModItems.PORCELAIN_JAR.get(), PorcelainType.CONTAINER_SLOTS_JAR));

    /** 摆在木板上的白瓷盒 / 白瓷枕 / 白瓷尊 / 白瓷香炉 / 白瓷灯 / 白瓷缸 */
    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_BOX = BLOCKS.register(
            "placed_porcelain_box",
            () -> new PlacedPorcelainBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(3.0, 0.0, 3.0, 13.0, 9.5, 13.0),
                    () -> ModItems.PORCELAIN_BOX.get(), PorcelainType.CONTAINER_SLOTS_BOX));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_PILLOW = BLOCKS.register(
            "placed_porcelain_pillow",
            () -> PlacedPorcelainBlock.sittable(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(2.0, 0.0, 4.0, 14.0, 6.0, 12.0),
                    () -> ModItems.PORCELAIN_PILLOW.get(), 0.375));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_ZUN = BLOCKS.register(
            "placed_porcelain_zun",
            () -> new PlacedPorcelainBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(2.5, 0.0, 2.5, 13.5, 15.0, 13.5),
                    () -> ModItems.PORCELAIN_ZUN.get()));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_CENSER = BLOCKS.register(
            "placed_porcelain_censer",
            () -> PlacedPorcelainBlock.censer(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(2.0, 0.0, 3.5, 14.0, 10.5, 12.5),
                    () -> ModItems.PORCELAIN_CENSER.get()));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_LAMP = BLOCKS.register(
            "placed_porcelain_lamp",
            () -> PlacedPorcelainBlock.lamp(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F)
                            .lightLevel(state -> state.getValue(PlacedPorcelainBlock.LIT) ? 14 : 0),
                    Block.box(3.0, 0.0, 3.0, 13.0, 14.0, 13.0),
                    () -> ModItems.PORCELAIN_LAMP.get()));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_VAT = BLOCKS.register(
            "placed_porcelain_vat",
            () -> new PlacedPorcelainBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(2.0, 0.0, 2.0, 14.0, 12.0, 14.0),
                    () -> ModItems.PORCELAIN_VAT.get(), PorcelainType.CONTAINER_SLOTS_VAT));

    /** 摆在木板上的扩展白瓷：瓷花盆 / 瓷勺 / 笔筒 / 水注 / 瓷绣墩 / 筷枕 / 砚台 */
    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_FLOWER_POT = BLOCKS.register(
            "placed_porcelain_flower_pot",
            () -> PlacedPorcelainBlock.flowerPot(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(4.0, 0.0, 4.0, 12.0, 8.0, 12.0),
                    () -> ModItems.PORCELAIN_FLOWER_POT.get()));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_SPOON = BLOCKS.register(
            "placed_porcelain_spoon",
            () -> new PlacedPorcelainBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(3.0, 0.0, 4.0, 13.0, 2.0, 12.0),
                    () -> ModItems.PORCELAIN_SPOON.get()));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_BRUSH_POT = BLOCKS.register(
            "placed_porcelain_brush_pot",
            () -> new PlacedPorcelainBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(4.0, 0.0, 4.0, 12.0, 12.0, 12.0),
                    () -> ModItems.PORCELAIN_BRUSH_POT.get()));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_WATER_DROPPER = BLOCKS.register(
            "placed_porcelain_water_dropper",
            () -> new PlacedPorcelainBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(3.0, 0.0, 5.0, 14.0, 8.0, 12.0),
                    () -> ModItems.PORCELAIN_WATER_DROPPER.get()));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_GARDEN_STOOL = BLOCKS.register(
            "placed_porcelain_garden_stool",
            () -> PlacedPorcelainBlock.sittable(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(3.0, 0.0, 3.0, 13.0, 10.0, 13.0),
                    () -> ModItems.PORCELAIN_GARDEN_STOOL.get(), 0.625));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_CHOPSTICK_REST = BLOCKS.register(
            "placed_porcelain_chopstick_rest",
            () -> new PlacedPorcelainBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(2.0, 0.0, 5.0, 14.0, 4.0, 11.0),
                    () -> ModItems.PORCELAIN_CHOPSTICK_REST.get()));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_PORCELAIN_INKSTONE = BLOCKS.register(
            "placed_porcelain_inkstone",
            () -> new PlacedPorcelainBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(2.0, 0.0, 5.0, 14.0, 2.0, 12.0),
                    () -> ModItems.PORCELAIN_INKSTONE.get()));

    /** 白瓷瓶/花盆与彩瓷瓶/花盆共用同一种方块实体类型（记录插在瓶里、放在盆里的花） */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlowerVaseBlockEntity>> PLACED_VASE_BE =
            BLOCK_ENTITIES.register("placed_porcelain_vase",
                    () -> BlockEntityType.Builder.of(FlowerVaseBlockEntity::new,
                            PLACED_PORCELAIN_VASE.get(),
                            PLACED_PORCELAIN_FLOWER_POT.get(),
                            ModBlocks.coloredPlaced(PorcelainType.SHAPE_VASE).get(),
                            ModBlocks.coloredPlaced(PorcelainType.SHAPE_FLOWER_POT).get()).build(null));

    /** 白瓷香炉和彩瓷香炉共用同一种方块实体类型（客户端持续冒香烟粒子） */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CenserBlockEntity>> PLACED_CENSER_BE =
            BLOCK_ENTITIES.register("placed_censer",
                    () -> BlockEntityType.Builder.of(CenserBlockEntity::new,
                            PLACED_PORCELAIN_CENSER.get(),
                            ModBlocks.coloredPlaced(PorcelainType.SHAPE_CENSER).get()).build(null));

    /** 可储物的瓷器：瓷盒 / 瓷罐 / 瓷缸，白瓷和彩瓷共用同一套方块实体与界面 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PorcelainContainerBlockEntity>> PORCELAIN_CONTAINER_BE =
            BLOCK_ENTITIES.register("porcelain_container",
                    () -> BlockEntityType.Builder.of(PorcelainContainerBlockEntity::new,
                            PLACED_PORCELAIN_BOX.get(),
                            PLACED_PORCELAIN_JAR.get(),
                            PLACED_PORCELAIN_VAT.get(),
                            ModBlocks.coloredPlaced(PorcelainType.SHAPE_BOX).get(),
                            ModBlocks.coloredPlaced(PorcelainType.SHAPE_JAR).get(),
                            ModBlocks.coloredPlaced(PorcelainType.SHAPE_VAT).get()).build(null));

    /** 摆在木板上的瓷杯（水 / 牛奶）和瓷碗装食物（装饰方块） */
    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_CUP_WATER = BLOCKS.register(
            "placed_cup_water",
            () -> new PlacedPorcelainBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(5.0, 0.0, 5.0, 11.0, 9.0, 11.0),
                    () -> ModItems.PORCELAIN_CUP_WATER.get()));

    public static final DeferredBlock<PlacedPorcelainBlock> PLACED_CUP_MILK = BLOCKS.register(
            "placed_cup_milk",
            () -> new PlacedPorcelainBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F),
                    Block.box(5.0, 0.0, 5.0, 11.0, 9.0, 11.0),
                    () -> ModItems.PORCELAIN_CUP_MILK.get()));

    /** 摆在木板上的瓷杯（农夫乐事饮品），用 flavor 属性区分口味 */
    public static final DeferredBlock<PlacedCupDrinkBlock> PLACED_CUP_DRINK = BLOCKS.register(
            "placed_cup_drink",
            () -> new PlacedCupDrinkBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F)));

    public static final DeferredBlock<PlacedBowlWithFoodBlock> PLACED_BOWL_FOOD = BLOCKS.register(
            "placed_bowl_food",
            () -> new PlacedBowlWithFoodBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F)));

    public static final DeferredBlock<PlacedPlateWithFoodBlock> PLACED_PLATE_FOOD = BLOCKS.register(
            "placed_plate_food",
            () -> new PlacedPlateWithFoodBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FoodPlateBlockEntity>> PLACED_PLATE_FOOD_BE =
            BLOCK_ENTITIES.register("placed_plate_food",
                    () -> BlockEntityType.Builder.of(FoodPlateBlockEntity::new, PLACED_PLATE_FOOD.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FoodBowlBlockEntity>> PLACED_BOWL_FOOD_BE =
            BLOCK_ENTITIES.register("placed_bowl_food",
                    () -> BlockEntityType.Builder.of(FoodBowlBlockEntity::new, PLACED_BOWL_FOOD.get()).build(null));


    /** ---- 古代窑炉 ---- */
    public static final DeferredBlock<AncientKilnBrickBlock> ANCIENT_KILN_BRICK = BLOCKS.register(
            "ancient_kiln_brick",
            () -> new AncientKilnBrickBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).strength(2.0F)));

    public static final DeferredBlock<AncientKilnCoreBlock> ANCIENT_KILN_CORE = BLOCKS.register(
            "ancient_kiln_core",
            () -> new AncientKilnCoreBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).strength(2.0F)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AncientKilnCoreBlockEntity>> ANCIENT_KILN_CORE_BE =
            BLOCK_ENTITIES.register("ancient_kiln_core",
                    () -> BlockEntityType.Builder.of(AncientKilnCoreBlockEntity::new, ANCIENT_KILN_CORE.get()).build(null));

    /** ---- 研究台：研究破损瓷器，解锁对应配方 ---- */
    public static final DeferredBlock<ResearchTableBlock> RESEARCH_TABLE = BLOCKS.register(
            "research_table",
            () -> new ResearchTableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE).strength(2.5F)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ResearchTableBlockEntity>> RESEARCH_TABLE_BE =
            BLOCK_ENTITIES.register("research_table",
                    () -> BlockEntityType.Builder.of(ResearchTableBlockEntity::new, RESEARCH_TABLE.get()).build(null));

    /**
     * 风箱：装了机械动力（Create）时注册成可接传动轴的动力学风箱，
     * 没装时注册成普通右键鼓风的风箱；两者共用同一个方块 ID。
     */
    public static final DeferredBlock<Block> BELLOWS = BLOCKS.register(
            "bellows",
            () -> {
                BlockBehaviour.Properties props = BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(1.5F);
                if (ModList.get().isLoaded("create")) {
                    return CreateCompat.createBellows(props);
                }
                return new BellowsBlock(props);
            });

    /** 只有装了机械动力才会登记风箱的方块实体类型 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> BELLOWS_BE;
    static {
        if (ModList.get().isLoaded("create")) {
            BELLOWS_BE = BLOCK_ENTITIES.register("bellows",
                    () -> CreateCompat.createBellowsBlockEntityType(BELLOWS.get()));
        } else {
            BELLOWS_BE = null;
        }
    }

    /** ---- 特殊地形黏土块：高岭土（高山/丘陵）、红壤土（恶地/热带草原）、紫金土（沼泽/黑森林）、青灰瓷土（河流/石岸/森林）、黄砂土（沙漠/沙滩） ---- */
    public static final Map<ClayKind, DeferredBlock<RawClayBlock>> RAW_CLAY = new EnumMap<>(ClayKind.class);
    static {
        for (ClayKind kind : ClayKind.values()) {
            RAW_CLAY.put(kind, BLOCKS.register(kind.blockId(),
                    () -> new RawClayBlock(
                            BlockBehaviour.Properties.ofFullCopy(Blocks.CLAY).strength(0.6F),
                            () -> ModItems.CLAY_BALLS.get(kind).get())));
        }
    }

    public static DeferredBlock<RawClayBlock> rawClay(ClayKind kind) {
        return RAW_CLAY.get(kind);
    }

    /** ---- 彩瓷摆放方块：盘/碗/杯/瓶/碟/壶/罐各一个，用 type 区分 12 瓷种 ---- */
    public static final List<DeferredBlock<? extends Block>> COLORED_PLACED = new ArrayList<>();
    static {
        for (int shape = 0; shape < PorcelainType.SHAPE_IDS.length; shape++) {
            final int sh = shape;
            COLORED_PLACED.add(BLOCKS.register("colored_placed_" + PorcelainType.SHAPE_IDS[sh],
                    () -> {
                        BlockBehaviour.Properties props = BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT).noOcclusion().strength(0.2F);
                        if (sh == PorcelainType.SHAPE_LAMP) {
                            props.lightLevel(state -> state.getValue(PlacedPorcelainBlock.LIT) ? 14 : 0);
                            return new ColoredPlacedPorcelainBlock.Lamp(props, sh);
                        }
                        if (sh == PorcelainType.SHAPE_CENSER) {
                            return new ColoredPlacedPorcelainBlock.Censer(props, sh);
                        }
                        return new ColoredPlacedPorcelainBlock(props, sh);
                    }));
        }
    }

    public static DeferredBlock<? extends Block> coloredPlaced(int shape) {
        return COLORED_PLACED.get(shape);
    }

    private ModBlocks() {
    }
}
