package com.statawakening;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class Stats {
    public static final int STRENGTH = 0, JUMP = 1, FOOD = 2, SPEED = 3, RESIST = 4;
    public static final AttachmentType<StatData> TYPE = AttachmentRegistry.create(
        Identifier.of("statawakening", "stats"),
        b -> b.persistent(StatData.CODEC).copyOnDeath().initializer(StatData::empty));

    public static StatData get(ServerPlayerEntity p) { return p.getAttachedOrCreate(TYPE); }

    public static void set(ServerPlayerEntity p, StatData d) {
        p.setAttached(TYPE, d);
        apply(p);
    }
    public static void gain(ServerPlayerEntity p, int stat, double v) {
        StatData d = get(p);
        if (d.unlocked()) set(p, d.add(stat, v));
    }
    public static void apply(ServerPlayerEntity p) {
        StatData d = get(p);
        double jump = Math.min(d.active(JUMP) * 0.01, 0.6);
        modify(p, EntityAttributes.ATTACK_DAMAGE, "strength", d.active(STRENGTH));
        modify(p, EntityAttributes.JUMP_STRENGTH, "jump", jump);
        modify(p, EntityAttributes.SAFE_FALL_DISTANCE, "fall", jump * 12);
        modify(p, EntityAttributes.MOVEMENT_SPEED, "speed", Math.min(d.active(SPEED) * 0.01, 0.15));
        ServerPlayNetworking.send(p, new Payloads.Sync(d));
    }
    private static void modify(ServerPlayerEntity p, RegistryEntry<EntityAttribute> a, String name, double v) {
        EntityAttributeInstance inst = p.getAttributeInstance(a);
        if (inst == null) return;
        Identifier id = Identifier.of("statawakening", name);
        inst.removeModifier(id);
        if (v > 0) inst.addTemporaryModifier(new EntityAttributeModifier(id, v, EntityAttributeModifier.Operation.ADD_VALUE));
    }
}
