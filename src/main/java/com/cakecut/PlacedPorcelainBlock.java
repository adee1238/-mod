package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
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
 * 摆在木板上的白瓷器皿（装饰与交互方块）。
 * 只能放在木板 / 木台阶上面（下面被挖掉就会掉下来），挖掉掉落对应的瓷器物品。
 * 香炉带方块实体和 smoking 状态，右键开关香烟；瓷灯带 lit 状态，右键开关照明；
 * 瓷碗 / 瓷盘可以手持食物右键直接盛装成对应的“装食物”方块；
 * 瓷绣墩 / 瓷枕可以右键坐下；瓷盒 / 瓷罐 / 瓷缸打开储物界面；
 * 瓷花盆带插花方块实体，可以放花、取花，挖掉时连花一起掉落。
 */
public class PlacedPorcelainBlock extends Block implements EntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final BooleanProperty SMOKING = BooleanProperty.create("smoking");

    public enum DishKind {
        NONE,
        BOWL,
        PLATE
    }

    private final VoxelShape shape;
    private final Supplier<Item> dropItem;
    private final boolean smoke;
    private final boolean lamp;
    private final int containerSlots;
    private final boolean flowerPot;
    private final DishKind dishKind;
    private final boolean seat;
    private final double seatSurface;

    public PlacedPorcelainBlock(Properties properties, VoxelShape shape, Supplier<Item> dropItem) {
        this(properties, shape, dropItem, false, false, 0, false, DishKind.NONE, false, 0.0);
    }

    public PlacedPorcelainBlock(Properties properties, VoxelShape shape, Supplier<Item> dropItem, int containerSlots) {
        this(properties, shape, dropItem, false, false, containerSlots, false, DishKind.NONE, false, 0.0);
    }

    protected PlacedPorcelainBlock(Properties properties, VoxelShape shape, Supplier<Item> dropItem,
                                   boolean smoke, boolean lamp, int containerSlots, boolean flowerPot,
                                   DishKind dishKind, boolean seat, double seatSurface) {
        super(properties);
        this.shape = shape;
        this.dropItem = dropItem;
        this.smoke = smoke;
        this.lamp = lamp;
        this.containerSlots = containerSlots;
        this.flowerPot = flowerPot;
        this.dishKind = dishKind;
        this.seat = seat;
        this.seatSurface = seatSurface;
        BlockState defaultState = stateDefinition.any();
        if (smoke) {
            defaultState = defaultState.setValue(SMOKING, true);
        }
        if (lamp) {
            defaultState = defaultState.setValue(LIT, true);
        }
        registerDefaultState(defaultState);
    }

    /** 可以放花 / 取花的瓷花盆 */
    public static PlacedPorcelainBlock flowerPot(Properties properties, VoxelShape shape, Supplier<Item> dropItem) {
        return new PlacedPorcelainBlock(properties, shape, dropItem, false, false, 0, true, DishKind.NONE, false, 0.0);
    }

    /** 可以右键开关照明的瓷灯 */
    public static PlacedPorcelainBlock lamp(Properties properties, VoxelShape shape, Supplier<Item> dropItem) {
        return new LampBlock(properties, shape, dropItem);
    }

    /** 可以右键开关香烟的瓷香炉 */
    public static PlacedPorcelainBlock censer(Properties properties, VoxelShape shape, Supplier<Item> dropItem) {
        return new CenserBlock(properties, shape, dropItem);
    }

    /** 可以手持食物右键直接盛装的瓷碗 */
    public static PlacedPorcelainBlock foodBowl(Properties properties, VoxelShape shape, Supplier<Item> dropItem) {
        return new PlacedPorcelainBlock(properties, shape, dropItem, false, false, 0, false, DishKind.BOWL, false, 0.0);
    }

    /** 可以手持食物右键直接盛装的瓷盘 */
    public static PlacedPorcelainBlock foodPlate(Properties properties, VoxelShape shape, Supplier<Item> dropItem) {
        return new PlacedPorcelainBlock(properties, shape, dropItem, false, false, 0, false, DishKind.PLATE, false, 0.0);
    }

    /** 可以右键坐下的瓷器（绣墩 / 瓷枕），seatSurface 为座面高度（格） */
    public static PlacedPorcelainBlock sittable(Properties properties, VoxelShape shape, Supplier<Item> dropItem,
                                                double seatSurface) {
        return new PlacedPorcelainBlock(properties, shape, dropItem, false, false, 0, false, DishKind.NONE, true, seatSurface);
    }

    public int getContainerSlots() {
        return containerSlots;
    }

    public boolean isFlowerPot() {
        return flowerPot;
    }

    public boolean isSeatBlock() {
        return seat;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (flowerPot) {
            return new FlowerVaseBlockEntity(pos, state);
        }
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
        return PorcelainSupport.canSupport(below);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (!level.isClientSide() && !canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    /** 服务端用：确保花盆有方块实体（兼容旧存档里没有方块实体的花盆） */
    @Nullable
    private FlowerVaseBlockEntity flowerPotAt(Level level, BlockPos pos, BlockState state) {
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
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (flowerPot) {
            if (!PlacedPorcelainVaseBlock.isPotPlant(stack)) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (level.isClientSide()) {
                return ItemInteractionResult.SUCCESS;
            }
            FlowerVaseBlockEntity be = flowerPotAt(level, pos, state);
            if (be == null || !be.getFlower().isEmpty()) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            be.setFlower(stack.copyWithCount(1));
            be.syncToClients();
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            player.swing(hand, true);
            level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 1.0F, 1.3F);
            return ItemInteractionResult.CONSUME;
        }
        if (dishKind != DishKind.NONE) {
            boolean fillable = dishKind == DishKind.BOWL
                    ? BowlFillRecipe.isFillable(stack)
                    : PlateFillRecipe.isFillable(stack);
            if (!fillable) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            ItemStack filled = dishKind == DishKind.BOWL
                    ? BowlFillRecipe.createFilledBowl(stack)
                    : PlateFillRecipe.createFilledPlate(stack);
            if (filled.isEmpty()) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (level.isClientSide()) {
                return ItemInteractionResult.SUCCESS;
            }
            BlockState placed = dishKind == DishKind.BOWL
                    ? ModBlocks.PLACED_BOWL_FOOD.get().defaultBlockState()
                    : ModBlocks.PLACED_PLATE_FOOD.get().defaultBlockState();
            if (!placed.canSurvive(level, pos)) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            level.setBlock(pos, placed, Block.UPDATE_ALL);
            if (dishKind == DishKind.BOWL) {
                if (level.getBlockEntity(pos) instanceof FoodBowlBlockEntity be) {
                    be.setContent(stack.copyWithCount(1));
                    level.sendBlockUpdated(pos, placed, placed, Block.UPDATE_ALL);
                }
            } else {
                if (level.getBlockEntity(pos) instanceof FoodPlateBlockEntity be) {
                    be.setContent(stack.copyWithCount(1));
                    level.sendBlockUpdated(pos, placed, placed, Block.UPDATE_ALL);
                }
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            player.swing(hand, true);
            level.gameEvent(player, GameEvent.BLOCK_PLACE, pos);
            level.playSound(null, pos, SoundEvents.DECORATED_POT_PLACE, SoundSource.BLOCKS, 1.0F, 1.25F);
            return ItemInteractionResult.CONSUME;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (lamp) {
            if (!level.isClientSide) {
                boolean lit = !state.getValue(LIT);
                level.setBlock(pos, state.setValue(LIT, lit), Block.UPDATE_ALL);
                level.playSound(null, pos,
                        lit ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.CANDLE_EXTINGUISH,
                        SoundSource.BLOCKS, 0.8F, lit ? 1.2F : 1.0F);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        if (smoke) {
            if (!level.isClientSide) {
                boolean smoking = !state.getValue(SMOKING);
                level.setBlock(pos, state.setValue(SMOKING, smoking), Block.UPDATE_ALL);
                level.playSound(null, pos,
                        smoking ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.CANDLE_EXTINGUISH,
                        SoundSource.BLOCKS, 0.8F, smoking ? 1.2F : 1.0F);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        if (seat) {
            return SeatHelper.sit(level, pos, player, seatSurface);
        }
        if (flowerPot) {
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            FlowerVaseBlockEntity be = flowerPotAt(level, pos, state);
            if (be == null || be.getFlower().isEmpty()) {
                return InteractionResult.PASS;
            }
            ItemStack flower = be.takeFlower();
            if (!flower.isEmpty() && !player.getInventory().add(flower)) {
                player.drop(flower, false);
            }
            be.syncToClients();
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.2F);
            return InteractionResult.CONSUME;
        }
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
        if (flowerPot) {
            BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
            if (be instanceof FlowerVaseBlockEntity pot && !pot.getFlower().isEmpty()) {
                drops.add(pot.getFlower().copy());
            }
        }
        if (containerSlots > 0) {
            BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
            if (be instanceof PorcelainContainerBlockEntity container) {
                container.addContentsToDrops(drops);
            }
        }
        return drops;
    }

    /** 白瓷灯：带 lit 属性，默认点亮 */
    private static final class LampBlock extends PlacedPorcelainBlock {
        LampBlock(Properties properties, VoxelShape shape, Supplier<Item> dropItem) {
            super(properties, shape, dropItem, false, true, 0, false, DishKind.NONE, false, 0.0);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(LIT);
        }
    }

    /** 白瓷香炉：带 smoking 属性，默认冒烟 */
    private static final class CenserBlock extends PlacedPorcelainBlock {
        CenserBlock(Properties properties, VoxelShape shape, Supplier<Item> dropItem) {
            super(properties, shape, dropItem, true, false, 0, false, DishKind.NONE, false, 0.0);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(SMOKING);
        }
    }
}
