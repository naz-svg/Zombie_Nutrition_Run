package com.example.zombienutritionrun;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class SelectPlayerActivity extends Activity {

    RecyclerView recyclerPlayers;
    ArrayList<PlayerProfile> players = new ArrayList<>();
    PlayerProfile selectedPlayer = null;
    PlayerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_player);

        recyclerPlayers = findViewById(R.id.recyclerPlayers);
        recyclerPlayers.setLayoutManager(new LinearLayoutManager(this));

        Button confirmButton = findViewById(R.id.confirmButton);
        Button backButton = findViewById(R.id.backButton);

        loadPlayers();

        checkFirstTimeUser();

        confirmButton.setOnClickListener(v -> {

            if (selectedPlayer == null) {
                Toast.makeText(this,
                        "Please select a survivor",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences sp =
                    getSharedPreferences("player", MODE_PRIVATE);

            sp.edit()
                    .putString("currentPlayer", selectedPlayer.name)
                    .putString("currentPlayerId", selectedPlayer.playerId)
                    .apply();

            Toast.makeText(this,
                    selectedPlayer.name + " selected",
                    Toast.LENGTH_SHORT).show();

            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        backButton.setOnClickListener(v -> finish());
    }

    // =========================
    // LOAD PLAYER
    // =========================
    private void loadPlayers() {

        FirebaseDatabase.getInstance()
                .getReference("players")
                .get()
                .addOnSuccessListener(snapshot -> {

                    players.clear();
                    selectedPlayer = null;

                    SharedPreferences sp =
                            getSharedPreferences("player", MODE_PRIVATE);

                    String myPlayers =
                            sp.getString("myPlayers", "");

                    for (DataSnapshot ds : snapshot.getChildren()) {

                        PlayerProfile player =
                                ds.getValue(PlayerProfile.class);

                        if (player != null &&
                                myPlayers.contains(player.playerId + ",")) {

                            players.add(player);
                        }
                    }
                    adapter = new PlayerAdapter(

                            players,

                            player -> {

                                selectedPlayer = player;

                                if (adapter != null) {
                                    adapter.setSelectedPlayer(player);
                                }

                                Toast.makeText(
                                        this,
                                        "Selected: " + player.name,
                                        Toast.LENGTH_SHORT
                                ).show();
                            },

                            player -> showDeleteDialog(player)

                    );

                    recyclerPlayers.setAdapter(adapter);
                });
    }

    // =========================
    // FIRST TIME CHECK
    // =========================
    private void checkFirstTimeUser() {

        SharedPreferences sp =
                getSharedPreferences("player", MODE_PRIVATE);

        String currentPlayer =
                sp.getString("currentPlayer", null);

        if (currentPlayer == null || currentPlayer.isEmpty()) {
            showFirstTimeDialog();
        }
    }

    // =========================
    // FIRST TIME DIALOG
    // =========================
    private void showFirstTimeDialog() {

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setCancelable(false)
                        .create();

        View view = getLayoutInflater()
                .inflate(R.layout.dialog_add_player, null);

        dialog.setView(view);

        EditText edtName = view.findViewById(R.id.edtPlayerName);
        Button btnCreate = view.findViewById(R.id.btnCreatePlayer);
        Button btnCancel = view.findViewById(R.id.btnCancelPlayer);

        btnCreate.setOnClickListener(v -> {

            String name = edtName.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this,
                        "Enter name",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            DatabaseReference ref =
                    FirebaseDatabase.getInstance()
                            .getReference("players");

            String playerId = ref.push().getKey();
            if (playerId == null) return;

            PlayerProfile player =
                    new PlayerProfile(playerId, name);

            ref.child(playerId).setValue(player);

            savePlayerId(playerId);

            selectedPlayer = player;

            SharedPreferences sp =
                    getSharedPreferences("player", MODE_PRIVATE);

            sp.edit()
                    .putString("currentPlayer", name)
                    .putString("currentPlayerId", playerId)
                    .apply();

            dialog.dismiss();

            Toast.makeText(this,
                    "Survivor Created Successfully",
                    Toast.LENGTH_SHORT).show();

            // ⭐ IMPORTANT FIX: pergi menu
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();

        });

        dialog.show();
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
    private void showDeleteDialog(PlayerProfile player){

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .create();

        View view = getLayoutInflater()
                .inflate(
                        R.layout.dialog_delete_player,
                        null
                );

        dialog.setView(view);

        TextView txtMessage =
                view.findViewById(
                        R.id.txtDeleteMessage
                );

        Button btnDelete =
                view.findViewById(
                        R.id.btnDeleteConfirm
                );

        Button btnCancel =
                view.findViewById(
                        R.id.btnDeleteCancel
                );

        txtMessage.setText(
                "Are you sure you want to delete\n"
                        + player.name + "?"
        );

        btnDelete.setOnClickListener(v -> {

            dialog.dismiss();

            deletePlayer(player);
        });

        btnCancel.setOnClickListener(v ->
                dialog.dismiss()
        );

        dialog.show();

        if(dialog.getWindow() != null){
            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent
            );
        }
    }

    private void deletePlayer(PlayerProfile player) {

        SharedPreferences sp =
                getSharedPreferences(
                        "player",
                        MODE_PRIVATE
                );

        FirebaseDatabase.getInstance()
                .getReference("players")
                .child(player.playerId)
                .removeValue()
                .addOnSuccessListener(unused -> {

                    // Buang player ID daripada senarai local device
                    String ids = sp.getString("myPlayers", "");

                    ids = ids.replace(player.playerId + ",", "");

                    sp.edit()
                            .putString("myPlayers", ids)
                            .apply();

                    Toast.makeText(
                            this,
                            player.name + " deleted",
                            Toast.LENGTH_SHORT
                    ).show();

                    String currentId =
                            sp.getString(
                                    "currentPlayerId",
                                    ""
                            );

                    if (currentId.equals(player.playerId)) {

                        sp.edit()
                                .remove("currentPlayer")
                                .remove("currentPlayerId")
                                .apply();
                    }

                    loadPlayers();
                });
    }

}