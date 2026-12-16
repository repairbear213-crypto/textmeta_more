package com.repair.textmetavanilla;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(TextMetaVanillaMod.MOD_ID)
public final class TextMetaVanillaMod {
    public static final String MOD_ID = "textmeta_vanilla";

    public TextMetaVanillaMod() {
        // Client only: nothing is loaded on a dedicated server.
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.init(FMLJavaModLoadingContext.get().getModEventBus());
        }
    }
}
