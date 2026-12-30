package com.cakecut;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 自定义数据组件：碗里装的是什么食物 */
public final class ModComponents {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CakeCutMod.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemStack>> BOWL_CONTENT =
            DATA_COMPONENTS.register("bowl_content", () -> DataComponentType.<ItemStack>builder()
                    .persistent(ItemStack.CODEC)
                    .networkSynchronized(ItemStack.STREAM_CODEC)
                    .cacheEncoding()
                    .build());

    private ModComponents() {
    }
}
