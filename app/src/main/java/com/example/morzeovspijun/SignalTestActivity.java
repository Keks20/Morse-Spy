package com.example.morzeovspijun;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// privremen ekran za proveru signala, u fazi 3 ga menja LearnActivity
public class SignalTestActivity extends AppCompatActivity {

    private EditText etText;
    private TextView tvCode;
    private View flashView;
    private Button btnVibration;
    private Button btnSound;
    private Button btnScreen;
    private Button btnStop;
    private Button btnBack;

    private MorsePlayer morsePlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signal_test);

        connectViews();
        morsePlayer = new MorsePlayer(this);

        btnVibration.setOnClickListener(v -> playVibration());
        btnSound.setOnClickListener(v -> playSound());
        btnScreen.setOnClickListener(v -> playScreen());
        btnStop.setOnClickListener(v -> stopSignal());
        btnBack.setOnClickListener(v -> finish());

        etText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                updateCode();
            }
        });
        updateCode();
    }

    private void connectViews() {
        etText = findViewById(R.id.etText);
        tvCode = findViewById(R.id.tvCode);
        flashView = findViewById(R.id.flashView);
        btnVibration = findViewById(R.id.btnVibration);
        btnSound = findViewById(R.id.btnSound);
        btnScreen = findViewById(R.id.btnScreen);
        btnStop = findViewById(R.id.btnStop);
        btnBack = findViewById(R.id.btnBack);
    }

    // slova odvojena sa tri razmaka, reči kosom crtom
    private void updateCode() {
        String text = etText.getText().toString();
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == ' ') {
                if (result.length() > 0) {
                    result.append("   /");
                }
                continue;
            }
            String code = MorseCode.getCode(c);
            if (code == null) {
                continue;
            }
            if (result.length() > 0) {
                result.append("   ");
            }
            result.append(MorseCode.toDisplay(code));
        }
        tvCode.setText(result.toString());
    }

    private long[] getTimings() {
        String text = etText.getText().toString();
        long[] timings = MorseCode.toTimings(text, MorseCode.DEFAULT_UNIT_MS);
        if (timings.length == 0) {
            Toast.makeText(this, "Upiši bar jedno slovo ili cifru", Toast.LENGTH_SHORT).show();
            return null;
        }
        return timings;
    }

    private void playVibration() {
        long[] timings = getTimings();
        if (timings == null) {
            return;
        }
        setPlayButtonsEnabled(false);
        morsePlayer.playVibration(timings, () -> setPlayButtonsEnabled(true));
    }

    private void playSound() {
        long[] timings = getTimings();
        if (timings == null) {
            return;
        }
        setPlayButtonsEnabled(false);
        morsePlayer.playSound(timings, () -> setPlayButtonsEnabled(true));
    }

    private void playScreen() {
        long[] timings = getTimings();
        if (timings == null) {
            return;
        }
        setPlayButtonsEnabled(false);
        morsePlayer.playScreen(timings, flashView, () -> setPlayButtonsEnabled(true));
    }

    // stop briše i zakazani onFinished, pa se dugmad ovde vraćaju ručno
    private void stopSignal() {
        morsePlayer.stop();
        setPlayButtonsEnabled(true);
    }

    private void setPlayButtonsEnabled(boolean enabled) {
        btnVibration.setEnabled(enabled);
        btnSound.setEnabled(enabled);
        btnScreen.setEnabled(enabled);
    }

    @Override
    protected void onPause() {
        stopSignal();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        morsePlayer.release();
        super.onDestroy();
    }
}
