package com.cakecut;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;

/** 瓷器图鉴菜单：没有物品槽，只负责把 260 件瓷器的收录位图同步给界面 */
public class PorcelainCodexMenu extends AbstractContainerMenu {
    private static final int DATA_WORDS = CodexData.INT_WORDS;
    private final ContainerData data;

    public PorcelainCodexMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, inventory.player);
    }

    public PorcelainCodexMenu(int id, Inventory inventory, Player player) {
        super(ModMenus.PORCELAIN_CODEX.get(), id);
        this.data = CodexData.menuData(player);
        this.addDataSlots(this.data);
    }

    public boolean isCollected(int index) {
        if (index < 0 || index >= CodexData.TOTAL) return false;
        int word = index >> 5;
        if (word >= DATA_WORDS) return false;
        return (this.data.get(word) & (1 << (index & 31))) != 0;
    }

    public int countOnPage(int page) {
        int start = page * CodexData.SHAPES;
        int count = 0;
        for (int i = 0; i < CodexData.SHAPES; i++) {
            if (isCollected(start + i)) count++;
        }
        return count;
    }

    public int totalCollected() {
        int count = 0;
        for (int i = 0; i < DATA_WORDS; i++) {
            count += Integer.bitCount(this.data.get(i));
        }
        return count;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
