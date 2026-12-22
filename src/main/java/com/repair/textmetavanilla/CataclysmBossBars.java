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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * L_Ender's Cataclysm boss bars (client only, registered only when Cataclysm is loaded).
 * <ul>
 *   <li>Ignis: the bar turns blue from the second phase on, so the name switches to the soul fire style.</li>
 *   <li>All bosses: below 30% health the name switches to its "rage" style (a faster, redder version).</li>
 * </ul>
 * The styles themselves live in the key styles (bossbar.textmeta_more.*), not in the code.
 */
final class CataclysmBossBars {
    private static final String NAME_PREFIX = "entity.cataclysm.";
    private static final String STYLE_PREFIX = "bossbar.textmeta_more.";
    private static final Set<String> BOSSES = Set.of(
            "ignis", "netherite_monstrosity", "ender_guardian", "the_harbinger",
            "the_leviathan", "ancient_remnant", "maledictus", "scylla");
    private static final float RAGE_ENTER = 0.30F;
    private static final float RAGE_EXIT = 0.35F;

    private static final class Tracked {
        Component original;
        Component shown;
        String boss;
        String variant;
        boolean rage;

        Tracked(Component original, String boss) {
            this.original = original;
            this.shown = original;
            this.boss = boss;
        }
    }

    private static final class Cached {
        final Component component;
        final String body;
        final Language language;

        Cached(Component component, String body, Language language) {
            this.component = component;
            this.body = body;
            this.language = language;
        }
    }

    /** Weak: a bar disappears with its fight. */
    private static final Map<LerpingBossEvent, Tracked> TRACKED = new WeakHashMap<>();
    private static final Map<String, Cached> CACHE = new HashMap<>();

    static void onBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        LerpingBossEvent bar = event.getBossEvent();
        Component name = bar.getName();
        Tracked tracked = TRACKED.get(bar);
        if (tracked == null) {
            String boss = bossId(name);
            if (boss == null) {
                return;
            }
            tracked = new Tracked(name, boss);
            TRACKED.put(bar, tracked);
        } else if (name != tracked.shown) {
            // The server sent a new name: start over with it.
            String boss = bossId(name);
            if (boss == null) {
                TRACKED.remove(bar);
                return;
            }
            tracked.original = name;
            tracked.shown = name;
            tracked.boss = boss;
            tracked.variant = null;
        }

        float progress = bar.getProgress();
        tracked.rage = tracked.rage ? progress < RAGE_EXIT : progress < RAGE_ENTER;
        boolean soul = "ignis".equals(tracked.boss) && bar.getColor() == BossEvent.BossBarColor.BLUE;

        String variant = null;
        if (soul) {
            variant = tracked.rage ? "ignis_soul_rage" : "ignis_soul";
        } else if (tracked.rage) {
            variant = tracked.boss + "_rage";
        }

        Component wanted = tracked.original;
        if (variant != null) {
            Component styled = styled(variant, tracked.boss);
            if (styled != null) {
                wanted = styled;
            } else {
                variant = null;
            }
        }

        tracked.variant = variant;
        if (bar.getName() != wanted) {
            bar.setName(wanted);
        }
        tracked.shown = wanted;
    }

    private static String bossId(Component name) {
        if (name.getContents() instanceof TranslatableContents translatable) {
            String key = translatable.getKey();
            if (key.startsWith(NAME_PREFIX)) {
                String id = key.substring(NAME_PREFIX.length());
                if (BOSSES.contains(id)) {
                    return id;
                }
            }
        }
        return null;
    }

    /** The styled name for a variant; rebuilt only when the style or the language changes. */
    private static Component styled(String variant, String boss) {
        String body = StyleRegistry.keyBodies().get(STYLE_PREFIX + variant);
        if (body == null) {
            return null;
        }
        Language language = Language.getInstance();
        Cached cached = CACHE.get(variant);
        if (cached == null || cached.language != language || !cached.body.equals(body)) {
            Component component = TextMetaApi.literal(
                    language.getOrDefault(NAME_PREFIX + boss),
                    List.of(TextMetaParser.parseMeta(body, true)));
            cached = new Cached(component, body, language);
            CACHE.put(variant, cached);
        }
        return cached.component;
    }
}
