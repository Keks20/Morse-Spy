package com.example.morzeovspijun;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    // na početku su otključana samo prva dva slova (E i T)
    private static final int START_UNLOCKED = 2;

    public DBHelper(Context context) {
        super(context, "MorzeovSpijun.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase DB) {
        DB.execSQL("create Table Letters(letter TEXT primary key, position INTEGER, correct INTEGER, wrong INTEGER, unlocked INTEGER)");
        DB.execSQL("create Table Missions(id INTEGER primary key, completed INTEGER)");
        insertLetters(DB);
    }

    @Override
    public void onUpgrade(SQLiteDatabase DB, int i, int ii) {
        DB.execSQL("drop Table if exists Letters");
        DB.execSQL("drop Table if exists Missions");
        onCreate(DB);
    }

    // ovde se koristi DB iz onCreate, jer getWritableDatabase tada još ne sme da se pozove
    private void insertLetters(SQLiteDatabase DB) {
        String order = MorseCode.LEARNING_ORDER;
        for (int i = 0; i < order.length(); i++) {
            ContentValues contentValues = new ContentValues();
            contentValues.put("letter", String.valueOf(order.charAt(i)));
            contentValues.put("position", i + 1);
            contentValues.put("correct", 0);
            contentValues.put("wrong", 0);
            contentValues.put("unlocked", i < START_UNLOCKED ? 1 : 0);
            DB.insert("Letters", null, contentValues);
        }
    }

    public List<LetterStats> getAllLetters() {
        SQLiteDatabase DB = this.getReadableDatabase();
        Cursor cursor = DB.rawQuery("Select letter, position, correct, wrong, unlocked from Letters order by position", null);
        List<LetterStats> letters = readLetters(cursor);
        cursor.close();
        return letters;
    }

    public List<LetterStats> getUnlockedLetters() {
        SQLiteDatabase DB = this.getReadableDatabase();
        Cursor cursor = DB.rawQuery("Select letter, position, correct, wrong, unlocked from Letters where unlocked = ? order by position", new String[]{"1"});
        List<LetterStats> letters = readLetters(cursor);
        cursor.close();
        return letters;
    }

    public LetterStats getLetter(char letter) {
        letter = Character.toUpperCase(letter);
        SQLiteDatabase DB = this.getReadableDatabase();
        Cursor cursor = DB.rawQuery("Select letter, position, correct, wrong, unlocked from Letters where letter = ?", new String[]{String.valueOf(letter)});
        List<LetterStats> letters = readLetters(cursor);
        cursor.close();
        if (letters.isEmpty()) {
            return null;
        }
        return letters.get(0);
    }

    public Boolean addAnswer(char letter, boolean correct) {
        LetterStats stats = getLetter(letter);
        if (stats == null) {
            return false;
        }

        SQLiteDatabase DB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        if (correct) {
            contentValues.put("correct", stats.getCorrect() + 1);
        } else {
            contentValues.put("wrong", stats.getWrong() + 1);
        }
        long result = DB.update("Letters", contentValues, "letter=?", new String[]{String.valueOf(stats.getLetter())});
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public Character unlockNextLetter() {
        SQLiteDatabase DB = this.getWritableDatabase();
        Cursor cursor = DB.rawQuery("Select letter from Letters where unlocked = ? order by position limit 1", new String[]{"0"});
        if (!cursor.moveToFirst()) {
            cursor.close();
            return null;   // sva slova su već otključana
        }
        String letter = cursor.getString(0);
        cursor.close();

        ContentValues contentValues = new ContentValues();
        contentValues.put("unlocked", 1);
        long result = DB.update("Letters", contentValues, "letter=?", new String[]{letter});
        if (result == -1) {
            return null;
        }
        return letter.charAt(0);
    }

    public Boolean resetProgress() {
        SQLiteDatabase DB = this.getWritableDatabase();

        ContentValues contentValues = new ContentValues();
        contentValues.put("correct", 0);
        contentValues.put("wrong", 0);
        contentValues.put("unlocked", 0);
        long result = DB.update("Letters", contentValues, null, null);
        if (result == -1) {
            return false;
        }

        ContentValues unlockValues = new ContentValues();
        unlockValues.put("unlocked", 1);
        result = DB.update("Letters", unlockValues, "position <= ?", new String[]{String.valueOf(START_UNLOCKED)});
        if (result == -1) {
            return false;
        }

        DB.delete("Missions", null, null);
        return true;
    }

    public Boolean isMissionCompleted(int id) {
        SQLiteDatabase DB = this.getReadableDatabase();
        Cursor cursor = DB.rawQuery("Select completed from Missions where id = ?", new String[]{String.valueOf(id)});
        boolean completed = false;
        if (cursor.moveToFirst()) {
            completed = cursor.getInt(0) == 1;
        }
        cursor.close();
        return completed;
    }

    public Boolean completeMission(int id) {
        SQLiteDatabase DB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("id", id);
        contentValues.put("completed", 1);
        // replace upisuje novi red, a ako misija sa tim id već postoji, menja postojeći
        long result = DB.replace("Missions", null, contentValues);
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public int getCompletedMissionCount() {
        SQLiteDatabase DB = this.getReadableDatabase();
        Cursor cursor = DB.rawQuery("Select count(*) from Missions where completed = ?", new String[]{"1"});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // kolone u upitu idu redom: letter, position, correct, wrong, unlocked
    private List<LetterStats> readLetters(Cursor cursor) {
        List<LetterStats> letters = new ArrayList<>();
        while (cursor.moveToNext()) {
            char letter = cursor.getString(0).charAt(0);
            int position = cursor.getInt(1);
            int correct = cursor.getInt(2);
            int wrong = cursor.getInt(3);
            boolean unlocked = cursor.getInt(4) == 1;
            letters.add(new LetterStats(letter, position, correct, wrong, unlocked));
        }
        return letters;
    }
}
