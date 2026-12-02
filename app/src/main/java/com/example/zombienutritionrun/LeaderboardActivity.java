package com.example.zombienutritionrun;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class LeaderboardActivity extends Activity {

    TextView txtLeaderboard;
    EditText edtSearch;
    ArrayList<PlayerProfile> allPlayers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {

        super.onCreate(b);
        setContentView(R.layout.activity_leaderboard);

        // Get best score from SharedPreferences
        int best = getSharedPreferences("score", Context.MODE_PRIVATE)
                .getInt("best", 0);

        // Display leaderboard
        txtLeaderboard = findViewById(R.id.txtLeaderboard);
        edtSearch = findViewById(R.id.edtSearch);

        loadLeaderboard();
        setupSearch();

        // Back button
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(LeaderboardActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();
        });
    }

    // =========================
    // LOAD FROM FIREBASE
    // =========================
    private void loadLeaderboard() {

        DatabaseReference ref =
                FirebaseDatabase.getInstance().getReference("players");

        ref.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                allPlayers.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {

                    PlayerProfile p = ds.getValue(PlayerProfile.class);
                    if (p != null) {
                        allPlayers.add(p);
                    }
                }

                sortAndDisplay(allPlayers);
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });
    }

    // =========================
    // SEARCH FUNCTION
    // =========================
    private void setupSearch() {

        edtSearch.addTextChangedListener(new android.text.TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                String query = s.toString().toLowerCase();

                ArrayList<PlayerProfile> filtered = new ArrayList<>();

                for (PlayerProfile p : allPlayers) {

                    if (p.name != null &&
                            p.name.toLowerCase().contains(query)) {

                        filtered.add(p);
                    }
                }

                sortAndDisplay(filtered);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    // =========================
    // SORT + DISPLAY
    // =========================
    private void sortAndDisplay(ArrayList<PlayerProfile> list) {

        Collections.sort(list,
                (a, b) -> Integer.compare(b.highscore, a.highscore));

        StringBuilder result = new StringBuilder();

        int rank = 1;

        for (PlayerProfile p : list) {

            result.append(rank)
                    .append(". ")
                    .append(p.name)
                    .append(" - ")
                    .append(p.highscore)
                    .append(" points\n\n");

            rank++;

            if (rank > 10) break;
        }

        txtLeaderboard.setText(result.toString());
    }
}