package com.repair.textmetavanilla;

import com.repair.textmeta.api.StyleRegistry;
import com.repair.textmeta.api.TextMetaApi;
import com.repair.textmeta.api.TextMetaParser;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.BossEvent;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * L_Ender's Cataclysm: Ignis turns his boss bar blue from the second phase on.
 * From then on the bar shows a differently styled name (the soul flame look).
 * Only registered when Cataclysm is loaded; works on the client only.
 */
final class IgnisBossBar {
    private static final String NAME_KEY = "entity.cataclysm.ignis";
    private static final String STYLE_KEY = "bossbar.textmeta_more.ignis_soul";

    /** Bars whose name has been swapped (weak: bars disappear with the fight). */
    private static final Map<LerpingBossEvent, Boolean> SWAPPED = new WeakHashMap<>();

    private static Component soulName;
    private static String soulBody;
    private static Language soulLanguage;

    static void onBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        LerpingBossEvent bar = event.getBossEvent();
        Component name = bar.getName();
        boolean swapped = SWAPPED.containsKey(bar);
        if (!swapped && bar.getColor() != BossEvent.BossBarColor.BLUE) {
            return;
        }
        if (!isIgnisName(name) && name != soulName) {
            if (swapped) {
                SWAPPED.remove(bar);
            }
            return;
        }
        Component soul = soul();
        if (soul == null || name == soul) {
            return;
        }
        SWAPPED.put(bar, Boolean.TRUE);
        bar.setName(soul);
    }

    private static boolean isIgnisName(Component name) {
        return name.getContents() instanceof TranslatableContents translatable
                && NAME_KEY.equals(translatable.getKey());
    }

    /** The soul flame name, rebuilt only when the style or the language changes. */
    private static Component soul() {
        String body = StyleRegistry.keyBodies().get(STYLE_KEY);
        if (body == null) {
            return null;
        }
        Language language = Language.getInstance();
        if (soulName == null || language != soulLanguage || !body.equals(soulBody)) {
            soulName = TextMetaApi.literal(language.getOrDefault(NAME_KEY),
                    List.of(TextMetaParser.parseMeta(body, true)));
            soulBody = body;
            soulLanguage = language;
        }
        return soulName;
    }
}
