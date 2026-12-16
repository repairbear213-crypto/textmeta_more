package com.repair.textmetavanilla;

import com.repair.textmeta.api.effect.EffectParams;
import com.repair.textmeta.api.effect.GlyphState;
import com.repair.textmeta.api.effect.TextEffect;

/** Now and then, a random character makes one full turn. */
final class RandomSpinEffect implements TextEffect {
    private final double interval;
    private final double length;
    private final double chance;

    RandomSpinEffect(EffectParams params) {
        interval = Math.max(0.1, params.num("interval", 1.2f));
        length = Math.min(interval, Math.max(0.05, params.num("length", 0.6f)));
        chance = Math.max(0.0, Math.min(1.0, params.num("chance", 0.15f)));
    }

    @Override
    public void apply(GlyphState state, int index, double time, double duration) {
        spin(state, index, System.nanoTime() / 1.0e9);
    }

    void spin(GlyphState state, int index, double now) {
        long slot = (long) (now / interval);
        long roll = GlitchEffect.mix(slot * 1031 + index);
        if ((roll & 0xFFFF) / 65536.0 >= chance) {
            return;
        }
        double start = ((roll >>> 16) & 0xFFFF) / 65536.0 * (interval - length);
        double progress = (now - slot * interval - start) / length;
        if (progress <= 0.0 || progress >= 1.0) {
            return;
        }
        double eased = progress * progress * (3.0 - 2.0 * progress);
        state.rot += (float) (eased * Math.PI * 2.0);
    }
}
