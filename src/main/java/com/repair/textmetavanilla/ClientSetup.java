package com.repair.textmetavanilla;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

final class ClientSetup {
    static void init() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        // LOW: run after other mods have edited the tooltip.
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, EnchantedOverlay::onTooltip);
    }
}
