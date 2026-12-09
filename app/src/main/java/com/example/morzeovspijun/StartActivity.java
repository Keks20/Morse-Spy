package com.example.morzeovspijun;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.List;

public class StartActivity extends AppCompatActivity {

    private static final int NOTIFICATION_PERMISSION_CODE = 1;

    private Button btnLearn;
    private Button btnSend;
    private Button btnMissions;
    private Button btnProgress;
    private Button btnInstructions;
    private TextView tvSummary;
    private SwitchCompat swReminder;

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

        // alarm se ponovo zakazuje, jer se posle restarta telefona gubi
        if (ReminderScheduler.isEnabled(this)) {
            ReminderScheduler.enable(this);
        }
        setReminderSwitch(ReminderScheduler.isEnabled(this));
    }

    private void connectViews() {
        btnLearn = findViewById(R.id.btnLearn);
        btnSend = findViewById(R.id.btnSend);
        btnMissions = findViewById(R.id.btnMissions);
        btnProgress = findViewById(R.id.btnProgress);
        btnInstructions = findViewById(R.id.btnInstructions);
        tvSummary = findViewById(R.id.tvSummary);
        swReminder = findViewById(R.id.swReminder);
    }

    // osvežava se i posle povratka sa drugog ekrana
    @Override
    protected void onResume() {
        super.onResume();
        updateSummary();
        checkReminderPermission();
    }

    // ako je korisnik u podešavanjima oduzeo dozvolu, podsetnik se gasi
    private void checkReminderPermission() {
        if (ReminderScheduler.isEnabled(this)
                && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ReminderScheduler.disable(this);
            setReminderSwitch(false);
        }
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

    // listener se skida dok se switch menja iz koda, da se ne bi ponovo pokrenuo
    private void setReminderSwitch(boolean checked) {
        swReminder.setOnCheckedChangeListener(null);
        swReminder.setChecked(checked);
        swReminder.setOnCheckedChangeListener((buttonView, isChecked) -> onReminderChanged(isChecked));
    }

    private void onReminderChanged(boolean isChecked) {
        if (!isChecked) {
            ReminderScheduler.disable(this);
            Toast.makeText(this, "Podsetnik je isključen", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. dozvola za obaveštenja postoji tek od Androida 13
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            // 2. nije data: sistem pita korisnika, odgovor stiže u onRequestPermissionsResult
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_CODE);
        } else {
            turnOnReminder();
        }
    }

    private void turnOnReminder() {
        ReminderScheduler.enable(this);
        ReminderScheduler.sendNow(this);
        Toast.makeText(this, "Podsetnik je uključen", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                turnOnReminder();
            } else {
                setReminderSwitch(false);
                Toast.makeText(this, "Bez dozvole nema podsetnika. Igra radi i bez njega.", Toast.LENGTH_LONG).show();
            }
        }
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
