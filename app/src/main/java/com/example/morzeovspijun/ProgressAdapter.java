package com.example.morzeovspijun;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.List;

public class ProgressAdapter extends BaseAdapter {

    private static final int COLOR_GOOD = Color.parseColor("#4CAF50");
    private static final int COLOR_MEDIUM = Color.parseColor("#BB86FC");
    private static final int COLOR_BAD = Color.parseColor("#CF6679");

    private final Context context;
    private final List<LetterStats> letters;

    public ProgressAdapter(Context context, List<LetterStats> letters) {
        this.context = context;
        this.letters = letters;
    }

    @Override
    public int getCount() {
        return letters.size();
    }

    @Override
    public Object getItem(int i) {
        return letters.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        // postojeći red se koristi ponovo, novi se pravi samo kad ga nema
        if (view == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_progress, viewGroup, false);
        }
        TextView tvLetter = view.findViewById(R.id.tvLetter);
        TextView tvCode = view.findViewById(R.id.tvCode);
        ProgressBar pbAccuracy = view.findViewById(R.id.pbAccuracy);
        TextView tvPercent = view.findViewById(R.id.tvPercent);

        LetterStats stats = letters.get(i);
        tvLetter.setText(String.valueOf(stats.getLetter()));

        // sve se postavlja svaki put, jer ponovo korišćen red čuva stari izgled
        if (!stats.isUnlocked()) {
            view.setAlpha(0.45f);
            tvCode.setText("Sledeće slovo");
            tvPercent.setText("");
            pbAccuracy.setVisibility(View.GONE);
            return view;
        }

        view.setAlpha(1f);
        tvCode.setText(MorseCode.toDisplay(MorseCode.getCode(stats.getLetter())));
        pbAccuracy.setVisibility(View.VISIBLE);

        if (stats.getTotal() == 0) {
            tvPercent.setText("—");
            pbAccuracy.setProgress(0);
        } else {
            int accuracy = stats.getAccuracy();
            tvPercent.setText(accuracy + "%");
            pbAccuracy.setProgress(accuracy);
            pbAccuracy.setProgressTintList(ColorStateList.valueOf(getAccuracyColor(accuracy)));
        }
        return view;
    }

    private int getAccuracyColor(int accuracy) {
        if (accuracy >= 90) {
            return COLOR_GOOD;
        } else if (accuracy >= 70) {
            return COLOR_MEDIUM;
        } else {
            return COLOR_BAD;
        }
    }
}
