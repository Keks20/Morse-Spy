package com.example.morzeovspijun;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MorseCode {

    public static final int DEFAULT_UNIT_MS = 150;

    // redosled otključavanja, od najjednostavnijih znakova
    public static final String LEARNING_ORDER = "ETIANMSURWDKGOHVFLPJBXCYZQ0123456789";

    private static final Map<Character, String> CODES = new LinkedHashMap<>();

    static {
        CODES.put('A', ".-");
        CODES.put('B', "-...");
        CODES.put('C', "-.-.");
        CODES.put('D', "-..");
        CODES.put('E', ".");
        CODES.put('F', "..-.");
        CODES.put('G', "--.");
        CODES.put('H', "....");
        CODES.put('I', "..");
        CODES.put('J', ".---");
        CODES.put('K', "-.-");
        CODES.put('L', ".-..");
        CODES.put('M', "--");
        CODES.put('N', "-.");
        CODES.put('O', "---");
        CODES.put('P', ".--.");
        CODES.put('Q', "--.-");
        CODES.put('R', ".-.");
        CODES.put('S', "...");
        CODES.put('T', "-");
        CODES.put('U', "..-");
        CODES.put('V', "...-");
        CODES.put('W', ".--");
        CODES.put('X', "-..-");
        CODES.put('Y', "-.--");
        CODES.put('Z', "--..");
        CODES.put('0', "-----");
        CODES.put('1', ".----");
        CODES.put('2', "..---");
        CODES.put('3', "...--");
        CODES.put('4', "....-");
        CODES.put('5', ".....");
        CODES.put('6', "-....");
        CODES.put('7', "--...");
        CODES.put('8', "---..");
        CODES.put('9', "----.");
    }

    private MorseCode() { }

    public static String getCode(char letter) {
        return CODES.get(Character.toUpperCase(letter));
    }

    public static Character getLetter(String code) {
        for (Map.Entry<Character, String> entry : CODES.entrySet()) {
            if (entry.getValue().equals(code)) {
                return entry.getKey();
            }
        }
        return null;
    }

    // ".-" postaje "· —"
    public static String toDisplay(String code) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < code.length(); i++) {
            if (i > 0) {
                result.append(' ');
            }
            if (code.charAt(i) == '.') {
                result.append("·");
            } else {
                result.append("—");
            }
        }
        return result.toString();
    }

    // niz ide pauza, signal, pauza, signal... i počinje pauzom 0
    public static long[] toTimings(String text, int unitMs) {
        List<Long> timings = new ArrayList<>();
        long pause = 0;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (c == ' ') {
                // razmak između reči, ali ne na samom početku
                if (!timings.isEmpty()) {
                    pause = 7L * unitMs;
                }
                continue;
            }

            String code = getCode(c);
            if (code == null) {
                continue;
            }

            for (int j = 0; j < code.length(); j++) {
                timings.add(pause);
                if (code.charAt(j) == '.') {
                    timings.add((long) unitMs);
                } else {
                    timings.add(3L * unitMs);
                }
                pause = unitMs;
            }
            pause = 3L * unitMs;
        }

        long[] result = new long[timings.size()];
        for (int i = 0; i < timings.size(); i++) {
            result[i] = timings.get(i);
        }
        return result;
    }
}
