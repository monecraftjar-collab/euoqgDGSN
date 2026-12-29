package com.statawakening.mixin;

import com.statawakening.Stats;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public class JumpMixin {
    @Inject(method = "jump", at = @At("TAIL"))
    private void statawakening$jump(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayerEntity p) Stats.gain(p, Stats.JUMP, 0.1);
    }
}
