package com.cakecut;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 瓷器图鉴的收集进度。
 * 共 13 页：第 0 页白瓷，第 1~12 页为 12 种彩瓷；每页 20 个器型，共 260 件。
 * 进度用位图保存在玩家持久 NBT 里，获得过的瓷器会永久点亮，不会因为丢弃/放置而熄灭。
 */
public final class CodexData {
    public static final int SHAPES = PorcelainType.SHAPE_IDS.length;
    public static final int PAGES = 1 + PorcelainType.values().length;
    public static final int TOTAL = PAGES * SHAPES;
    public static final int INT_WORDS = (TOTAL + 31) / 32;
    private static final int LONG_WORDS = (TOTAL + 63) / 64;
    private static final String TAG_BITS = "cakecut_codex_collected";
    private static final ResourceLocation ROOT_ADVANCEMENT =
            ResourceLocation.fromNamespaceAndPath(CakeCutMod.MODID, "porcelain_root");
    private static final ResourceLocation ALL_ADVANCEMENT =
            ResourceLocation.fromNamespaceAndPath(CakeCutMod.MODID, "porcelain_all");
    private static final String CRITERION = "collected";

    private static List<Item> items;
    private static Map<Item, Integer> itemIndex;

    private CodexData() {
    }

    /** 按图鉴顺序排列的全部瓷器：先 20 件白瓷，再按瓷种依次排列 12×20 件彩瓷 */
    public static synchronized List<Item> items() {
        if (items == null) {
            List<Item> built = new ArrayList<>(TOTAL);
            Map<Item, Integer> index = new HashMap<>();
            for (int shape = 0; shape < SHAPES; shape++) {
                add(built, index, ModItems.whiteItem(shape).get());
            }
            for (PorcelainType type : PorcelainType.values()) {
                for (int shape = 0; shape < SHAPES; shape++) {
                    add(built, index, ModItems.coloredItem(type, shape).get());
                }
            }
            if (built.size() != TOTAL) {
                throw new IllegalStateException("瓷器图鉴条目数量不正确: " + built.size() + " / " + TOTAL);
            }
            items = Collections.unmodifiableList(built);
            itemIndex = index;
        }
        return items;
    }

    private static void add(List<Item> built, Map<Item, Integer> index, Item item) {
        int id = built.size();
        built.add(item);
        index.putIfAbsent(item, id);
    }

    public static int pageOf(int index) {
        return index / SHAPES;
    }

    public static int shapeOf(int index) {
        return index % SHAPES;
    }

    public static Item itemAt(int index) {
        return items().get(index);
    }

    public static int indexOf(Item item) {
        items();
        Integer value = itemIndex.get(item);
        return value == null ? -1 : value;
    }

    private static long[] readBits(Player player) {
        CompoundTag tag = player.getPersistentData();
        long[] bits = tag.getLongArray(TAG_BITS);
        if (bits.length != LONG_WORDS) {
            long[] fixed = new long[LONG_WORDS];
            System.arraycopy(bits, 0, fixed, 0, Math.min(bits.length, LONG_WORDS));
            bits = fixed;
        }
        return bits;
    }

    public static boolean isCollected(Player player, int index) {
        if (index < 0 || index >= TOTAL) return false;
        long[] bits = readBits(player);
        return (bits[index >> 6] & (1L << (index & 63))) != 0L;
    }

    public static int collectedCount(Player player) {
        long[] bits = readBits(player);
        int count = 0;
        for (long word : bits) count += Long.bitCount(word);
        return count;
    }

    /** 扫描玩家背包、副手、装备栏和鼠标上的物品，把看到的瓷器收录进图鉴 */
    public static void collectInventory(Player player) {
        if (player == null || player.level().isClientSide) return;
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            collectStack(player, inventory.getItem(i));
        }
        if (player.containerMenu != null) {
            collectStack(player, player.containerMenu.getCarried());
        }
    }

    /** 收录一件瓷器；返回是否是新收录的 */
    public static boolean collectStack(Player player, ItemStack stack) {
        if (player == null || stack == null || stack.isEmpty() || player.level().isClientSide) return false;
        int index = indexOf(stack.getItem());
        if (index < 0) return false;
        return unlock(player, index);
    }

    private static boolean unlock(Player player, int index) {
        if (isCollected(player, index)) return false;
        long[] bits = readBits(player);
        bits[index >> 6] |= 1L << (index & 63);
        CompoundTag tag = player.getPersistentData();
        tag.putLongArray(TAG_BITS, bits);
        int count = 0;
        for (long word : bits) count += Long.bitCount(word);
        if (player instanceof ServerPlayer serverPlayer) {
            award(serverPlayer, ROOT_ADVANCEMENT);
            if (count >= TOTAL) {
                award(serverPlayer, ALL_ADVANCEMENT);
            }
        }
        return true;
    }

    private static void award(ServerPlayer player, ResourceLocation id) {
        var holder = player.server.getAdvancements().get(id);
        if (holder != null) {
            player.getAdvancements().award(holder, CRITERION);
        }
    }

    /** 生成同步给界面的 9 个 int 进度位图 */
    public static ContainerData menuData(Player player) {
        long[] bits = readBits(player);
        final int[] words = new int[INT_WORDS];
        for (int i = 0; i < INT_WORDS; i++) {
            long word = bits[i >> 1];
            words[i] = (i & 1) == 0 ? (int) word : (int) (word >>> 32);
        }
        return new ContainerData() {
            @Override
            public int get(int index) {
                return index >= 0 && index < words.length ? words[index] : 0;
            }

            @Override
            public void set(int index, int value) {
                // 只读快照：收录进度由服务端在获得物品时写入，不需要客户端回写
            }

            @Override
            public int getCount() {
                return words.length;
            }
        };
    }
}
