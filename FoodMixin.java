package com.statawakening.mixin;

import com.statawakening.Stats;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodComponent.class)
public class FoodMixin {
    @Inject(method = "onConsume", at = @At("TAIL"))
    private void statawakening$eat(World world, LivingEntity user, ItemStack stack, ConsumableComponent c, CallbackInfo ci) {
        if (user instanceof ServerPlayerEntity p && Stats.get(p).unlocked()) {
            int bonus = (int) Math.min(Stats.get(p).active(Stats.FOOD), 20);
            if (bonus > 0) p.getHungerManager().add(bonus, 0.5f);
            Stats.gain(p, Stats.FOOD, 0.5);
        }
    }
}
