package com.repair.textmetavanilla;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/textmeta_more-client.toml */
final class ClientConfig {
    static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue QUARK_ATTRIBUTE_EFFECTS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("quark");
        QUARK_ATTRIBUTE_EFFECTS = builder
                .comment("Apply TextMeta effects to the numbers in Quark's attribute tooltip (the icon display).")
                .define("attributeEffects", true);
        builder.pop();
        SPEC = builder.build();
    }

    static boolean quarkAttributeEffects() {
        try {
            return QUARK_ATTRIBUTE_EFFECTS.get();
        } catch (IllegalStateException notLoadedYet) {
            return true;
        }
    }
}
