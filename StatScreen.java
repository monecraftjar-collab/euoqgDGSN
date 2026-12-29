package com.statawakening;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class StatScreen extends Screen {
    private static final String[] NAMES = {"strength", "jump", "food", "speed", "resist"};

    public StatScreen() { super(Text.translatable("screen.statawakening.title")); }

    @Override
    protected void init() {
        if (!StatClient.data.unlocked()) return;
        for (int i = 0; i < 5; i++) addDrawableChild(new StatSlider(i, width / 2 - 110, 35 + i * 25));
    }
    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        Text head = StatClient.data.unlocked() ? title : Text.translatable("screen.statawakening.locked");
        ctx.drawCenteredTextWithShadow(textRenderer, head, width / 2, 15, 0xFFFFFF);
    }
    @Override
    public boolean shouldPause() { return false; }

    private static class StatSlider extends SliderWidget {
        private final int stat;
        private final double max;
        StatSlider(int stat, int x, int y) {
            super(x, y, 220, 20, Text.empty(), 0);
            this.stat = stat;
            this.max = StatClient.data.max().get(stat);
            this.value = max > 0 ? StatClient.data.active(stat) / max : 0;
            updateMessage();
        }
        @Override
        protected void updateMessage() {
            setMessage(Text.translatable("stat.statawakening." + NAMES[stat])
                .append(String.format(": %.2f / %.2f", value * max, max)));
        }
        @Override
        protected void applyValue() {
            ClientPlayNetworking.send(new Payloads.Limit(stat, value >= 0.999 ? -1 : value * max));
        }
    }
}
