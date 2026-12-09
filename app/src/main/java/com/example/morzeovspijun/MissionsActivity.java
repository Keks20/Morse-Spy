package com.example.morzeovspijun;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MissionsActivity extends AppCompatActivity {

    private Button btnBack;
    private ListView lvMissions;
    private TextView tvTitle;

    private DBHelper dbHelper;
    private List<Mission> missions;
    private List<LetterStats> unlocked;
    private List<Integer> completedIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_missions);

        connectViews();
        dbHelper = new DBHelper(this);
        missions = MissionData.getMissions();

        btnBack.setOnClickListener(v -> finish());
        tvTitle.setOnLongClickListener(v -> {
            unlockAllLetters();
            return true;
        });
        lvMissions.setOnItemClickListener((parent, view, position, id) -> openMission(missions.get(position)));
    }

    private void connectViews() {
        btnBack = findViewById(R.id.btnBack);
        lvMissions = findViewById(R.id.lvMissions);
        tvTitle = findViewById(R.id.tvTitle);
    }

    // učitava se ovde, da se posle završene misije odmah vidi novi status
    @Override
    protected void onResume() {
        super.onResume();
        loadMissions();
    }

    private void loadMissions() {
        unlocked = dbHelper.getUnlockedLetters();
        completedIds = new ArrayList<>();
        for (Mission mission : missions) {
            if (dbHelper.isMissionCompleted(mission.getId())) {
                completedIds.add(mission.getId());
            }
        }
        MissionAdapter adapter = new MissionAdapter(this, missions, unlocked, completedIds);
        lvMissions.setAdapter(adapter);
    }

    // skrivena prečica za brzu demonstraciju: dugi pritisak na naslov otključava sva slova
    private void unlockAllLetters() {
        while (dbHelper.unlockNextLetter() != null) {
            // otključava slovo po slovo dok ne ostane nijedno zaključano
        }
        loadMissions();
        Toast.makeText(this, "Sva slova su otključana", Toast.LENGTH_SHORT).show();
    }

    private void openMission(Mission mission) {
        List<Character> missing = MissionData.getMissingLetters(mission, unlocked);
        boolean completed = completedIds.contains(mission.getId());
        if (!missing.isEmpty() && !completed) {
            Toast.makeText(this, "Prvo otključaj slova: " + TextUtils.join(", ", missing), Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(MissionsActivity.this, MissionActivity.class);
        intent.putExtra("missionId", mission.getId());
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
