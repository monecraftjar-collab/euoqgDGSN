package com.statawakening;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class StatMod implements ModInitializer {
    private final Map<UUID, Vec3d> last = new HashMap<>();
    private final Map<UUID, Double> walked = new HashMap<>();

    @Override
    public void onInitialize() {
        ModBlocks.register();
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of("statawakening", "stat_unlocker"));
        Item item = Registry.register(Registries.ITEM, key, new UnlockerItem(new Item.Settings().registryKey(key).maxCount(1)));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(e -> e.add(item));

        PayloadTypeRegistry.playS2C().register(Payloads.Sync.ID, Payloads.Sync.CODEC);
        PayloadTypeRegistry.playC2S().register(Payloads.Limit.ID, Payloads.Limit.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Payloads.Limit.ID, (msg, ctx) -> {
            if (msg.stat() < 0 || msg.stat() > 4 || !Double.isFinite(msg.value())) return;
            StatData d = Stats.get(ctx.player());
            if (d.unlocked()) Stats.set(ctx.player(), d.withLimit(msg.stat(), msg.value()));
        });

        ServerPlayConnectionEvents.JOIN.register((h, sender, server) -> Stats.apply(h.player));
        ServerPlayerEvents.AFTER_RESPAWN.register((old, p, alive) -> Stats.apply(p));

        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, attacker, victim) -> {
            if (attacker instanceof ServerPlayerEntity p)
                Stats.gain(p, Stats.STRENGTH, 0.5 * Math.max(1, victim.getMaxHealth() / 20));
        });
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
            if (entity instanceof ServerPlayerEntity p && taken > 0 && !blocked && Stats.get(p).max().get(Stats.RESIST) < 0.8)
                Stats.gain(p, Stats.RESIST, 0.05);
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                Vec3d prev = last.put(p.getUuid(), p.getPos());
                if (prev == null || !p.isOnGround() || p.hasVehicle() || p.getAbilities().flying) continue;
                double step = Math.hypot(p.getX() - prev.x, p.getZ() - prev.z);
                if (step > 2) continue;
                double total = walked.merge(p.getUuid(), step, Double::sum);
                if (total >= 10) {
                    walked.put(p.getUuid(), total - 10);
                    Stats.gain(p, Stats.SPEED, 0.1);
                }
            }
        });
    }
}
