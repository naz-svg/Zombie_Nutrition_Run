package com.example.zombienutritionrun;

public class PlayerProfile {

    public String playerId;
    public String name;

    public int highscore;

    public int healthyFood;
    public int junkFood;

    public int accuracy;

    public PlayerProfile() {
    }

    public PlayerProfile(String playerId, String name) {

        this.playerId = playerId;
        this.name = name;

        highscore = 0;

        healthyFood = 0;
        junkFood = 0;

        accuracy = 0;
    }
}