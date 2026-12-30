package com.cakecut;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/** 把插在瓷瓶里的那朵花画在瓶口上 */
public class VaseBlockEntityRenderer implements BlockEntityRenderer<FlowerVaseBlockEntity> {
    public VaseBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(FlowerVaseBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        ItemStack flower = be.getFlower();
        if (flower.isEmpty() || !(flower.getItem() instanceof BlockItem blockItem)) {
            return;
        }
        BlockState flowerState = blockItem.getBlock().defaultBlockState();
        poseStack.pushPose();
        poseStack.translate(0.5, 0.95, 0.5);
        poseStack.scale(0.72F, 0.72F, 0.72F);
        poseStack.translate(-0.5, 0.0, -0.5);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                flowerState, poseStack, bufferSource, packedLight, packedOverlay,
                ModelData.EMPTY, RenderType.cutout());
        poseStack.popPose();
    }
}
