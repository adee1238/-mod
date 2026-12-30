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
    public static final String[] SHAPE_IDS = {"plate", "bowl", "cup", "vase", "dish", "teapot", "jar", "box", "pillow", "zun", "censer", "lamp", "vat"};
    public static final String[] SHAPE_ZH = {"瓷盘", "瓷碗", "瓷杯", "瓷瓶", "瓷碟", "瓷壶", "瓷罐", "瓷盒", "瓷枕", "瓷尊", "瓷香炉", "瓷灯", "瓷缸"};
    public static final String[] SHAPE_EN = {"Plate", "Bowl", "Cup", "Vase", "Dish", "Teapot", "Jar", "Box", "Pillow", "Zun", "Censer", "Lamp", "Vat"};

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
    public String glazeId() { return id + "_glaze"; }

    public static PorcelainType byIndex(int i) {
        PorcelainType[] v = values();
        return v[Math.floorMod(i, v.length)];
    }
}
