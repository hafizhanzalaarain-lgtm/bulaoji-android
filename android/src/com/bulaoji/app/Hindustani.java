package com.bulaoji.app;

import java.util.HashMap;
import java.util.Map;

/**
 * Roman Urdu to Devanagari, for the phone's Hindi voice. Spoken Urdu and Hindi are the same everyday language,
 * and Devanagari writes every vowel, so "main aa raha hoon" (मैं आ रहा हूँ) is read exactly as people say it.
 * Urdu sounds q, z, f use nukta letters (क़ ज़ फ़); kh / gh words from Arabic-Persian (khud, ghalat) are in the word list. The Hindi voice is installed on
 * almost every Android phone with Google text-to-speech, the Urdu one often is not.
 */
final class Hindustani {
    private Hindustani() {}

    private static final Map<String, String> WORDS = new HashMap<String, String>();

    private static void w(String deva, String... roman) {
        for (String r : roman) WORDS.put(r, deva);
    }

    static {
        // nasal endings, retroflex letters and English loanwords that letter rules cannot know
        w("मैं", "main", "mai", "mn", "mien");
        w("में", "mein", "me");
        w("हूँ", "hoon", "hun", "hu", "hon", "hoo");
        w("है", "hai", "he", "hy", "hay", "h");
        w("हैं", "hain", "hen", "hn", "hein");
        w("नहीं", "nahi", "nahin", "nhi", "nahe");
        w("हाँ", "haan", "han", "ha");
        w("कहाँ", "kahan", "kahaan", "kha");
        w("यहाँ", "yahan", "yahaan");
        w("वहाँ", "wahan", "wahaan", "vahan");
        w("क्यों", "kyun", "kyon", "kiun");
        w("क्या", "kya", "kia", "kiya");
        w("करें", "karein", "karen", "krein", "kren");
        w("करो", "karo", "kro");
        w("कर", "kar", "kr");
        w("दें", "dein", "den");
        w("जाएँ", "jaein", "jayen");
        w("आएँ", "aaein", "aayein", "aain");
        w("बताएँ", "batain", "bataein", "bataen");
        w("सकें", "sakein");
        w("जाऊँगा", "jaunga", "jaonga", "jaoonga");
        w("जाऊँगी", "jaungi", "jaongi");
        w("आऊँगा", "aaunga", "aunga", "aonga");
        w("आऊँगी", "aaungi", "aungi");
        w("करूँगा", "karunga", "karonga", "krunga");
        w("करूँगी", "karungi", "krungi");
        w("होगा", "hoga");
        w("आ", "aa", "a");
        w("आओ", "aao", "ao");
        w("आया", "aaya", "aya");
        w("आई", "aayi", "aai", "ayi");
        w("आए", "aaye", "aae", "aye");
        w("रहा", "raha", "rha");
        w("रही", "rahi", "rhi");
        w("रहे", "rahe", "rhe");
        w("आप", "aap", "ap", "app");
        w("यह", "yeh", "ye", "yh");
        w("वह", "woh", "wo", "vo", "voh");
        w("ठीक", "theek", "thik", "theak", "thk");
        w("ठीक है", "ok", "okay");
        w("थोड़ा", "thora", "thoda");
        w("थोड़ी", "thori", "thodi");
        w("बड़ा", "bara", "bada");
        w("बड़ी", "bari", "badi");
        w("छोटा", "chhota", "chota");
        w("गाड़ी", "gari", "gaari", "gadi");
        w("घंटा", "ghanta");
        w("घंटे", "ghante");
        w("पैसे", "paise", "pese", "paisay");
        w("रुपये", "rupay", "rupee", "rupees", "rs");
        w("भाई", "bhai", "bhae");
        w("साहब", "sahab", "sahib", "sb");
        w("शुक्रिया", "shukriya", "shukria", "shukrya");
        w("मेहरबानी", "meherbani", "mehrbani");
        w("अस्सलाम अलैकुम", "aoa", "assalamualaikum", "asalamualaikum");
        w("सलाम", "salam");
        w("मसला", "masla", "maslah");
        w("इंतज़ार", "intezar", "intizar");
        w("जल्दी", "jaldi");
        w("पहुँच", "pohanch", "pahunch", "pohnch", "puhanch");
        w("पहुँचा", "pohancha", "pahuncha");
        w("पहुँच गया", "pohanchgaya");
        w("गया", "gaya", "gya");
        w("गई", "gayi", "gai", "gyi");
        w("गए", "gaye", "gae", "gye");
        w("लिए", "liye", "liay", "lye");
        w("अभी", "abhi");
        w("आज", "aaj", "aj");
        w("बजे", "baje", "bajay");
        w("बाद", "baad", "bad");
        w("पहले", "pehle", "pehlay", "phle");
        w("साथ", "saath", "sath");
        w("चाहिए", "chahiye", "chahie", "chaiye");
        w("मुझे", "mujhe", "mujhy", "mjhe");
        w("और", "aur", "or");
        w("से", "se", "say", "sy");
        w("पर", "par", "pe", "py");
        w("को", "ko");
        w("का", "ka");
        w("की", "ki");
        w("के", "ke", "kay");
        w("भी", "bhi");
        w("जी", "ji", "jee");
        w("दरवाज़ा", "darwaza", "drwaza");
        w("बाहर", "bahar", "baahar");
        w("बिजली", "bijli");
        w("पानी", "pani", "paani");
        w("क़ीमत", "qeemat", "keemat", "qimat");
        w("पेशकश", "peshkash");
        w("ऑर्डर", "order", "orders");
        w("मिनट", "minute", "minat", "mint", "minutes", "mins", "min");
        w("कॉल", "call");
        w("फ़ोन", "phone", "fon");
        w("टाइम", "time", "taim");
        w("टेक्नीशियन", "technician", "technicians");
        w("लोकेशन", "location");
        w("रिक्वेस्ट", "request");
        w("रिपेयर", "repair");
        w("कन्फ़र्म", "confirm", "confirmed");
        w("एक्सेप्ट", "accept", "accepted");
        w("कैंसल", "cancel", "cancelled", "canceled");
        w("ऑफ़र", "offer");
        w("एसी", "ac");
        w("पंक्चर", "puncture", "panchar");
        w("प्लंबर", "plumber");
        w("इलेक्ट्रीशियन", "electrician");
        w("ख़ुद", "khud");
        w("ख़ुश", "khush");
        w("ख़त्म", "khatam", "khatm", "khatum");
        w("ख़बर", "khabar");
        w("ख़राब", "kharab", "khrab");
        w("ख़रीद", "khareed", "kharid");
        w("ख़ास", "khaas", "khas");
        w("ख़याल", "khayal", "khyal");
        w("ख़िदमत", "khidmat");
        w("ख़ाली", "khali", "khaali");
        w("ग़लत", "ghalat", "glt");
        w("ग़ैर", "ghair");
        w("खड़ा", "khara", "khada");
        w("खड़ी", "khari", "khadi");
        w("खड़े", "khare", "khade");
        w("पड़ा", "para", "pada");
        w("लड़का", "larka", "ladka");
        w("सुबह", "subah", "subha");
        w("शाम", "shaam", "sham");
        w("रात", "raat", "rat");
        w("दिन", "din");
        w("टायर", "tyre", "tire", "tyres");
        w("वायर", "wire");
        w("फ़ैन", "fan");
        w("लाइट", "light", "lights");
        w("गैस", "gas");
        w("सिलेंडर", "cylinder");
        w("गीज़र", "geyser", "geezer");
        w("बैटरी", "battery");
        w("इंजन", "engine");
        w("बाइक", "bike");
        w("कार", "car");
        w("सर्विस", "service");
        w("प्रॉब्लम", "problem");
        w("एड्रेस", "address");
        w("पेमेंट", "payment");
        w("प्राइस", "price");
        w("अकाउंट", "account");
        w("मैसेज", "message", "msg");
        w("चार्ज", "charge", "charges");
        w("फ़्रिज", "fridge");
        w("वॉशिंग मशीन", "washingmachine");
        w("मशीन", "machine");
        w("मिस्त्री", "mistri");
        w("चैट", "chat");
        w("गेट", "gate");
        w("डोर", "door");
        w("बेल", "bell");
        w("घंटी", "ghanti");
        w("नई", "nayi", "nai");
        w("नया", "naya", "nya");
        w("नए", "naye", "nae");
        w("बुकिंग", "booking");
        w("अपडेट", "update");
        w("रिव्यू", "review");
        w("वॉलेट", "wallet");
        w("फ़ीस", "fee", "fees");
        w("ऑनलाइन", "online");
        w("ऑफ़लाइन", "offline");
        w("सर", "sir");
        w("मैडम", "madam");
        w("प्लीज़", "please", "plz", "pls");
        w("सॉरी", "sorry");
    }

    /** Roman Urdu sentence to Devanagari; digits and punctuation are kept. */
    static String convert(String text) {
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
            if (i < text.length()) out.append(ch == '.' ? '।' : ch);
        }
        return out.toString();
    }

    private static String word(String w) {
        String known = WORDS.get(w);
        if (known != null) return known;
        String squeezed = w.replaceAll("([a-z])\\1{2,}", "$1"); // "bhaiii"
        known = WORDS.get(squeezed);
        if (known != null) return known;
        // infinitives are usually typed with a single a: jana, khana, karwana = jaana, khaana, karwaana
        if (squeezed.length() >= 4 && squeezed.endsWith("ana") && !squeezed.endsWith("aana")) {
            squeezed = squeezed.substring(0, squeezed.length() - 3) + "aana";
        }
        return rules(squeezed);
    }

    // ------------------------------------------------------------------ letter rules
    private static final String[][] CONS = {
            {"chh", "छ"}, {"kh", "ख"}, {"gh", "घ"}, {"sh", "श"}, {"ch", "च"}, {"th", "थ"}, {"ph", "फ"}, {"bh", "भ"},
            {"dh", "ध"}, {"jh", "झ"}, {"zh", "झ़"}, {"rh", "ढ़"},
            {"k", "क"}, {"g", "ग"}, {"j", "ज"}, {"t", "त"}, {"d", "द"}, {"n", "न"}, {"p", "प"}, {"b", "ब"}, {"m", "म"},
            {"y", "य"}, {"r", "र"}, {"l", "ल"}, {"v", "व"}, {"w", "व"}, {"s", "स"}, {"h", "ह"}, {"q", "क़"}, {"z", "ज़"},
            {"f", "फ़"}, {"c", "क"}, {"x", "क्स"},
    };
    /** {roman, independent letter, sign after a consonant} */
    private static final String[][] VOW = {
            {"aa", "आ", "ा"}, {"ee", "ई", "ी"}, {"ii", "ई", "ी"}, {"oo", "ऊ", "ू"}, {"uu", "ऊ", "ू"}, {"ai", "ऐ", "ै"},
            {"ay", "ऐ", "ै"}, {"ae", "ऐ", "ै"}, {"au", "औ", "ौ"}, {"ei", "ए", "े"}, {"ey", "ए", "े"},
            {"a", "अ", ""}, {"i", "इ", "ि"}, {"u", "उ", "ु"}, {"e", "ए", "े"}, {"o", "ओ", "ो"},
    };

    private static String rules(String w) {
        StringBuilder o = new StringBuilder();
        int i = 0, n = w.length();
        boolean prevCons = false; // last thing written was a consonant still waiting for its vowel
        while (i < n) {
            String[] v = match(VOW, w, i);
            if (v != null) {
                int len = v[0].length();
                boolean last = i + len >= n;
                String roman = v[0];
                // word-final short vowels are long in speech: raha, rahi, tu
                if (last && "a".equals(roman)) v = new String[]{"a", "आ", "ा"};
                else if (last && "i".equals(roman)) v = new String[]{"i", "ई", "ी"};
                else if (last && "u".equals(roman)) v = new String[]{"u", "ऊ", "ू"};
                o.append(prevCons ? v[2] : v[1]);
                prevCons = false;
                i += len;
                continue;
            }
            String[] c = match(CONS, w, i);
            if (c == null) { // not a letter we know
                i++;
                continue;
            }
            int len = c[0].length();
            boolean nextIsCons = i + len < n && match(VOW, w, i + len) == null;
            if ("n".equals(c[0]) && !prevCons && o.length() > 0 && nextIsCons) {
                o.append('ं'); // n before a consonant after a vowel: andar, pohanch
                i += len;
                continue;
            }
            if (prevCons) o.append('्'); // consonant cluster
            o.append(c[1]);
            prevCons = true;
            i += len;
        }
        return o.toString();
    }

    private static String[] match(String[][] table, String w, int i) {
        for (String[] t : table) {
            if (w.startsWith(t[0], i)) return t;
        }
        return null;
    }
}
