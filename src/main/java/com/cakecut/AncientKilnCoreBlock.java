package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

/** 古代窑炉核心：用古代窑砖垒成 3×3×3（底层侧面留窑口），需要旁边有风箱鼓风才有温度烧彩瓷 */
public class AncientKilnCoreBlock extends Block implements EntityBlock {
    public static final BooleanProperty LIT = BooleanProperty.create("lit");

    public AncientKilnCoreBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AncientKilnCoreBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return (lvl, pos, st, be) -> {
            if (be instanceof AncientKilnCoreBlockEntity kiln) AncientKilnCoreBlockEntity.serverTick(lvl, pos, st, kiln);
        };
    }

    /** 结构与白瓷窑相同：3×3×3 空心，四周和顶必须是古代窑砖，底层侧面中间可留窑口（至少一个） */
    public static boolean isFormed(Level level, BlockPos corePos) {
        int openings = 0;
        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = corePos.offset(dx, dy, dz);
                    if (p.equals(corePos)) continue;
                    if (dy == 1 && dx == 0 && dz == 0) {
                        if (!level.isEmptyBlock(p)) return false;
                        continue;
                    }
                    boolean openingPos = dy == 0
                            && ((dx == 0 && Math.abs(dz) == 1) || (dz == 0 && Math.abs(dx) == 1));
                    if (openingPos && level.isEmptyBlock(p)) {
                        openings++;
                        continue;
                    }
                    BlockState wall = level.getBlockState(p);
                    // 中层任意一侧的中间格可以嵌风箱，代替一块古代窑砖
                    boolean bellowsWallPos = dy == 1
                            && ((dx == 0 && Math.abs(dz) == 1) || (dz == 0 && Math.abs(dx) == 1));
                    if (bellowsWallPos && wall.getBlock() instanceof BellowsPart) continue;
                    if (!(wall.getBlock() instanceof AncientKilnBrickBlock)) return false;
                }
            }
        }
        return openings >= 1;
    }

    public static void refresh(Level level, BlockPos corePos) {
        if (level.isClientSide()) return;
        BlockState state = level.getBlockState(corePos);
        if (!(state.getBlock() instanceof AncientKilnCoreBlock)) return;
        boolean formed = isFormed(level, corePos);
        if (state.getValue(LIT) != formed) {
            level.setBlock(corePos, state.setValue(LIT, formed), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide()) refresh(level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (!level.isClientSide()) refresh(level, pos);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            if (!state.getValue(LIT)) {
                serverPlayer.displayClientMessage(Component.translatable("message.cakecut.ancient_kiln.not_formed"), true);
                return InteractionResult.CONSUME;
            }
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof AncientKilnCoreBlockEntity kiln) {
                serverPlayer.openMenu(new SimpleMenuProvider(
                        (id, inv, p) -> new AncientKilnMenu(id, inv, kiln),
                        Component.translatable("container.cakecut.ancient_kiln")), pos);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof AncientKilnCoreBlockEntity kiln) {
                for (int i = 0; i < kiln.getContainerSize(); i++) {
                    ItemStack stack = kiln.getItem(i);
                    if (!stack.isEmpty()) Block.popResource(level, pos, stack);
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
