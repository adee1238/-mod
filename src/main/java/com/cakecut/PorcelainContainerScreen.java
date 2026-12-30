package com.cakecut;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** 瓷器储物界面：按容量选择瓷盒 / 瓷罐 / 瓷缸三种背景贴图 */
public class PorcelainContainerScreen extends AbstractContainerScreen<PorcelainContainerMenu> {
    private static final int TEXT_COLOR = 0x404040;
    private static final ResourceLocation BOX_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CakeCutMod.MODID, "textures/gui/porcelain_box.png");
    private static final ResourceLocation JAR_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CakeCutMod.MODID, "textures/gui/porcelain_jar.png");
    private static final ResourceLocation VAT_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CakeCutMod.MODID, "textures/gui/porcelain_vat.png");

    private final ResourceLocation texture;

    public PorcelainContainerScreen(PorcelainContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 168;
        this.inventoryLabelY = this.imageHeight - 94;
        int capacity = menu.getCapacity();
        if (capacity <= PorcelainType.CONTAINER_SLOTS_BOX) {
            this.texture = BOX_TEXTURE;
        } else if (capacity <= PorcelainType.CONTAINER_SLOTS_JAR) {
            this.texture = JAR_TEXTURE;
        } else {
            this.texture = VAT_TEXTURE;
        }
    }

    @Override
    protected void renderBg(GuiGraphics gg, float partialTick, int mouseX, int mouseY) {
        gg.blit(this.texture, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics gg, int mouseX, int mouseY) {
        int titleW = this.font.width(this.title);
        gg.drawString(this.font, this.title, (this.imageWidth - titleW) / 2, 6, TEXT_COLOR, false);
        gg.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, TEXT_COLOR, false);
    }
}
