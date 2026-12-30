package com.cakecut.compat.create;

import com.cakecut.BellowsLogic;
import com.cakecut.BellowsPart;
import com.cakecut.ModBlocks;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

/**
 * 机械动力兼容版风箱：外形、手动右键鼓风、嵌入古代窑炉侧墙的规则都和普通风箱一样，
 * 额外允许 Create 的传动轴沿着风箱朝向（前后轴）接入，按转速自动鼓风。
 */
public class KineticBellowsBlock extends HorizontalKineticBlock implements IBE<KineticBellowsBlockEntity>, BellowsPart {
    public KineticBellowsBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KineticBellowsBlockEntity(pos, state);
    }

    @Override
    public Class<KineticBellowsBlockEntity> getBlockEntityClass() {
        return KineticBellowsBlockEntity.class;
    }

    @Override
    @SuppressWarnings("unchecked")
    public BlockEntityType<? extends KineticBellowsBlockEntity> getBlockEntityType() {
        return (BlockEntityType<? extends KineticBellowsBlockEntity>) (BlockEntityType<?>) ModBlocks.BELLOWS_BE.get();
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        // 风箱朝外的前脸（铜风嘴）和背面都能接传动轴；嵌在墙里时直接从正前方接一根轴即可
        return face.getAxis() == state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        // 装了机械动力后仍然保留空手右键手动鼓风
        return BellowsLogic.handleManualUse(level, pos, state, player);
    }
}