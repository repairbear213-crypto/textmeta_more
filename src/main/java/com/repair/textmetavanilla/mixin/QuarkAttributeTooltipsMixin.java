package com.repair.textmetavanilla.mixin;

import com.repair.textmetavanilla.AttributeEffects;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Quark is optional: if it is missing or changed, this mixin is simply skipped. */
@Pseudo
@Mixin(targets = "org.violetmoon.quark.content.client.tooltip.AttributeTooltips", remap = false)
public abstract class QuarkAttributeTooltipsMixin {
    @Inject(method = "format", at = @At("RETURN"), cancellable = true, remap = false)
    private static void textmetaMore$applyEffect(Attribute attribute, double value, @Coerce Object displayType,
                                                 CallbackInfoReturnable<MutableComponent> cir) {
        AttributeEffects.apply(attribute, value, cir);
    }
}
