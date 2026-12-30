package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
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

/**
 * 窑炉核心：放在地面正中间，周围用窑砖垒成 3×3×3 的空心窑（底层至少留一个窑口）。
 * 搭好后 lit=true，会冒烟发光；右键窑口里的核心会打开烧瓷界面。
 */
public class KilnCoreBlock extends Block implements EntityBlock {
    public static final BooleanProperty LIT = BooleanProperty.create("lit");

    public KilnCoreBlock(Properties properties) {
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
        return new KilnCoreBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return (lvl, pos, st, be) -> {
            if (be instanceof KilnCoreBlockEntity kiln) KilnCoreBlockEntity.serverTick(lvl, pos, st, kiln);
        };
    }

    /**
     * 检查以 corePos 为底心、向上 3 格、四周各 1 格的 3×3×3 窑体。
     * 底层四个侧面的正中间（紧挨着核心的 4 个位置）可以留空当窑口，但至少要留一个，
     * 这样人才能透过窑口右键到里面的窑炉核心。
     */
    public static boolean isFormed(Level level, BlockPos corePos) {
        int openings = 0;
        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = corePos.offset(dx, dy, dz);
                    if (p.equals(corePos)) continue;
                    if (dy == 1 && dx == 0 && dz == 0) {
                        // 内部必须是空的
                        if (!level.isEmptyBlock(p)) return false;
                        continue;
                    }
                    boolean openingPos = dy == 0
                            && ((dx == 0 && Math.abs(dz) == 1) || (dz == 0 && Math.abs(dx) == 1));
                    if (openingPos && level.isEmptyBlock(p)) {
                        openings++;
                        continue;
                    }
                    if (!(level.getBlockState(p).getBlock() instanceof KilnBrickBlock)) return false;
                }
            }
        }
        return openings > 0;
    }

    public static void refresh(Level level, BlockPos pos) {
        if (level.isClientSide) return;
        BlockState st = level.getBlockState(pos);
        if (!(st.getBlock() instanceof KilnCoreBlock)) return;
        boolean formed = isFormed(level, pos);
        if (st.getValue(LIT) != formed) {
            level.setBlock(pos, st.setValue(LIT, formed), 3);
            if (formed) {
                level.playSound(null, pos, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.8F, 1.0F);
            }
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        refresh(level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        refresh(level, pos);
    }

    /** 右键窑炉核心：窑搭好了就打开界面（放湿坯 / 塞燃料 / 取成品和次品） */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(LIT)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.cakecut.kiln_not_formed"), true);
            }
            return InteractionResult.CONSUME;
        }
        if (player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof KilnCoreBlockEntity be) {
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new KilnMenu(id, inv, be),
                    Component.translatable("container.cakecut.kiln")), pos);
        }
        return InteractionResult.SUCCESS;
    }

    /** 窑被挖掉/换成别的方块时，把里面的东西都吐出来 */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof KilnCoreBlockEntity be) {
                for (int i = 0; i < be.getContainerSize(); i++) {
                    ItemStack s = be.getItem(i);
                    if (!s.isEmpty()) Block.popResource(level, pos, s);
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        // 窑膛里的火
        double cx = pos.getX() + 0.5, cy = pos.getY() + 1.1, cz = pos.getZ() + 0.5;
        for (int i = 0; i < 2; i++) {
            level.addParticle(ParticleTypes.FLAME,
                    cx + (random.nextDouble() - 0.5) * 0.4,
                    cy + random.nextDouble() * 0.3,
                    cz + (random.nextDouble() - 0.5) * 0.4,
                    0, 0.01, 0);
        }
        if (random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    cx + (random.nextDouble() - 0.5) * 0.3,
                    pos.getY() + 3.0,
                    cz + (random.nextDouble() - 0.5) * 0.3,
                    0, 0.03, 0);
        }
    }
}