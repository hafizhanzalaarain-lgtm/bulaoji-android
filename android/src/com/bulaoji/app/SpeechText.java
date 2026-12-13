package com.bulaoji.app;

import java.util.ArrayList;
import java.util.List;

/** Plain-Java text handling for read-aloud (no Android classes, so it can be unit tested). */
final class SpeechText {
    private SpeechText() {}

    static final int EN = 0, ROMAN = 1, UR = 2, AR = 3;

    static boolean isArabicScript(char ch) {
        return ch >= 0x0600 && ch <= 0x06FF || ch >= 0x0750 && ch <= 0x077F || ch >= 0xFB50 && ch <= 0xFEFF;
    }

    /** Letters used in Urdu but not in Arabic: ٹ ڈ ڑ ں ے ھ ہ گ چ پ ژ ک ی */
    private static boolean urduLetter(char ch) {
        return "ٹڈڑںےھہگچپژکی".indexOf(ch) >= 0;
    }

    /** Splits a message into runs of one script: "I am coming / میں آ رہا ہوں" gives two parts. */
    static List<String> parts(String text) {
        List<String> out = new ArrayList<String>();
        StringBuilder cur = new StringBuilder();
        int curScript = -1; // 0 latin, 1 arabic script
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            int s = isArabicScript(ch) ? 1 : (ch < 0x80 && Character.isLetter(ch)) ? 0 : -1;
            if (s >= 0 && curScript >= 0 && s != curScript) {
                if (cur.toString().trim().length() > 0) out.add(cur.toString().trim());
                cur.setLength(0);
            }
            if (s >= 0) curScript = s;
            cur.append(ch);
        }
        if (cur.toString().trim().length() > 0) out.add(cur.toString().trim());
        return out;
    }

    static int languageOf(String part) {
        int arabicScript = 0, urdu = 0;
        for (int i = 0; i < part.length(); i++) {
            char ch = part.charAt(i);
            if (isArabicScript(ch)) {
                arabicScript++;
                if (urduLetter(ch)) urdu++;
            }
        }
        if (arabicScript > 0) return urdu > 0 ? UR : AR;
        return RomanUrdu.looksRomanUrdu(part) ? ROMAN : EN;
    }

    /** Text cleaned for speaking: no links, emoji or markdown; title and body joined with a pause. */
    static String clean(String title, String body) {
        String t = title == null ? "" : title.trim();
        String b = body == null ? "" : body.trim();
        String text = t.isEmpty() ? b : b.isEmpty() ? t : t + (t.matches(".*[.!?:۔؟]$") ? " " : ". ") + b;
        text = text.replaceAll("https?://\\S+", "").replaceAll("[\\p{So}\\p{Cn}\\p{Cs}*_#]", " ").replaceAll("\\s+", " ").replaceAll(" ([.,!?:])", "$1").trim();
        if (text.length() > 400) text = text.substring(0, 400);
        return text;
    }

}
