package com.example.zombienutritionrun;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.getkeepsafe.taptargetview.TapTarget;
import com.getkeepsafe.taptargetview.TapTargetView;

public class MainActivity extends Activity {

    TextView highScoreText;
    TextView txtMyHighscore;
    TextView txtOverallHighscore;
    private ImageButton btnSound;

    private ImageButton btnStore;
    private boolean soundOn;

    private ImageButton btnSetting;

    private MediaPlayer menuMusic;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        highScoreText =
                findViewById(R.id.highScoreText);

        txtMyHighscore =
                findViewById(R.id.txtMyHighscore);

        txtOverallHighscore =
                findViewById(R.id.txtOverallHighscore);

        // Load saved sound setting
        SharedPreferences sp = getSharedPreferences("settings", MODE_PRIVATE);
        soundOn = sp.getBoolean("sound", true);

        // Menu background music
        // Menu background music
        menuMusic = MediaPlayer.create(this, R.raw.menu_sound);
        menuMusic.setLooping(true);
        menuMusic.setVolume(1.0f, 1.0f);

        btnSound = findViewById(R.id.btnSound);
        updateSoundIcon();

        // Start music jika sound ON
        if (soundOn && menuMusic != null) {
            menuMusic.start();
        }

        // Toggle Sound Button
        btnSound.setOnClickListener(v -> {

            soundOn = !soundOn;

            sp.edit().putBoolean("sound", soundOn).apply();

            updateSoundIcon();

            if (soundOn) {
                if (menuMusic != null && !menuMusic.isPlaying()) {
                    menuMusic.start();
                }
            } else {
                if (menuMusic != null && menuMusic.isPlaying()) {
                    menuMusic.pause();
                }
            }
        });

        btnStore = findViewById(R.id.btnStore);

        btnStore.setOnClickListener(v ->
                startActivity(new Intent(this, PlayerManagementActivity.class)));

        btnSetting = findViewById(R.id.btnSetting);

        SharedPreferences playerSP =
                getSharedPreferences("player", MODE_PRIVATE);

        String playerId =
                playerSP.getString("currentPlayerId", "");

        if (playerId.isEmpty()) {

            btnSetting.post(() ->

                    TapTargetView.showFor(
                            MainActivity.this,

                            TapTarget.forView(
                                            btnSetting,
                                            "Create Your Survivor",
                                            "Register to save your progress and continue your high score on any device."
                                    )
                                    .outerCircleColor(android.R.color.holo_blue_dark)
                                    .targetCircleColor(android.R.color.white)
                                    .transparentTarget(true)
                                    .cancelable(true)
                                    .drawShadow(true)
                                    .tintTarget(false)
                    )
            );
        }

        btnSetting.setOnClickListener(v -> showPlayerManagementDialog());
        // Play
        ((Button) findViewById(R.id.btnPlay))
                .setOnClickListener(v ->
                        startActivity(new Intent(this, GameActivity.class)));

        // How To Play
        ((Button) findViewById(R.id.btnHow))
                .setOnClickListener(v ->
                        startActivity(new Intent(this, HowToPlayActivity.class)));

        // Leaderboard
        ((Button) findViewById(R.id.btnLeaderboard))
                .setOnClickListener(v ->
                        startActivity(new Intent(this, LeaderboardActivity.class)));

        // Exit
        ((Button) findViewById(R.id.btnExit))
                .setOnClickListener(v -> finish());
    }

    private void updateSoundIcon() {
        if (soundOn) {
            btnSound.setImageResource(R.drawable.ic_sound_on);
        } else {
            btnSound.setImageResource(R.drawable.ic_sound_off);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (menuMusic != null && menuMusic.isPlaying()) {
            menuMusic.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPlayerData();

        if (soundOn && menuMusic != null && !menuMusic.isPlaying()) {
            menuMusic.start();
        }
    }

    private void loadPlayerData() {

        SharedPreferences sp =
                getSharedPreferences(
                        "player",
                        MODE_PRIVATE
                );

        String currentPlayer =
                sp.getString(
                        "currentPlayer",
                        "Unknown"
                );

        String playerId =
                sp.getString(
                        "currentPlayerId",
                        ""
                );

        highScoreText.setText("Welcome " + currentPlayer + " !");

        if(playerId.isEmpty()){
            return;
        }

        FirebaseDatabase.getInstance()
                .getReference("players")
                .child(playerId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    PlayerProfile player =
                            snapshot.getValue(
                                    PlayerProfile.class
                            );

                    if(player != null){

                        txtMyHighscore.setText(
                                "My Highscore: "
                                        + player.highscore
                        );
                    }
                });

        FirebaseDatabase.getInstance()
                .getReference("players")
                .get()
                .addOnSuccessListener(snapshot -> {

                    int highest = 0;

                    for(DataSnapshot ds :
                            snapshot.getChildren()) {

                        PlayerProfile player =
                                ds.getValue(
                                        PlayerProfile.class
                                );

                        if(player != null &&
                                player.highscore > highest){

                            highest =
                                    player.highscore;
                        }
                    }

                    txtOverallHighscore.setText(
                            "Overall Highscore: "
                                    + highest
                    );
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (menuMusic != null) {
            menuMusic.release();
            menuMusic = null;
        }
    }

    private void showPlayerManagementDialog() {

        AlertDialog dialog = new AlertDialog.Builder(this).create();

        View view = getLayoutInflater().inflate(
                R.layout.dialog_player_management,
                null
        );

        dialog.setView(view);

        Button btnSurvivor = view.findViewById(R.id.btnSelectPlayer);
        Button btnAdd = view.findViewById(R.id.btnAddPlayer);


        btnSurvivor.setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(this, SelectPlayerActivity.class));
        });

        btnAdd.setOnClickListener(v -> {
            dialog.dismiss();
            showAddPlayerDialog();
        });

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
    }

    private void showAddPlayerDialog() {

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .create();

        View view =
                getLayoutInflater().inflate(
                        R.layout.dialog_add_player,
                        null
                );

        dialog.setView(view);

        EditText edtName =
                view.findViewById(
                        R.id.edtPlayerName
                );

        Button btnCreate =
                view.findViewById(
                        R.id.btnCreatePlayer
                );

        Button btnCancelPlayer =
                view.findViewById(
                        R.id.btnCancelPlayer
                );

        btnCancelPlayer.setOnClickListener(v -> {

            dialog.dismiss();

        });

        btnCreate.setOnClickListener(v -> {



            String name =
                    edtName.getText()
                            .toString()
                            .trim();

            if(name.isEmpty()){

                Toast.makeText(
                        MainActivity.this,
                        "Enter survivor name",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            DatabaseReference databaseReference =
                    FirebaseDatabase.getInstance()
                            .getReference("players");

            String playerId =
                    databaseReference.push().getKey();

            if(playerId == null){
                return;
            }

            PlayerProfile player =
                    new PlayerProfile(
                            playerId,
                            name
                    );

            databaseReference
                    .child(playerId)
                    .setValue(player);

            savePlayerId(playerId);

            SharedPreferences sp =
                    getSharedPreferences(
                            "player",
                            MODE_PRIVATE
                    );

            sp.edit()
                    .putString(
                            "currentPlayer",
                            name
                    )
                    .putString(
                            "currentPlayerId",
                            playerId
                    )
                    .apply();

            loadPlayerData();

            dialog.dismiss();

            Toast.makeText(
                    MainActivity.this,
                    "Survivor Created Successfully",
                    Toast.LENGTH_SHORT
            ).show();
        });

        dialog.show();

        if(dialog.getWindow() != null){

            dialog.getWindow()
                    .setBackgroundDrawableResource(
                            android.R.color.transparent
                    );
        }
    }

    private void savePlayerId(String playerId) {

        SharedPreferences sp =
                getSharedPreferences("player", MODE_PRIVATE);

        String existingIds =
                sp.getString("myPlayers", "");

        if (!existingIds.contains(playerId)) {

            existingIds += playerId + ",";

            sp.edit()
                    .putString("myPlayers", existingIds)
                    .apply();
        }
    }
}

