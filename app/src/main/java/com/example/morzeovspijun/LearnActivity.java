package com.example.morzeovspijun;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class LearnActivity extends AppCompatActivity {

    // koliko puta svako slovo mora da se pogodi na nivou
    private static final int HITS_PER_LETTER = 3;
    private static final int FIRST_PLAY_DELAY = 500;
    private static final int NEXT_QUESTION_DELAY = 1500;

    private static final int COLOR_CORRECT = Color.parseColor("#4CAF50");
    private static final int COLOR_WRONG = Color.parseColor("#CF6679");
    private static final int COLOR_INFO = Color.parseColor("#FFFFFF");

    private Button btnBack;
    private TextView tvLevel;
    private TextView tvLetters;
    private RadioGroup rgMode;
    private View flashView;
    private TextView tvSignal;
    private Button btnReplay;
    private GridLayout glAnswers;
    private TextView tvFeedback;
    private TextView tvLevelProgress;
    private ProgressBar pbLevelProgress;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private final List<Button> answerButtons = new ArrayList<>();
    // pogoci po slovu na trenutnom nivou, od 0 do HITS_PER_LETTER
    private final Map<Character, Integer> levelHits = new HashMap<>();

    private MorsePlayer morsePlayer;
    private DBHelper dbHelper;

    private Character currentLetter = null;
    // novo otključano slovo se pušta odmah u sledećoj rundi
    private Character nextLetter = null;
    private boolean waitingForAnswer = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_learn);

        connectViews();
        morsePlayer = new MorsePlayer(this);
        dbHelper = new DBHelper(this);

        btnBack.setOnClickListener(v -> finish());
        btnReplay.setOnClickListener(v -> playCurrentLetter());

        List<LetterStats> letters = dbHelper.getUnlockedLetters();
        for (LetterStats stats : letters) {
            addLetterButton(stats.getLetter());
        }
        updateLevel(letters);
        updateLevelProgress();
        showFirstLettersIfNew(letters);
    }

    private void connectViews() {
        btnBack = findViewById(R.id.btnBack);
        tvLevel = findViewById(R.id.tvLevel);
        tvLetters = findViewById(R.id.tvLetters);
        rgMode = findViewById(R.id.rgMode);
        flashView = findViewById(R.id.flashView);
        tvSignal = findViewById(R.id.tvSignal);
        btnReplay = findViewById(R.id.btnReplay);
        glAnswers = findViewById(R.id.glAnswers);
        tvFeedback = findViewById(R.id.tvFeedback);
        tvLevelProgress = findViewById(R.id.tvLevelProgress);
        pbLevelProgress = findViewById(R.id.pbLevelProgress);
    }

    private void addLetterButton(char letter) {
        Button button = new Button(this, null, 0, R.style.LetterKey);
        button.setText(String.valueOf(letter));

        // dugme zauzima jednu kolonu, a kolone dele širinu na jednake delove
        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        button.setLayoutParams(params);

        button.setOnClickListener(v -> checkAnswer(letter));
        glAnswers.addView(button);
        answerButtons.add(button);
    }

    private void updateLevel(List<LetterStats> letters) {
        tvLevel.setText("NIVO " + (letters.size() - 1));
        StringBuilder text = new StringBuilder("Slova:");
        for (LetterStats stats : letters) {
            text.append(" ").append(stats.getLetter());
        }
        tvLetters.setText(text.toString());
    }

    private void showFirstLettersIfNew(List<LetterStats> letters) {
        for (LetterStats stats : letters) {
            if (stats.getTotal() > 0) {
                return;
            }
        }
        StringBuilder text = new StringBuilder("Prva slova:");
        for (LetterStats stats : letters) {
            text.append(" ").append(letterWithCode(stats.getLetter())).append("  ");
        }
        showFeedback(text.toString().trim(), COLOR_INFO);
    }

    private void startRound() {
        currentLetter = pickLetter();
        waitingForAnswer = true;
        tvSignal.setText("?");
        setAnswerButtonsEnabled(false);
        handler.postDelayed(this::playCurrentLetter, FIRST_PLAY_DELAY);
    }

    // slova sa manje pogodaka na nivou javljaju se češće, isto slovo ne ide dvaput zaredom
    private char pickLetter() {
        if (nextLetter != null) {
            char letter = nextLetter;
            nextLetter = null;
            return letter;
        }

        List<LetterStats> letters = dbHelper.getUnlockedLetters();
        List<LetterStats> candidates = new ArrayList<>();
        for (LetterStats stats : letters) {
            boolean sameAsLast = currentLetter != null && stats.getLetter() == currentLetter;
            if (!sameAsLast || letters.size() == 1) {
                candidates.add(stats);
            }
        }

        int totalWeight = 0;
        for (LetterStats stats : candidates) {
            totalWeight += getWeight(stats.getLetter());
        }

        int roll = random.nextInt(totalWeight);
        for (LetterStats stats : candidates) {
            roll -= getWeight(stats.getLetter());
            if (roll < 0) {
                return stats.getLetter();
            }
        }
        return candidates.get(0).getLetter();
    }

    // bez pogodaka težina 7, sa svim pogocima 1
    private int getWeight(char letter) {
        return (HITS_PER_LETTER - getHits(letter)) * 2 + 1;
    }

    private int getHits(char letter) {
        Integer hits = levelHits.get(letter);
        if (hits == null) {
            return 0;
        }
        return hits;
    }

    private void playCurrentLetter() {
        if (currentLetter == null) {
            return;
        }
        setAnswerButtonsEnabled(false);
        long[] timings = MorseCode.toTimings(String.valueOf(currentLetter), MorseCode.DEFAULT_UNIT_MS);
        Runnable onFinished = () -> setAnswerButtonsEnabled(true);

        int mode = rgMode.getCheckedRadioButtonId();
        if (mode == R.id.rbSound) {
            morsePlayer.playSound(timings, onFinished);
        } else if (mode == R.id.rbScreen) {
            morsePlayer.playScreen(timings, flashView, onFinished);
        } else {
            morsePlayer.playVibration(timings, onFinished);
        }
    }

    private void checkAnswer(char answer) {
        if (!waitingForAnswer) {
            return;
        }
        waitingForAnswer = false;
        setAnswerButtonsEnabled(false);

        boolean correct = answer == currentLetter;
        dbHelper.addAnswer(currentLetter, correct);
        tvSignal.setText(MorseCode.toDisplay(MorseCode.getCode(currentLetter)));

        if (correct) {
            showFeedback("Tačno!  " + letterWithCode(currentLetter), COLOR_CORRECT);
        } else {
            showFeedback("Netačno. To je " + letterWithCode(currentLetter), COLOR_WRONG);
        }

        // tačan odgovor dodaje pogodak tom slovu, netačan oduzima jedan
        int hits = getHits(currentLetter);
        if (correct) {
            hits = Math.min(hits + 1, HITS_PER_LETTER);
        } else {
            hits = Math.max(hits - 1, 0);
        }
        levelHits.put(currentLetter, hits);
        updateLevelProgress();
        checkUnlock();

        handler.postDelayed(this::startRound, NEXT_QUESTION_DELAY);
    }

    private void checkUnlock() {
        if (getLevelProgress() < 100) {
            return;
        }
        if (answerButtons.size() == MorseCode.LEARNING_ORDER.length()) {
            return;
        }

        Character newLetter = dbHelper.unlockNextLetter();
        if (newLetter == null) {
            return;
        }

        levelHits.clear();
        addLetterButton(newLetter);
        updateLevel(dbHelper.getUnlockedLetters());
        updateLevelProgress();
        showFeedback("Novo slovo: " + letterWithCode(newLetter), COLOR_INFO);
        nextLetter = newLetter;

        if (answerButtons.size() == MorseCode.LEARNING_ORDER.length()) {
            Toast.makeText(this, "Otključao si sva slova!", Toast.LENGTH_LONG).show();
        }
    }

    // zbir pogodaka svih slova u odnosu na potreban broj
    private int getLevelProgress() {
        int totalHits = 0;
        for (Button button : answerButtons) {
            totalHits += getHits(button.getText().charAt(0));
        }
        int neededHits = HITS_PER_LETTER * answerButtons.size();
        return totalHits * 100 / neededHits;
    }

    private void updateLevelProgress() {
        int progress = getLevelProgress();
        tvLevelProgress.setText("Napredak nivoa: " + progress + "%");
        pbLevelProgress.setProgress(progress);
    }

    // npr. "A = · —"
    private String letterWithCode(char letter) {
        return letter + " = " + MorseCode.toDisplay(MorseCode.getCode(letter));
    }

    private void showFeedback(String text, int color) {
        tvFeedback.setText(text);
        tvFeedback.setTextColor(color);
    }

    private void setAnswerButtonsEnabled(boolean enabled) {
        for (Button button : answerButtons) {
            button.setEnabled(enabled);
        }
        btnReplay.setEnabled(enabled);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (waitingForAnswer) {
            // runda je prekinuta pre odgovora, isto slovo se pušta ponovo
            handler.postDelayed(this::playCurrentLetter, FIRST_PLAY_DELAY);
        } else {
            startRound();
        }
    }

    @Override
    protected void onPause() {
        morsePlayer.stop();
        handler.removeCallbacksAndMessages(null);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        morsePlayer.release();
        dbHelper.close();
        super.onDestroy();
    }
}
