package com.repair.textmetavanilla;

import com.repair.textmeta.api.effect.EffectParams;
import com.repair.textmeta.api.effect.GlyphState;
import com.repair.textmeta.api.effect.TextEffect;

/** Now and then, a random character turns into random characters for a short moment. */
final class GlitchEffect implements TextEffect {
    private static final String NARROW = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789#$%&?";
    private static final String WIDE = "アイウエオカキクケコサシスセソタチツテトナニヌネノ日月火水木金土影夢心深闇";

    private final double interval;
    private final double length;
    private final double chance;
    private final double speed;

    GlitchEffect(EffectParams params) {
        interval = Math.max(0.1, params.num("interval", 1.6f));
        length = Math.min(interval, Math.max(0.05, params.num("length", 0.25f)));
        chance = Math.max(0.0, Math.min(1.0, params.num("chance", 0.2f)));
        speed = Math.max(1.0, params.num("speed", 20f));
    }

    @Override
    public void apply(GlyphState state, int index, double time, double duration) {
        int original = state.origCp;
        if (original <= ' ' || Character.isWhitespace(original)) {
            return;
        }
        // A real clock keeps the timing irregular even when the effect timeline repeats.
        glitch(state, index, System.nanoTime() / 1.0e9);
    }

    void glitch(GlyphState state, int index, double now) {
        long slot = (long) (now / interval);
        long roll = mix(slot * 1031 + index);
        if ((roll & 0xFFFF) / 65536.0 >= chance) {
            return;
        }
        double start = ((roll >>> 16) & 0xFFFF) / 65536.0 * (interval - length);
        double inSlot = now - slot * interval;
        if (inSlot < start || inSlot > start + length) {
            return;
        }
        String pool = state.origCp < 128 ? NARROW : WIDE;
        long pick = mix((long) (now * speed) * 1031 + index);
        state.cp = pool.charAt((int) Math.floorMod(pick, (long) pool.length()));
    }

    static long mix(long v) {
        v = (v ^ (v >>> 30)) * 0xBF58476D1CE4E5B9L;
        v = (v ^ (v >>> 27)) * 0x94D049BB133111EBL;
        return v ^ (v >>> 31);
    }
}
