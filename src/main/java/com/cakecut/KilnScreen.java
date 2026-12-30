package com.cakecut;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** 瓷窑界面：上面 4 个槽 + 进度箭头 + 火焰，下面是玩家背包 */
public class KilnScreen extends AbstractContainerScreen<KilnMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CakeCutMod.MODID, "textures/gui/kiln.png");
    private static final int TEXT_COLOR = 0x404040;

    public KilnScreen(KilnMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 184;
    }

    @Override
    protected void renderBg(GuiGraphics gg, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        gg.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        // 进度箭头：52×14，底图在 (176,0)，亮条在 (176,14)
        int total = Math.max(1, this.menu.getCookTotal());
        int w = Math.min(52, this.menu.getProgress() * 52 / total);
        if (w > 0) {
            gg.blit(TEXTURE, x + 42, y + 30, 176, 14, w, 14);
        }

        // 火焰：有燃料时亮（176,42），没燃料时暗（176,28）
        boolean burning = this.menu.getBurn() > 0;
        gg.blit(TEXTURE, x + 40, y + 57, 176, burning ? 42 : 28, 14, 14);
    }

    @Override
    protected void renderLabels(GuiGraphics gg, int mouseX, int mouseY) {
        // 标题（居中）
        int titleW = this.font.width(this.title);
        gg.drawString(this.font, this.title, (this.imageWidth - titleW) / 2, 6, TEXT_COLOR, false);

        // 槽位上的小标签
        Component input = Component.translatable("gui.cakecut.kiln.input");
        Component fuel = Component.translatable("gui.cakecut.kiln.fuel");
        Component good = Component.translatable("gui.cakecut.kiln.good");
        Component bad = Component.translatable("gui.cakecut.kiln.bad");
        gg.drawCenteredString(this.font, input, 26, 12, TEXT_COLOR);
        gg.drawCenteredString(this.font, good, 108, 12, TEXT_COLOR);
        gg.drawCenteredString(this.font, bad, 142, 12, TEXT_COLOR);
        gg.drawCenteredString(this.font, fuel, 26, 44, TEXT_COLOR);

        // 未研究解锁提示
        if (this.menu.getLockStatus() == 1) {
            gg.drawCenteredString(this.font, Component.translatable("gui.cakecut.kiln.locked"),
                    this.imageWidth / 2, 82, 0xB91C1C);
        }

        // 物品栏标题
        gg.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, TEXT_COLOR, false);
    }
}
