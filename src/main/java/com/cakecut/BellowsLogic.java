package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 风箱鼓风的共用逻辑：手动右键和机械动力自动鼓风都走这里。
 */
public final class BellowsLogic {
    private BellowsLogic() {
    }

    /**
     * 给附近最近一台已经成型点火（LIT=true）的古代窑炉升温，并喷出火焰/白烟粒子。
     *
     * @return 是否成功加热到一台窑炉
     */
    public static boolean pumpNearest(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return false;
        BlockPos best = null;
        int bestDist = Integer.MAX_VALUE;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -2; dy <= 3; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    BlockPos p = pos.offset(dx, dy, dz);
                    BlockState st = level.getBlockState(p);
                    if (st.getBlock() instanceof AncientKilnCoreBlock && st.getValue(AncientKilnCoreBlock.LIT)) {
                        int d = dx * dx + dy * dy + dz * dz;
                        if (d < bestDist) {
                            bestDist = d;
                            best = p.immutable();
                        }
                    }
                }
            }
        }

        boolean heated = false;
        if (best != null && level.getBlockEntity(best) instanceof AncientKilnCoreBlockEntity kiln) {
            kiln.addHeat(AncientKilnCoreBlockEntity.PUMP_HEAT);
            heated = true;
            if (level instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.FLAME, best.getX() + 0.5, best.getY() + 0.25, best.getZ() + 0.5,
                        5, 0.18, 0.18, 0.18, 0.01);
            }
        }

        if (level instanceof ServerLevel sl) {
            Direction facing = state.getValue(BellowsBlock.FACING);
            double px = pos.getX() + 0.5 + facing.getStepX() * 0.58;
            double py = pos.getY() + 0.55;
            double pz = pos.getZ() + 0.5 + facing.getStepZ() * 0.58;
            sl.sendParticles(ParticleTypes.CLOUD, px, py, pz, heated ? 10 : 2, 0.16, 0.16, 0.16, 0.02);
        }
        return heated;
    }

    /** 玩家空手右键风箱：鼓风 + 声音 + 提示文字 */
    public static InteractionResult handleManualUse(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            boolean heated = pumpNearest(level, pos, state);
            level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, heated ? 0.7F : 0.5F);
            player.displayClientMessage(Component.translatable(heated ? "message.cakecut.bellows.ok" : "message.cakecut.bellows.no_kiln"), true);
            player.swing(player.getUsedItemHand(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}