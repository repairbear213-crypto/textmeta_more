package com.repair.textmetavanilla;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;

final class ClientSetup {
    static void init() {
        // LOW: run after other mods have edited the tooltip.
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, EnchantedOverlay::onTooltip);
    }
}
