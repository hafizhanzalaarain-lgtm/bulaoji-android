package com.bulaoji.app;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Roman Urdu ("main aa raha hoon") to Urdu script ("میں آ رہا ہوں"), so the Urdu voice reads it in Urdu style
 * instead of an English voice spelling it out. Common words come from a word list, the rest from letter rules.
 */
final class RomanUrdu {
    private RomanUrdu() {}

    private static final Map<String, String> WORDS = new HashMap<String, String>();
    private static final Set<String> MARKERS = new HashSet<String>();

    private static void w(String urdu, String... roman) {
        for (String r : roman) WORDS.put(r, urdu);
    }

    static {
        w("میں", "main", "mein", "mai", "me", "mn", "mien");
        w("آ", "aa", "a");
        w("آؤ", "aao", "ao");
        w("آئیں", "aaein", "aayein", "aain");
        w("آیا", "aaya", "aya");
        w("آئی", "aayi", "aai", "ayi");
        w("آئے", "aaye", "aae", "aye");
        w("رہا", "raha", "rha");
        w("رہی", "rahi", "rhi");
        w("رہے", "rahe", "rhe");
        w("ہوں", "hoon", "hun", "hu", "hon", "hoo");
        w("ہے", "hai", "he", "hy", "hay", "h");
        w("ہیں", "hain", "hen", "hn", "hein");
        w("ہو", "ho");
        w("تھا", "tha");
        w("تھی", "thi");
        w("تھے", "thay", "the");
        w("آپ", "aap", "ap", "app");
        w("تم", "tum");
        w("ہم", "hum", "ham");
        w("وہ", "woh", "wo", "vo", "voh");
        w("یہ", "yeh", "ye", "yah", "yh");
        w("کیا", "kya", "kia", "kiya");
        w("کیوں", "kyun", "kyon", "kiun");
        w("کب", "kab");
        w("کہاں", "kahan", "kahaan", "kha");
        w("کتنا", "kitna");
        w("کتنی", "kitni");
        w("کتنے", "kitne");
        w("کون", "kaun", "kon");
        w("کیسے", "kaise", "kese", "kaisay");
        w("نہیں", "nahi", "nahin", "nai", "nhi", "nahe");
        w("ہاں", "haan", "han", "ha", "hn");
        w("جی", "ji", "jee");
        w("کا", "ka");
        w("کی", "ki");
        w("کے", "ke", "kay");
        w("کو", "ko");
        w("سے", "se", "say", "sy");
        w("پر", "par", "pe", "py");
        w("اور", "aur", "or");
        w("بھی", "bhi");
        w("لیے", "liye", "liay", "lye");
        w("ابھی", "abhi");
        w("آج", "aaj", "aj");
        w("کل", "kal");
        w("جلدی", "jaldi");
        w("تھوڑا", "thora", "thoda");
        w("تھوڑی", "thori", "thodi");
        w("دیر", "der", "dair");
        w("منٹ", "minute", "minat", "mint", "minutes", "mins", "min");
        w("گھنٹہ", "ghanta");
        w("بجے", "baje", "bajay");
        w("گھر", "ghar");
        w("راستے", "raste", "rastay");
        w("پہنچ", "pohanch", "pahunch", "pohnch", "puhanch");
        w("گیا", "gaya", "gya");
        w("گئی", "gayi", "gai", "gyi");
        w("گئے", "gaye", "gae", "gye");
        w("کر", "kar", "kr");
        w("کرو", "karo", "kro");
        w("کریں", "karein", "karen", "krein", "kren");
        w("کرنا", "karna", "krna");
        w("کروں", "karun", "karoon");
        w("دیں", "dein", "den");
        w("دو", "do");
        w("دیا", "diya", "dia");
        w("لے", "le", "lay");
        w("لو", "lo");
        w("جا", "ja");
        w("جاؤ", "jao");
        w("جائیں", "jaein", "jayen");
        w("ٹھیک", "theek", "thik", "theak", "thk");
        w("اچھا", "acha", "accha", "achha", "acha");
        w("بھائی", "bhai", "bhae");
        w("صاحب", "sahab", "sahib", "sb");
        w("شکریہ", "shukriya", "shukria", "shukrya");
        w("مہربانی", "meherbani", "mehrbani");
        w("سلام", "salam", "slam", "aoa");
        w("پیسے", "paise", "pese", "paisay");
        w("روپے", "rupay", "rupee", "rupees", "rs");
        w("کام", "kaam", "kam");
        w("مسئلہ", "masla", "maslah", "masala");
        w("دروازہ", "darwaza", "drwaza");
        w("باہر", "bahar", "baahar");
        w("اندر", "andar");
        w("انتظار", "intezar", "intizar", "wait");
        w("مجھے", "mujhe", "mujhy", "mjhe");
        w("آپ کو", "apko", "aapko");
        w("میرا", "mera");
        w("میری", "meri");
        w("میرے", "mere", "meray");
        w("آپ کا", "apka", "aapka");
        w("آپ کی", "apki", "aapki");
        w("بات", "baat", "bat");
        w("فون", "phone", "fon");
        w("کال", "call", "kaal");
        w("آرڈر", "order");
        w("ٹیکنیشن", "technician");
        w("لوکیشن", "location");
        w("نیا", "naya", "nya");
        w("نئی", "nayi", "nai");
        w("پہلے", "pehle", "pehlay", "phle");
        w("بعد", "baad", "bad");
        w("ساتھ", "saath", "sath");
        w("والا", "wala", "waala");
        w("والی", "wali", "waali");
        w("والے", "wale", "waale");
        w("سکتا", "sakta");
        w("سکتی", "sakti");
        w("چاہیے", "chahiye", "chahie", "chaiye");
        w("بتائیں", "batain", "bataein", "bataen");
        w("بتاؤ", "batao");
        w("ٹائم", "time", "taim");
        w("قیمت", "qeemat", "keemat", "qimat");
        w("پیشکش", "peshkash");
        w("جاؤں گا", "jaunga", "jaonga", "jaoonga");
        w("جاؤں گی", "jaungi", "jaongi");
        w("آؤں گا", "aaunga", "aunga", "aonga");
        w("آؤں گی", "aaungi", "aungi");
        w("کروں گا", "karunga", "karonga", "krunga");
        w("کروں گی", "karungi", "krungi");
        w("ہوں گا", "hounga", "hunga");
        w("کنفرم", "confirm", "confirmed");
        w("ریکویسٹ", "request");
        w("ریپیئر", "repair");
        w("ایکسیپٹ", "accept", "accepted");
        w("کینسل", "cancel", "cancelled", "canceled");
        w("اے سی", "ac");
        w("بجلی", "bijli");
        w("پانی", "pani", "paani");
        w("گاڑی", "gari", "gaari", "gadi");
        w("پنکچر", "puncture", "panchar");
        w("پلمبر", "plumber");
        w("الیکٹریشن", "electrician");
        w("ٹھیک ہے", "thk", "okay", "ok");
        w("کھڑا", "khara", "khada");
        w("کھڑی", "khari", "khadi");
        w("کھول", "khol");
        w("گیٹ", "gate");
        w("چیٹ", "chat");
        w("آفر", "offer");
        w("بکنگ", "booking");
        w("اپڈیٹ", "update");
        w("خود", "khud");
        w("خوش", "khush");
        w("ختم", "khatam", "khatm");
        w("خبر", "khabar");
        w("خراب", "kharab");
        w("غلط", "ghalat");
        w("صبح", "subah", "subha");
        w("دن", "din");
        w("رات", "raat");
        w("ٹائر", "tyre", "tire");
        String[] markers = {"hoon", "hun", "hai", "hain", "raha", "rahi", "rahe", "aap", "kya", "kia", "nahi", "nahin", "nhi",
                "mein", "mujhe", "tum", "theek", "thik", "bhai", "gaya", "gayi", "karo", "karein", "kro", "liye", "abhi", "haan",
                "acha", "accha", "shukriya", "ghar", "pohanch", "pahunch", "jaldi", "kahan", "kitna", "paise", "rupay", "baje",
                "wala", "wali", "jaunga", "aaunga", "karunga", "saath", "pehle", "kaise", "kyun", "aaj", "tha", "thi", "sahab", "masla", "chahiye", "ka", "ki",
                "ke", "ko", "se", "aa", "nayi", "naya", "naye", "dein", "khara", "bahar", "darwaza", "khol", "subah", "raha", "jana", "karwana", "hoga", "gari", "aaya", "aayi", "jee", "ji", "batao", "bataein", "kal", "kar", "ho", "hy", "yeh", "woh"};
        for (String m : markers) MARKERS.add(m);
    }

    /** True when Latin-letter text looks like Roman Urdu rather than English. */
    static boolean looksRomanUrdu(String text) {
        String[] tokens = text.toLowerCase(Locale.ROOT).split("[^a-z]+");
        int words = 0, hits = 0;
        for (String t : tokens) {
            if (t.isEmpty()) continue;
            words++;
            if (MARKERS.contains(t)) hits++;
        }
        return hits >= 2 || (hits == 1 && words <= 8);
    }

    /** Roman Urdu to Urdu script; numbers and punctuation are kept. */
    static String toUrdu(String text) {
        StringBuilder out = new StringBuilder();
        StringBuilder word = new StringBuilder();
        for (int i = 0; i <= text.length(); i++) {
            char ch = i < text.length() ? text.charAt(i) : ' ';
            if (ch < 0x80 && Character.isLetter(ch)) {
                word.append(Character.toLowerCase(ch));
                continue;
            }
            if (word.length() > 0) {
                out.append(word(word.toString()));
                word.setLength(0);
            }
            if (i < text.length()) {
                if (ch == '?') out.append('؟');
                else if (ch == ',') out.append('،');
                else if (ch == '.') out.append('۔');
                else out.append(ch);
            }
        }
        return out.toString();
    }

    private static String word(String w) {
        String known = WORDS.get(w);
        if (known != null) return known;
        // collapse repeated letters people type for emphasis ("bhaiii")
        w = w.replaceAll("([a-z])\\1{2,}", "$1");
        known = WORDS.get(w);
        if (known != null) return known;
        return rules(w);
    }

    private static final String[][] DIGRAPHS = {
            {"kh", "کھ"}, {"gh", "گھ"}, {"sh", "ش"}, {"ch", "چ"}, {"th", "تھ"}, {"ph", "پھ"}, {"bh", "بھ"}, {"dh", "دھ"},
            {"jh", "جھ"}, {"zh", "ژ"}, {"aa", "ا"}, {"ee", "ی"}, {"oo", "و"}, {"ai", "ے"}, {"au", "و"}, {"ou", "و"},
    };

    private static final Map<Character, String> LETTERS = new HashMap<Character, String>();

    static {
        String[] map = {"b", "ب", "c", "ک", "d", "د", "f", "ف", "g", "گ", "h", "ہ", "j", "ج", "k", "ک", "l", "ل", "m", "م",
                "n", "ن", "p", "پ", "q", "ق", "r", "ر", "s", "س", "t", "ت", "v", "و", "w", "و", "x", "کس", "y", "ی", "z", "ز"};
        for (int i = 0; i < map.length; i += 2) LETTERS.put(map[i].charAt(0), map[i + 1]);
    }

    /** Letter rules: short vowels are not written inside a word, as in Urdu; long vowels and word-initial vowels are. */
    private static String rules(String w) {
        StringBuilder o = new StringBuilder();
        int n = w.length();
        int i = 0;
        while (i < n) {
            boolean first = i == 0;
            boolean last;
            String two = i + 1 < n ? w.substring(i, i + 2) : "";
            String hit = null;
            for (String[] d : DIGRAPHS) {
                if (d[0].equals(two)) {
                    hit = d[1];
                    break;
                }
            }
            if (hit != null) {
                last = i + 2 >= n;
                if (first && "ا".equals(hit)) hit = "آ";
                else if (first && ("ی".equals(hit) || "و".equals(hit) || "ے".equals(hit))) hit = "ا" + hit;
                if ("ے".equals(hit) && !last) hit = "ی";
                o.append(hit);
                i += 2;
                continue;
            }
            char c = w.charAt(i);
            last = i + 1 >= n;
            switch (c) {
                case 'a':
                    if (first) o.append("ا");
                    else if (last) o.append("ا");
                    break;
                case 'e':
                    if (first) o.append("ای");
                    else if (last) o.append("ے");
                    else o.append("ی");
                    break;
                case 'i':
                    if (first) o.append("ا");
                    else if (last) o.append("ی");
                    break;
                case 'o':
                    if (first) o.append("او");
                    else o.append("و");
                    break;
                case 'u':
                    if (first) o.append("ا");
                    else if (last) o.append("و");
                    break;
                case 'n':
                    // nasal n at the end after a long vowel: hain, main, hoon
                    o.append(last && i > 0 && "aeiou".indexOf(w.charAt(i - 1)) >= 0 && n > 2 ? "ں" : "ن");
                    break;
                default:
                    String m = LETTERS.get(c);
                    if (m != null) o.append(m);
            }
            i++;
        }
        return o.toString();
    }
}
