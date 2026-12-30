package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 摆在木板上的瓷香炉（白瓷 / 彩瓷共用）。
 * 仅客户端每 tick 检查，定时在香炉口上方冒出一缕香烟粒子。
 */
public class CenserBlockEntity extends BlockEntity {
    public CenserBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.PLACED_CENSER_BE.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, CenserBlockEntity be) {
        if (!level.isClientSide) {
            return;
        }
        if (state.hasProperty(PlacedPorcelainBlock.SMOKING) && !state.getValue(PlacedPorcelainBlock.SMOKING)) {
            return;
        }
        RandomSource random = level.random;
        if (random.nextInt(7) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.14;
            double y = pos.getY() + 0.70;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.14;
            level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.025, 0.0);
        }
    }
}