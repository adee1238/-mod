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
 * 瓷杯装饮品的物品栏/手持图标：按杯里装的农夫乐事饮品选对应的 16x16 像素贴图
 * （白色瓷杯 + 对应颜色的饮品液面），图标风格和瓷杯（水/牛奶）一致。
 */
public class CupWithDrinkRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation EMPTY_CUP = ResourceLocation.fromNamespaceAndPath("cakecut", "textures/item/porcelain_cup.png");
    private static final ResourceLocation DEFAULT_DRINK = ResourceLocation.fromNamespaceAndPath("cakecut", "textures/item/porcelain_cup_water.png");
    private static final Map<String, ResourceLocation> CACHE = new ConcurrentHashMap<>();

    public CupWithDrinkRenderer() {
        super(null, null);
    }

    private static ResourceLocation textureFor(ItemStack content) {
        if (content == null || content.isEmpty()) {
            return EMPTY_CUP;
        }
        ResourceLocation id = content.getItemHolder().unwrapKey().map(k -> k.location()).orElse(null);
        if (id == null) {
            return DEFAULT_DRINK;
        }
        return CACHE.computeIfAbsent(id.toString(), k -> {
            String path = id.getPath().replaceAll("[^a-z0-9_]", "_");
            ResourceLocation candidate = ResourceLocation.fromNamespaceAndPath("cakecut", "textures/item/cup_drink/" + path + ".png");
            try {
                if (Minecraft.getInstance().getResourceManager().getResource(candidate).isPresent()) {
                    return candidate;
                }
            } catch (Exception ignored) {
            }
            return DEFAULT_DRINK;
        });
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ItemStack content = stack.get(ModComponents.BOWL_CONTENT.get());
        ResourceLocation texture = textureFor(content);
        poseStack.pushPose();
        // 与 PlateWithFoodRenderer 相同：把 -0.5..0.5 的面向观察者的面片放到物品格中央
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