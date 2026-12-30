package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

/**
 * 窑炉核心：带 4 个格子的容器（0 湿坯输入 / 1 燃料 / 2 成品 / 3 次品）。
 * 有燃料就会把湿坯一个个烧出来，每片 5 秒，有 15% 概率烧坏变成破损瓷片。
 */
public class KilnCoreBlockEntity extends BlockEntity implements Container {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_FUEL = 1;
    public static final int SLOT_GOOD = 2;
    public static final int SLOT_BAD = 3;
    public static final int SLOT_COUNT = 4;

    /** 一次最多能放多少个湿坯 */
    public static final int MAX_WET = 8;
    /** 烧一片要多少 tick（20 tick = 1 秒，100 tick = 5 秒） */
    public static final int COOK_TOTAL = 100;
    /** 损坏率：15% 概率烧成次品（破损瓷片） */
    public static final float DEFECT_RATE = 0.15F;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private int burn = 0;
    private int progress = 0;
    private UUID owner;

    public KilnCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.KILN_CORE_BE.get(), pos, state);
    }

    /** 所有湿坯（不管什么器型） */
    public static boolean isWetBlank(ItemStack stack) {
        return ModItems.wetBlankShape(stack) >= 0;
    }

    /** 湿坯烧好后对应的白瓷成品 */
    public static ItemStack firedResult(ItemStack blank) {
        int shape = ModItems.wetBlankShape(blank);
        if (shape < 0) return new ItemStack(ModItems.CERAMIC_PLATE.get());
        return new ItemStack(ModItems.whiteItem(shape).get());
    }

    /** 打开界面时记住是谁在用，用于按玩家研究进度判断配方是否解锁 */
    public void setOwner(Player player) {
        if (player == null) return;
        if (!player.getUUID().equals(owner)) {
            owner = player.getUUID();
            setChanged();
        }
    }

    public Player getOwnerPlayer() {
        if (owner == null || !(level instanceof ServerLevel serverLevel)) return null;
        return serverLevel.getPlayerByUUID(owner);
    }

    /** 0 = 无输入或配方已解锁；1 = 白瓷器型尚未研究解锁 */
    public int getLockStatus() {
        ItemStack input = items.get(SLOT_INPUT);
        if (input.isEmpty()) return 0;
        int shape = ModItems.wetBlankShape(input);
        if (shape < 0) return 0;
        if (ResearchData.isStarter(null, shape)) return 0;
        return ResearchData.isUnlocked(getOwnerPlayer(), null, shape) ? 0 : 1;
    }

    /** 燃料的燃烧时长（tick），不认识的返回 0 */
    public static int fuelValue(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) return 1600;
        if (stack.is(Items.COAL_BLOCK)) return 16000;
        if (stack.is(Items.BLAZE_ROD)) return 2400;
        if (stack.is(Items.STICK)) return 100;
        if (stack.is(net.minecraft.tags.ItemTags.PLANKS) || stack.is(net.minecraft.tags.ItemTags.LOGS)) return 300;
        return 0;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, KilnCoreBlockEntity be) {
        if (!state.getValue(KilnCoreBlock.LIT)) {
            if (be.burn != 0 || be.progress != 0) {
                be.burn = 0;
                be.progress = 0;
                be.setChanged();
            }
            return;
        }
        boolean dirty = false;

        boolean locked = be.getLockStatus() == 1;

        // 没火了就从燃料格拿一个燃料（配方未解锁时不点火、不耗燃料）
        ItemStack fuel = be.items.get(SLOT_FUEL);
        if (be.burn <= 0 && !locked) {
            int v = fuelValue(fuel);
            if (v > 0) {
                fuel.shrink(1);
                be.burn = v;
                dirty = true;
            }
        }

        ItemStack input = be.items.get(SLOT_INPUT);
        if (be.burn > 0 && !input.isEmpty() && !locked) {
            if (be.progress < COOK_TOTAL) {
                be.burn--;
                be.progress++;
                dirty = true;
            }
            if (be.progress >= COOK_TOTAL) {
                if (be.tryFinish(level)) {
                    be.progress = 0;
                    dirty = true;
                }
            }
        } else if (be.progress != 0) {
            be.progress = 0;
            dirty = true;
        }

        if (dirty) be.setChanged();
    }

    /** 烧完一片：掷骰子决定出成品还是次品，对应格子放得下才扣湿坯 */
    private boolean tryFinish(Level level) {
        if (getLockStatus() != 0) return false;
        boolean bad = level.random.nextFloat() < DEFECT_RATE;
        ItemStack product = bad ? new ItemStack(ModItems.DEFECTIVE_PLATE.get()) : firedResult(items.get(SLOT_INPUT));
        int target = bad ? SLOT_BAD : SLOT_GOOD;
        if (!insertInto(target, product)) return false;
        items.get(SLOT_INPUT).shrink(1);
        return true;
    }

    private boolean insertInto(int slot, ItemStack stack) {
        ItemStack cur = items.get(slot);
        if (cur.isEmpty()) {
            items.set(slot, stack);
            return true;
        }
        if (ItemStack.isSameItemSameComponents(cur, stack) && cur.getCount() < cur.getMaxStackSize()) {
            cur.grow(1);
            return true;
        }
        return false;
    }

    /** 给菜单用的同步数据：0 = 剩余燃料 tick，1 = 当前进度 0..COOK_TOTAL，2 = 未解锁状态 0/1 */
    public ContainerData createData() {
        return new ContainerData() {
            @Override
            public int getCount() {
                return 3;
            }

            @Override
            public int get(int index) {
                if (index == 0) return burn;
                if (index == 1) return progress;
                return getLockStatus();
            }

            @Override
            public void set(int index, int value) {
                if (index == 0) burn = value;
                else if (index == 1) progress = value;
            }
        };
    }

    // ---------------- Container ----------------

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : items) {
            if (!s.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack r = ContainerHelper.removeItem(items, slot, amount);
        if (!r.isEmpty()) setChanged();
        return r;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > stack.getMaxStackSize()) stack.setCount(stack.getMaxStackSize());
        setChanged();
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == SLOT_INPUT) return isWetBlank(stack);
        if (slot == SLOT_FUEL) return fuelValue(stack) > 0;
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
        setChanged();
    }

    // ---------------- 存档 ----------------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("Burn", burn);
        tag.putInt("Progress", progress);
        if (owner != null) tag.putString("Owner", owner.toString());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.clear();
        if (tag.contains("Items")) {
            ContainerHelper.loadAllItems(tag, items, registries);
        } else {
            // 兼容 1.8.x 的旧存档（Wet/Out 数字）
            int wet = Math.min(tag.getInt("Wet"), MAX_WET);
            if (wet > 0) items.set(SLOT_INPUT, new ItemStack(ModItems.WET_PLATE_BLANK.get(), wet));
            int out = tag.getInt("Out");
            if (out > 0) items.set(SLOT_GOOD, new ItemStack(ModItems.CERAMIC_PLATE.get(), Math.min(out, 64)));
        }
        burn = tag.getInt("Burn");
        progress = tag.getInt("Progress");
        owner = null;
        if (tag.hasUUID("Owner")) owner = tag.getUUID("Owner");
    }
}