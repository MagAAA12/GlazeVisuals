package com.example.visual;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean info = true;
    public boolean armor = true;
    public boolean potions = true;
    public boolean keys = true;
    public boolean jumpCircle = true;
    public boolean trail = true;
    public boolean hitParticles = true;
    public boolean chinaHat = true;
    public boolean crosshair = true;
    public int color = 0;

    public static final int[] COLORS = {0x8A5CFF, 0x3DB8FF, 0xFF4F8B, 0x4DFF88, 0xFFB02E, 0xFFFFFF};
    public static final String[] COLOR_NAMES = {"Фиолетовый", "Голубой", "Розовый", "Зелёный", "Оранжевый", "Белый"};

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance = new Config();

    public static Config get() {
        return instance;
    }

    public int rgb() {
        return COLORS[Math.floorMod(color, COLORS.length)];
    }

    public int argb() {
        return 0xFF000000 | rgb();
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("visual.json");
    }

    public static void load() {
        try {
            if (Files.exists(file())) {
                Config loaded = GSON.fromJson(Files.readString(file()), Config.class);
                if (loaded != null) instance = loaded;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[Visual] не удалось прочитать настройки: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(instance));
        } catch (IOException e) {
            System.err.println("[Visual] не удалось сохранить настройки: " + e.getMessage());
        }
    }
}
