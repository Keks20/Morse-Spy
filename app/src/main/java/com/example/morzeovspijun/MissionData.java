package com.example.morzeovspijun;

import java.util.ArrayList;
import java.util.List;

public final class MissionData {

    private MissionData() { }

    public static List<Mission> getMissions() {
        List<Mission> missions = new ArrayList<>();
        missions.add(new Mission(1, "Prvi kontakt",
                "Agent iz štaba proverava vezu. Dešifruj njegov kratki pozdrav.", "TIM"));
        missions.add(new Mission(2, "Signal iz luke",
                "Brod u luci javlja da je spreman. Šta je spremno?", "RADAR"));
        missions.add(new Mission(3, "Agent u gradu",
                "Štab prati kretanje svog čoveka. Gde je on sada?", "AGENT U GRADU"));
        missions.add(new Mission(4, "Noćna smena",
                "Svetionik šalje poruku bljeskom. Ko je poslao signal?", "SVETIONIK"));
        missions.add(new Mission(5, "Poslednji izveštaj",
                "Stiže završna poruka iz štaba. Dešifruj je do kraja.", "MISIJA ZAVRSENA"));
        return missions;
    }

    public static Mission getMission(int id) {
        for (Mission mission : getMissions()) {
            if (mission.getId() == id) {
                return mission;
            }
        }
        return null;
    }

    // slova iz poruke koja igrač još nije otključao; prazna lista znači da je misija dostupna
    public static List<Character> getMissingLetters(Mission mission, List<LetterStats> unlocked) {
        List<Character> unlockedLetters = new ArrayList<>();
        for (LetterStats stats : unlocked) {
            unlockedLetters.add(stats.getLetter());
        }

        List<Character> missing = new ArrayList<>();
        String message = mission.getMessage();
        for (int i = 0; i < message.length(); i++) {
            char c = message.charAt(i);
            if (c != ' ' && !unlockedLetters.contains(c) && !missing.contains(c)) {
                missing.add(c);
            }
        }
        return missing;
    }
}
