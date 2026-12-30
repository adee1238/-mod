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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.UUID;

/**
 * 古代窑炉核心：
 * 0 = 素坯（湿瓷盘/碗/杯/瓶坯），1 = 釉料，2 = 彩瓷成品，3 = 烧坏的彩瓷残片。
 * 窑体搭好、有温度时才烧：每烧一件消耗 1 个素坯 + 1 份对应瓷种的釉料，5 秒一件，15% 概率烧成残片。
 * 温度由风箱右键鼓风补充（每下 +220，上限 400），烧制时降温更快。
 */
public class AncientKilnCoreBlockEntity extends BlockEntity implements Container {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_GLAZE = 1;
    public static final int SLOT_GOOD = 2;
    public static final int SLOT_BAD = 3;
    public static final int SLOT_COUNT = 4;

    public static final int MAX_WET = 8;
    public static final int COOK_TOTAL = 100;
    public static final float DEFECT_RATE = 0.15F;
    public static final int MAX_HEAT = 400;
    public static final int PUMP_HEAT = 220;
    public static final int MIN_HEAT_TO_FIRE = 30;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private int heat = 0;
    private int progress = 0;
    private UUID owner;

    public AncientKilnCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.ANCIENT_KILN_CORE_BE.get(), pos, state);
    }

    public static boolean isWetBlank(ItemStack stack) {
        return KilnCoreBlockEntity.isWetBlank(stack);
    }

    public static int blankShape(ItemStack blank) {
        int shape = ModItems.wetBlankShape(blank);
        return shape < 0 ? PorcelainType.SHAPE_PLATE : shape;
    }

    public static PorcelainType glazeType(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (Map.Entry<PorcelainType, ? extends net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.Item>> e : ModItems.GLAZES.entrySet()) {
            if (stack.is(e.getValue().get())) return e.getKey();
        }
        return null;
    }

    public int getHeat() { return heat; }
    public int getProgress() { return progress; }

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

    /** 0 = 还没放素坯/釉料或配方已解锁；1 = 这种“器型 + 釉色”尚未研究解锁 */
    public int getLockStatus() {
        ItemStack input = items.get(SLOT_INPUT);
        if (input.isEmpty()) return 0;
        PorcelainType glazeT = glazeType(items.get(SLOT_GLAZE));
        if (glazeT == null) return 0;
        return ResearchData.isUnlocked(getOwnerPlayer(), glazeT, blankShape(input)) ? 0 : 1;
    }

    public void addHeat(int amount) {
        heat = Math.min(MAX_HEAT, heat + amount);
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AncientKilnCoreBlockEntity be) {
        // 每 0.5 秒检查一次窑体结构，保证最后放的是中层侧墙/风箱时也能及时生火
        if (level.getGameTime() % 10 == 0) {
            AncientKilnCoreBlock.refresh(level, pos);
            state = level.getBlockState(pos);
        }
        if (!state.getValue(AncientKilnCoreBlock.LIT)) {
            if (be.progress != 0 || be.heat != 0) {
                be.heat = 0;
                be.progress = 0;
                be.setChanged();
            }
            return;
        }
        boolean dirty = false;

        ItemStack input = be.items.get(SLOT_INPUT);
        ItemStack glaze = be.items.get(SLOT_GLAZE);
        PorcelainType glazeT = glazeType(glaze);
        boolean canFire = be.heat >= MIN_HEAT_TO_FIRE && !input.isEmpty() && glazeT != null
                && be.getLockStatus() == 0 && be.canAcceptResult(input, glazeT);

        if (be.heat > 0) {
            be.heat--;
            dirty = true;
        }
        if (canFire) {
            if (be.progress < COOK_TOTAL) {
                be.progress++;
                be.heat = Math.max(0, be.heat - 1);
                dirty = true;
            }
            if (be.progress >= COOK_TOTAL) {
                be.finish(level, input, glaze, glazeT);
                be.progress = 0;
                dirty = true;
            }
        } else if (be.progress != 0) {
            be.progress = 0;
            dirty = true;
        }

        if (dirty) be.setChanged();
    }

    /** 湿坯的泥料 + 釉料决定次品率：普通黏土 15%，特殊泥料契合 0%，不契合 30% */
    public static float defectRate(ItemStack blank, PorcelainType glazeT) {
        ClayKind kind = ClayKind.fromStack(blank);
        return kind == null ? DEFECT_RATE : kind.defectRate(glazeT);
    }

    private static ItemStack productFor(ItemStack input, PorcelainType glazeT, boolean bad) {
        return bad
                ? new ItemStack(ModItems.SHARDS.get(glazeT).get())
                : new ItemStack(ModItems.coloredItem(glazeT, blankShape(input)).get());
    }

    private boolean canInsert(int slot, ItemStack product) {
        ItemStack cur = items.get(slot);
        return cur.isEmpty() || (ItemStack.isSameItemSameComponents(cur, product) && cur.getCount() < cur.getMaxStackSize());
    }

    private boolean canAcceptResult(ItemStack input, PorcelainType glazeT) {
        if (canInsert(SLOT_GOOD, productFor(input, glazeT, false))) {
            return true;
        }
        float rate = defectRate(input, glazeT);
        return rate > 0.0F && canInsert(SLOT_BAD, productFor(input, glazeT, true));
    }

    private boolean insertInto(int slot, ItemStack product) {
        ItemStack cur = items.get(slot);
        if (cur.isEmpty()) {
            items.set(slot, product.copy());
            return true;
        }
        if (ItemStack.isSameItemSameComponents(cur, product) && cur.getCount() < cur.getMaxStackSize()) {
            cur.grow(1);
            return true;
        }
        return false;
    }

    private void finish(Level level, ItemStack input, ItemStack glaze, PorcelainType glazeT) {
        float rate = defectRate(input, glazeT);
        boolean bad = rate > 0.0F && level.random.nextFloat() < rate;
        ItemStack product = productFor(input, glazeT, bad);
        int slot = bad ? SLOT_BAD : SLOT_GOOD;
        if (!insertInto(slot, product)) return;
        input.shrink(1);
        glaze.shrink(1);
    }

    public ContainerData createData() {
        return new ContainerData() {
            @Override
            public int getCount() { return 3; }

            @Override
            public int get(int index) {
                if (index == 0) return heat;
                if (index == 1) return progress;
                return getLockStatus();
            }

            @Override
            public void set(int index, int value) {
                if (index == 0) heat = value;
                else if (index == 1) progress = value;
            }
        };
    }

    // ---------------- Container ----------------

    @Override
    public int getContainerSize() { return SLOT_COUNT; }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : items) if (!s.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getItem(int slot) { return items.get(slot); }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack r = ContainerHelper.removeItem(items, slot, amount);
        if (!r.isEmpty()) setChanged();
        return r;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > stack.getMaxStackSize()) stack.setCount(stack.getMaxStackSize());
        setChanged();
    }

    @Override
    public int getMaxStackSize() { return 64; }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == SLOT_INPUT) return isWetBlank(stack);
        if (slot == SLOT_GLAZE) return glazeType(stack) != null;
        return false;
    }

    @Override
    public boolean stillValid(Player player) { return Container.stillValidBlockEntity(this, player); }

    @Override
    public void clearContent() {
        items.clear();
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("Heat", heat);
        tag.putInt("Progress", progress);
        if (owner != null) tag.putString("Owner", owner.toString());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.clear();
        if (tag.contains("Items")) ContainerHelper.loadAllItems(tag, items, registries);
        heat = tag.getInt("Heat");
        progress = tag.getInt("Progress");
        owner = null;
        if (tag.hasUUID("Owner")) owner = tag.getUUID("Owner");
    }
}
