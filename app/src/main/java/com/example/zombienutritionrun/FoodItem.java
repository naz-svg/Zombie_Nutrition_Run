package com.example.zombienutritionrun;

public class FoodItem {

    public int lane;
    public float y;

    public String category;
    public String icon;

    public boolean junk;

    public int scoreValue;

    public FoodItem(int lane,
                    float y,
                    String category,
                    String icon,
                    boolean junk) {

        this.lane = lane;
        this.y = y;
        this.category = category;
        this.icon = icon;
        this.junk = junk;

        if(junk){
            scoreValue = -10;
        }else{
            scoreValue = 10;
        }
    }
}