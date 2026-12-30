package com.cakecut;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** 研究台界面：1 个破损瓷器槽 + 进度条 + 状态提示 */
public class ResearchTableScreen extends AbstractContainerScreen<ResearchTableMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CakeCutMod.MODID, "textures/gui/research_table.png");
    private static final int TEXT_COLOR = 0x404040;

    public ResearchTableScreen(ResearchTableMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 184;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics gg, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        gg.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        int barX = x + 52;
        int barY = y + 57;
        int barW = 72;
        int barH = 5;
        gg.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF2B2B2B);
        gg.fill(barX, barY, barX + barW, barY + barH, 0xFF4A4A4A);
        int total = Math.max(1, this.menu.getResearchTotal());
        int fillW = Math.max(0, Math.min(barW, this.menu.getProgress() * barW / total));
        if (fillW > 0) {
            gg.fill(barX, barY, barX + fillW, barY + barH, this.menu.getStatus() == 2 ? 0xFF3FA34D : 0xFF4D9BD6);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics gg, int mouseX, int mouseY) {
        int titleW = this.font.width(this.title);
        gg.drawString(this.font, this.title, (this.imageWidth - titleW) / 2, 6, TEXT_COLOR, false);

        int status = this.menu.getStatus();
        Component line;
        int color;
        if (status == 2) {
            line = Component.translatable("gui.cakecut.research.unlocked");
            color = 0x166534;
        } else if (status == 1) {
            line = Component.translatable("gui.cakecut.research.researching");
            color = 0x1D4ED8;
        } else {
            line = Component.translatable("gui.cakecut.research.input_hint");
            color = 0x6B7280;
        }
        gg.drawCenteredString(this.font, line, this.imageWidth / 2, 72, color);

        gg.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, TEXT_COLOR, false);
    }
}
