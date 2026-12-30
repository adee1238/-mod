package com.cakecut;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.data.ModelData;

/** 画出摆在木板上的瓷盘装食物：白瓷盘 + 平放在盘里的食物 */
public class FoodPlateBlockEntityRenderer implements BlockEntityRenderer<FoodPlateBlockEntity> {
    public FoodPlateBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(FoodPlateBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                ModBlocks.PLACED_PORCELAIN_PLATE.get().defaultBlockState(),
                poseStack, bufferSource, packedLight, packedOverlay, ModelData.EMPTY, RenderType.cutout());
        ItemStack content = be.getContent();
        if (!content.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5, 0.095, 0.5);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.scale(0.40F, 0.40F, 0.40F);
            ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
            itemRenderer.renderStatic(content, ItemDisplayContext.NONE, packedLight, packedOverlay,
                    poseStack, bufferSource, Minecraft.getInstance().level, 0);
            poseStack.popPose();
        }
    }
}
