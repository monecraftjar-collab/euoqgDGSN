package com.statawakening;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public final class Payloads {
    public record Sync(StatData data) implements CustomPayload {
        public static final Id<Sync> ID = new Id<>(Identifier.of("statawakening", "sync"));
        public static final PacketCodec<RegistryByteBuf, Sync> CODEC = PacketCodec.of((p, b) -> {
            b.writeBoolean(p.data.unlocked());
            for (int i = 0; i < 5; i++) { b.writeDouble(p.data.max().get(i)); b.writeDouble(p.data.limit().get(i)); }
        }, b -> {
            boolean u = b.readBoolean();
            List<Double> m = new ArrayList<>(), l = new ArrayList<>();
            for (int i = 0; i < 5; i++) { m.add(b.readDouble()); l.add(b.readDouble()); }
            return new Sync(new StatData(u, m, l));
        });
        public Id<Sync> getId() { return ID; }
    }
    public record Limit(int stat, double value) implements CustomPayload {
        public static final Id<Limit> ID = new Id<>(Identifier.of("statawakening", "limit"));
        public static final PacketCodec<RegistryByteBuf, Limit> CODEC = PacketCodec.of(
            (p, b) -> { b.writeInt(p.stat); b.writeDouble(p.value); },
            b -> new Limit(b.readInt(), b.readDouble()));
        public Id<Limit> getId() { return ID; }
    }
}
