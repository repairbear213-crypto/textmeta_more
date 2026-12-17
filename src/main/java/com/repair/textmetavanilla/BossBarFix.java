package com.repair.textmetavanilla;

import com.repair.textmeta.api.StyleRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;

/**
 * Entity names carry an ID in the style "insertion" field, which TextMeta also uses
 * for effects. Removing the ID lets the effect show on boss bars.
 */
final class BossBarFix {
    static void onBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        Component name = event.getBossEvent().getName();
        if (name.getStyle().getInsertion() != null
                && name.getContents() instanceof TranslatableContents contents
                && StyleRegistry.keyBodies().containsKey(contents.getKey())) {
            event.getBossEvent().setName(name.copy().withStyle(style -> style.withInsertion(null)));
        }
    }
}
