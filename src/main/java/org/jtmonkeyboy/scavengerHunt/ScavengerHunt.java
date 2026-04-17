package org.jtmonkeyboy.scavengerHunt;

import org.bukkit.plugin.java.JavaPlugin;
import org.jtmonkeyboy.scavengerHunt.commands.ScavengerCmd;
import org.jtmonkeyboy.scavengerHunt.managers.ConfigManager;


public final class ScavengerHunt extends JavaPlugin {
    private ConfigManager configManager;
    private static ScavengerHunt plugin;

    @Override
    public void onEnable() {
        plugin = this;
        // Create the ConfigManager and load the config
    	getLogger().info("ScavengerHunt has been enabled!");
        configManager = new ConfigManager();
        configManager.load();

    	getCommand("scav").setExecutor(new ScavengerCmd());
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    /**
     * getPlugin allows other classes to access the main plugin instance
     * @return
     */
    public static ScavengerHunt getPlugin() {
        return plugin;
    }

    /**
     * getConfigManager allows other classes to access the config manager instance
     * @return
     */
    public ConfigManager getConfigManager() {
        return configManager;
    }
}
