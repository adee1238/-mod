package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 瓷绣墩 / 瓷枕的隐形座位实体：没有模型、不保存、玩家下车或方块被拆掉就自动消失。
 */
public class SeatEntity extends Entity {
    private BlockPos seatPos = BlockPos.ZERO;

    public SeatEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public SeatEntity(Level level, BlockPos pos, double seatSurface) {
        this(ModEntities.SEAT.get(), level);
        this.seatPos = pos;
        this.setPos(pos.getX() + 0.5D, pos.getY() + seatSurface - 0.70D, pos.getZ() + 0.5D);
    }

    public BlockPos getSeatPos() {
        return seatPos;
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("SeatPos")) {
            seatPos = BlockPos.of(tag.getLong("SeatPos"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putLong("SeatPos", seatPos.asLong());
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        if (!isValidSeat(level(), seatPos)) {
            ejectPassengers();
            discard();
            return;
        }
        if (tickCount > 2 && !isVehicle()) {
            discard();
        }
    }

    private static boolean isValidSeat(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof PlacedPorcelainBlock block) {
            return block.isSeatBlock();
        }
        if (state.getBlock() instanceof ColoredPlacedPorcelainBlock block) {
            return block.isSeatedShape();
        }
        return false;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        callback.accept(passenger, this.getX(), this.getY(), this.getZ());
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }
}
