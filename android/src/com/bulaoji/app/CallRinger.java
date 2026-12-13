package com.bulaoji.app;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.os.VibrationEffect;
import android.os.VibratorManager;

/**
 * Keeps an incoming call ringing: the phone's ringtone repeats and the phone keeps vibrating until
 * {@link #stop()} is called (the call was answered or declined, or the caller gave up). Used when the app is in the
 * background (from {@link LiveService}) and when the native call dialog is open.
 *
 * A notification sound plays only once, so it cannot do this job on its own.
 * In silent mode there is no ringtone, only vibration; in vibrate mode the same.
 * Stops by itself after {@link #MAX_MS} as a safety net (the server also stops offering a call after 2 minutes).
 */
final class CallRinger {
    private static final long MAX_MS = 2 * 60 * 1000L;
    private static final long[] PATTERN = {0, 900, 400, 900, 400};

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static MediaPlayer player;
    private static Vibrator vibrator;
    private static boolean active;

    private static final Runnable timeout = new Runnable() {
        @Override
        public void run() {
            stop();
        }
    };

    private CallRinger() {}

    /** Starts ringing (no-op if already ringing). Safe from any thread. */
    static synchronized void start(Context c) {
        if (active) return;
        active = true;
        Context app = c.getApplicationContext();
        AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
        boolean sound = am == null || am.getRingerMode() == AudioManager.RINGER_MODE_NORMAL;
        if (sound) playRingtone(app);
        vibrate(app);
        main.removeCallbacks(timeout);
        main.postDelayed(timeout, MAX_MS);
    }

    /** Stops ringing and vibration. Safe to call when nothing is ringing. */
    static synchronized void stop() {
        active = false;
        main.removeCallbacks(timeout);
        if (player != null) {
            try {
                player.stop();
            } catch (Exception ignored) {
                // already stopped
            }
            try {
                player.release();
            } catch (Exception ignored) {
                // nothing to release
            }
            player = null;
        }
        if (vibrator != null) {
            try {
                vibrator.cancel();
            } catch (Exception ignored) {
                // ignore
            }
            vibrator = null;
        }
    }

    static synchronized boolean isRinging() {
        return active;
    }

    private static void playRingtone(Context app) {
        Uri uri = null;
        try {
            uri = RingtoneManager.getActualDefaultRingtoneUri(app, RingtoneManager.TYPE_RINGTONE);
        } catch (Exception ignored) {
            // fall back below
        }
        if (uri == null) uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
        if (uri == null) return;
        try {
            MediaPlayer mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
            mp.setDataSource(app, uri);
            mp.setLooping(true);
            mp.prepare();
            mp.start();
            player = mp;
        } catch (Exception e) {
            // no ringtone available: vibration still runs
            player = null;
        }
    }

    private static void vibrate(Context c) {
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                VibratorManager vm = (VibratorManager) c.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                vibrator = vm == null ? null : vm.getDefaultVibrator();
            } else {
                vibrator = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
            }
            if (vibrator == null || !vibrator.hasVibrator()) {
                vibrator = null;
                return;
            }
            if (Build.VERSION.SDK_INT >= 26) {
                vibrator.vibrate(VibrationEffect.createWaveform(PATTERN, 0)); // 0 = repeat from the start
            } else {
                vibrator.vibrate(PATTERN, 0);
            }
        } catch (Exception ignored) {
            vibrator = null;
        }
    }
}
