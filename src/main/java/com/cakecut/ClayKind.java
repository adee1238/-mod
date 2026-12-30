package com.cakecut;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.EnumSet;
import java.util.Set;

/**
 * 特殊地形泥料：不同地形生成的黏土，捏成湿坯后适合烧不同体系的彩瓷。
 * 普通原版黏土（没有本组件）仍然对所有彩瓷通用。
 */
public enum ClayKind {
    /** 高山/丘陵：胎白细腻，适合白胎彩绘瓷 */
    KAOLIN("kaolin", EnumSet.of(
            PorcelainType.BLUE_WHITE,
            PorcelainType.UNDERGLAZE_RED,
            PorcelainType.FAMILLE,
            PorcelainType.JILAN,
            PorcelainType.YELLOW_GLAZE,
            PorcelainType.JIHONG
    )),
    /** 恶地/热带草原：含铁红土，适合红釉、窑变和唐三彩 */
    RED("red", EnumSet.of(
            PorcelainType.JIHONG,
            PorcelainType.JUN,
            PorcelainType.SANCAI,
            PorcelainType.YELLOW_GLAZE
    )),
    /** 沼泽/黑森林：含铁紫黑土，适合黑釉、青瓷和开片瓷 */
    ZIJIN("zijin", EnumSet.of(
            PorcelainType.JIAN,
            PorcelainType.GE,
            PorcelainType.CELADON,
            PorcelainType.RU,
            PorcelainType.JUN
    )),
    /** 河流/石岸/森林：青灰胎，适合厚釉青瓷、汝窑、哥窑和霁蓝 */
    QINGHUI("qinghui", EnumSet.of(
            PorcelainType.CELADON,
            PorcelainType.RU,
            PorcelainType.GE,
            PorcelainType.JUN,
            PorcelainType.JILAN
    )),
    /** 沙漠/沙滩：疏松偏黄的砂质土，适合低温铅釉和砂胎陶器（唐三彩、黄釉） */
    HUANGSHA("huangsha", EnumSet.of(
            PorcelainType.SANCAI,
            PorcelainType.YELLOW_GLAZE
    ));

    /** 特殊泥料 + 契合釉料的次品率：0（不会烧坏） */
    public static final float MATCH_DEFECT_RATE = 0.0F;
    /** 特殊泥料 + 不契合釉料的次品率：30% */
    public static final float MISMATCH_DEFECT_RATE = 0.30F;

    private final String id;
    private final Set<PorcelainType> compatible;

    ClayKind(String id, Set<PorcelainType> compatible) {
        this.id = id;
        this.compatible = compatible;
    }

    public String getId() {
        return id;
    }

    public String ballId() {
        return id + "_clay_ball";
    }

    public String blockId() {
        return id + "_clay";
    }

    public Component displayName() {
        return Component.translatable("clay.cakecut." + id);
    }

    public Component affinityText() {
        return Component.translatable("clay.cakecut." + id + ".affinity");
    }

    public boolean isCompatible(PorcelainType type) {
        return type != null && compatible.contains(type);
    }

    public float defectRate(PorcelainType type) {
        return isCompatible(type) ? MATCH_DEFECT_RATE : MISMATCH_DEFECT_RATE;
    }

    public static ClayKind byId(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        for (ClayKind kind : values()) {
            if (kind.id.equals(id)) {
                return kind;
            }
        }
        return null;
    }

    public static ClayKind fromStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        return byId(stack.get(ModComponents.CLAY_KIND.get()));
    }

    /** 判断物品是不是某种特殊黏土球，是则返回对应泥料 */
    public static ClayKind fromBall(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        for (ClayKind kind : values()) {
            if (stack.is(ModItems.CLAY_BALLS.get(kind).get())) {
                return kind;
            }
        }
        return null;
    }
}