package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 瓷器储物界面：瓷盒 3×3（9 格）、瓷罐 3×6（18 格）、瓷缸 3×9（27 格）。
 * 白瓷与 12 种彩瓷共用这套界面。
 */
public class PorcelainContainerMenu extends AbstractContainerMenu {
    private static final int ROWS = 3;
    private final Container container;
    private final int capacity;

    public PorcelainContainerMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        this(id, playerInv, clientTarget(playerInv, buf));
    }

    private PorcelainContainerMenu(int id, Inventory playerInv, ClientTarget target) {
        this(id, playerInv, target.container(), target.capacity());
    }

    public PorcelainContainerMenu(int id, Inventory playerInv, Container container, int capacity) {
        super(ModMenus.PORCELAIN_CONTAINER.get(), id);
        checkContainerSize(container, capacity);
        this.container = container;
        this.capacity = capacity;

        int columns = columnsFor(capacity);
        int startX = 8 + (9 - columns) * 9;
        int topY = 18;
        for (int i = 0; i < capacity; i++) {
            int row = i / columns;
            int col = i % columns;
            this.addSlot(new Slot(container, i, startX + col * 18, topY + row * 18));
        }

        int invStartY = 86;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                this.addSlot(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, invStartY + r * 18));
            }
        }
        int hotbarY = 144;
        for (int c = 0; c < 9; c++) {
            this.addSlot(new Slot(playerInv, c, 8 + c * 18, hotbarY));
        }
    }

    private record ClientTarget(Container container, int capacity) {
    }

    private static ClientTarget clientTarget(Inventory inv, RegistryFriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        BlockState state = inv.player.level().getBlockState(pos);
        int capacity = PorcelainContainerBlockEntity.capacityFor(state);
        if (capacity <= 0) capacity = PorcelainType.CONTAINER_SLOTS_BOX;
        if (inv.player.level().getBlockEntity(pos) instanceof PorcelainContainerBlockEntity be
                && be.getContainerSize() == capacity) {
            return new ClientTarget(be, capacity);
        }
        return new ClientTarget(new SimpleContainer(capacity), capacity);
    }

    public static int columnsFor(int capacity) {
        if (capacity <= PorcelainType.CONTAINER_SLOTS_BOX) return 3;
        if (capacity <= PorcelainType.CONTAINER_SLOTS_JAR) return 6;
        return 9;
    }

    public int getCapacity() {
        return this.capacity;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            int invStart = this.capacity;
            int invEnd = invStart + ROWS * 9;
            int hotbarEnd = invEnd + 9;
            if (index < this.capacity) {
                if (!this.moveItemStackTo(stack, invStart, hotbarEnd, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, this.capacity, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (stack.getCount() == result.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stack);
        }
        return result;
    }
}
