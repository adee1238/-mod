package com.cakecut;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 自定义数据组件：碗里装的是什么食物；湿坯用的是什么特色泥料 */
public final class ModComponents {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CakeCutMod.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemStack>> BOWL_CONTENT =
            DATA_COMPONENTS.register("bowl_content", () -> DataComponentType.<ItemStack>builder()
                    .persistent(ItemStack.CODEC)
                    .networkSynchronized(ItemStack.STREAM_CODEC)
                    .cacheEncoding()
                    .build());

    /** 湿坯携带的泥料种类 id（kaolin / red / zijin / qinghui / huangsha）；没有该组件表示普通黏土 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> CLAY_KIND =
            DATA_COMPONENTS.register("clay_kind", () -> DataComponentType.<String>builder()
                    .persistent(Codec.STRING)
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8)
                    .cacheEncoding()
                    .build());

    private ModComponents() {
    }
}
