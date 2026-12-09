package com.example.morzeovspijun;

public class LetterStats {
    private char letter;
    private int position;
    private int correct;
    private int wrong;
    private boolean unlocked;

    public LetterStats(char letter, int position, int correct, int wrong, boolean unlocked) {
        this.letter = letter;
        this.position = position;
        this.correct = correct;
        this.wrong = wrong;
        this.unlocked = unlocked;
    }

    public char getLetter() { return letter; }
    public void setLetter(char letter) { this.letter = letter; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    public int getCorrect() { return correct; }
    public void setCorrect(int correct) { this.correct = correct; }
    public int getWrong() { return wrong; }
    public void setWrong(int wrong) { this.wrong = wrong; }
    public boolean isUnlocked() { return unlocked; }
    public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; }

    public int getTotal() {
        return correct + wrong;
    }

    public int getAccuracy() {
        if (getTotal() == 0) {
            return 0;
        }
        return correct * 100 / getTotal();
    }
}
