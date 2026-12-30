package com.cakecut;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, CakeCutMod.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<KilnMenu>> KILN =
            MENUS.register("kiln", () -> IMenuTypeExtension.create(KilnMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<AncientKilnMenu>> ANCIENT_KILN =
            MENUS.register("ancient_kiln", () -> IMenuTypeExtension.create(AncientKilnMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ResearchTableMenu>> RESEARCH_TABLE =
            MENUS.register("research_table", () -> IMenuTypeExtension.create(ResearchTableMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<PorcelainContainerMenu>> PORCELAIN_CONTAINER =
            MENUS.register("porcelain_container", () -> IMenuTypeExtension.create(PorcelainContainerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<PorcelainCodexMenu>> PORCELAIN_CODEX =
            MENUS.register("porcelain_codex", () -> IMenuTypeExtension.create(PorcelainCodexMenu::new));

    private ModMenus() {
    }
}
