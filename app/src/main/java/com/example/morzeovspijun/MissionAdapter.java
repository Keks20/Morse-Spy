package com.example.morzeovspijun;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

public class MissionAdapter extends BaseAdapter {

    private static final int COLOR_COMPLETED = Color.parseColor("#4CAF50");
    private static final int COLOR_AVAILABLE = Color.parseColor("#BB86FC");
    private static final int COLOR_LOCKED = Color.parseColor("#888888");

    private final Context context;
    private final List<Mission> missions;
    private final List<LetterStats> unlocked;
    private final List<Integer> completedIds;

    public MissionAdapter(Context context, List<Mission> missions, List<LetterStats> unlocked, List<Integer> completedIds) {
        this.context = context;
        this.missions = missions;
        this.unlocked = unlocked;
        this.completedIds = completedIds;
    }

    @Override
    public int getCount() {
        return missions.size();
    }

    @Override
    public Object getItem(int i) {
        return missions.get(i);
    }

    @Override
    public long getItemId(int i) {
        return missions.get(i).getId();
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        if (view == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_mission, viewGroup, false);
        }
        TextView tvNumber = view.findViewById(R.id.tvNumber);
        TextView tvStatus = view.findViewById(R.id.tvStatus);
        TextView tvTitle = view.findViewById(R.id.tvTitle);
        TextView tvBrief = view.findViewById(R.id.tvBrief);

        Mission mission = missions.get(i);
        tvNumber.setText("MISIJA " + mission.getId());
        tvTitle.setText(mission.getTitle());

        // sve se postavlja svaki put, jer ponovo korišćen red čuva stari izgled
        List<Character> missing = MissionData.getMissingLetters(mission, unlocked);
        if (completedIds.contains(mission.getId())) {
            view.setAlpha(1f);
            tvStatus.setText("Završena");
            tvStatus.setTextColor(COLOR_COMPLETED);
            tvBrief.setText(mission.getBrief());
        } else if (missing.isEmpty()) {
            view.setAlpha(1f);
            tvStatus.setText("Dostupna");
            tvStatus.setTextColor(COLOR_AVAILABLE);
            tvBrief.setText(mission.getBrief());
        } else {
            view.setAlpha(0.45f);
            tvStatus.setText("Zaključana");
            tvStatus.setTextColor(COLOR_LOCKED);
            tvBrief.setText("Potrebna slova: " + TextUtils.join(", ", missing));
        }
        return view;
    }
}
