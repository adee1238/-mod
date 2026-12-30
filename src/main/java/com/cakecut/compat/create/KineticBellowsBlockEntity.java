package com.cakecut.compat.create;

import com.cakecut.BellowsLogic;
import com.cakecut.ModBlocks;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 机械动力动力学风箱方块实体。
 * 接入传动轴后：转速 >= 1 RPM 且未过载时，每累计转满一圈自动鼓风一次（+220 温度）。
 * 16 RPM 时约 3.75 秒鼓一次风，正好能跟上 5 秒烧一件彩瓷的耗热。
 */
public class KineticBellowsBlockEntity extends KineticBlockEntity {
    /** 累计转动角度（度），到 360 度触发一次鼓风 */
    private float pumpAngle = 0F;

    public KineticBellowsBlockEntity(BlockPos pos, BlockState state) {
        super((BlockEntityType<?>) ModBlocks.BELLOWS_BE.get(), pos, state);
    }

    @Override
    public float calculateStressApplied() {
        return 1.0F;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;

        float speed = Math.abs(getSpeed());
        if (speed < 1.0F || isOverStressed()) {
            pumpAngle = 0F;
            return;
        }

        // Create 的转速单位是 RPM；每 tick 转动角度 = RPM * 360 / 1200 = RPM * 0.3 度
        pumpAngle += speed * 0.3F;
        if (pumpAngle >= 360F) {
            pumpAngle %= 360F;
            BlockState state = getBlockState();
            if (state.getBlock() instanceof KineticBellowsBlock
                    && BellowsLogic.pumpNearest(level, worldPosition, state)) {
                level.playSound(null, worldPosition, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.7F, 0.8F);
            }
        }
    }
}