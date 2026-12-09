package com.example.morzeovspijun;

import android.graphics.Color;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SendActivity extends AppCompatActivity {

    // pritisak kraći od ovoga je tačka, duži je crta
    private static final int DASH_THRESHOLD = 2 * MorseCode.DEFAULT_UNIT_MS;
    private static final int MAX_CODE_LENGTH = 6;

    private static final int COLOR_CORRECT = Color.parseColor("#4CAF50");
    private static final int COLOR_WRONG = Color.parseColor("#CF6679");

    private Button btnBack;
    private TextView tvLetters;
    private TextView tvTarget;
    private TextView tvTyped;
    private TextView tvResult;
    private Button btnTap;
    private TextView tvScore;
    private Button btnClear;
    private Button btnCheck;
    private Button btnSkip;

    private final Random random = new Random();

    private MorsePlayer morsePlayer;
    private DBHelper dbHelper;

    private Character targetLetter = null;
    private String typedCode = "";
    private long pressStart = 0;
    private boolean pressing = false;
    // posle tačnog slova dodiri se ignorišu, a dugme vodi na sledeće slovo
    private boolean waitingForNext = false;
    // posle pogrešnog slova sledeći dodir kreće iz početka
    private boolean clearOnNextTap = false;
    private int correctCount = 0;
    private int totalCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send);

        connectViews();
        morsePlayer = new MorsePlayer(this);
        dbHelper = new DBHelper(this);

        btnBack.setOnClickListener(v -> finish());
        btnClear.setOnClickListener(v -> clearTyped());
        btnCheck.setOnClickListener(v -> onCheckClick());
        btnSkip.setOnClickListener(v -> skipLetter());
        btnTap.setOnTouchListener((v, event) -> handleTouch(v, event));

        updateLetters(dbHelper.getUnlockedLetters());
        newTarget();
    }

    private void connectViews() {
        btnBack = findViewById(R.id.btnBack);
        tvLetters = findViewById(R.id.tvLetters);
        tvTarget = findViewById(R.id.tvTarget);
        tvTyped = findViewById(R.id.tvTyped);
        tvResult = findViewById(R.id.tvResult);
        btnTap = findViewById(R.id.btnTap);
        tvScore = findViewById(R.id.tvScore);
        btnClear = findViewById(R.id.btnClear);
        btnCheck = findViewById(R.id.btnCheck);
        btnSkip = findViewById(R.id.btnSkip);
    }

    private void updateLetters(List<LetterStats> letters) {
        StringBuilder text = new StringBuilder("Slova:");
        for (LetterStats stats : letters) {
            text.append(" ").append(stats.getLetter());
        }
        tvLetters.setText(text.toString());
    }

    private void newTarget() {
        targetLetter = pickLetter();
        tvTarget.setText(String.valueOf(targetLetter));
        typedCode = "";
        tvResult.setText("");
        waitingForNext = false;
        clearOnNextTap = false;
        updateTyped();
    }

    // nasumično otključano slovo, ne isto dvaput zaredom
    private char pickLetter() {
        List<LetterStats> letters = dbHelper.getUnlockedLetters();
        List<LetterStats> candidates = new ArrayList<>();
        for (LetterStats stats : letters) {
            boolean sameAsLast = targetLetter != null && stats.getLetter() == targetLetter;
            if (!sameAsLast || letters.size() == 1) {
                candidates.add(stats);
            }
        }
        int index = random.nextInt(candidates.size());
        return candidates.get(index).getLetter();
    }

    private boolean handleTouch(View v, MotionEvent event) {
        int action = event.getAction();
        if (action == MotionEvent.ACTION_DOWN) {
            if (!waitingForNext) {
                startPress(v);
            }
        } else if (action == MotionEvent.ACTION_UP) {
            if (pressing) {
                endPress(v);
                v.performClick();
            }
        } else if (action == MotionEvent.ACTION_CANCEL) {
            if (pressing) {
                pressing = false;
                v.setPressed(false);
                morsePlayer.stopTone();
            }
        }
        return true;
    }

    private void startPress(View v) {
        if (clearOnNextTap) {
            typedCode = "";
            tvResult.setText("");
            clearOnNextTap = false;
            updateTyped();
        }
        // da ScrollView ne preuzme dodir kad se prst malo pomeri
        v.getParent().requestDisallowInterceptTouchEvent(true);
        v.setPressed(true);
        pressing = true;
        pressStart = System.currentTimeMillis();
        morsePlayer.startTone();
    }

    private void endPress(View v) {
        morsePlayer.stopTone();
        v.setPressed(false);
        pressing = false;

        long duration = System.currentTimeMillis() - pressStart;
        if (duration < DASH_THRESHOLD) {
            typedCode += ".";
        } else {
            typedCode += "-";
        }
        updateTyped();

        if (typedCode.length() > MAX_CODE_LENGTH) {
            checkLetter();
        }
    }

    // isto dugme proverava slovo, a posle tačnog vodi na sledeće
    private void onCheckClick() {
        if (waitingForNext) {
            newTarget();
        } else {
            checkLetter();
        }
    }

    private void checkLetter() {
        if (typedCode.isEmpty()) {
            return;
        }
        totalCount++;

        Character recognized = MorseCode.getLetter(typedCode);
        if (recognized != null && recognized.equals(targetLetter)) {
            correctCount++;
            tvResult.setText("Prepoznato: " + recognized + " ✓");
            tvResult.setTextColor(COLOR_CORRECT);
            waitingForNext = true;
        } else {
            String answer = "(" + targetLetter + " = " + MorseCode.toDisplay(MorseCode.getCode(targetLetter)) + ")";
            if (recognized == null) {
                tvResult.setText("Nepoznat znak ✗  " + answer);
            } else {
                tvResult.setText("Prepoznato: " + recognized + " ✗  " + answer);
            }
            tvResult.setTextColor(COLOR_WRONG);
            clearOnNextTap = true;
        }
        updateScore();
        updateCheckButton();
    }

    private void clearTyped() {
        typedCode = "";
        tvResult.setText("");
        clearOnNextTap = false;
        updateTyped();
    }

    // preskakanje se računa kao netačan pokušaj, osim ako je slovo već pogođeno
    private void skipLetter() {
        if (!waitingForNext) {
            totalCount++;
            updateScore();
        }
        newTarget();
    }

    private void updateTyped() {
        tvTyped.setText(MorseCode.toDisplay(typedCode));
        updateCheckButton();
    }

    private void updateCheckButton() {
        if (waitingForNext) {
            btnCheck.setText("SLEDEĆE");
            btnCheck.setEnabled(true);
        } else {
            btnCheck.setText("PROVERI");
            // posle pogrešne provere čeka se novo kucanje
            btnCheck.setEnabled(!typedCode.isEmpty() && !clearOnNextTap);
        }
    }

    private void updateScore() {
        tvScore.setText("Tačno: " + correctCount + " od " + totalCount);
    }

    @Override
    protected void onPause() {
        morsePlayer.stopTone();
        pressing = false;
        btnTap.setPressed(false);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        morsePlayer.release();
        dbHelper.close();
        super.onDestroy();
    }
}
