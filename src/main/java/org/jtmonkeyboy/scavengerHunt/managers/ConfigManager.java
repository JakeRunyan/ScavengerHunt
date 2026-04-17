package org.jtmonkeyboy.scavengerHunt.managers;

import org.bukkit.Material;
import org.jtmonkeyboy.scavengerHunt.ScavengerHunt;

import java.util.ArrayList;
import java.util.List;

public class ConfigManager {
    private final ScavengerHunt plugin;

    private int roundDurationSeconds;
    private int totalLives;
    private List<Material> itemPool = new ArrayList<>();

    /**
     * Constructor
     */
    public ConfigManager() {
        this.plugin = ScavengerHunt.getPlugin();
    }

    /**
     * load is responsible for loading the config values
     */
    public void load() {
        plugin.saveDefaultConfig();

        roundDurationSeconds = plugin.getConfig().getInt("round-duration-seconds", 120);
        totalLives = plugin.getConfig().getInt("lives", 1);
        itemPool = loadItemPool();
    }

    /**
     * loadItemPool is responsible for loading the item pool from the config and validating it
     * @return
     */
    private List<Material> loadItemPool() {
        List<String> configured = plugin.getConfig().getStringList("item-pool");
        List<Material> loaded = new ArrayList<>();

        for (String entry : configured) {
            String normalized = entry.trim().toUpperCase();

            try {
                Material material = Material.valueOf(normalized);
                if (!material.isItem() || material == Material.AIR) {
                    plugin.getLogger().warning("Skipping invalid scavenger item: " + normalized);
                    continue;
                }

                loaded.add(material);
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("Unknown material in config: " + normalized);
            }
        }

        if (loaded.isEmpty()) {
            plugin.getLogger().warning("No valid materials found in item-pool. Using fallback items.");
            loaded.add(Material.DIRT);
            loaded.add(Material.COBBLESTONE);
            loaded.add(Material.APPLE);
        }

        return loaded;
    }

    public int getRoundTime() {
        return roundDurationSeconds;
    }

    public int getTotalLives() {
        return totalLives;
    }

    public List<Material> getItemPool() {
        return itemPool;
    }
}