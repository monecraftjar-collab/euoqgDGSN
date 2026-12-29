package com.statawakening.mixin;

import com.statawakening.StatData;
import com.statawakening.Stats;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class ResistMixin {
    @Inject(method = "modifyAppliedDamage", at = @At("RETURN"), cancellable = true)
    private void statawakening$resist(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof ServerPlayerEntity p && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            StatData d = Stats.get(p);
            if (d.unlocked()) cir.setReturnValue(cir.getReturnValueF() * (float) (1 - Math.min(d.active(Stats.RESIST), 0.8)));
        }
    }
}
