package com.cakecut;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** 瓷器与瓷餐具允许摆放的支撑方块：任意木板、木台阶，以及石英类方块和石英台阶。 */
public final class PorcelainSupport {
    private PorcelainSupport() {}

    public static boolean canSupport(BlockState state) {
        return state.is(BlockTags.PLANKS)
                || state.is(BlockTags.WOODEN_SLABS)
                || state.is(Blocks.QUARTZ_BLOCK)
                || state.is(Blocks.SMOOTH_QUARTZ)
                || state.is(Blocks.CHISELED_QUARTZ_BLOCK)
                || state.is(Blocks.QUARTZ_PILLAR)
                || state.is(Blocks.QUARTZ_BRICKS)
                || state.is(Blocks.QUARTZ_SLAB)
                || state.is(Blocks.SMOOTH_QUARTZ_SLAB)
                || state.is(Blocks.QUARTZ_STAIRS)
                || state.is(Blocks.SMOOTH_QUARTZ_STAIRS);
    }
}
