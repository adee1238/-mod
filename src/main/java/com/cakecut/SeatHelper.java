package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** 右键瓷绣墩 / 瓷枕时生成座位实体并让玩家坐下 */
public final class SeatHelper {
    public static InteractionResult sit(Level level, BlockPos pos, Player player, double seatSurface) {
        if (player.isShiftKeyDown() || player.isPassenger()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        AABB area = new AABB(
                pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 1.0D, pos.getY() + 1.0D, pos.getZ() + 1.0D
        ).inflate(0.5D, 1.0D, 0.5D);
        for (SeatEntity existing : level.getEntitiesOfClass(SeatEntity.class, area,
                entity -> entity.isAlive() && pos.equals(entity.getSeatPos()))) {
            if (existing.isVehicle()) {
                return InteractionResult.CONSUME;
            }
            existing.discard();
        }
        SeatEntity seat = new SeatEntity(level, pos, seatSurface);
        level.addFreshEntity(seat);
        if (!player.startRiding(seat, true)) {
            seat.discard();
            return InteractionResult.PASS;
        }
        return InteractionResult.CONSUME;
    }

    private SeatHelper() {
    }
}
