package org.jtmonkeyboy.scavengerHunt.ui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.jtmonkeyboy.scavengerHunt.managers.PlayerGameData;

import java.util.Map;
import java.util.UUID;

public class ScoreboardManager {

    /**
     * updateAllSidebars sends all players to updatePlayerSidebar to update their sidebars
     * @param playerMap
     */
    public void updateAllSidebars(Map<UUID, PlayerGameData> playerMap) {
        for (Map.Entry<UUID, PlayerGameData> entry : playerMap.entrySet()) {
            UUID id = entry.getKey();
            Player p = Bukkit.getPlayer(id);
            PlayerGameData data = entry.getValue();

            updatePlayerSidebar(p, data.getTargetItem(), data.getScore(), data.getLives());
        }
    }

    /**
     * updatePlayerSidebar updates the sidebar for a specific player
     * @param player
     * @param mat
     * @param round
     * @param lifeCount
     */
    public void updatePlayerSidebar(Player player, Material mat, int round, int lifeCount) {
        if (player == null) return;

        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective objective = board.registerNewObjective("scavenger", "dummy", "§6§lScavenger Hunt");
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        objective.getScore("§7----------------").setScore(5);
        objective.getScore("§eRound: §f" + round).setScore(4);
        objective.getScore("§aLives: §f" + lifeCount).setScore(3);
        objective.getScore("§dItem: §f" + formatMaterial(mat)).setScore(2);
        objective.getScore("§8----------------").setScore(1);

        player.setScoreboard(board);
    }

    /**
     * clearSidebar cleans the sidebar for a specific player
     * @param player
     */
    public void clearSidebar(Player player) {
        if (player == null) return;

        player.getScoreboard().clearSlot(DisplaySlot.SIDEBAR);
    }

    /**
     * formatMaterial formats a Material enum into a more readable string
     * @param material
     * @return
     */
    private String formatMaterial(Material material) {
        if (material == null) return "None";

        String raw = material.name().toLowerCase().replace("_", " ");
        String[] parts = raw.split(" ");
        StringBuilder builder = new StringBuilder();

        for (String part : parts) {
            if (part.isEmpty()) continue;

            builder.append(Character.toUpperCase(part.charAt(0)))
                    .append(part.substring(1)).append(" ");
        }

        return builder.toString().trim();
    }
}