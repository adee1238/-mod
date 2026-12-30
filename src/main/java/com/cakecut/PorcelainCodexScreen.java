package com.cakecut;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** 瓷器图鉴界面：5×4 器型格，13 个分类页，点击箭头或滚轮翻页 */
public class PorcelainCodexScreen extends AbstractContainerScreen<PorcelainCodexMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CakeCutMod.MODID, "textures/gui/porcelain_codex.png");
    private static final int COLS = 5;
    private static final int ROWS = 4;
    private static final int SLOT_SIZE = 20;
    private static final int PITCH_X = 27;
    private static final int PITCH_Y = 25;
    private static final int SLOT_X = 24;
    private static final int SLOT_Y = 30;
    private static final int ARROW_Y = 12;
    private static final int ARROW_W = 14;
    private static final int ARROW_H = 16;
    private static final int LEFT_ARROW_X = 7;
    private static final int RIGHT_ARROW_X = 155;
    private static final int TEXT_DARK = 0x3E2A1E;
    private static final int TEXT_MID = 0x5A4331;
    private static final int TEXT_SOFT = 0x7A6450;

    private int page;

    public PorcelainCodexScreen(PorcelainCodexMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 184;
    }

    private Component categoryName(int pageIndex) {
        if (pageIndex <= 0) {
            return Component.translatable("gui.cakecut.codex.category.white");
        }
        return Component.translatable("gui.cakecut.codex.category." + PorcelainType.byIndex(pageIndex - 1).getId());
    }

    private void changePage(int delta) {
        this.page = Math.floorMod(this.page + delta, CodexData.PAGES);
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
    }

    private boolean overArrow(double mouseX, double mouseY, boolean left) {
        int ax = left ? LEFT_ARROW_X : RIGHT_ARROW_X;
        double rx = mouseX - this.leftPos;
        double ry = mouseY - this.topPos;
        return rx >= ax && rx < ax + ARROW_W && ry >= ARROW_Y && ry < ARROW_Y + ARROW_H;
    }

    private int hoveredIndex(double mouseX, double mouseY) {
        double rx = mouseX - this.leftPos;
        double ry = mouseY - this.topPos;
        if (rx < SLOT_X || ry < SLOT_Y) return -1;
        int col = (int) ((rx - SLOT_X) / PITCH_X);
        int row = (int) ((ry - SLOT_Y) / PITCH_Y);
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return -1;
        double insideX = rx - (SLOT_X + col * PITCH_X);
        double insideY = ry - (SLOT_Y + row * PITCH_Y);
        if (insideX >= SLOT_SIZE || insideY >= SLOT_SIZE) return -1;
        return this.page * CodexData.SHAPES + row * COLS + col;
    }

    @Override
    protected void renderBg(GuiGraphics gg, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        gg.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        int start = this.page * CodexData.SHAPES;
        for (int i = 0; i < CodexData.SHAPES; i++) {
            int col = i % COLS;
            int row = i / COLS;
            int sx = x + SLOT_X + col * PITCH_X;
            int sy = y + SLOT_Y + row * PITCH_Y;
            int index = start + i;
            if (this.menu.isCollected(index)) {
                gg.renderItem(new ItemStack(CodexData.itemAt(index)), sx + 2, sy + 2);
            } else {
                gg.drawCenteredString(this.font, "?", sx + SLOT_SIZE / 2, sy + 6, 0xAA9480);
            }
        }

        int hovered = hoveredIndex(mouseX, mouseY);
        if (hovered >= 0) {
            int i = hovered - start;
            int col = i % COLS;
            int row = i / COLS;
            gg.renderOutline(x + SLOT_X + col * PITCH_X - 1, y + SLOT_Y + row * PITCH_Y - 1,
                    SLOT_SIZE + 2, SLOT_SIZE + 2, 0xFFC58B2A);
        }

        // 底部总进度条
        int total = this.menu.totalCollected();
        int barX = x + 23;
        int barY = y + 171;
        int barW = 130;
        int barH = 7;
        int fillW = Math.max(0, Math.min(barW - 2, (barW - 2) * total / CodexData.TOTAL));
        if (fillW > 0) {
            gg.fill(barX + 1, barY + 1, barX + 1 + fillW, barY + barH - 1,
                    total >= CodexData.TOTAL ? 0xFFD2A64A : 0xFF5E9C86);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics gg, int mouseX, int mouseY) {
        gg.drawCenteredString(this.font, this.title, this.imageWidth / 2, 5, TEXT_DARK);
        Component line = Component.translatable("gui.cakecut.codex.category_page",
                categoryName(this.page), this.page + 1, CodexData.PAGES);
        gg.drawCenteredString(this.font, line, this.imageWidth / 2, 15, TEXT_MID);

        boolean leftHover = overArrow(mouseX, mouseY, true);
        boolean rightHover = overArrow(mouseX, mouseY, false);
        if (leftHover) {
            gg.fill(LEFT_ARROW_X + 1, ARROW_Y + 1, LEFT_ARROW_X + ARROW_W - 1, ARROW_Y + ARROW_H - 1, 0x33FFD27F);
        }
        if (rightHover) {
            gg.fill(RIGHT_ARROW_X + 1, ARROW_Y + 1, RIGHT_ARROW_X + ARROW_W - 1, ARROW_Y + ARROW_H - 1, 0x33FFD27F);
        }
        gg.drawString(this.font, "<", LEFT_ARROW_X + 4, ARROW_Y + 4, leftHover ? 0xB5651D : TEXT_DARK, false);
        gg.drawString(this.font, ">", RIGHT_ARROW_X + 4, ARROW_Y + 4, rightHover ? 0xB5651D : TEXT_DARK, false);

        gg.drawCenteredString(this.font,
                Component.translatable("gui.cakecut.codex.page_progress",
                        this.menu.countOnPage(this.page), CodexData.SHAPES),
                this.imageWidth / 2, 134, TEXT_MID);
        gg.drawCenteredString(this.font,
                Component.translatable("gui.cakecut.codex.total_progress",
                        this.menu.totalCollected(), CodexData.TOTAL),
                this.imageWidth / 2, 146, TEXT_MID);
        gg.drawCenteredString(this.font,
                Component.translatable("gui.cakecut.codex.hint"),
                this.imageWidth / 2, 158, TEXT_SOFT);
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        super.render(gg, mouseX, mouseY, partialTick);
        int index = hoveredIndex(mouseX, mouseY);
        if (index >= 0) {
            ItemStack stack = new ItemStack(CodexData.itemAt(index));
            List<Component> lines = new ArrayList<>();
            if (this.menu.isCollected(index)) {
                lines.add(stack.getHoverName().copy().withStyle(ChatFormatting.WHITE));
                lines.add(Component.translatable("gui.cakecut.codex.collected_tooltip").withStyle(ChatFormatting.GREEN));
            } else {
                lines.add(Component.translatable("gui.cakecut.codex.unknown").withStyle(ChatFormatting.WHITE));
                lines.add(Component.translatable("gui.cakecut.codex.locked_tooltip").withStyle(ChatFormatting.GRAY));
            }
            gg.renderTooltip(this.font, lines, Optional.empty(), stack, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (overArrow(mouseX, mouseY, true)) {
                changePage(-1);
                return true;
            }
            if (overArrow(mouseX, mouseY, false)) {
                changePage(1);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY > 0) {
            changePage(-1);
            return true;
        }
        if (scrollY < 0) {
            changePage(1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_LEFT) {
            changePage(-1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT) {
            changePage(1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
