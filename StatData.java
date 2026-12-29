package com.statawakening;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;

public record StatData(boolean unlocked, List<Double> max, List<Double> limit) {
    public static final Codec<StatData> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.BOOL.fieldOf("unlocked").forGetter(StatData::unlocked),
        Codec.DOUBLE.listOf().fieldOf("max").forGetter(StatData::max),
        Codec.DOUBLE.listOf().fieldOf("limit").forGetter(StatData::limit)
    ).apply(i, StatData::new));

    public static StatData empty() {
        return new StatData(false, List.of(0d,0d,0d,0d,0d), List.of(-1d,-1d,-1d,-1d,-1d));
    }
    public double active(int s) {
        double l = limit.get(s);
        return l < 0 ? max.get(s) : Math.min(l, max.get(s));
    }
    public StatData add(int s, double v) {
        List<Double> m = new ArrayList<>(max);
        m.set(s, m.get(s) + v);
        return new StatData(unlocked, List.copyOf(m), limit);
    }
    public StatData withLimit(int s, double v) {
        List<Double> l = new ArrayList<>(limit);
        l.set(s, v);
        return new StatData(unlocked, max, List.copyOf(l));
    }
}
