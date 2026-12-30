package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** 研究台界面：只有 1 个破损瓷器槽，放入后自动研究。 */
public class ResearchTableMenu extends AbstractContainerMenu {
    public static final int SLOT_INPUT = 0;
    private static final int CONTAINER_SLOTS = 1;
    private static final int INV_START = 1;
    private static final int HOTBAR_START = 28;
    private static final int HOTBAR_END = 37;
    private static final int DATA_COUNT = 3;

    private final Container container;
    private final ContainerData data;

    public ResearchTableMenu(int id, Inventory playerInv, ResearchTableBlockEntity be) {
        this(id, playerInv, (Container) be, be.createData());
        be.setOwner(playerInv.player);
    }

    public ResearchTableMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        this(id, playerInv, containerFrom(playerInv, buf.readBlockPos()));
    }

    private static Container containerFrom(Inventory inv, BlockPos pos) {
        var be = inv.player.level().getBlockEntity(pos);
        if (be instanceof ResearchTableBlockEntity table) return table;
        return new SimpleContainer(CONTAINER_SLOTS);
    }

    public ResearchTableMenu(int id, Inventory playerInv, Container container) {
        this(id, playerInv, container,
                container instanceof ResearchTableBlockEntity table ? table.createData() : new SimpleContainerData(DATA_COUNT));
    }

    private ResearchTableMenu(int id, Inventory playerInv, Container container, ContainerData data) {
        super(ModMenus.RESEARCH_TABLE.get(), id);
        checkContainerSize(container, CONTAINER_SLOTS);
        checkContainerDataCount(data, DATA_COUNT);
        this.container = container;
        this.data = data;

        this.addSlot(new Slot(container, SLOT_INPUT, 80, 32) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return ResearchTableBlockEntity.isBroken(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public int getMaxStackSize(ItemStack stack) {
                return 1;
            }
        });

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                this.addSlot(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 102 + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            this.addSlot(new Slot(playerInv, c, 8 + c * 18, 160));
        }
        this.addDataSlots(data);
    }

    public int getProgress() {
        return data.get(0);
    }

    public int getResearchTotal() {
        return data.get(1);
    }

    /** 0 = 空槽，1 = 研究中，2 = 已解锁 */
    public int getStatus() {
        return data.get(2);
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
            if (index < CONTAINER_SLOTS) {
                if (!this.moveItemStackTo(stack, INV_START, HOTBAR_END, true)) return ItemStack.EMPTY;
            } else if (ResearchTableBlockEntity.isBroken(stack)) {
                if (!this.moveItemStackTo(stack, SLOT_INPUT, SLOT_INPUT + 1, false)) return ItemStack.EMPTY;
            } else if (index >= INV_START && index < HOTBAR_START) {
                if (!this.moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false)) return ItemStack.EMPTY;
            } else if (index >= HOTBAR_START && index < HOTBAR_END) {
                if (!this.moveItemStackTo(stack, INV_START, HOTBAR_START, false)) return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            if (stack.getCount() == result.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, stack);
        }
        return result;
    }
}
