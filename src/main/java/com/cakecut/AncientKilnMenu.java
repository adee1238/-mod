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

/** 古代窑炉界面：0 素坯，1 釉料，2 成品，3 残片 */
public class AncientKilnMenu extends AbstractContainerMenu {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_GLAZE = 1;
    public static final int SLOT_GOOD = 2;
    public static final int SLOT_BAD = 3;
    private static final int CONTAINER_SLOTS = 4;
    private static final int INV_START = 4;
    private static final int HOTBAR_START = 31;
    private static final int HOTBAR_END = 40;
    private static final int DATA_COUNT = 3;

    private final Container container;
    private final ContainerData data;

    public AncientKilnMenu(int id, Inventory playerInv, AncientKilnCoreBlockEntity be) {
        this(id, playerInv, (Container) be, be.createData());
        be.setOwner(playerInv.player);
    }

    public AncientKilnMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        this(id, playerInv, containerFrom(playerInv, buf.readBlockPos()));
    }

    private static Container containerFrom(Inventory inv, BlockPos pos) {
        var be = inv.player.level().getBlockEntity(pos);
        if (be instanceof AncientKilnCoreBlockEntity kiln) return kiln;
        return new SimpleContainer(CONTAINER_SLOTS);
    }

    public AncientKilnMenu(int id, Inventory playerInv, Container container) {
        this(id, playerInv, container,
                container instanceof AncientKilnCoreBlockEntity kiln ? kiln.createData() : new SimpleContainerData(DATA_COUNT));
    }

    private AncientKilnMenu(int id, Inventory playerInv, Container container, ContainerData data) {
        super(ModMenus.ANCIENT_KILN.get(), id);
        checkContainerSize(container, CONTAINER_SLOTS);
        checkContainerDataCount(data, DATA_COUNT);
        this.container = container;
        this.data = data;

        this.addSlot(new Slot(container, SLOT_INPUT, 18, 24) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return AncientKilnCoreBlockEntity.isWetBlank(stack);
            }

            @Override
            public int getMaxStackSize() {
                return AncientKilnCoreBlockEntity.MAX_WET;
            }

            @Override
            public int getMaxStackSize(ItemStack stack) {
                return AncientKilnCoreBlockEntity.MAX_WET;
            }
        });
        this.addSlot(new Slot(container, SLOT_GLAZE, 18, 56) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return AncientKilnCoreBlockEntity.glazeType(stack) != null;
            }
        });
        this.addSlot(new Slot(container, SLOT_GOOD, 100, 24) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        this.addSlot(new Slot(container, SLOT_BAD, 134, 24) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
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

    public int getHeat() { return data.get(0); }
    public int getProgress() { return data.get(1); }
    public int getCookTotal() { return AncientKilnCoreBlockEntity.COOK_TOTAL; }

    /** 1 = 素坯 + 釉料对应的彩瓷配方还没研究解锁 */
    public int getLockStatus() { return data.get(2); }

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
            } else if (AncientKilnCoreBlockEntity.isWetBlank(stack)) {
                if (!this.moveItemStackTo(stack, SLOT_INPUT, SLOT_INPUT + 1, false)) return ItemStack.EMPTY;
            } else if (AncientKilnCoreBlockEntity.glazeType(stack) != null) {
                if (!this.moveItemStackTo(stack, SLOT_GLAZE, SLOT_GLAZE + 1, false)) return ItemStack.EMPTY;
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
