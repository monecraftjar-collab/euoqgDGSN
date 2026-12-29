package com.statawakening;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class UnlockerItem extends Item {
    public UnlockerItem(Settings s) { super(s); }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (!(user instanceof ServerPlayerEntity p)) return ActionResult.SUCCESS;
        StatData d = Stats.get(p);
        if (d.unlocked()) return ActionResult.FAIL;
        Stats.set(p, new StatData(true, d.max(), d.limit()));
        user.getStackInHand(hand).decrement(1);
        world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1f, 1f);
        p.getServerWorld().spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, p.getX(), p.getY() + 1, p.getZ(), 60, 0.5, 0.8, 0.5, 0.2);
        p.sendMessage(Text.translatable("message.statawakening.unlocked"), true);
        return ActionResult.SUCCESS;
    }
}
