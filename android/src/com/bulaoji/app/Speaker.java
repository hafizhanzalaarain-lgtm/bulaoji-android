package com.bulaoji.app;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Reads new orders and messages aloud, for people who cannot read. Uses the phone's own text-to-speech engine.
 * A message is split by script, and each part gets its own voice:
 *  - Roman Urdu ("main aa raha hoon") is turned into Devanagari for the Hindi voice, which speaks everyday Urdu
 *    naturally and is on almost every phone; with no Hindi voice, the Urdu voice reads it in Urdu script;
 *  - Urdu script is read by the Urdu voice (if the phone lacks it, the person is asked once to install it);
 *  - Arabic by the Arabic voice, English by an English voice.
 * On by default; "Bolna band karein" on a notification turns it off, the app icon shortcut turns it back on.
 */
final class Speaker {
    private static final String PREFS = "speak";
    private static final long IDLE_SHUTDOWN_MS = 90000;
    private static final int ASK_VOICE_NOTIF = 4203;

    private static TextToSpeech tts;
    private static boolean ready;
    private static final List<String> waiting = new ArrayList<String>();
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static Context appContext;
    private static final Runnable shutdown = new Runnable() {
        @Override
        public void run() {
            if (tts != null) {
                tts.shutdown();
                tts = null;
                ready = false;
            }
        }
    };

    private Speaker() {}

    static boolean enabled(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("on", true);
    }

    static void setEnabled(Context c, boolean on) {
        SharedPreferences.Editor e = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit();
        e.putBoolean("on", on).apply();
        if (!on) main.post(new Runnable() {
            @Override
            public void run() {
                if (tts != null) tts.stop();
                waiting.clear();
            }
        });
    }

    // ------------------------------------------------------------------ speaking
    /** Speak after the alert sound (cha-ching / ding) has played. Safe from any thread. */
    static void say(Context c, String title, String body) {
        if (!enabled(c)) return;
        if (!Sounds.ringerAllowsSound(c)) return;
        final String said = SpeechText.clean(title, body);
        if (said.replaceAll("[\\p{P}\\s]", "").isEmpty()) return;
        appContext = c.getApplicationContext();
        main.post(new Runnable() {
            @Override
            public void run() {
                enqueue(appContext, said);
            }
        });
    }

    /** Speak right away because the user asked (test voice, speaker icon on an alert). Ignores the on/off switch. */
    static void sayNow(Context c, String title, String body) {
        final String said = SpeechText.clean(title, body);
        if (said.replaceAll("[\\p{P}\\s]", "").isEmpty()) return;
        appContext = c.getApplicationContext();
        main.post(new Runnable() {
            @Override
            public void run() {
                if (tts != null) tts.stop();
                waiting.clear();
                enqueue(appContext, said);
            }
        });
    }

    private static void enqueue(Context c, String text) {
        main.removeCallbacks(shutdown);
        main.postDelayed(shutdown, IDLE_SHUTDOWN_MS);
        if (waiting.size() > 6) waiting.remove(0);
        waiting.add(text);
        if (tts == null) {
            ready = false;
            tts = new TextToSpeech(c, new TextToSpeech.OnInitListener() {
                @Override
                public void onInit(final int status) {
                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            if (tts == null) return;
                            if (status != TextToSpeech.SUCCESS) {
                                tts.shutdown();
                                tts = null;
                                waiting.clear();
                                return;
                            }
                            tts.setAudioAttributes(new AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
                            ready = true;
                            flush();
                        }
                    });
                }
            });
            return;
        }
        if (ready) flush();
    }

    private static int seq;

    private static void flush() {
        while (!waiting.isEmpty()) {
            String message = waiting.remove(0);
            boolean first = true;
            for (String part : SpeechText.parts(message)) {
                String[] spoken = voiceFor(part);
                if (spoken == null) continue;
                // pause so the cha-ching / ding is heard first, and a short breath between languages
                tts.playSilentUtterance(first ? 1200 : 350, TextToSpeech.QUEUE_ADD, "gap" + (++seq));
                first = false;
                speakIn(spoken[0], spoken[1]);
            }
        }
    }

    /** {locale tag, text to speak}, or null when the phone has no fitting voice. */
    private static String[] voiceFor(String part) {
        switch (SpeechText.languageOf(part)) {
            case SpeechText.ROMAN: {
                String hi = have("hi-IN", "hi");
                if (hi != null) return new String[]{hi, Hindustani.convert(part)};
                String ur = have("ur-PK", "ur-IN", "ur");
                if (ur != null) return new String[]{ur, RomanUrdu.toUrdu(part)};
                String en = have("en-IN", "en-GB", "en-US", "en");
                return en == null ? null : new String[]{en, part};
            }
            case SpeechText.UR: {
                String ur = have("ur-PK", "ur-IN", "ur");
                if (ur != null) return new String[]{ur, part};
                askForUrduVoice();
                return null;
            }
            case SpeechText.AR: {
                String ar = have("ar-SA", "ar", "ar-EG");
                return ar == null ? null : new String[]{ar, part};
            }
            default: {
                String en = have("en-IN", "en-GB", "en-US", "en");
                return en == null ? null : new String[]{en, part};
            }
        }
    }

    private static void speakIn(String tag, String text) {
        Locale loc = Locale.forLanguageTag(tag);
        Voice best = bestVoice(loc);
        if (best != null) tts.setVoice(best);
        else tts.setLanguage(loc);
        tts.setPitch(1.0f);
        tts.setSpeechRate("en".equals(loc.getLanguage()) ? 0.95f : 0.88f); // a little slower for Urdu / Hindi
        tts.speak(text, TextToSpeech.QUEUE_ADD, new Bundle(), "say" + (++seq));
    }

    /** The clearest installed voice for a locale: works offline, highest quality, same country if possible. */
    private static Voice bestVoice(Locale want) {
        try {
            Voice best = null;
            int bestScore = -1;
            for (Voice v : tts.getVoices()) {
                Locale l = v.getLocale();
                if (!l.getLanguage().equals(want.getLanguage())) continue;
                if (v.getFeatures() != null && v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) continue;
                int score = v.getQuality() + (v.isNetworkConnectionRequired() ? 0 : 1000)
                        + (want.getCountry().isEmpty() || want.getCountry().equals(l.getCountry()) ? 100 : 0);
                if (score > bestScore) {
                    bestScore = score;
                    best = v;
                }
            }
            return best;
        } catch (Exception e) {
            return null;
        }
    }

    /** First locale (BCP-47 tag) the engine can speak with installed data, or null. */
    private static String have(String... tags) {
        for (String t : tags) {
            int r = tts.isLanguageAvailable(Locale.forLanguageTag(t));
            if (r >= TextToSpeech.LANG_AVAILABLE) return t;
        }
        return null;
    }

    /** At most once a week: a notification that opens the phone's voice download screen. */
    @SuppressWarnings("deprecation")
    private static void askForUrduVoice() {
        Context c = appContext;
        if (c == null) return;
        SharedPreferences p = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        if (now - p.getLong("asked_ur", 0) < 7L * 24 * 3600 * 1000) return;
        p.edit().putLong("asked_ur", now).apply();
        if (!Notifier.hasPermission(c)) return;
        Intent install = new Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (install.resolveActivity(c.getPackageManager()) == null) {
            install = new Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        PendingIntent pi = PendingIntent.getActivity(c, ASK_VOICE_NOTIF, install, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification n = Notifier.builder(c, Notifier.CH_GENERAL)
                .setSmallIcon(R.drawable.ic_stat)
                .setContentTitle("Urdu awaaz install karein")
                .setContentText("Urdu messages bol kar sunne ke liye phone mein Urdu awaaz download karein")
                .setStyle(new Notification.BigTextStyle().bigText(
                        "Urdu messages bol kar sunne ke liye yahan dabayein, phir Urdu (Pakistan) chun kar download karein."))
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build();
        try {
            ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(ASK_VOICE_NOTIF, n);
        } catch (SecurityException ignored) {
            // permission revoked
        }
    }
}
