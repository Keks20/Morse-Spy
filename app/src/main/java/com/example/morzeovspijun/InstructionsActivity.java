package com.example.morzeovspijun;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class InstructionsActivity extends AppCompatActivity {

    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instructions);

        connectViews();
        btnBack.setOnClickListener(v -> finish());
    }

    private void connectViews() {
        btnBack = findViewById(R.id.btnBack);
    }
}
