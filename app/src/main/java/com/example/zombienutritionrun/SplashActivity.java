package com.example.zombienutritionrun;

import android.animation.ObjectAnimator;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

public class SplashActivity extends Activity {

    MediaPlayer mediaPlayer;
    ProgressBar loadingProgressBar;
    TextView loadingText;
    ImageView adventurerRun, zombieRun;

    Handler handler = new Handler();
    int progress = 0;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_splash);

        loadingProgressBar = findViewById(R.id.loadingProgressBar);
        loadingText = findViewById(R.id.loadingText);
        adventurerRun = findViewById(R.id.adventurerRun);
        zombieRun = findViewById(R.id.zombieRun);

        SharedPreferences sp = getSharedPreferences("settings", MODE_PRIVATE);
        boolean soundOn = sp.getBoolean("sound", true);

        if (soundOn) {
            mediaPlayer = MediaPlayer.create(this, R.raw.splash_audio);
            mediaPlayer.start();
        }

        startCharacterAnimation();
        startLoading();
    }

    private void startCharacterAnimation() {
        ObjectAnimator adventurerAnimator = ObjectAnimator.ofFloat(
                adventurerRun,
                "translationX",
                0f,
                260f
        );
        adventurerAnimator.setDuration(2500);
        adventurerAnimator.start();

        ObjectAnimator zombieAnimator = ObjectAnimator.ofFloat(
                zombieRun,
                "translationX",
                0f,
                240f
        );
        zombieAnimator.setDuration(2500);
        zombieAnimator.start();
    }

    private void startLoading() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                progress += 4;

                loadingProgressBar.setProgress(progress);
                loadingText.setText("Loading... " + progress + "%");

                if (progress < 100) {
                    handler.postDelayed(this, 100);
                } else {
                    goToMainMenu();
                }
            }
        }, 100);
    }

    private void goToMainMenu() {
        stopAudio();

        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void stopAudio() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }

            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAudio();
    }
}