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

/**
 * 瓷窑界面：
 * 槽位 0 = 湿坯（最多 8 个），1 = 燃料，2 = 成品（瓷盘），3 = 次品（破损瓷片）。
 */
public class KilnMenu extends AbstractContainerMenu {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_FUEL = 1;
    public static final int SLOT_GOOD = 2;
    public static final int SLOT_BAD = 3;
    private static final int CONTAINER_SLOTS = 4;
    private static final int INV_START = 4;
    private static final int HOTBAR_START = 31;
    private static final int HOTBAR_END = 40;
    private static final int DATA_COUNT = 3;

    private final Container container;
    private final ContainerData data;

    /** 服务端打开界面时用：直接绑定窑炉核心的方块实体 */
    public KilnMenu(int id, Inventory playerInv, KilnCoreBlockEntity be) {
        this(id, playerInv, (Container) be, be.createData());
        be.setOwner(playerInv.player);
    }

    /** 客户端用：服务器把方块坐标发过来，按坐标找到方块实体 */
    public KilnMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        this(id, playerInv, containerFrom(playerInv, buf.readBlockPos()));
    }

    private static Container containerFrom(Inventory inv, BlockPos pos) {
        var be = inv.player.level().getBlockEntity(pos);
        if (be instanceof KilnCoreBlockEntity kiln) return kiln;
        return new SimpleContainer(CONTAINER_SLOTS);
    }

    public KilnMenu(int id, Inventory playerInv, Container container) {
        this(id, playerInv, container,
                container instanceof KilnCoreBlockEntity kiln ? kiln.createData() : new SimpleContainerData(DATA_COUNT));
    }

    private KilnMenu(int id, Inventory playerInv, Container container, ContainerData data) {
        super(ModMenus.KILN.get(), id);
        checkContainerSize(container, CONTAINER_SLOTS);
        checkContainerDataCount(data, DATA_COUNT);
        this.container = container;
        this.data = data;

        // 湿坯槽：湿瓷盘/碗/杯/瓶坯都能放，最多 8 个
        this.addSlot(new Slot(container, SLOT_INPUT, 18, 24) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return KilnCoreBlockEntity.isWetBlank(stack);
            }

            @Override
            public int getMaxStackSize() {
                return KilnCoreBlockEntity.MAX_WET;
            }

            @Override
            public int getMaxStackSize(ItemStack stack) {
                return KilnCoreBlockEntity.MAX_WET;
            }
        });
        // 燃料槽：只能放能烧的东西
        this.addSlot(new Slot(container, SLOT_FUEL, 18, 56) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return KilnCoreBlockEntity.fuelValue(stack) > 0;
            }
        });
        // 成品槽（只能拿不能放）
        this.addSlot(new Slot(container, SLOT_GOOD, 100, 24) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        // 次品槽（只能拿不能放）
        this.addSlot(new Slot(container, SLOT_BAD, 134, 24) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // 玩家背包 3×9
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                this.addSlot(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 102 + r * 18));
            }
        }
        // 快捷栏
        for (int c = 0; c < 9; c++) {
            this.addSlot(new Slot(playerInv, c, 8 + c * 18, 160));
        }
        this.addDataSlots(data);
    }

    public int getBurn() {
        return data.get(0);
    }

    public int getProgress() {
        return data.get(1);
    }

    public int getCookTotal() {
        return KilnCoreBlockEntity.COOK_TOTAL;
    }

    /** 1 = 湿坯对应的白瓷器型还没研究解锁 */
    public int getLockStatus() {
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
                // 窑里的格子 → 玩家背包
                if (!this.moveItemStackTo(stack, INV_START, HOTBAR_END, true)) return ItemStack.EMPTY;
            } else if (KilnCoreBlockEntity.isWetBlank(stack)) {
                // 湿坯：先试湿坯槽，放不下再去燃料槽？不行，只放湿坯槽
                if (!this.moveItemStackTo(stack, SLOT_INPUT, SLOT_INPUT + 1, false)) return ItemStack.EMPTY;
            } else if (KilnCoreBlockEntity.fuelValue(stack) > 0) {
                if (!this.moveItemStackTo(stack, SLOT_FUEL, SLOT_FUEL + 1, false)) return ItemStack.EMPTY;
            } else if (index >= INV_START && index < HOTBAR_START) {
                if (!this.moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false)) return ItemStack.EMPTY;
            } else if (index >= HOTBAR_START && index < HOTBAR_END) {
                if (!this.moveItemStackTo(stack, INV_START, HOTBAR_START, false)) return ItemStack.EMPTY;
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