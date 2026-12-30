package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 摆在木板上的白瓷器皿（装饰方块）。
 * 只能放在木板 / 木台阶上面（下面被挖掉就会掉下来），挖掉掉落对应的瓷器物品。
 * 香炉额外带一个方块实体，用来在客户端持续冒香烟粒子；
 * 瓷盒 / 瓷罐 / 瓷缸带储物方块实体，右键打开储物界面。
 */
public class PlacedPorcelainBlock extends Block implements EntityBlock {
    private final VoxelShape shape;
    private final Supplier<Item> dropItem;
    private final boolean smoke;
    private final int containerSlots;

    public PlacedPorcelainBlock(Properties properties, VoxelShape shape, Supplier<Item> dropItem) {
        this(properties, shape, dropItem, false, 0);
    }

    public PlacedPorcelainBlock(Properties properties, VoxelShape shape, Supplier<Item> dropItem, boolean smoke) {
        this(properties, shape, dropItem, smoke, 0);
    }

    public PlacedPorcelainBlock(Properties properties, VoxelShape shape, Supplier<Item> dropItem, int containerSlots) {
        this(properties, shape, dropItem, false, containerSlots);
    }

    private PlacedPorcelainBlock(Properties properties, VoxelShape shape, Supplier<Item> dropItem, boolean smoke, int containerSlots) {
        super(properties);
        this.shape = shape;
        this.dropItem = dropItem;
        this.smoke = smoke;
        this.containerSlots = containerSlots;
    }

    public int getContainerSlots() {
        return containerSlots;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (containerSlots > 0) {
            return new PorcelainContainerBlockEntity(pos, state);
        }
        return smoke ? new CenserBlockEntity(pos, state) : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (smoke && level.isClientSide && type == ModBlocks.PLACED_CENSER_BE.get()) {
            return (lvl, pos, st, be) -> CenserBlockEntity.clientTick(lvl, pos, st, (CenserBlockEntity) be);
        }
        return null;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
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
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (containerSlots <= 0) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        PorcelainContainerBlockEntity be = PorcelainContainerBlockEntity.getOrCreate(level, pos, state);
        if (be != null && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new PorcelainContainerMenu(id, inv, be, be.getContainerSize()),
                    Component.translatable(PorcelainContainerBlockEntity.titleKey(state))), pos);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(dropItem.get()));
        if (containerSlots > 0) {
            BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
            if (be instanceof PorcelainContainerBlockEntity container) {
                container.addContentsToDrops(drops);
            }
        }
        return drops;
    }
}
