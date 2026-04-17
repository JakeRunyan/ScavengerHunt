package org.jtmonkeyboy.scavengerHunt.managers;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jtmonkeyboy.scavengerHunt.ui.ScoreboardManager;

import java.time.Duration;
import java.util.*;

public class GameManager {
    private final ScoreboardManager scoreboardManager;
    private final BossBarManager bossBarManager;
    private RoundManager roundManager;

    private int roundNum;
    private Map<UUID, PlayerGameData> playerMap;

    /**
     * Constructor
     */
    public GameManager() {
        playerMap = new HashMap<>();
        scoreboardManager = new ScoreboardManager();
        bossBarManager = new BossBarManager();
        roundNum = 1;

        this.roundManager = new RoundManager(this);
    }

    /**
     * startGame is responsible for starting the game and initializing data for all players on the server
     */
    public void startGame() {
        Collection<Player> playersList = (Collection<Player>) Bukkit.getOnlinePlayers();
        for (Player p : playersList) {
            // Add all players to the game and initialize their data
            playerMap.put(p.getUniqueId(), new PlayerGameData());

            // Display welcome title
            p.showTitle(Title.title(
                    Component.text("Welcome to the hunt", NamedTextColor.DARK_BLUE),
                    Component.text("Game starting shortly", NamedTextColor.BLUE),
                    Title.Times.times(Duration.ofMillis(300), Duration.ofSeconds(2), Duration.ofMillis(300))
            ));
        }

        // Start the first round
        roundManager.startRound();
    }

    /**
     * endGame is responsible for ending the game and clearing all data
     */
    public void endGame() {
            for (Map.Entry<UUID, PlayerGameData> entry : playerMap.entrySet()) {
                UUID id = entry.getKey();
                Player p = Bukkit.getPlayer(id);
                if (p == null) return;

                p.sendMessage(MiniMessage.miniMessage().deserialize("<aqua>Thanks for playing JT's scavenger hunt! The game has ended!<aqua>"));
                leaveGame(p);
            }

            roundManager.endRound();
    }

    /**
     * joinGame is responsible for handling a player joining the game
     * @param player
     */
    public void joinGame(Player player) {
        playerMap.put(player.getUniqueId(), new PlayerGameData());
        // Display welcome title
        player.showTitle(Title.title(
                Component.text("Welcome to the hunt", NamedTextColor.DARK_BLUE),
                Component.text("Get hunting you have already started!", NamedTextColor.BLUE),
                Title.Times.times(Duration.ofMillis(300), Duration.ofSeconds(2), Duration.ofMillis(300))
        ));
    }

    /**
     * leaveGame is responsible for handling a player leaving the game
     * @param player
     */
    public void leaveGame(Player player) {
        player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Better luck next time! - You have left the game<red>"));

        playerMap.remove(player.getUniqueId());
        bossBarManager.removeBar(player);
        scoreboardManager.clearSidebar(player);
    }

    /**
     * nextRound handles starting the next round for a player
     * @param player
     * @param data
     */
    public void nextRound(Player player, PlayerGameData data) {
        roundNum++;
        data.rollTargetItem();

        bossBarManager.removeBar(player);
        roundManager.startRound();
    }

    public Map<UUID, PlayerGameData> getPlayerMap() {
        return playerMap;
    }

    public ScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }

    public BossBarManager getBossBarManager() {
        return bossBarManager;
    }
}