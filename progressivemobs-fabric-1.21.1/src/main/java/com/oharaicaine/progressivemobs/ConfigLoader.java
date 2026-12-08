package com.oharaicaine.progressivemobs;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * config/progressivemobs.json. "advancements" maps advancement id -> scale (0.1-10.0); every listed advancement
 * a player has completed adds its scale to that player's tier. Remove an entry to disable it.
 */
public final class ConfigLoader {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static double checkRange = 128.0;
    private static Map<ResourceLocation, Double> advancements = new LinkedHashMap<>();

    public static double checkRange() { return checkRange; }
    public static Map<ResourceLocation, Double> advancements() { return advancements; }

    private static Map<String, Double> defaults() {
        Map<String, Double> m = new LinkedHashMap<>();
        m.put("minecraft:story/smelt_iron", 1.0);        // acquireIron
        m.put("minecraft:story/mine_diamond", 1.0);      // diamonds
        m.put("minecraft:story/enchant_item", 0.5);      // enchantments
        m.put("minecraft:story/enter_the_nether", 1.0);  // portal
        m.put("minecraft:end/kill_dragon", 1.0);         // theEnd2
        m.put("progressivemobs:kill_wither", 1.5);       // killWither
        m.put("minecraft:adventure/overkill", 2.0);      // overkill
        return m;
    }

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("progressivemobs.json");
        JsonObject root = new JsonObject();
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file)) {
                JsonObject read = GSON.fromJson(r, JsonObject.class);
                if (read != null) root = read;
            } catch (Exception e) {
                ProgressiveMobs.LOGGER.error("Could not read {}, using defaults", file, e);
            }
        }
        boolean dirty = false;
        if (!root.has("checkRange")) { root.addProperty("checkRange", 128.0); dirty = true; }
        if (!root.has("advancements")) {
            JsonObject adv = new JsonObject();
            defaults().forEach(adv::addProperty);
            root.add("advancements", adv);
            dirty = true;
        }

        checkRange = Math.max(1.0, Math.min(1024.0, root.get("checkRange").getAsDouble()));
        Map<ResourceLocation, Double> map = new LinkedHashMap<>();
        for (var e : root.getAsJsonObject("advancements").entrySet()) {
            try {
                double scale = Math.max(0.1, Math.min(10.0, e.getValue().getAsDouble()));
                map.put(ResourceLocation.parse(e.getKey()), scale);
            } catch (Exception ex) {
                ProgressiveMobs.LOGGER.warn("Ignoring bad advancement entry '{}'", e.getKey());
            }
        }
        advancements = map;

        if (dirty) {
            try (Writer w = Files.newBufferedWriter(file)) {
                GSON.toJson(root, w);
            } catch (IOException e) {
                ProgressiveMobs.LOGGER.error("Could not write {}", file, e);
            }
        }
    }

    private ConfigLoader() {}
}
