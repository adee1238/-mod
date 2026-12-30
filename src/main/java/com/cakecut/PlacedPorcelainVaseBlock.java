package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 摆在木板上的白瓷瓶：
 * - 空瓶：右键可以插进一朵小花（蒲公英、虞美人、郁金香等原版小花），右键空手可以把花拿出来。
 * - 只能放在木板 / 木台阶上面（下面被挖掉就会掉下来）。
 */
public class PlacedPorcelainVaseBlock extends Block implements EntityBlock {
    public static final BooleanProperty FLOWERED = BooleanProperty.create("flowered");
    private static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 15.0, 11.0);

    public PlacedPorcelainVaseBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FLOWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FLOWERED);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FlowerVaseBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return PorcelainSupport.canSupport(below);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (!level.isClientSide() && !canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(ModItems.PORCELAIN_VASE.get()));
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof FlowerVaseBlockEntity vase && !vase.getFlower().isEmpty()) {
            drops.add(vase.getFlower().copy());
        }
        return drops;
    }

    /** 能不能插进花瓶：原版的小花、蕨、枯萎的灌木 */
    public static boolean isVaseFlower(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return false;
        }
        Block block = blockItem.getBlock();
        return block.defaultBlockState().is(BlockTags.SMALL_FLOWERS)
                || block == Blocks.FERN
                || block == Blocks.DEAD_BUSH;
    }

    /** 瓷花盆可以放的东西：小花、蕨、枯萎的灌木、树苗、仙人掌、竹子、蘑菇 */
    public static boolean isPotPlant(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return false;
        }
        Block block = blockItem.getBlock();
        return block.defaultBlockState().is(BlockTags.SMALL_FLOWERS)
                || block.defaultBlockState().is(BlockTags.SAPLINGS)
                || block == Blocks.FERN
                || block == Blocks.DEAD_BUSH
                || block == Blocks.CACTUS
                || block == Blocks.BAMBOO
                || block == Blocks.RED_MUSHROOM
                || block == Blocks.BROWN_MUSHROOM
                || block == Blocks.CRIMSON_FUNGUS
                || block == Blocks.WARPED_FUNGUS;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (state.getValue(FLOWERED) || !isVaseFlower(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(level.getBlockEntity(pos) instanceof FlowerVaseBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (!level.isClientSide()) {
            be.setFlower(stack.copyWithCount(1));
            BlockState newState = state.setValue(FLOWERED, true);
            level.setBlock(pos, newState, Block.UPDATE_ALL);
            level.sendBlockUpdated(pos, state, newState, Block.UPDATE_ALL);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            player.swing(hand, true);
            level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 1.0F, 1.3F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!state.getValue(FLOWERED)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FlowerVaseBlockEntity be) {
            ItemStack flower = be.takeFlower();
            if (!flower.isEmpty() && !player.getInventory().add(flower)) {
                player.drop(flower, false);
            }
            BlockState newState = state.setValue(FLOWERED, false);
            level.setBlock(pos, newState, Block.UPDATE_ALL);
            level.sendBlockUpdated(pos, state, newState, Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.2F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
