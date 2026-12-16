package com.repair.textmetavanilla;

import com.repair.textmeta.api.effect.EffectParams;
import com.repair.textmeta.api.effect.GlyphState;
import com.repair.textmeta.api.effect.TextEffect;

/** Characters swell and shrink. */
final class PulseEffect implements TextEffect {
    private final double speed;
    private final double amp;
    private final double phase;

    PulseEffect(EffectParams params) {
        speed = params.num("speed", 0.8f);
        amp = params.num("amp", 0.3f);
        phase = params.num("phase", 0.4f);
    }

    @Override
    public void apply(GlyphState state, int index, double time, double duration) {
        double wave = Math.sin(time * speed * Math.PI * 2.0 - index * phase);
        state.scale *= (float) (1.0 + amp * Math.max(0.0, wave));
    }
}
