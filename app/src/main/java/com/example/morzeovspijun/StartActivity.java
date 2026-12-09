package com.example.morzeovspijun;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class StartActivity extends AppCompatActivity {

    private Button btnLearn;
    private Button btnSend;
    private Button btnMissions;
    private Button btnProgress;
    private Button btnInstructions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start);

        connectViews();

        btnLearn.setOnClickListener(v -> openLearn());
        btnSend.setOnClickListener(v -> openSend());
        btnMissions.setOnClickListener(v -> showComingSoon());
        btnProgress.setOnClickListener(v -> showComingSoon());
        btnInstructions.setOnClickListener(v -> openInstructions());
    }

    private void connectViews() {
        btnLearn = findViewById(R.id.btnLearn);
        btnSend = findViewById(R.id.btnSend);
        btnMissions = findViewById(R.id.btnMissions);
        btnProgress = findViewById(R.id.btnProgress);
        btnInstructions = findViewById(R.id.btnInstructions);
    }

    private void openLearn() {
        Intent intent = new Intent(StartActivity.this, LearnActivity.class);
        startActivity(intent);
    }

    private void openSend() {
        Intent intent = new Intent(StartActivity.this, SendActivity.class);
        startActivity(intent);
    }

    private void openInstructions() {
        Intent intent = new Intent(StartActivity.this, InstructionsActivity.class);
        startActivity(intent);
    }

    // privremeno, dok ti ekrani ne budu napravljeni
    private void showComingSoon() {
        Toast.makeText(this, "Ovaj deo stiže uskoro", Toast.LENGTH_SHORT).show();
    }
}
