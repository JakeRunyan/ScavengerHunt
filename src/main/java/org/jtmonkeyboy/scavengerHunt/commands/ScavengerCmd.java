package org.jtmonkeyboy.scavengerHunt.commands;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jtmonkeyboy.scavengerHunt.ScavengerHunt;
import org.jtmonkeyboy.scavengerHunt.managers.GameManager;

public class ScavengerCmd implements CommandExecutor {
    private GameManager gameManager;
    private final ScavengerHunt plugin;

    /**
     * Constructor
     */
    public ScavengerCmd() {
        this.plugin = ScavengerHunt.getPlugin();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        // Checks
        if (!(sender instanceof Player player)) return false;
        if (args.length != 1) {
            player.sendMessage("Usage: /scav <start|stop|join|leave>");
            return false;
        }

        // What command is being executed?
        switch (args[0].toLowerCase()) {
            case "start" -> { // /scav start
                gameManager = new GameManager();

                gameManager.startGame();
                break;
            }
            case "stop" -> { // /scav stop
                gameManager.endGame();

                gameManager = null;
                break;
            }
            case "join" -> { // /scav join
                // TODO: Implement player joining logic here (e.g., add player to game, initialize player data, etc.)
                try {
                    gameManager.joinGame(player);
                } catch (NullPointerException e) {
                    sender.sendMessage(MiniMessage.miniMessage().deserialize("<red>No game is currently running<red>"));
                }
                break;
            }
            case "leave" -> { // /scav leave
                try {
                    gameManager.leaveGame(player);
                } catch (NullPointerException e) {
                    sender.sendMessage(MiniMessage.miniMessage().deserialize("<red>No game is currently running<red>"));
                }
                break;
            }
            default -> {
                player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Unknown subcommand. Usage: /scavenger <start|stop|join|leave><red>"));
                return false;
            }
        }

        return true;
    }
}
