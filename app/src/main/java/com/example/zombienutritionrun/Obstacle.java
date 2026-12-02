package com.example.zombienutritionrun;

public class Obstacle {

    public int lane;
    public float y;
    public int damage;
    public String type;

    public Obstacle(int lane, float y, String type) {
        this.lane = lane;
        this.y = y;
        this.type = type;
        damage = 20;
    }
}