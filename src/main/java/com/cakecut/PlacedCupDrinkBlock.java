package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * 摆在木板上的“瓷杯装农夫乐事饮品”：用 flavor 属性记住饮品口味，
 * 挖掉/空手右键端起来会按原口味掉落/返还对应的瓷杯装饮品。
 */
public class PlacedCupDrinkBlock extends Block {
    public static final IntegerProperty FLAVOR = IntegerProperty.create("flavor", 0, FarmerDelightCompat.CUP_DRINK_COUNT - 1);
    private static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 9.0, 11.0);

    public PlacedCupDrinkBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FLAVOR, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FLAVOR);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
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

    private static ItemStack drinkForState(BlockState state) {
        ItemStack content = FarmerDelightCompat.cupDrinkForFlavor(state.getValue(FLAVOR));
        if (content.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return CupFillRecipe.createFilledCupDrink(content);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        ItemStack cup = drinkForState(state);
        return List.of(cup.isEmpty() ? new ItemStack(ModItems.PORCELAIN_CUP.get()) : cup);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            ItemStack toGive = drinkForState(state);
            if (toGive.isEmpty()) {
                toGive = new ItemStack(ModItems.PORCELAIN_CUP.get());
            }
            if (!player.getInventory().add(toGive)) {
                player.drop(toGive, false);
            }
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.DECORATED_POT_PLACE, SoundSource.BLOCKS, 1.0F, 1.1F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}