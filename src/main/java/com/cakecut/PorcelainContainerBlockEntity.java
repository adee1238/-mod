package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 可储物的瓷器方块实体：瓷盒 9 格、瓷罐 18 格、瓷缸 27 格。
 * 白瓷和彩瓷共用这一个方块实体类型，容量由摆放的器型决定。
 */
public class PorcelainContainerBlockEntity extends BlockEntity implements Container {
    private final NonNullList<ItemStack> items;

    public PorcelainContainerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.PORCELAIN_CONTAINER_BE.get(), pos, state);
        this.items = NonNullList.withSize(capacityFor(state), ItemStack.EMPTY);
    }

    /** 当前方块状态对应的储物格数（盒 9 / 罐 18 / 缸 27，其余器型返回 0） */
    public static int capacityFor(BlockState state) {
        if (state.getBlock() instanceof ColoredPlacedPorcelainBlock colored) {
            return PorcelainType.containerSlots(colored.getShape());
        }
        if (state.is(ModBlocks.PLACED_PORCELAIN_BOX.get())) return PorcelainType.CONTAINER_SLOTS_BOX;
        if (state.is(ModBlocks.PLACED_PORCELAIN_JAR.get())) return PorcelainType.CONTAINER_SLOTS_JAR;
        if (state.is(ModBlocks.PLACED_PORCELAIN_VAT.get())) return PorcelainType.CONTAINER_SLOTS_VAT;
        return 0;
    }

    /** 界面标题（按器型区分瓷盒 / 瓷罐 / 瓷缸） */
    public static String titleKey(BlockState state) {
        if (state.getBlock() instanceof ColoredPlacedPorcelainBlock colored) {
            return titleKeyForShape(colored.getShape());
        }
        if (state.is(ModBlocks.PLACED_PORCELAIN_BOX.get())) return "container.cakecut.porcelain_box";
        if (state.is(ModBlocks.PLACED_PORCELAIN_JAR.get())) return "container.cakecut.porcelain_jar";
        if (state.is(ModBlocks.PLACED_PORCELAIN_VAT.get())) return "container.cakecut.porcelain_vat";
        return "container.cakecut.porcelain_box";
    }

    public static String titleKeyForShape(int shape) {
        if (shape == PorcelainType.SHAPE_JAR) return "container.cakecut.porcelain_jar";
        if (shape == PorcelainType.SHAPE_VAT) return "container.cakecut.porcelain_vat";
        return "container.cakecut.porcelain_box";
    }

    /** 服务端用：取得或补建方块实体（兼容旧存档里没有方块实体的瓷器） */
    @Nullable
    public static PorcelainContainerBlockEntity getOrCreate(Level level, BlockPos pos, BlockState state) {
        if (level.getBlockEntity(pos) instanceof PorcelainContainerBlockEntity container) {
            return container;
        }
        if (!level.isClientSide()) {
            PorcelainContainerBlockEntity created = new PorcelainContainerBlockEntity(pos, state);
            level.setBlockEntity(created);
            return created;
        }
        return null;
    }

    /** 把容器里的物品加入掉落列表（破坏瓷器时内容物全部掉落） */
    public void addContentsToDrops(List<ItemStack> drops) {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                drops.add(stack.copy());
            }
        }
    }

    // ---------------- Container ----------------

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < this.items.size() ? this.items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(this.items, slot, amount);
        if (!removed.isEmpty()) {
            this.setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= this.items.size()) return;
        this.items.set(slot, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.clear();
        if (tag.contains("Items")) {
            ContainerHelper.loadAllItems(tag, this.items, registries);
        }
    }
}
