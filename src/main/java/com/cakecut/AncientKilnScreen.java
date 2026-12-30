package com.cakecut;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** 古代窑炉界面：白瓷窑同款布局，火焰亮度代表炉温 */
public class AncientKilnScreen extends AbstractContainerScreen<AncientKilnMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CakeCutMod.MODID, "textures/gui/kiln.png");
    private static final int TEXT_COLOR = 0x404040;

    public AncientKilnScreen(AncientKilnMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 184;
    }

    @Override
    protected void renderBg(GuiGraphics gg, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        gg.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        int total = Math.max(1, this.menu.getCookTotal());
        int w = Math.min(52, this.menu.getProgress() * 52 / total);
        if (w > 0) {
            gg.blit(TEXTURE, x + 42, y + 30, 176, 14, w, 14);
        }

        int heat = Math.max(0, Math.min(AncientKilnCoreBlockEntity.MAX_HEAT, this.menu.getHeat()));
        boolean hot = heat > 0;
        gg.blit(TEXTURE, x + 40, y + 57, 176, hot ? 42 : 28, 14, 14);

        // 温度条：蓝色=凉，橙色=温热，红色=高温；黄色刻度线是最低可烧制温度
        int barX = x + 58;
        int barY = y + 58;
        int barW = 96;
        int barH = 8;
        gg.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF2B2B2B);
        gg.fill(barX, barY, barX + barW, barY + barH, 0xFF4A4A4A);
        int fillW = heat * barW / AncientKilnCoreBlockEntity.MAX_HEAT;
        if (fillW > 0) {
            gg.fill(barX, barY, barX + fillW, barY + barH, heatColor(heat));
        }
        int minX = barX + AncientKilnCoreBlockEntity.MIN_HEAT_TO_FIRE * barW / AncientKilnCoreBlockEntity.MAX_HEAT;
        gg.fill(minX, barY - 1, minX + 1, barY + barH + 1, 0xFFFFE066);
    }

    private static int heatColor(int heat) {
        if (heat < AncientKilnCoreBlockEntity.MIN_HEAT_TO_FIRE) return 0xFF3B6FB5;
        float t = Math.min(1.0F, heat / (float) AncientKilnCoreBlockEntity.MAX_HEAT);
        int r = 255;
        int g = Math.max(45, (int) (170 - 120 * t));
        int b = Math.max(0, (int) (45 - 40 * t));
        return (0xFF << 24) | (r << 16) | (g << 8) | b;
    }

    @Override
    protected void renderLabels(GuiGraphics gg, int mouseX, int mouseY) {
        int titleW = this.font.width(this.title);
        gg.drawString(this.font, this.title, (this.imageWidth - titleW) / 2, 6, TEXT_COLOR, false);

        Component inputLabel = Component.translatable("gui.cakecut.ancient_kiln.input");
        Component glazeLabel = Component.translatable("gui.cakecut.ancient_kiln.glaze");
        Component good = Component.translatable("gui.cakecut.kiln.good");
        Component bad = Component.translatable("gui.cakecut.ancient_kiln.bad");
        gg.drawCenteredString(this.font, inputLabel, 26, 12, TEXT_COLOR);
        gg.drawCenteredString(this.font, good, 108, 12, TEXT_COLOR);
        gg.drawCenteredString(this.font, bad, 142, 12, TEXT_COLOR);
        gg.drawCenteredString(this.font, glazeLabel, 26, 44, TEXT_COLOR);
        int heat = this.menu.getHeat();
        gg.drawString(this.font, Component.translatable("gui.cakecut.ancient_kiln.heat", heat), 58, 44,
                heat >= AncientKilnCoreBlockEntity.MIN_HEAT_TO_FIRE ? 0x9A3412 : TEXT_COLOR, false);
        Component status;
        int statusColor;
        boolean locked = this.menu.getLockStatus() == 1;
        if (locked) {
            status = Component.translatable("gui.cakecut.ancient_kiln.status_locked");
            statusColor = 0xB91C1C;
        } else if (heat <= 0) {
            status = Component.translatable("gui.cakecut.ancient_kiln.status_off");
            statusColor = 0x6B7280;
        } else if (heat < AncientKilnCoreBlockEntity.MIN_HEAT_TO_FIRE) {
            status = Component.translatable("gui.cakecut.ancient_kiln.status_low");
            statusColor = 0xB45309;
        } else if (this.menu.getProgress() > 0) {
            status = Component.translatable("gui.cakecut.ancient_kiln.status_burning");
            statusColor = 0xB91C1C;
        } else {
            status = Component.translatable("gui.cakecut.ancient_kiln.status_idle");
            statusColor = 0x166534;
        }
        gg.drawString(this.font, Component.translatable("gui.cakecut.ancient_kiln.status", status), 58, 70, statusColor, false);

        // 特殊泥料 + 釉料契合提示
        ItemStack inputStack = this.menu.getSlot(AncientKilnMenu.SLOT_INPUT).getItem();
        ItemStack glazeStack = this.menu.getSlot(AncientKilnMenu.SLOT_GLAZE).getItem();
        ClayKind clay = ClayKind.fromStack(inputStack);
        PorcelainType glazeType = AncientKilnCoreBlockEntity.glazeType(glazeStack);
        if (locked) {
            gg.drawCenteredString(this.font, Component.translatable("gui.cakecut.ancient_kiln.locked"),
                    this.imageWidth / 2, 80, 0xB91C1C);
        } else if (clay != null && glazeType != null) {
            boolean match = clay.isCompatible(glazeType);
            Component clayStatus = match
                    ? Component.translatable("gui.cakecut.ancient_kiln.clay_match", clay.displayName())
                    : Component.translatable("gui.cakecut.ancient_kiln.clay_mismatch", clay.displayName(), 30);
            gg.drawCenteredString(this.font, clayStatus, this.imageWidth / 2, 80, match ? 0x166534 : 0xB45309);
        }

        gg.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, TEXT_COLOR, false);
    }
}
