package com.example.zombienutritionrun;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.database.FirebaseDatabase;

public class ResultActivity extends Activity {

    private MediaPlayer resultMusic;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_result);

        // Play result audio if sound is ON
        SharedPreferences sp = getSharedPreferences("settings", MODE_PRIVATE);
        boolean soundOn = sp.getBoolean("sound", true);

        if (soundOn) {
            resultMusic = MediaPlayer.create(this, R.raw.result_audio);
            resultMusic.start();
        }

        int score = getIntent().getIntExtra("score", 0);
        SharedPreferences spPlayer =
                getSharedPreferences("player", MODE_PRIVATE);

        String playerId =
                spPlayer.getString("currentPlayerId", "");

        if(!playerId.isEmpty()) {

            FirebaseDatabase.getInstance()
                    .getReference("players")
                    .child(playerId)
                    .get()
                    .addOnSuccessListener(snapshot -> {

                        PlayerProfile player =
                                snapshot.getValue(PlayerProfile.class);

                        if(player != null &&
                                score > player.highscore){

                            FirebaseDatabase.getInstance()
                                    .getReference("players")
                                    .child(playerId)
                                    .child("highscore")
                                    .setValue(score);
                        }
                    });
        }
        int healthy = getIntent().getIntExtra("healthy", 0);
        int junk = getIntent().getIntExtra("junk", 0);
        int accuracy = getIntent().getIntExtra("accuracy", 0);

        TextView totalScoreText = findViewById(R.id.totalScoreText);
        TextView healthyText = findViewById(R.id.healthyText);
        TextView junkText = findViewById(R.id.junkText);
        TextView accuracyText = findViewById(R.id.accuracyText);
        TextView performanceLabel = findViewById(R.id.performanceLabel);

        totalScoreText.setText("" + score);

        healthyText.setText("Healthy Food Collected: " + healthy);
        junkText.setText("Junk/Wrong Food Collected: " + junk);
        accuracyText.setText("Accuracy: " + accuracy + "%");


        if (accuracy >= 80) {
            performanceLabel.setText("🔥 EXCELLENT SURVIVAL! 🔥");
        } else if (accuracy >= 50) {
            performanceLabel.setText("👍 GOOD EFFORT!");
        } else {
            performanceLabel.setText("💀 NEED MORE PRACTICE");
        }

        Button btnHome = findViewById(R.id.btnHome);
        Button btnLeaderboard = findViewById(R.id.btnLeaderboard);

        btnHome.setOnClickListener(v -> {
            stopAudio();

            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();
        });

        btnLeaderboard.setOnClickListener(v -> {
            stopAudio();
            startActivity(new Intent(this, LeaderboardActivity.class));
        });
    }

    private void stopAudio() {
        if (resultMusic != null) {
            if (resultMusic.isPlaying()) {
                resultMusic.stop();
            }
            resultMusic.release();
            resultMusic = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAudio();
    }
}