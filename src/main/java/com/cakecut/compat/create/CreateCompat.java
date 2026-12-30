package com.cakecut.compat.create;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * 机械动力兼容的入口类。只有检测到安装了 create 时才会被调用/加载，
 * 没装 create 时这个类不会被类加载，因此不会出现 NoClassDefFoundError。
 */
public final class CreateCompat {
    private CreateCompat() {
    }

    public static Block createBellows(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
        return new KineticBellowsBlock(properties);
    }

    public static BlockEntityType<?> createBellowsBlockEntityType(Block block) {
        return BlockEntityType.Builder.of(KineticBellowsBlockEntity::new, block).build(null);
    }
}