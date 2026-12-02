package com.example.zombienutritionrun;

import java.util.Random;

public class GameManager {

    public int healthy = 0;
    public int junk = 0;

    private String[] missions = {
            "Protein",
            "Vegetables",
            "Fruits",
            "Dairy",
            "Grains"
    };

    public String currentMission;

    public int score = 0;
    public int coins = 0;

    public int health = 100;

    // 100 = zombie far, 50 = zombie appears, 0 = zombie catches player
    public int zombie = 100;

    public int obstaclesHit = 0;
    public int totalPickup = 0;

    Random random = new Random();

    public GameManager() {
        currentMission = missions[random.nextInt(missions.length)];
    }

    public void collectHealthyFood() {
        score += 10;
        coins += 2;

        healthy++;
        totalPickup++;



        if (zombie > 100) {
            zombie = 100;
        }
    }

    public void collectWrongFood() {
        health -= 10;

        junk++;
        totalPickup++;

        zombie -= 15;

        if (health < 0) {
            health = 0;
        }

        if (zombie < 0) {
            zombie = 0;
        }
    }

    public void hitObstacle() {
        health -= 20;
        obstaclesHit++;

        zombie -= 20;

        if (health < 0) {
            health = 0;
        }

        if (zombie < 0) {
            zombie = 0;
        }
    }

    public boolean isGameOver() {
        return health <= 0 || zombie <= 0;
    }

    public int accuracy() {
        if (totalPickup == 0) {
            return 0;
        }

        return (healthy * 100) / totalPickup;
    }

    public void generateNewMission() {
        currentMission = missions[random.nextInt(missions.length)];
    }

    public int getHealthy() {
        return healthy;
    }

    public int getJunk() {
        return junk;
    }

    public int getObstacleHits() {
        return obstaclesHit;
    }

    public void hit() {
        hitObstacle();
    }

    public void correct() {
        collectHealthyFood();

        if (healthy % 5 == 0) {
            generateNewMission();
        }
    }

    public void wrong() {
        collectWrongFood();
    }

    public boolean over() {
        return isGameOver();
    }

    public void collectWrongHealthyFood() {

        totalPickup++;

        zombie -= 10;

        if (zombie < 0) {
            zombie = 0;
        }
    }
}