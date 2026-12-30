package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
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
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * 摆在木板上的彩瓷（盘/碗/杯/瓶/碟/壶/罐），用 type=0..11 区分瓷种。
 * 其中彩瓷瓶和普通瓷瓶一样可以插花、取花，花记录在方块实体里。
 */
public class ColoredPlacedPorcelainBlock extends Block implements EntityBlock {
    public static final IntegerProperty TYPE = IntegerProperty.create("type", 0, PorcelainType.values().length - 1);
    private static final VoxelShape[] SHAPES = {
            Block.box(1.5, 0.0, 3.5, 14.5, 1.5, 12.5),   // 0 盘
            Block.box(4.0, 0.0, 4.0, 12.0, 5.0, 12.0),   // 1 碗
            Block.box(5.0, 0.0, 5.0, 11.0, 9.0, 11.0),   // 2 杯
            Block.box(5.0, 0.0, 5.0, 11.0, 15.0, 11.0),  // 3 瓶
            Block.box(2.5, 0.0, 2.5, 13.5, 2.5, 13.5),   // 4 碟
            Block.box(3.0, 0.0, 5.0, 14.0, 10.0, 11.0),  // 5 壶
            Block.box(4.0, 0.0, 5.0, 12.0, 12.0, 11.0),  // 6 罐
            Block.box(3.0, 0.0, 3.0, 13.0, 9.5, 13.0),   // 7 盒
            Block.box(2.0, 0.0, 4.0, 14.0, 6.0, 12.0),   // 8 枕
            Block.box(2.5, 0.0, 2.5, 13.5, 15.0, 13.5),  // 9 尊
            Block.box(2.0, 0.0, 3.5, 14.0, 10.5, 12.5),  // 10 香炉
            Block.box(3.0, 0.0, 3.0, 13.0, 14.0, 13.0),  // 11 灯
            Block.box(2.0, 0.0, 2.0, 14.0, 12.0, 14.0),  // 12 缸
            Block.box(4.0, 0.0, 4.0, 12.0, 8.0, 12.0),   // 13 花盆
            Block.box(3.0, 0.0, 4.0, 13.0, 2.0, 12.0),   // 14 勺
            Block.box(4.0, 0.0, 4.0, 12.0, 12.0, 12.0),  // 15 笔筒
            Block.box(3.0, 0.0, 5.0, 14.0, 8.0, 12.0),   // 16 水注
            Block.box(3.0, 0.0, 3.0, 13.0, 10.0, 13.0),  // 17 绣墩
            Block.box(2.0, 0.0, 5.0, 14.0, 4.0, 11.0),   // 18 筷枕
            Block.box(2.0, 0.0, 5.0, 14.0, 2.0, 12.0)    // 19 砚台
    };
    private final int shape;

    public ColoredPlacedPorcelainBlock(Properties properties, int shape) {
        super(properties);
        this.shape = shape;
        registerDefaultState(stateDefinition.any().setValue(TYPE, 0));
    }

    public int getShape() {
        return shape;
    }

    private boolean isVase() {
        return shape == PorcelainType.SHAPE_VASE;
    }

    private boolean isContainer() {
        return PorcelainType.isContainerShape(shape);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TYPE);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (isContainer()) {
            return new PorcelainContainerBlockEntity(pos, state);
        }
        if (isVase()) {
            return new FlowerVaseBlockEntity(pos, state);
        }
        if (shape == PorcelainType.SHAPE_CENSER) {
            return new CenserBlockEntity(pos, state);
        }
        return null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (shape == PorcelainType.SHAPE_CENSER && level.isClientSide && type == ModBlocks.PLACED_CENSER_BE.get()) {
            return (lvl, pos, st, be) -> CenserBlockEntity.clientTick(lvl, pos, st, (CenserBlockEntity) be);
        }
        return null;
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
        List<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(item));
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (isVase() && be instanceof FlowerVaseBlockEntity vase && !vase.getFlower().isEmpty()) {
            drops.add(vase.getFlower().copy());
        }
        if (isContainer() && be instanceof PorcelainContainerBlockEntity container) {
            container.addContentsToDrops(drops);
        }
        return drops;
    }

    /** 服务端用：确保彩瓷瓶有方块实体（兼容旧存档里没有方块实体的彩瓷瓶） */
    @Nullable
    private FlowerVaseBlockEntity vaseAt(Level level, BlockPos pos, BlockState state) {
        if (level.getBlockEntity(pos) instanceof FlowerVaseBlockEntity be) {
            return be;
        }
        if (!level.isClientSide()) {
            FlowerVaseBlockEntity created = new FlowerVaseBlockEntity(pos, state);
            level.setBlockEntity(created);
            return created;
        }
        return null;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!isVase() || !PlacedPorcelainVaseBlock.isVaseFlower(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        FlowerVaseBlockEntity be = vaseAt(level, pos, state);
        if (be == null || !be.getFlower().isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        be.setFlower(stack.copyWithCount(1));
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        player.swing(hand, true);
        level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 1.0F, 1.3F);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (isContainer()) {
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
        if (!isVase()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        FlowerVaseBlockEntity be = vaseAt(level, pos, state);
        if (be == null || be.getFlower().isEmpty()) {
            return InteractionResult.PASS;
        }
        ItemStack flower = be.takeFlower();
        if (!flower.isEmpty() && !player.getInventory().add(flower)) {
            player.drop(flower, false);
        }
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.2F);
        return InteractionResult.CONSUME;
    }
}
