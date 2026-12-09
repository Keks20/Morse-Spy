package com.example.morzeovspijun;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ProgressActivity extends AppCompatActivity {

    private Button btnBack;
    private TextView tvUnlocked;
    private TextView tvTotalAccuracy;
    private TextView tvMissions;
    private ListView lvProgress;
    private Button btnReset;

    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        connectViews();
        dbHelper = new DBHelper(this);

        btnBack.setOnClickListener(v -> finish());
        btnReset.setOnClickListener(v -> showResetDialog());
    }

    private void connectViews() {
        btnBack = findViewById(R.id.btnBack);
        tvUnlocked = findViewById(R.id.tvUnlocked);
        tvTotalAccuracy = findViewById(R.id.tvTotalAccuracy);
        tvMissions = findViewById(R.id.tvMissions);
        lvProgress = findViewById(R.id.lvProgress);
        btnReset = findViewById(R.id.btnReset);
    }

    // podaci se učitavaju ovde, da budu sveži posle povratka sa drugog ekrana
    @Override
    protected void onResume() {
        super.onResume();
        loadProgress();
    }

    private void loadProgress() {
        List<LetterStats> allLetters = dbHelper.getAllLetters();
        // sva otključana slova i samo prvo zaključano, ono koje sledi
        List<LetterStats> shownLetters = new ArrayList<>();
        boolean nextAdded = false;
        int unlockedCount = 0;
        int totalCorrect = 0;
        int totalAnswers = 0;

        for (LetterStats stats : allLetters) {
            if (stats.isUnlocked()) {
                shownLetters.add(stats);
                unlockedCount++;
            } else if (!nextAdded) {
                shownLetters.add(stats);
                nextAdded = true;
            }
            totalCorrect += stats.getCorrect();
            totalAnswers += stats.getTotal();
        }

        tvUnlocked.setText(unlockedCount + " / " + MorseCode.LEARNING_ORDER.length());
        if (totalAnswers == 0) {
            tvTotalAccuracy.setText("—");
        } else {
            tvTotalAccuracy.setText((totalCorrect * 100 / totalAnswers) + "%");
        }

        tvMissions.setText(dbHelper.getCompletedMissionCount() + " / " + MissionData.getMissions().size());

        ProgressAdapter adapter = new ProgressAdapter(this, shownLetters);
        lvProgress.setAdapter(adapter);
    }

    private void showResetDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(ProgressActivity.this);
        builder.setTitle("Reset napretka");
        builder.setMessage("Obrisaće se svi odgovori, otključana slova i završene misije. Nastaviti?");
        builder.setPositiveButton("Obriši", (dialog, which) -> resetProgress());
        builder.setNegativeButton("Otkaži", null);
        builder.show();
    }

    private void resetProgress() {
        if (dbHelper.resetProgress()) {
            loadProgress();
            Toast.makeText(this, "Napredak je obrisan", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Brisanje nije uspelo", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
