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

/** 画出摆在木板上的瓷碗装食物：白瓷碗 + 平放在碗里的那种食物本身 */
public class FoodBowlBlockEntityRenderer implements BlockEntityRenderer<FoodBowlBlockEntity> {
    public FoodBowlBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(FoodBowlBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        // 1) 白瓷碗（复用空心碗的方块模型）
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                ModBlocks.PLACED_PORCELAIN_BOWL.get().defaultBlockState(),
                poseStack, bufferSource, packedLight, packedOverlay, ModelData.EMPTY, RenderType.cutout());

        // 2) 碗里的食物：平躺缩小放在碗口
        ItemStack content = be.getContent();
        if (!content.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5, 0.33, 0.5);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.scale(0.38F, 0.38F, 0.38F);
            ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
            itemRenderer.renderStatic(content, ItemDisplayContext.NONE, packedLight, packedOverlay,
                    poseStack, bufferSource, Minecraft.getInstance().level, 0);
            poseStack.popPose();
        }
    }
}
