package com.example.zombienutritionrun;
import android.app.Activity;import android.os.Bundle;import android.widget.Button;
public class HowToPlayActivity extends Activity{public void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_how_to_play);((Button)findViewById(R.id.btnBack)).setOnClickListener(v->finish());}}
