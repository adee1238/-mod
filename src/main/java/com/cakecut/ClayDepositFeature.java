package com.cakecut;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * 地表黏土矿床：把一小片地表土壤/石头/红沙/陶瓦替换成对应的特色黏土块。
 * 用于高岭土（高山/丘陵）、红壤土（恶地/热带草原）、紫金土（沼泽/黑森林）、
 * 青灰瓷土（河流/石岸/森林）、黄砂土（沙漠/沙滩）。
 */
public class ClayDepositFeature extends Feature<ClayDepositFeature.Config> {
    public record Config(BlockState block, int radius) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockState.CODEC.fieldOf("block").forGetter(Config::block),
                Codec.intRange(1, 6).fieldOf("radius").forGetter(Config::radius)
        ).apply(instance, Config::new));
    }

    public ClayDepositFeature() {
        super(Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        Config config = context.config();
        int radius = config.radius();
        BlockState clay = config.block();
        int placed = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                // 不规则圆形矿斑，边缘随机缺几格
                if (dist > radius + (random.nextFloat() - 0.5F) * 0.9F) {
                    continue;
                }
                int startY = origin.getY() + 3;
                cursor.set(origin.getX() + dx, startY, origin.getZ() + dz);
                for (int step = 0; step < 12; step++) {
                    BlockState state = level.getBlockState(cursor);
                    if (isPassThrough(state)) {
                        cursor.move(Direction.DOWN);
                        continue;
                    }
                    if (canReplace(state)) {
                        setBlock(level, cursor, clay);
                        placed++;
                        BlockPos belowPos = cursor.below();
                        if (random.nextBoolean() && canReplace(level.getBlockState(belowPos))) {
                            setBlock(level, belowPos, clay);
                        }
                    }
                    break;
                }
            }
        }
        return placed > 0;
    }

    private static boolean isPassThrough(BlockState state) {
        return state.isAir()
                || state.is(Blocks.SNOW)
                || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN)
                || state.is(Blocks.LARGE_FERN)
                || state.is(Blocks.DEAD_BUSH)
                // 河流/沼泽水面和河床水草：穿过水和海草，让矿斑落在河床上
                || state.is(Blocks.WATER)
                || state.is(Blocks.SEAGRASS)
                || state.is(Blocks.TALL_SEAGRASS)
                || state.is(Blocks.ICE)
                // 森林树冠：穿过树叶，避免被树挡在树顶无法生成
                || state.is(BlockTags.LEAVES);
    }

    private static boolean canReplace(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.ROOTED_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.MYCELIUM)
                || state.is(Blocks.STONE)
                || state.is(Blocks.GRANITE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.ANDESITE)
                || state.is(BlockTags.DIRT)
                || state.is(BlockTags.SAND)
                || state.is(BlockTags.TERRACOTTA)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.CLAY);
    }
}