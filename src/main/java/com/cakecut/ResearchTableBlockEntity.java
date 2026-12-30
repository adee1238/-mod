package com.cakecut;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

/**
 * 研究台：放入 1 个破损瓷器，3 秒后消耗它并解锁对应“器型 + 釉色”的烧制配方。
 * 不需要燃料；结果记在玩家的持久数据里（每个存档 / 每个玩家独立）。
 */
public class ResearchTableBlockEntity extends BlockEntity implements Container {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_COUNT = 1;
    public static final int RESEARCH_TOTAL = 60;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private int progress = 0;
    private UUID owner;

    public ResearchTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.RESEARCH_TABLE_BE.get(), pos, state);
    }

    public static boolean isBroken(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof BrokenPorcelainItem;
    }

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

    public int getProgress() {
        return progress;
    }

    /** 0 = 空槽 / 无主；1 = 研究中；2 = 该配方已经解锁 */
    public int computeStatus() {
        ItemStack input = items.get(SLOT_INPUT);
        if (!isBroken(input)) return 0;
        BrokenPorcelainItem broken = (BrokenPorcelainItem) input.getItem();
        Player player = getOwnerPlayer();
        if (player != null && ResearchData.isUnlocked(player, broken)) return 2;
        return 1;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ResearchTableBlockEntity be) {
        int status = be.computeStatus();
        if (status != 1) {
            if (be.progress != 0) {
                be.progress = 0;
                be.setChanged();
            }
            return;
        }
        Player player = be.getOwnerPlayer();
        if (player == null) return; // 主人离线时暂停

        be.progress++;
        if (be.progress >= RESEARCH_TOTAL) {
            ItemStack input = be.items.get(SLOT_INPUT);
            if (isBroken(input)) {
                BrokenPorcelainItem broken = (BrokenPorcelainItem) input.getItem();
                if (ResearchData.unlock(player, broken.getType(), broken.getShape())) {
                    ItemStack result = broken.resultStack();
                    player.displayClientMessage(Component.translatable("message.cakecut.research_unlocked",
                            result.getHoverName()).withStyle(ChatFormatting.GREEN), false);
                    input.shrink(1);
                }
            }
            be.progress = 0;
        }
        be.setChanged();
    }

    /** 菜单同步数据：0 = 进度，1 = 总进度，2 = 状态（0 空 / 1 研究中 / 2 已解锁） */
    public ContainerData createData() {
        return new ContainerData() {
            @Override
            public int getCount() {
                return 3;
            }

            @Override
            public int get(int index) {
                if (index == 0) return progress;
                if (index == 1) return RESEARCH_TOTAL;
                return computeStatus();
            }

            @Override
            public void set(int index, int value) {
                if (index == 0) progress = value;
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
        return items.get(SLOT_INPUT).isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack r = ContainerHelper.removeItem(items, slot, amount);
        if (!r.isEmpty()) {
            progress = 0;
            setChanged();
        }
        return r;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (stack.getCount() > 1) stack.setCount(1);
        ItemStack old = items.get(slot);
        if (!ItemStack.isSameItemSameComponents(old, stack)) {
            progress = 0;
        }
        items.set(slot, stack);
        setChanged();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_INPUT && isBroken(stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
        progress = 0;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("Progress", progress);
        if (owner != null) tag.putString("Owner", owner.toString());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.clear();
        if (tag.contains("Items")) ContainerHelper.loadAllItems(tag, items, registries);
        progress = tag.getInt("Progress");
        owner = null;
        if (tag.hasUUID("Owner")) owner = tag.getUUID("Owner");
    }
}
