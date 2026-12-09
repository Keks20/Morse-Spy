package com.example.morzeovspijun;

import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MissionActivity extends AppCompatActivity {

    private static final int MAX_ATTEMPTS = 3;
    // sporije puštanje, za duže poruke
    private static final int SLOW_UNIT_MS = 250;

    private static final int COLOR_CORRECT = Color.parseColor("#4CAF50");
    private static final int COLOR_WRONG = Color.parseColor("#CF6679");

    private Button btnBack;
    private TextView tvTitle;
    private TextView tvBrief;
    private RadioGroup rgMode;
    private RadioButton rbTorch;
    private View flashView;
    private Button btnPlay;
    private Button btnSlow;
    private EditText etAnswer;
    private TextView tvResult;
    private Button btnCheck;
    private TextView tvAttempts;

    private MorsePlayer morsePlayer;
    private DBHelper dbHelper;
    private Mission mission;

    private boolean slow = false;
    private int attempts = 0;
    private boolean solved = false;
    private boolean failed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mission);

        connectViews();
        morsePlayer = new MorsePlayer(this);
        dbHelper = new DBHelper(this);

        int missionId = getIntent().getIntExtra("missionId", 1);
        mission = MissionData.getMission(missionId);
        tvTitle.setText("Misija " + mission.getId() + " · " + mission.getTitle());
        tvBrief.setText(mission.getBrief());

        // blic se nudi samo ako ga telefon ima
        if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)) {
            rbTorch.setVisibility(View.GONE);
        }

        btnBack.setOnClickListener(v -> finish());
        btnPlay.setOnClickListener(v -> playMessage());
        btnSlow.setOnClickListener(v -> toggleSlow());
        btnCheck.setOnClickListener(v -> onCheckClick());
    }

    private void connectViews() {
        btnBack = findViewById(R.id.btnBack);
        tvTitle = findViewById(R.id.tvTitle);
        tvBrief = findViewById(R.id.tvBrief);
        rgMode = findViewById(R.id.rgMode);
        rbTorch = findViewById(R.id.rbTorch);
        flashView = findViewById(R.id.flashView);
        btnPlay = findViewById(R.id.btnPlay);
        btnSlow = findViewById(R.id.btnSlow);
        etAnswer = findViewById(R.id.etAnswer);
        tvResult = findViewById(R.id.tvResult);
        btnCheck = findViewById(R.id.btnCheck);
        tvAttempts = findViewById(R.id.tvAttempts);
    }

    private void playMessage() {
        int unitMs = slow ? SLOW_UNIT_MS : MorseCode.DEFAULT_UNIT_MS;
        long[] timings = MorseCode.toTimings(mission.getMessage(), unitMs);
        setPlaying(true);
        Runnable onFinished = () -> setPlaying(false);

        int mode = rgMode.getCheckedRadioButtonId();
        if (mode == R.id.rbSound) {
            morsePlayer.playSound(timings, onFinished);
        } else if (mode == R.id.rbScreen) {
            morsePlayer.playScreen(timings, flashView, onFinished);
        } else if (mode == R.id.rbTorch) {
            morsePlayer.playTorch(timings, onFinished);
        } else {
            morsePlayer.playVibration(timings, onFinished);
        }
    }

    private void setPlaying(boolean playing) {
        btnPlay.setEnabled(!playing);
        btnCheck.setEnabled(!playing);
    }

    private void toggleSlow() {
        slow = !slow;
        if (slow) {
            btnSlow.setText("NORMALNO");
        } else {
            btnSlow.setText("SPORIJE");
        }
    }

    // isto dugme proverava, posle uspeha vraća na misije, a posle neuspeha kreće ispočetka
    private void onCheckClick() {
        if (solved) {
            finish();
        } else if (failed) {
            restart();
        } else {
            checkAnswer();
        }
    }

    private void checkAnswer() {
        String answer = normalize(etAnswer.getText().toString());
        if (answer.isEmpty()) {
            return;
        }

        if (answer.equals(mission.getMessage())) {
            solved = true;
            dbHelper.completeMission(mission.getId());
            tvResult.setText("Misija uspešna! Poruka: " + mission.getMessage());
            tvResult.setTextColor(COLOR_CORRECT);
            etAnswer.setEnabled(false);
            btnCheck.setText("NAZAD NA MISIJE");
            return;
        }

        attempts++;
        updateAttempts();
        if (attempts >= MAX_ATTEMPTS) {
            failed = true;
            tvResult.setText("Pokušaji su potrošeni. Rešenje: " + mission.getMessage()
                    + "\n" + getSolutionCode());
            etAnswer.setEnabled(false);
            btnCheck.setText("POKUŠAJ PONOVO");
        } else {
            tvResult.setText("Netačno, pokušaj ponovo");
        }
        tvResult.setTextColor(COLOR_WRONG);
    }

    // velika slova i samo po jedan razmak između reči
    private String normalize(String text) {
        return text.trim().replaceAll("\\s+", " ").toUpperCase();
    }

    // znakovi poruke, slova odvojena sa tri razmaka, reči kosom crtom
    private String getSolutionCode() {
        String message = mission.getMessage();
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < message.length(); i++) {
            char c = message.charAt(i);
            if (c == ' ') {
                result.append("   /");
                continue;
            }
            if (result.length() > 0) {
                result.append("   ");
            }
            result.append(MorseCode.toDisplay(MorseCode.getCode(c)));
        }
        return result.toString();
    }

    private void restart() {
        failed = false;
        attempts = 0;
        updateAttempts();
        etAnswer.setText("");
        etAnswer.setEnabled(true);
        tvResult.setText("");
        btnCheck.setText("PROVERI");
    }

    private void updateAttempts() {
        tvAttempts.setText("Pokušaji: " + attempts + " od " + MAX_ATTEMPTS);
    }

    @Override
    protected void onPause() {
        morsePlayer.stop();
        // stop briše i zakazani onFinished, pa se dugmad ovde vraćaju
        setPlaying(false);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        morsePlayer.release();
        dbHelper.close();
        super.onDestroy();
    }
}
