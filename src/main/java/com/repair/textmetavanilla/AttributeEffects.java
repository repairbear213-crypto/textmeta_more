package com.repair.textmetavanilla;

import com.repair.textmeta.api.StyleRegistry;
import com.repair.textmeta.api.TextMeta;
import com.repair.textmeta.api.TextMetaApi;
import com.repair.textmeta.api.TextMetaParser;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gives the numbers of Quark's attribute tooltip a TextMeta effect.
 * Effects come from key_styles: the attribute's own key (for example
 * "attribute.name.generic.attack_damage") first, then the shared up/down keys.
 */
public final class AttributeEffects {
    private static final String UP_KEY = "tooltip.textmeta_more.attribute_up";
    private static final String DOWN_KEY = "tooltip.textmeta_more.attribute_down";
    private static final Map<String, TextMeta> PARSED = new HashMap<>();

    private AttributeEffects() {
    }

    public static void apply(Attribute attribute, double value, CallbackInfoReturnable<MutableComponent> cir) {
        if (!ClientConfig.quarkAttributeEffects()) {
            return;
        }
        try {
            Map<String, String> bodies = StyleRegistry.keyBodies();
            String body = bodies.get(attribute.getDescriptionId());
            if (body == null) {
                body = bodies.get(value < 0 ? DOWN_KEY : UP_KEY);
            }
            if (body == null) {
                return;
            }
            TextMeta meta = PARSED.get(body);
            if (meta == null) {
                meta = TextMetaParser.parseMeta(body, true);
                if (meta == null) {
                    return;
                }
                PARSED.put(body, meta);
            }
            MutableComponent original = cir.getReturnValue();
            MutableComponent wrapped = TextMetaApi.literal(original.getString(), List.of(meta));
            // Quark's own color wins; the effect is carried in the remaining style fields.
            wrapped.setStyle(original.getStyle().applyTo(wrapped.getStyle()));
            cir.setReturnValue(wrapped);
        } catch (RuntimeException ignored) {
            // Never break the tooltip because of a cosmetic effect.
        }
    }
}
