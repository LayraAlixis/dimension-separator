package fr.layraalixis.dimensionseparator;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class DimensionSeparatorConfig {

    private static final Logger LOGGER = LogManager.getLogger("DimensionSeparator");

    public static class DimConfig {
        String mode = "blacklist";  // "blacklist" or "whitelist"
        int bypassLevel = -1;       // -1 for no bypass
        Set<String> namespaces = new HashSet<>();
        Set<String> blacklistedIds = new HashSet<>();
        Set<String> whitelistedIds = new HashSet<>();
        boolean features, mobs, loot, items, structures;
    }

    private static volatile Map<String, DimConfig> DIMENSIONS = new HashMap<>();

    private static final Path CONFIG_PATH = Paths.get("config/dimensionseparator.json");

    public static void load() {
        try {
            if (!Files.exists(CONFIG_PATH)) createDefault();

            JsonObject json = JsonParser.parseString(Files.readString(CONFIG_PATH)).getAsJsonObject();
            JsonObject dims = json.getAsJsonObject("dimensions");

            Map<String, DimConfig> newDimensions = new HashMap<>();

            for (String key : dims.keySet()) {
                JsonObject d = dims.getAsJsonObject(key);
                DimConfig cfg = new DimConfig();

                cfg.mode = d.has("mode") ? d.get("mode").getAsString() : "blacklist";

                cfg.bypassLevel = d.has("bypassLevel") ? d.get("bypassLevel").getAsInt() : -1;

                if (d.has("namespaces"))
                    for (JsonElement e : d.getAsJsonArray("namespaces"))
                        cfg.namespaces.add(e.getAsString());

                if (d.has("blacklistedIds"))
                    for (JsonElement e : d.getAsJsonArray("blacklistedIds"))
                        cfg.blacklistedIds.add(e.getAsString());

                if (d.has("whitelistedIds"))
                    for (JsonElement e : d.getAsJsonArray("whitelistedIds"))
                        cfg.whitelistedIds.add(e.getAsString());

                cfg.features = d.get("features").getAsBoolean();
                cfg.mobs     = d.get("mobs").getAsBoolean();
                cfg.loot     = d.get("loot").getAsBoolean();
                cfg.items    = d.get("items").getAsBoolean();
                cfg.structures    = d.get("structures").getAsBoolean();

                newDimensions.put(key, cfg);
            }

            DIMENSIONS = newDimensions;
            LOGGER.info("Config chargée : {} dimension(s) configurée(s)", DIMENSIONS.size());

        } catch (JsonParseException e) {
            LOGGER.error("Le fichier de config est invalide (JSON malformé) : {}", CONFIG_PATH, e);
        } catch (Exception e) {
            LOGGER.error("Erreur lors du chargement de la config : {}", CONFIG_PATH, e);
        }
    }

    private static void createDefault() throws Exception {
        Files.createDirectories(CONFIG_PATH.getParent());

        String defaultJson = """
        {
                    "dimensions": {
                        "minecraft:overworld": {
                            "mode": "blacklist",
                            "bypassLevel": 2,
                            "namespaces": ["ars_nouveau", "iceandfire"],
                            "blacklistedIds": ["minecraft:zombie"],
                            "whitelistedIds": [],
                            "features": true,
                            "mobs": true,
                            "loot": true,
                            "items": true,
                            "structures": true
                        }
                    }
                }
        """;

        Files.writeString(CONFIG_PATH, defaultJson);
        LOGGER.info("Fichier de config par défaut créé : {}", CONFIG_PATH);
    }

    public static int getBypassLevel(ResourceKey<Level> dim) {
        DimConfig cfg = DIMENSIONS.get(dim.location().toString());
        if (cfg == null) return -1;
        return cfg.bypassLevel;
    }

    public static boolean shouldBlock(ResourceKey<Level> dim, String namespace, String id, String type) {

        DimConfig cfg = DIMENSIONS.get(dim.location().toString());
        if (cfg == null) return false;

        // Category Check
        boolean categoryEnabled = switch (type) {
            case "features" -> cfg.features;
            case "mobs"     -> cfg.mobs;
            case "loot"     -> cfg.loot;
            case "items"    -> cfg.items;
            case "structures"-> cfg.structures;
            default         -> false;
        };
        if (!categoryEnabled) {
            return false;
        }

        // Exact IDs always take precedence
        if (cfg.blacklistedIds.contains(id)) {
            return true;
        }
        if (cfg.whitelistedIds.contains(id)) {
            return false;
        }

        // Next, we apply the mode's logic to the namespaces
        return switch (cfg.mode) {
            case "whitelist" -> !cfg.namespaces.contains(namespace);
            default          -> cfg.namespaces.contains(namespace); // blacklist
        };
    }
}