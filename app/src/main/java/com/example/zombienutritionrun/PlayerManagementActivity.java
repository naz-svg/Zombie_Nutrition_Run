package com.example.zombienutritionrun;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

public class PlayerManagementActivity extends Activity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_player_management);

        View cardAdventurer = findViewById(R.id.cardAdventurer);
        View cardSoldier = findViewById(R.id.cardSoldier);
        View cardFemale = findViewById(R.id.cardFemale);
        View cardPlayer = findViewById(R.id.cardPlayer);
        View btnBack = findViewById(R.id.btnBack);

        if (cardAdventurer != null)
            cardAdventurer.setOnClickListener(v -> saveCharacter("adventurer"));

        if (cardSoldier != null)
            cardSoldier.setOnClickListener(v -> saveCharacter("soldier"));

        if (cardFemale != null)
            cardFemale.setOnClickListener(v -> saveCharacter("female"));

        if (cardPlayer != null)
            cardPlayer.setOnClickListener(v -> saveCharacter("player"));

        if (btnBack != null)
            btnBack.setOnClickListener(v -> finish());
    }

    private void saveCharacter(String character) {
        SharedPreferences sp = getSharedPreferences("player", MODE_PRIVATE);
        sp.edit().putString("character", character).apply();

        Toast.makeText(this, character + " selected", Toast.LENGTH_SHORT).show();
        finish();
    }
}