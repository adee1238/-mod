package com.cakecut;

import net.minecraft.world.entity.player.Player;

/**
 * 玩家研究进度：以原版玩家持久 NBT（NeoForgeData）保存，每个存档 / 玩家独立。
 * 开局只会做四种基础白瓷（盘/碗/杯/瓶）；其余器型与全部彩瓷必须用研究台研究破损瓷器解锁。
 */
public final class ResearchData {
    private static final String PREFIX = "cakecut_unlock_";

    private ResearchData() {
    }

    /** 配方键：白瓷为 white_<shape>，彩瓷为 <type>_<shape>（与物品 ID 一致） */
    public static String key(PorcelainType type, int shape) {
        String prefix = type == null ? "white" : type.getId();
        return prefix + "_" + PorcelainType.SHAPE_IDS[shape];
    }

    /** 开局默认解锁：瓷盘、瓷碗、瓷杯、瓷瓶四种基础白瓷 */
    public static boolean isStarter(PorcelainType type, int shape) {
        return type == null && PorcelainType.isStarterShape(shape);
    }

    public static boolean isUnlocked(Player player, PorcelainType type, int shape) {
        if (isStarter(type, shape)) {
            return true;
        }
        if (player == null) {
            return false;
        }
        return player.getPersistentData().getBoolean(PREFIX + key(type, shape));
    }

    public static boolean isUnlocked(Player player, BrokenPorcelainItem broken) {
        return broken != null && isUnlocked(player, broken.getType(), broken.getShape());
    }

    public static boolean unlock(Player player, PorcelainType type, int shape) {
        if (player == null) {
            return false;
        }
        String flag = PREFIX + key(type, shape);
        if (player.getPersistentData().getBoolean(flag)) {
            return false;
        }
        player.getPersistentData().putBoolean(flag, true);
        return true;
    }
}
