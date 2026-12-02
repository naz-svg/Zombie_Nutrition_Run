package com.example.zombienutritionrun;

public class Player {
    public int lane = 1;

    public boolean jumping = false;
    public boolean ducking = false;
    public String character = "adventurer";

    public float jumpOffset = 0;
    private float jumpVelocity = 0;
    private final float gravity = 2.8f;

    public long actionStartTime = 0;

    public void left() {
        if (lane > 0) lane--;
    }

    public void right() {
        if (lane < 2) lane++;
    }

    public void jump() {
        if (!jumping && !ducking) {
            jumping = true;
            jumpVelocity = -38f;
        }
    }

    public void duck() {
        if (!jumping && !ducking) {
            ducking = true;
            actionStartTime = System.currentTimeMillis();
        }
    }

    public void updateAction() {
        if (jumping) {
            jumpOffset += jumpVelocity;
            jumpVelocity += gravity;

            if (jumpOffset >= 0) {
                jumpOffset = 0;
                jumping = false;
                jumpVelocity = 0;
            }
        }

        if (ducking && System.currentTimeMillis() - actionStartTime > 650) {
            ducking = false;
        }
    }
}