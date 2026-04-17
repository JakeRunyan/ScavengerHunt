package org.jtmonkeyboy.scavengerHunt.managers;

import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.jtmonkeyboy.scavengerHunt.ScavengerHunt;

import java.util.Map;
import java.util.UUID;

public class BossBarManager {

    private BossBar bossBar;

    /**
     * Constructor
     */
    public BossBarManager() {
        bossBar = null;
    }

    /**
     * createBars is responsible for creating the boss bars
     * @param title
     * @param playerMap
     */
    public void createBars(String title, Map<UUID, PlayerGameData> playerMap) {
        removeBars();

        bossBar = Bukkit.createBossBar(title, BarColor.WHITE, BarStyle.SOLID);


        for(Map.Entry<UUID, PlayerGameData> entry : playerMap.entrySet()) {
            UUID id = entry.getKey();
            Player p = Bukkit.getPlayer(id);

            bossBar.addPlayer(p);
        }

        bossBar.setVisible(true);
    }

    /**
     * updateBar updates the boss bar with the remaining time
     * @param progress
     */
    public void updateBar(double progress) {
        if (bossBar == null) return;
        int totalTime = ScavengerHunt.getPlugin().getConfigManager().getRoundTime();

        bossBar.setTitle("Timer: " + (int) progress + " Seconds");

        progress = progress / totalTime;
        bossBar.setProgress(progress);
    }

    /**
     * removeBars is responsible for removing the boss bar and cleaning for everyone!
     */
    public void removeBars() {
        if (bossBar == null) return;

        bossBar.removeAll();
        bossBar.setVisible(false);
        bossBar = null;
    }

    /**
     * removeBar is responsible for cleaning up the boss bar for a player
     */
    public void removeBar(Player player) {
        if (bossBar == null) return;

        bossBar.removePlayer(player);
    }
}