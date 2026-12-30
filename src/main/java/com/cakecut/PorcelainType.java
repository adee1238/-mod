package com.cakecut;

/** 古代彩瓷的 12 个瓷种 */
public enum PorcelainType {
    CELADON("celadon", "青瓷", "Celadon Ware"),
    RU("ru", "汝窑天青", "Ru Ware"),
    GE("ge", "哥窑开片", "Ge Ware"),
    JUN("jun", "钧窑窑变", "Jun Ware"),
    JIAN("jian", "黑釉建盏", "Black Glaze"),
    BLUE_WHITE("blue_white", "青花瓷", "Blue and White Porcelain"),
    UNDERGLAZE_RED("underglaze_red", "釉里红", "Underglaze Red"),
    FAMILLE("famille", "粉彩", "Famille Rose"),
    SANCAI("sancai", "唐三彩", "Sancai"),
    JILAN("jilan", "霁蓝釉", "Jilan Blue Glaze"),
    YELLOW_GLAZE("yellow_glaze", "黄釉", "Yellow Glaze"),
    JIHONG("jihong", "祭红釉", "Sacrificial Red Glaze");

    public static final int SHAPE_PLATE = 0;
    public static final int SHAPE_BOWL = 1;
    public static final int SHAPE_CUP = 2;
    public static final int SHAPE_VASE = 3;
    public static final int SHAPE_DISH = 4;
    public static final int SHAPE_TEAPOT = 5;
    public static final int SHAPE_JAR = 6;
    public static final int SHAPE_BOX = 7;
    public static final int SHAPE_PILLOW = 8;
    public static final int SHAPE_ZUN = 9;
    public static final int SHAPE_CENSER = 10;
    public static final int SHAPE_LAMP = 11;
    public static final int SHAPE_VAT = 12;
    public static final int SHAPE_FLOWER_POT = 13;
    public static final int SHAPE_SPOON = 14;
    public static final int SHAPE_BRUSH_POT = 15;
    public static final int SHAPE_WATER_DROPPER = 16;
    public static final int SHAPE_GARDEN_STOOL = 17;
    public static final int SHAPE_CHOPSTICK_REST = 18;
    public static final int SHAPE_INKSTONE = 19;
    public static final String[] SHAPE_IDS = {"plate", "bowl", "cup", "vase", "dish", "teapot", "jar", "box", "pillow", "zun", "censer", "lamp", "vat", "flower_pot", "spoon", "brush_pot", "water_dropper", "garden_stool", "chopstick_rest", "inkstone"};
    public static final String[] SHAPE_ZH = {"瓷盘", "瓷碗", "瓷杯", "瓷瓶", "瓷碟", "瓷壶", "瓷罐", "瓷盒", "瓷枕", "瓷尊", "瓷香炉", "瓷灯", "瓷缸", "瓷花盆", "瓷勺", "笔筒", "水注", "瓷绣墩", "筷枕", "砚台"};
    public static final String[] SHAPE_EN = {"Plate", "Bowl", "Cup", "Vase", "Dish", "Teapot", "Jar", "Box", "Pillow", "Zun", "Censer", "Lamp", "Vat", "Flower Pot", "Spoon", "Brush Pot", "Water Dropper", "Garden Stool", "Chopstick Rest", "Inkstone"};

    private final String id;
    private final String zh;
    private final String en;

    PorcelainType(String id, String zh, String en) {
        this.id = id;
        this.zh = zh;
        this.en = en;
    }

    public String getId() { return id; }
    public String getZh() { return zh; }
    public String getEn() { return en; }

    public String itemId(int shape) {
        return id + "_" + SHAPE_IDS[shape];
    }

    public String shardId() { return id + "_shard"; }

    /** 开局自带的四种白瓷器型：瓷盘、瓷碗、瓷杯、瓷瓶 */
    public static boolean isStarterShape(int shape) {
        return shape == SHAPE_PLATE || shape == SHAPE_BOWL || shape == SHAPE_CUP || shape == SHAPE_VASE;
    }

    /** 可储物的瓷器容量：瓷盒 9 格、瓷罐 18 格、瓷缸 27 格 */
    public static final int CONTAINER_SLOTS_BOX = 9;
    public static final int CONTAINER_SLOTS_JAR = 18;
    public static final int CONTAINER_SLOTS_VAT = 27;

    public static boolean isContainerShape(int shape) {
        return containerSlots(shape) > 0;
    }

    public static int containerSlots(int shape) {
        if (shape == SHAPE_BOX) return CONTAINER_SLOTS_BOX;
        if (shape == SHAPE_JAR) return CONTAINER_SLOTS_JAR;
        if (shape == SHAPE_VAT) return CONTAINER_SLOTS_VAT;
        return 0;
    }
    public String glazeId() { return id + "_glaze"; }

    public static PorcelainType byIndex(int i) {
        PorcelainType[] v = values();
        return v[Math.floorMod(i, v.length)];
    }
}
