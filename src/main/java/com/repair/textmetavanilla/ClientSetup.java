package com.repair.textmetavanilla;

import com.repair.textmeta.api.effect.EffectInfo;
import com.repair.textmeta.api.effect.TextEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;

final class ClientSetup {
    static void init() {
        // Must be registered before resource packs are read.
        TextEffects.register(new ResourceLocation(TextMetaVanillaMod.MOD_ID, "random_spin"), RandomSpinEffect::new,
                new EffectInfo("Random characters spin at random moments",
                        "interval(sec)=1.2 chance=0.15 length(sec)=0.6",
                        "textmeta_more:random_spin(interval=1.2,chance=0.15)"));
        // LOW: run after other mods have edited the tooltip.
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, EnchantedOverlay::onTooltip);
        MinecraftForge.EVENT_BUS.addListener(BossBarFix::onBossBar);
    }
}
