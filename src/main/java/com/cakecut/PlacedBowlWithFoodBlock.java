package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 摆在木板上的“瓷碗装食物”：左边模型还是那只白瓷碗，碗里的食物由方块实体渲染器画上去；
 * 右键空手可以端起来收回，挖掉会掉落原来那份“瓷碗装食物”。
 */
public class PlacedBowlWithFoodBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 7.0, 12.0);

    public PlacedBowlWithFoodBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FoodBowlBlockEntity(pos, state);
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

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof FoodBowlBlockEntity bowl && !bowl.getContent().isEmpty()) {
            ItemStack filled = BowlFillRecipe.createFilledBowl(bowl.getContent());
            if (!filled.isEmpty()) {
                return List.of(filled);
            }
        }
        return List.of(new ItemStack(ModItems.PORCELAIN_BOWL.get()));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FoodBowlBlockEntity bowl) {
            ItemStack content = bowl.getContent();
            ItemStack toGive = content.isEmpty()
                    ? new ItemStack(ModItems.PORCELAIN_BOWL.get())
                    : BowlFillRecipe.createFilledBowl(content);
            if (toGive.isEmpty()) {
                toGive = new ItemStack(ModItems.PORCELAIN_BOWL.get());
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
