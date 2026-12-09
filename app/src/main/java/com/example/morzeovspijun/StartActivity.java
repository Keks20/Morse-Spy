package com.example.morzeovspijun;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class StartActivity extends AppCompatActivity {

    private Button btnLearn;
    private Button btnSend;
    private Button btnMissions;
    private Button btnProgress;
    private Button btnInstructions;
    private TextView tvSummary;

    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start);

        connectViews();
        dbHelper = new DBHelper(this);

        btnLearn.setOnClickListener(v -> openLearn());
        btnSend.setOnClickListener(v -> openSend());
        btnMissions.setOnClickListener(v -> openMissions());
        btnProgress.setOnClickListener(v -> openProgress());
        btnInstructions.setOnClickListener(v -> openInstructions());
    }

    private void connectViews() {
        btnLearn = findViewById(R.id.btnLearn);
        btnSend = findViewById(R.id.btnSend);
        btnMissions = findViewById(R.id.btnMissions);
        btnProgress = findViewById(R.id.btnProgress);
        btnInstructions = findViewById(R.id.btnInstructions);
        tvSummary = findViewById(R.id.tvSummary);
    }

    // osvežava se i posle povratka sa drugog ekrana
    @Override
    protected void onResume() {
        super.onResume();
        updateSummary();
    }

    private void updateSummary() {
        List<LetterStats> letters = dbHelper.getAllLetters();
        int unlockedCount = 0;
        int totalCorrect = 0;
        int totalAnswers = 0;
        for (LetterStats stats : letters) {
            if (stats.isUnlocked()) {
                unlockedCount++;
            }
            totalCorrect += stats.getCorrect();
            totalAnswers += stats.getTotal();
        }

        String text = "Otključano " + unlockedCount + " od " + MorseCode.LEARNING_ORDER.length();
        if (totalAnswers > 0) {
            text += " · tačnost " + (totalCorrect * 100 / totalAnswers) + "%";
        }
        int completedMissions = dbHelper.getCompletedMissionCount();
        if (completedMissions > 0) {
            text += " · misije " + completedMissions + "/" + MissionData.getMissions().size();
        }
        tvSummary.setText(text);
    }

    private void openLearn() {
        Intent intent = new Intent(StartActivity.this, LearnActivity.class);
        startActivity(intent);
    }

    private void openSend() {
        Intent intent = new Intent(StartActivity.this, SendActivity.class);
        startActivity(intent);
    }

    private void openProgress() {
        Intent intent = new Intent(StartActivity.this, ProgressActivity.class);
        startActivity(intent);
    }

    private void openInstructions() {
        Intent intent = new Intent(StartActivity.this, InstructionsActivity.class);
        startActivity(intent);
    }

    private void openMissions() {
        Intent intent = new Intent(StartActivity.this, MissionsActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
