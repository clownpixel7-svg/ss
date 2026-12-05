package com.colorboost;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    public static boolean enabled = true;
    public static double saturation = 1.0;  // 0 = grayscale, 1 = normal
    public static double contrast = 1.0;    // 1 = normal
    public static double brightness = 0.0;  // 0 = normal
    public static double hue = 0.0;         // degrees

    public static final double SAT_MIN = 0.0, SAT_MAX = 3.0;
    public static final double CON_MIN = 0.5, CON_MAX = 1.5;
    public static final double BRI_MIN = -0.3, BRI_MAX = 0.3;
    public static final double HUE_MIN = -180.0, HUE_MAX = 180.0;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static class Data {
        boolean enabled = true;
        double saturation = 1.0, contrast = 1.0, brightness = 0.0, hue = 0.0;
    }

    private Config() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("colorboost.json");
    }

    public static boolean isNeutral() {
        return saturation == 1.0 && contrast == 1.0 && brightness == 0.0 && hue == 0.0;
    }

    public static void reset() {
        saturation = 1.0;
        contrast = 1.0;
        brightness = 0.0;
        hue = 0.0;
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    public static void load() {
        try {
            Path f = file();
            if (!Files.exists(f)) return;
            Data d = GSON.fromJson(Files.readString(f), Data.class);
            if (d == null) return;
            enabled = d.enabled;
            saturation = clamp(d.saturation, SAT_MIN, SAT_MAX);
            contrast = clamp(d.contrast, CON_MIN, CON_MAX);
            brightness = clamp(d.brightness, BRI_MIN, BRI_MAX);
            hue = clamp(d.hue, HUE_MIN, HUE_MAX);
        } catch (Exception e) {
            System.err.println("[ColorBoost] Could not read config: " + e);
        }
    }

    public static void save() {
        try {
            Data d = new Data();
            d.enabled = enabled;
            d.saturation = saturation;
            d.contrast = contrast;
            d.brightness = brightness;
            d.hue = hue;
            Files.writeString(file(), GSON.toJson(d));
        } catch (IOException e) {
            System.err.println("[ColorBoost] Could not save config: " + e);
        }
    }
}
