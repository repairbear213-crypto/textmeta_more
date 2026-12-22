package com.repair.textmetavanilla;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

final class ClientSetup {
    static void init() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        // LOW: run after other mods have edited the tooltip.
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, EnchantedOverlay::onTooltip);
        // HIGHEST: swap the boss bar names (Ignis form, rage) before Cataclysm draws its own boss bar.
        if (ModList.get().isLoaded("cataclysm")) {
            MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, CataclysmBossBars::onBossBar);
        }
    }
}
