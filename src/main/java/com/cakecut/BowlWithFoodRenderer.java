package com.cakecut;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * 瓷碗装食物的动态图标：3D 白瓷碗斜着拿在手里（能看到碗口的食物），
 * 装面包显示面包、装苹果显示苹果。
 */
public class BowlWithFoodRenderer extends BlockEntityWithoutLevelRenderer {
    public BowlWithFoodRenderer() { super(null, null); }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Minecraft mc = Minecraft.getInstance();
        ItemRenderer itemRenderer = mc.getItemRenderer();
        mc.getBlockRenderer().renderSingleBlock(
                ModBlocks.PLACED_PORCELAIN_BOWL.get().defaultBlockState(),
                poseStack, buffer, packedLight, packedOverlay, ModelData.EMPTY, RenderType.cutout());
        ItemStack content = stack.get(ModComponents.BOWL_CONTENT.get());
        if (content != null && !content.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5F, 0.33F, 0.5F);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.scale(0.38F, 0.38F, 0.38F);
            itemRenderer.renderStatic(content, ItemDisplayContext.NONE, packedLight, packedOverlay,
                    poseStack, buffer, mc.level, 0);
            poseStack.popPose();
        }
    }
}
