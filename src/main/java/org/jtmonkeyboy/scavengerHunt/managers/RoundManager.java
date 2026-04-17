package org.jtmonkeyboy.scavengerHunt.managers;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.jtmonkeyboy.scavengerHunt.ScavengerHunt;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

public class RoundManager {
    private final GameManager gameManager;
    private final BossBarManager bossBarManager;

    private BukkitTask roundTask;
    private BukkitTask countdownTask;

    private int remainingSeconds;
    private int countdown;

    public RoundManager(GameManager gameManager) {
        this.gameManager = gameManager;
        bossBarManager = gameManager.getBossBarManager();
    }

    public void startRound() {
        roundTask = null;
        countdownTask = null;
        countdown = 3;
        remainingSeconds = ScavengerHunt.getPlugin().getConfigManager().getRoundTime();

        startRoundTimer();
    }

    private void startRoundTimer() {
        long delay = 40L;

        countdownTask = Bukkit.getScheduler().runTaskTimer(ScavengerHunt.getPlugin(), () -> {
            if (countdown <= 0) {
                // Get playing players
                gameManager.getPlayerMap().forEach((id, data) -> {
                    Player p = Bukkit.getPlayer(id);
                    if (p == null) return;

                    // Display a countdown title
                    p.showTitle(Title.title(
                            Component.text("Your item is:", NamedTextColor.DARK_BLUE),
                            Component.text("" + data.getTargetItem(), NamedTextColor.BLUE),
                            Title.Times.times(Duration.ofMillis(100), Duration.ofSeconds(1), Duration.ofMillis(100))
                    ));
                });

                countdownTask.cancel();
                return;
            }

            // Get playing players
            gameManager.getPlayerMap().forEach((id, data) -> {
                Player p = Bukkit.getPlayer(id);
                if (p == null) return;

                // Display a countdown title
                p.showTitle(Title.title(
                        Component.text("Game is starting", NamedTextColor.DARK_AQUA),
                        Component.text("in " + countdown, NamedTextColor.AQUA),
                        Title.Times.times(Duration.ofMillis(100), Duration.ofSeconds(1), Duration.ofMillis(100))
                ));
            });

            countdown--;
        }, delay, 20L);

        // Create boss bar and start timer task
        bossBarManager.createBars("Timer", gameManager.getPlayerMap());
        roundTask = Bukkit.getScheduler().runTaskTimer(ScavengerHunt.getPlugin(), () -> {

            // Update player boss bars and scoreboards
            bossBarManager.updateBar(remainingSeconds);
            gameManager.getScoreboardManager().updateAllSidebars(gameManager.getPlayerMap());

            // When timer is done
            if (remainingSeconds <= 0) {
                roundTask.cancel();
                endRound();
                return;
            }

            ScavengerHunt.getPlugin().getLogger().info("Hunt task is running!");
            remainingSeconds--;

        }, 80L + delay, 20L);
    }

    public void endRound() {
        ScavengerHunt.getPlugin().getLogger().info("Task ended!");
        if (roundTask != null) {
            roundTask.cancel();
            roundTask = null;
        }


        gameManager.getPlayerMap().forEach((id, data) -> {
            Player p = Bukkit.getPlayer(id);
            if (p == null) return;

            // If player has item in either hand, move to the next round
            if (p.getInventory().getItemInMainHand().getType() == data.getTargetItem() ||
                    p.getInventory().getItemInOffHand().getType() == data.getTargetItem()) {
                // Display message
                p.sendMessage("Nice cock... I mean job!");
                p.showTitle(Title.title(
                        Component.text("Good job!", NamedTextColor.GOLD),
                        Component.text("Moving onto the next round...", NamedTextColor.YELLOW),
                        Title.Times.times(Duration.ofMillis(300), Duration.ofSeconds(2), Duration.ofMillis(300))
                ));

                // Send player to the next round and adjust score
                data.addScore(1);
                gameManager.nextRound(p, data);

            } else { // If player doesn't have item, explode and remove life.
                p.sendMessage(MiniMessage.miniMessage().deserialize("<red>You didn't find the item! Die!!!!<red>"));

                data.loseLife();
                // If player has no lives left, remove them from the game and send message.
                if (data.getLives() <= 0)
                    gameManager.leaveGame(p);

                p.getWorld().createExplosion(p.getLocation(), 10F, false, false);
            }
        });
    }
}
