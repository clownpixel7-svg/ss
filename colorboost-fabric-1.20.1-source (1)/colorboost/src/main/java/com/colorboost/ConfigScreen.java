package com.colorboost;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.Locale;
import java.util.function.DoubleConsumer;

public class ConfigScreen extends Screen {
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Text.literal("Color Boost"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int w = 200;
        int x = this.width / 2 - w / 2;
        int y = this.height / 2 - 70;
        int step = 24;

        this.addDrawableChild(ButtonWidget.builder(toggleText(), b -> {
            Config.enabled = !Config.enabled;
            b.setMessage(toggleText());
        }).dimensions(x, y, w, 20).build());

        this.addDrawableChild(new ValueSlider(x, y + step, w, 20, "Saturation",
                Config.SAT_MIN, Config.SAT_MAX, Config.saturation, v -> Config.saturation = v));
        this.addDrawableChild(new ValueSlider(x, y + step * 2, w, 20, "Contrast",
                Config.CON_MIN, Config.CON_MAX, Config.contrast, v -> Config.contrast = v));
        this.addDrawableChild(new ValueSlider(x, y + step * 3, w, 20, "Brightness",
                Config.BRI_MIN, Config.BRI_MAX, Config.brightness, v -> Config.brightness = v));
        this.addDrawableChild(new ValueSlider(x, y + step * 4, w, 20, "Hue",
                Config.HUE_MIN, Config.HUE_MAX, Config.hue, v -> Config.hue = v));

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), b -> {
            Config.reset();
            this.client.setScreen(new ConfigScreen(parent));
        }).dimensions(x, y + step * 5 + 6, w / 2 - 2, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> this.close())
                .dimensions(x + w / 2 + 2, y + step * 5 + 6, w / 2 - 2, 20).build());
    }

    private Text toggleText() {
        return Text.literal("Color Boost: " + (Config.enabled ? "ON" : "OFF"));
    }

    @Override
    public void renderBackground(DrawContext context) {
        // no dark overlay, so you can see the effect live
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 95, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }

    @Override
    public void removed() {
        Config.save();
    }

    private static class ValueSlider extends SliderWidget {
        private final String label;
        private final double min, max;
        private final DoubleConsumer setter;

        ValueSlider(int x, int y, int w, int h, String label, double min, double max,
                    double current, DoubleConsumer setter) {
            super(x, y, w, h, Text.empty(), (current - min) / (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.setter = setter;
            updateMessage();
        }

        private double real() {
            return min + (max - min) * this.value;
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(label + ": " + String.format(Locale.ROOT, "%.2f", real())));
        }

        @Override
        protected void applyValue() {
            setter.accept(real());
        }
    }
}
