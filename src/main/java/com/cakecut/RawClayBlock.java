package com.cakecut;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.List;
import java.util.function.Supplier;

/** 地形生成的特色黏土块：挖掉直接掉 4 个对应的黏土球（和原版黏土块一样） */
public class RawClayBlock extends Block {
    private final Supplier<Item> dropItem;

    public RawClayBlock(Properties properties, Supplier<Item> dropItem) {
        super(properties);
        this.dropItem = dropItem;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(new ItemStack(dropItem.get(), 4));
    }
}