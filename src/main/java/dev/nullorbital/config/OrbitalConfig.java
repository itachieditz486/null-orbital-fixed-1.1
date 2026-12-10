package dev.nullorbital.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class OrbitalConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nullorbital.json");
    private static OrbitalConfig INSTANCE = defaults();

    public int spawnCount = 10;
    public double commanderChance = 50.0;
    public double specialChance = 30.0;
    public double jamatopChance = 20.0;
    public boolean breakPortalAfterSpawn = true;
    public boolean singleUse = true;
    public int maxUseRange = 48;
    /** Optional VexBot shared-kit code for ordinary Null soldiers. Empty means VexBot default. */
    public String soldierKit = "";
    /** Optional VexBot shared-kit codes; empty strings preserve VexBot defaults. */
    public String commanderKit = "";
    public String specialKit = "";
    public String spokeKit = "";
    public String leader = "jamatop";
    public boolean joinTeam = false;
    public String team = "";

    private static OrbitalConfig defaults() { return new OrbitalConfig(); }

    public static synchronized OrbitalConfig get() { return INSTANCE; }

    public static synchronized void load() throws IOException {
        if (Files.notExists(FILE)) {
            INSTANCE = defaults();
            save();
            return;
        }
        try (var reader = Files.newBufferedReader(FILE)) {
            OrbitalConfig loaded = GSON.fromJson(reader, OrbitalConfig.class);
            INSTANCE = loaded == null ? defaults() : loaded;
        }
        INSTANCE.validate();
    }

    public static synchronized void save() throws IOException {
        INSTANCE.validate();
        Files.createDirectories(FILE.getParent());
        try (var writer = Files.newBufferedWriter(FILE)) { GSON.toJson(INSTANCE, writer); }
    }

    private void validate() {
        spawnCount = clamp(spawnCount, 1, 50);
        maxUseRange = clamp(maxUseRange, 4, 128);
        commanderChance = clamp(commanderChance, 0, 100);
        specialChance = clamp(specialChance, 0, 100);
        jamatopChance = clamp(jamatopChance, 0, 100);
        soldierKit = safe(soldierKit);
        commanderKit = safe(commanderKit);
        specialKit = safe(specialKit);
        spokeKit = safe(spokeKit);
        team = safe(team);
        leader = "spoke".equalsIgnoreCase(leader) ? "spoke" : "jamatop";
    }

    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }
    private static double clamp(double value, double min, double max) {
        if (!Double.isFinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }
    private static String safe(String value) { return value == null ? "" : value.trim(); }
}
