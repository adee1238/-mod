package com.cakecut;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 瓷盘（空盘 / 盘装食物）的物品栏和手持图标：
 * 直接用提前画好的 16x16 像素合成贴图（白瓷盘 + 摆好的食物，带厚度阴影），
 * 和“盘装蛋糕切片”图标同一画风，不再用 3D 渲染免得叠层/z-fighting/偏小。
 */
public class PlateWithFoodRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation EMPTY_PLATE = ResourceLocation.fromNamespaceAndPath("cakecut", "textures/item/ceramic_plate.png");
    private static final ResourceLocation GENERIC_FOOD = ResourceLocation.fromNamespaceAndPath("cakecut", "textures/item/plate_food/_generic.png");
    private static final Map<String, ResourceLocation> CACHE = new ConcurrentHashMap<>();

    public PlateWithFoodRenderer() { super(null, null); }

    private static ResourceLocation textureFor(ItemStack content) {
        if (content == null || content.isEmpty()) return EMPTY_PLATE;
        ResourceLocation id = content.getItemHolder().unwrapKey().map(k -> k.location()).orElse(null);
        if (id == null) return GENERIC_FOOD;
        return CACHE.computeIfAbsent(id.toString(), k -> {
            String path = id.getPath().replaceAll("[^a-z0-9_]", "_");
            if (id.getNamespace().equals("minecraft")) {
                path = switch (path) {
                    case "enchanted_golden_apple" -> "golden_apple";
                    default -> path;
                };
            }
            ResourceLocation candidate = ResourceLocation.fromNamespaceAndPath("cakecut", "textures/item/plate_food/" + path + ".png");
            try {
                if (Minecraft.getInstance().getResourceManager().getResource(candidate).isPresent()) return candidate;
            } catch (Exception ignored) {}
            return GENERIC_FOOD;
        });
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ItemStack content = stack.get(ModComponents.BOWL_CONTENT.get());
        ResourceLocation texture = textureFor(content);
        poseStack.pushPose();
        // ItemRenderer 在调用 renderByItem 前已经 translate(-0.5,-0.5,-0.5)，这里挪回原点按 -0.5..0.5 画一个朝向观察者的面片
        poseStack.translate(0.5F, 0.5F, 0.5F);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(texture));
        PoseStack.Pose pose = poseStack.last();
        consumer.addVertex(pose, -0.5F, 0.5F, 0.0F).setColor(255, 255, 255, 255).setUv(0.0F, 0.0F).setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, 0.0F, 0.0F, 1.0F);
        consumer.addVertex(pose, -0.5F, -0.5F, 0.0F).setColor(255, 255, 255, 255).setUv(0.0F, 1.0F).setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, 0.0F, 0.0F, 1.0F);
        consumer.addVertex(pose, 0.5F, -0.5F, 0.0F).setColor(255, 255, 255, 255).setUv(1.0F, 1.0F).setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, 0.0F, 0.0F, 1.0F);
        consumer.addVertex(pose, 0.5F, 0.5F, 0.0F).setColor(255, 255, 255, 255).setUv(1.0F, 0.0F).setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, 0.0F, 0.0F, 1.0F);
        poseStack.popPose();
    }
}
