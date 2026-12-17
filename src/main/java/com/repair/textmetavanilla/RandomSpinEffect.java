package com.repair.textmetavanilla;

import com.repair.textmeta.api.effect.EffectParams;
import com.repair.textmeta.api.effect.GlyphState;
import com.repair.textmeta.api.effect.TextEffect;

/**
 * Now and then, a random character makes one full turn. Uses a real clock, so the
 * choice stays random even when the effect is combined with a repeating colour fade.
 */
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
        double now = System.nanoTime() / 1.0e9;
        long slot = (long) (now / interval);
        long roll = mix(slot * 1031 + index);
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

    private static long mix(long v) {
        v = (v ^ (v >>> 30)) * 0xBF58476D1CE4E5B9L;
        v = (v ^ (v >>> 27)) * 0x94D049BB133111EBL;
        return v ^ (v >>> 31);
    }
}
