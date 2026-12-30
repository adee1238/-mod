package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/** 摆在木板上的彩瓷（盘/碗/杯/瓶），用 type=0..11 区分瓷种 */
public class ColoredPlacedPorcelainBlock extends Block {
    public static final IntegerProperty TYPE = IntegerProperty.create("type", 0, PorcelainType.values().length - 1);
    private static final VoxelShape[] SHAPES = {
            Block.box(1.5, 0.0, 3.5, 14.5, 1.5, 12.5),
            Block.box(4.0, 0.0, 4.0, 12.0, 5.0, 12.0),
            Block.box(5.0, 0.0, 5.0, 11.0, 9.0, 11.0),
            Block.box(5.0, 0.0, 5.0, 11.0, 15.0, 11.0)
    };
    private final int shape;

    public ColoredPlacedPorcelainBlock(Properties properties, int shape) {
        super(properties);
        this.shape = shape;
        registerDefaultState(stateDefinition.any().setValue(TYPE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TYPE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[shape];
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return below.is(BlockTags.PLANKS) || below.is(BlockTags.WOODEN_SLABS);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (!level.isClientSide() && !canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        PorcelainType type = PorcelainType.byIndex(state.getValue(TYPE));
        Item item = ModItems.coloredItem(type, shape).get();
        return List.of(new ItemStack(item));
    }
}
