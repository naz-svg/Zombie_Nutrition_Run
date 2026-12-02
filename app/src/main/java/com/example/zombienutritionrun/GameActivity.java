package com.example.zombienutritionrun;

import android.app.Activity;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;

public class GameActivity extends Activity {

    private GameView gameView;

    private MediaPlayer bgMusic;

    private SoundPool soundPool;
    private int runSoundId;
    private int runStreamId = 0;
    private boolean runSoundLoaded = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        gameView = new GameView(this);
        setContentView(gameView);

        // Background Music
        bgMusic = MediaPlayer.create(this, R.raw.bg_audio);
        bgMusic.setLooping(true);

        // SoundPool for running sound
        AudioAttributes audioAttributes =
                new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(2)
                .setAudioAttributes(audioAttributes)
                .build();

        soundPool.setOnLoadCompleteListener((sp, sampleId, status) -> {
            if (status == 0) {
                runSoundLoaded = true;
                startRunSound();
            }
        });

        runSoundId = soundPool.load(this, R.raw.run_audio, 1);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (gameView != null) {
            gameView.resumeGame();
        }

        SharedPreferences sp =
                getSharedPreferences("settings", MODE_PRIVATE);

        boolean soundOn =
                sp.getBoolean("sound", true);

        if (soundOn) {

            if (bgMusic != null && !bgMusic.isPlaying()) {
                bgMusic.start();
            }

            startRunSound();
        }
    }

    void startRunSound() {

        SharedPreferences sp =
                getSharedPreferences("settings", MODE_PRIVATE);

        boolean soundOn =
                sp.getBoolean("sound", true);

        if (!soundOn) {
            return;
        }

        if (soundPool != null &&
                runSoundLoaded &&
                runStreamId == 0) {

            runStreamId = soundPool.play(
                    runSoundId,
                    1.0f,   // left volume
                    1.0f,   // right volume
                    1,      // priority
                    -1,     // repeat forever
                    1.0f    // normal speed
            );
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (gameView != null) {
            gameView.pauseGame();
        }

        if (bgMusic != null && bgMusic.isPlaying()) {
            bgMusic.pause();
        }

        if (soundPool != null && runStreamId != 0) {
            soundPool.stop(runStreamId);
            runStreamId = 0;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (bgMusic != null) {
            if (bgMusic.isPlaying()) {
                bgMusic.stop();
            }
            bgMusic.release();
            bgMusic = null;
        }

        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }

    public void stopRunSound() {
        if (soundPool != null && runStreamId != 0) {
            soundPool.stop(runStreamId);
            runStreamId = 0;
        }
    }
}