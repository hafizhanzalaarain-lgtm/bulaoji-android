package com.bulaoji.app;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Design system for the native screens: colours, rounded cards, buttons, text styles. */
final class Ui {
    private Ui() {}

    static final int INK = 0xFF1E1B4B, INK2 = 0xFF312E81, BRAND = 0xFFFACC15, BRAND_SOFT = 0xFFFEF9C3;
    static final int BG = 0xFFF4F5FA, CARD = 0xFFFFFFFF, TEXT = 0xFF1F2937, MUTED = 0xFF6B7280, LINE = 0xFFE5E7EB;
    static final int GREEN = 0xFF10B981, RED = 0xFFE11D48, BLUE = 0xFF3B82F6, AMBER = 0xFFF59E0B;
    /** Soft tile colours for service icons (background, icon ring). */
    static final int[] TILES = {0xFFFFF4D6, 0xFFE0F2FE, 0xFFDCFCE7, 0xFFFCE7F3, 0xFFEDE9FE, 0xFFFFE4E6, 0xFFE0E7FF, 0xFFFFEDD5};

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable round(int color, float radiusDp, Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    static GradientDrawable stroke(int fill, int line, float radiusDp, Context c) {
        GradientDrawable g = round(fill, radiusDp, c);
        g.setStroke(dp(c, 1), line);
        return g;
    }

    static GradientDrawable gradient(int from, int to, float radiusDp, Context c) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{from, to});
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    static Drawable ripple(Drawable base, int rippleColor) {
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), base, null);
    }

    static TextView text(Context c, CharSequence s, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return t;
    }

    static LinearLayout col(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    static LinearLayout card(Context c) {
        LinearLayout l = col(c);
        l.setBackground(round(CARD, 20, c));
        l.setElevation(dp(c, 2));
        int p = dp(c, 16);
        l.setPadding(p, p, p, p);
        return l;
    }

    static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    static LinearLayout.LayoutParams matchWrap(Context c, float top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(c, top);
        return p;
    }

    static LinearLayout.LayoutParams weight(float w) {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, w);
    }

    /** Big rounded button. primary = yellow on ink text, otherwise ink with white text. */
    static TextView button(Context c, String label, boolean primary) {
        TextView b = text(c, label, 16, primary ? INK : 0xFFFFFFFF, true);
        b.setGravity(Gravity.CENTER);
        b.setBackground(ripple(round(primary ? BRAND : INK, 16, c), primary ? 0x33000000 : 0x33FFFFFF));
        b.setPadding(dp(c, 16), dp(c, 15), dp(c, 16), dp(c, 15));
        b.setClickable(true);
        b.setFocusable(true);
        return b;
    }

    static TextView pill(Context c, String label, int bg, int fg) {
        TextView t = text(c, label, 11, fg, true);
        t.setBackground(round(bg, 50, c));
        t.setPadding(dp(c, 10), dp(c, 4), dp(c, 10), dp(c, 4));
        t.setMaxLines(1);
        return t;
    }

    /** Emoji in a soft round tile. */
    static TextView iconTile(Context c, String emoji, int bg, float sizeDp, float textSp) {
        TextView t = text(c, emoji, textSp, TEXT, false);
        t.setGravity(Gravity.CENTER);
        t.setBackground(round(bg, sizeDp * 0.32f, c));
        t.setLayoutParams(new LinearLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp)));
        return t;
    }

    static EditText input(Context c, String hint, int type) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setInputType(type);
        e.setTextSize(16);
        e.setTextColor(TEXT);
        e.setHintTextColor(0xFF9CA3AF);
        e.setSingleLine(true);
        e.setBackground(stroke(0xFFF9FAFB, LINE, 14, c));
        e.setPadding(dp(c, 16), dp(c, 14), dp(c, 16), dp(c, 14));
        if ((type & InputType.TYPE_TEXT_VARIATION_PASSWORD) != 0) e.setTypeface(Typeface.DEFAULT);
        return e;
    }

    static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(LINE);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
        return v;
    }

    static void pressable(View v) {
        v.setClickable(true);
        v.setFocusable(true);
        Drawable bg = v.getBackground();
        v.setBackground(ripple(bg != null ? bg : round(0x00000000, 16, v.getContext()), 0x14000000));
    }

    /** Colours for an order status code. {background, text}. */
    static int[] statusColors(String code) {
        if (code == null) code = "";
        switch (code) {
            case "completed": return new int[]{0xFFDCFCE7, 0xFF047857};
            case "cancelled": case "rejected": case "expired": return new int[]{0xFFFFE4E6, 0xFFBE123C};
            case "searching": return new int[]{0xFFFEF3C7, 0xFF92400E};
            case "booked": return new int[]{0xFFE0F2FE, 0xFF0369A1};
            default: return new int[]{0xFFE0E7FF, 0xFF3730A3};
        }
    }

    static String serviceEmoji(String key) {
        if (key == null) return "🧰";
        switch (key) {
            case "electric": return "⚡";
            case "plumber": return "🚰";
            case "ac": return "❄️";
            case "car": return "🚗";
            case "bike": return "🏍️";
            case "carpenter": return "🪚";
            case "paint": return "🎨";
            case "clean": return "🧹";
            case "tv": return "📺";
            case "mobile": return "📱";
            case "computer": return "💻";
            case "gas": return "🔥";
            case "appliance": return "🔌";
            case "pest": return "🐜";
            case "lock": return "🔑";
            case "cctv": return "📹";
            case "solar": return "☀️";
            case "truck": return "🚚";
            case "garden": return "🌿";
            case "salon": return "✂️";
            default: return "🧰";
        }
    }

    static String notifEmoji(String type) {
        if (type == null) return "🔔";
        switch (type) {
            case "chat": return "💬";
            case "booking": return "🛠️";
            case "offer": return "🏷️";
            case "request": return "⚡";
            case "fee": return "💰";
            case "review": return "⭐";
            case "missed_call": return "📵";
            case "account": return "✅";
            default: return "🔔";
        }
    }
}
