package org.jtmonkeyboy.scavengerHunt.managers;

import org.bukkit.Material;
import org.jtmonkeyboy.scavengerHunt.ScavengerHunt;

import java.util.Random;

public class PlayerGameData {
    private int score;
    private int lives;
    private Material targetItem;

    /**
     * Constructor for a player's game data
     */
    public PlayerGameData() {
        score = 0;
        lives = ScavengerHunt.getPlugin().getConfigManager().getTotalLives();

        rollTargetItem();
    }

    public int getScore() {
        return score;
    }

    public void addScore(int points) {
        this.score += points;
    }

    public int getLives() {
        return lives;
    }

    public void loseLife() {
        if (lives > 0) {
            lives--;
        }
    }

    public Material getTargetItem() {
        return targetItem;
    }

    public void rollTargetItem() {
        Random rand = new Random();
        int index = rand.nextInt(ScavengerHunt.getPlugin().getConfigManager().getItemPool().size());
        targetItem = ScavengerHunt.getPlugin().getConfigManager().getItemPool().get(index);
    }
}
