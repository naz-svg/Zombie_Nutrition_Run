package com.example.zombienutritionrun;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class GameOverActivity extends Activity {

    int score, healthy, junk, accuracy;
    MediaPlayer gameOverMusic;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_game_over);

        score = getIntent().getIntExtra("score", 0);
        healthy = getIntent().getIntExtra("healthy", 0);
        junk = getIntent().getIntExtra("junk", 0);
        accuracy = getIntent().getIntExtra("accuracy", 0);

        ((TextView) findViewById(R.id.txtScore))
                .setText("Score: " + score);

        // Main game over audio jika sound ON
        SharedPreferences sp = getSharedPreferences("settings", MODE_PRIVATE);
        boolean soundOn = sp.getBoolean("sound", true);

        if (soundOn) {
            gameOverMusic = MediaPlayer.create(this, R.raw.game_over_audio);
            gameOverMusic.start();
        }

        ((Button) findViewById(R.id.btnRetry)).setOnClickListener(v -> {
            stopAudio();
            startActivity(new Intent(this, GameActivity.class));
            finish();
        });

        ((Button) findViewById(R.id.btnHome)).setOnClickListener(v -> {
            stopAudio();

            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();
        });

        ((Button) findViewById(R.id.btnResult)).setOnClickListener(v -> {
            stopAudio();

            Intent i = new Intent(this, ResultActivity.class);
            i.putExtra("score", score);
            i.putExtra("healthy", healthy);
            i.putExtra("junk", junk);
            i.putExtra("accuracy", accuracy);

            startActivity(i);
        });
    }

    private void stopAudio() {
        if (gameOverMusic != null) {
            if (gameOverMusic.isPlaying()) {
                gameOverMusic.stop();
            }
            gameOverMusic.release();
            gameOverMusic = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAudio();
    }
}