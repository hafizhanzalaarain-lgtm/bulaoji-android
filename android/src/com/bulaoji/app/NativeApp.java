package com.bulaoji.app;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Native Android screens: sign in, Home, Orders, Alerts and Profile with bottom tabs.
 * Screens that need the live map, chat or in-app calling open the matching website page inside the app.
 */
final class NativeApp {
    private static final String[] TABS = {"home", "orders", "alerts", "profile"};
    private static final String[] TAB_ICONS = {"🏠", "📋", "🔔", "👤"};
    private static final long POLL_MS = 10000;

    private final MainActivity a;
    private final FrameLayout host;
    private final boolean tech = AppPolicy.isTech();
    private final Handler main = new Handler(Looper.getMainLooper());

    private String tab = "home";
    private LinearLayout content;
    private ScrollView scroll;
    private TextView badge;
    private final TextView[] tabViews = new TextView[4];
    private ProgressBar spinner;
    private boolean loggedIn, polling, callOpen;
    private int loadSeq;
    private long lastCallId;

    NativeApp(MainActivity a, FrameLayout host) {
        this.a = a;
        this.host = host;
    }

    private int dp(float v) {
        return Ui.dp(a, v);
    }

    private String t(String k) {
        return L.t(a, k);
    }

    private void applyDirection(View v) {
        v.setLayoutDirection(L.ur(a) ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
    }

    // ================================================================== start
    /** Decides between sign-in and the main screen. */
    void start() {
        host.removeAllViews();
        FrameLayout wait = new FrameLayout(a);
        wait.setBackgroundColor(Ui.INK);
        ProgressBar pb = new ProgressBar(a);
        pb.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(Ui.BRAND));
        wait.addView(pb, new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.CENTER));
        host.addView(wait);
        Api.go("api/app.php?action=home", null, new Api.Done() {
            @Override
            public void ok(JSONObject r) {
                if (!BuildConfig.ROLE.equals(r.optString("role"))) {
                    a.wrongRole();
                    showLogin();
                    return;
                }
                loggedIn = true;
                showMain("home", r);
            }

            @Override
            public void fail(int code, String error) {
                if (code == 0) showOffline();
                else showLogin();
            }
        });
    }

    private void showOffline() {
        host.removeAllViews();
        LinearLayout box = Ui.col(a);
        box.setGravity(Gravity.CENTER);
        box.setBackgroundColor(Ui.BG);
        box.setPadding(dp(32), dp(32), dp(32), dp(32));
        TextView ic = Ui.text(a, "📶", 54, Ui.TEXT, false);
        ic.setGravity(Gravity.CENTER);
        box.addView(ic);
        TextView m = Ui.text(a, t("no_net"), 16, Ui.TEXT, true);
        m.setGravity(Gravity.CENTER);
        box.addView(m, Ui.matchWrap(a, 16));
        TextView b = Ui.button(a, t("retry"), true);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                start();
            }
        });
        box.addView(b, Ui.matchWrap(a, 24));
        applyDirection(box);
        host.addView(box);
    }

    // ================================================================== sign in
    void showLogin() {
        loggedIn = false;
        stopPolling();
        host.removeAllViews();
        ScrollView sv = new ScrollView(a);
        sv.setFillViewport(true);
        sv.setBackgroundColor(Ui.INK);
        LinearLayout page = Ui.col(a);
        sv.addView(page);

        // header
        LinearLayout head = Ui.col(a);
        head.setPadding(dp(24), dp(20), dp(24), dp(44));
        LinearLayout top = Ui.row(a);
        ImageView logo = new ImageView(a);
        logo.setImageResource(R.mipmap.ic_launcher);
        top.addView(logo, new LinearLayout.LayoutParams(dp(48), dp(48)));
        TextView name = Ui.text(a, a.getString(R.string.app_name), 22, Ui.BRAND, true);
        name.setPadding(dp(12), 0, dp(12), 0);
        top.addView(name, Ui.weight(1));
        top.addView(langChip(true));
        head.addView(top);
        TextView hi = Ui.text(a, t("welcome") + " 👋", 30, 0xFFFFFFFF, true);
        head.addView(hi, Ui.matchWrap(a, 36));
        TextView sub = Ui.text(a, t(tech ? "login_sub_t" : "login_sub_c"), 15, 0xCCFFFFFF, false);
        head.addView(sub, Ui.matchWrap(a, 8));
        page.addView(head);

        // white sheet
        LinearLayout sheet = Ui.col(a);
        GradientTop(sheet);
        sheet.setPadding(dp(24), dp(28), dp(24), dp(32));
        final EditText phone = Ui.input(a, t("phone"), InputType.TYPE_CLASS_PHONE);
        phone.setText(a.getSharedPreferences("app", 0).getString("last_phone", ""));
        sheet.addView(phone, Ui.matchWrap(a, 0));
        final EditText pass = Ui.input(a, t("password"), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        pass.setImeOptions(EditorInfo.IME_ACTION_DONE);
        sheet.addView(pass, Ui.matchWrap(a, 12));
        final TextView err = Ui.text(a, "", 14, Ui.RED, true);
        err.setVisibility(View.GONE);
        err.setBackground(Ui.round(0xFFFFE4E6, 12, a));
        err.setPadding(dp(14), dp(10), dp(14), dp(10));
        sheet.addView(err, Ui.matchWrap(a, 12));
        final TextView go = Ui.button(a, t("login"), true);
        sheet.addView(go, Ui.matchWrap(a, 18));
        final View.OnClickListener submit = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String ph = phone.getText().toString().trim();
                final String pw = pass.getText().toString();
                if (ph.isEmpty() || pw.isEmpty()) {
                    showErr(err, t("fill_both"));
                    return;
                }
                go.setEnabled(false);
                go.setText("…");
                err.setVisibility(View.GONE);
                a.getSharedPreferences("app", 0).edit().putString("last_phone", ph).apply();
                Api.bg(new Runnable() {
                    @Override
                    public void run() {
                        final Api.Login r = Api.login(ph, pw);
                        Api.ui(new Runnable() {
                            @Override
                            public void run() {
                                go.setEnabled(true);
                                go.setText(t("login"));
                                if (r.ok) {
                                    pass.setText("");
                                    start();
                                } else if (r.wrongRole) {
                                    showErr(err, t(tech ? "wrong_app_t" : "wrong_app_c"));
                                } else if (r.network) {
                                    showErr(err, t("no_net"));
                                } else {
                                    showErr(err, r.error != null && !r.error.startsWith("HTTP") ? r.error : t("wrong_login"));
                                }
                            }
                        });
                    }
                });
            }
        };
        go.setOnClickListener(submit);
        pass.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event) {
                submit.onClick(go);
                return true;
            }
        });

        TextView forgot = link(t("forgot"));
        forgot.setOnClickListener(web("login.php?as=" + BuildConfig.ROLE));
        sheet.addView(forgot, Ui.matchWrap(a, 18));
        TextView create = link(t(tech ? "new_partner" : "new_account"));
        create.setTextColor(Ui.INK2);
        create.setOnClickListener(web(tech ? "technician/register.php" : "register.php"));
        sheet.addView(create, Ui.matchWrap(a, 6));
        TextView ver = Ui.text(a, L.f(a, "version", BuildConfig.VERSION_NAME), 12, 0xFF9CA3AF, false);
        ver.setGravity(Gravity.CENTER);
        sheet.addView(ver, Ui.matchWrap(a, 28));

        page.addView(sheet, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        applyDirection(sv);
        host.addView(sv);
        a.secure(true);
    }

    private void GradientTop(LinearLayout sheet) {
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setColor(0xFFFFFFFF);
        float r = dp(30);
        g.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        sheet.setBackground(g);
    }

    private void showErr(TextView err, String msg) {
        err.setText(msg);
        err.setVisibility(View.VISIBLE);
    }

    private TextView link(String s) {
        TextView l = Ui.text(a, s, 15, Ui.MUTED, true);
        l.setGravity(Gravity.CENTER);
        l.setPadding(0, dp(8), 0, dp(8));
        Ui.pressable(l);
        return l;
    }

    private View.OnClickListener web(final String path) {
        return new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                a.openWeb(path);
            }
        };
    }

    /** "English | اردو" switch. */
    private View langChip(boolean dark) {
        TextView c = Ui.text(a, L.ur(a) ? "English" : "اردو", 14, dark ? Ui.INK : Ui.INK, true);
        c.setBackground(Ui.round(dark ? Ui.BRAND : Ui.BRAND_SOFT, 50, a));
        c.setPadding(dp(14), dp(7), dp(14), dp(7));
        Ui.pressable(c);
        c.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setLanguage(L.ur(a) ? "en" : "ur");
            }
        });
        return c;
    }

    private void setLanguage(final String code) {
        L.set(a, code);
        // keep the website pages in the same language
        Api.bg(new Runnable() {
            @Override
            public void run() {
                Api.call("lang.php?l=" + code + "&back=%2F", null);
            }
        });
        if (loggedIn) showMain(tab, null);
        else showLogin();
    }

    // ================================================================== main screen with tabs
    void showMain(String which, JSONObject preloaded) {
        a.secure(false);
        tab = which;
        host.removeAllViews();
        LinearLayout frame = Ui.col(a);
        frame.setBackgroundColor(Ui.BG);

        // top bar
        LinearLayout bar = Ui.row(a);
        bar.setBackgroundColor(Ui.INK);
        bar.setPadding(dp(18), dp(12), dp(10), dp(12));
        ImageView logo = new ImageView(a);
        logo.setImageResource(R.mipmap.ic_launcher);
        bar.addView(logo, new LinearLayout.LayoutParams(dp(34), dp(34)));
        TextView title = Ui.text(a, a.getString(R.string.app_name), 20, Ui.BRAND, true);
        title.setPadding(dp(10), 0, dp(10), 0);
        bar.addView(title, Ui.weight(1));
        FrameLayout bell = new FrameLayout(a);
        TextView bellIc = Ui.text(a, "🔔", 20, 0xFFFFFFFF, false);
        bellIc.setGravity(Gravity.CENTER);
        bell.addView(bellIc, new FrameLayout.LayoutParams(dp(44), dp(44)));
        badge = Ui.text(a, "", 10, 0xFFFFFFFF, true);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(Ui.round(Ui.RED, 20, a));
        badge.setPadding(dp(4), 0, dp(4), 0);
        badge.setVisibility(View.GONE);
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(17), Gravity.TOP | Gravity.END);
        blp.topMargin = dp(4);
        badge.setMinWidth(dp(17));
        bell.addView(badge, blp);
        Ui.pressable(bell);
        bell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                select("alerts");
            }
        });
        bar.addView(bell);
        TextView refresh = Ui.text(a, "⟳", 22, 0xFFFFFFFF, true);
        refresh.setGravity(Gravity.CENTER);
        Ui.pressable(refresh);
        refresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                load();
            }
        });
        bar.addView(refresh, new LinearLayout.LayoutParams(dp(44), dp(44)));
        frame.addView(bar);

        // content
        FrameLayout body = new FrameLayout(a);
        scroll = new ScrollView(a);
        content = Ui.col(a);
        content.setPadding(dp(16), dp(16), dp(16), dp(24));
        scroll.addView(content);
        body.addView(scroll);
        spinner = new ProgressBar(a);
        spinner.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(Ui.INK));
        body.addView(spinner, new FrameLayout.LayoutParams(dp(36), dp(36), Gravity.CENTER_HORIZONTAL | Gravity.TOP));
        ((FrameLayout.LayoutParams) spinner.getLayoutParams()).topMargin = dp(60);
        frame.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        // bottom tabs
        LinearLayout nav = Ui.row(a);
        nav.setBackgroundColor(0xFFFFFFFF);
        nav.setElevation(dp(10));
        nav.setPadding(dp(6), dp(6), dp(6), dp(6));
        String[] labels = {t("tab_home"), t("tab_orders"), t("tab_alerts"), t("tab_profile")};
        for (int i = 0; i < 4; i++) {
            final String key = TABS[i];
            TextView tv = Ui.text(a, TAB_ICONS[i] + "\n" + labels[i], 12, Ui.MUTED, true);
            tv.setGravity(Gravity.CENTER);
            tv.setLineSpacing(dp(2), 1f);
            tv.setPadding(0, dp(6), 0, dp(6));
            tv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    select(key);
                }
            });
            tabViews[i] = tv;
            nav.addView(tv, Ui.weight(1));
        }
        frame.addView(nav);
        applyDirection(frame);
        host.addView(frame);
        paintTabs();
        if (preloaded != null && "home".equals(which)) render(preloaded);
        else load();
        startPolling();
    }

    private void paintTabs() {
        for (int i = 0; i < 4; i++) {
            boolean on = TABS[i].equals(tab);
            tabViews[i].setTextColor(on ? Ui.INK : 0xFF9CA3AF);
            tabViews[i].setBackground(on ? Ui.round(Ui.BRAND_SOFT, 16, a) : null);
        }
    }

    void select(String which) {
        if (content == null) {
            showMain(which, null);
            return;
        }
        tab = which;
        paintTabs();
        load();
    }

    /** Reloads the current tab. */
    void load() {
        if (content == null || !loggedIn) return;
        final int seq = ++loadSeq;
        spinner.setVisibility(View.VISIBLE);
        if ("profile".equals(tab) && content.getChildCount() == 0) content.removeAllViews();
        String action = "home".equals(tab) ? "home" : "orders".equals(tab) ? "orders" : "alerts".equals(tab) ? "notifications" : "profile";
        Api.go("api/app.php?action=" + action, null, new Api.Done() {
            @Override
            public void ok(JSONObject r) {
                if (seq != loadSeq) return;
                spinner.setVisibility(View.GONE);
                render(r);
            }

            @Override
            public void fail(int code, String error) {
                if (seq != loadSeq) return;
                spinner.setVisibility(View.GONE);
                if (code == 401) {
                    showLogin();
                    return;
                }
                content.removeAllViews();
                TextView m = Ui.text(a, code == 0 ? t("no_net") : (error == null || error.isEmpty() ? t("error") : error), 15, Ui.MUTED, true);
                m.setGravity(Gravity.CENTER);
                content.addView(m, Ui.matchWrap(a, 40));
                TextView b = Ui.button(a, t("retry"), true);
                b.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        load();
                    }
                });
                content.addView(b, Ui.matchWrap(a, 16));
            }
        });
    }

    private void render(JSONObject r) {
        if (spinner != null) spinner.setVisibility(View.GONE);
        setUnread(r.optInt("unread", 0));
        content.removeAllViews();
        scroll.scrollTo(0, 0);
        switch (tab) {
            case "home":
                if (tech) techHome(r);
                else customerHome(r);
                break;
            case "orders":
                orders(r);
                break;
            case "alerts":
                alerts(r);
                break;
            default:
                profile(r);
                break;
        }
    }

    private void setUnread(int n) {
        if (badge == null) return;
        badge.setVisibility(n > 0 ? View.VISIBLE : View.GONE);
        badge.setText(n > 99 ? "99+" : String.valueOf(n));
    }

    private TextView h2(String s, float top) {
        TextView h = Ui.text(a, s, 18, Ui.TEXT, true);
        content.addView(h, Ui.matchWrap(a, top));
        return h;
    }

    // ------------------------------------------------------------------ customer home
    private void customerHome(JSONObject r) {
        String first = r.optString("name", "").trim();
        if (first.contains(" ")) first = first.substring(0, first.indexOf(' '));

        LinearLayout hero = Ui.col(a);
        hero.setBackground(Ui.gradient(Ui.INK, Ui.INK2, 24, a));
        hero.setPadding(dp(20), dp(20), dp(20), dp(20));
        LinearLayout hr = Ui.row(a);
        TextView hi = Ui.text(a, L.f(a, "hello", first), 22, 0xFFFFFFFF, true);
        hr.addView(hi, Ui.weight(1));
        TextView w = Ui.pill(a, "💳 " + r.optString("wallet", ""), Ui.BRAND, Ui.INK);
        w.setTextSize(13);
        w.setOnClickListener(web("customer/wallet.php"));
        hr.addView(w);
        hero.addView(hr);
        hero.addView(Ui.text(a, t("need_today"), 15, 0xCCFFFFFF, false), Ui.matchWrap(a, 4));
        LinearLayout search = Ui.row(a);
        search.setBackground(Ui.round(0xFFFFFFFF, 16, a));
        search.setPadding(dp(14), dp(14), dp(14), dp(14));
        search.addView(Ui.text(a, "🔍", 16, Ui.TEXT, false));
        TextView st = Ui.text(a, t("search"), 14, Ui.MUTED, false);
        st.setPadding(dp(10), 0, dp(10), 0);
        search.addView(st, Ui.weight(1));
        Ui.pressable(search);
        search.setOnClickListener(web("customer/request.php"));
        hero.addView(search, Ui.matchWrap(a, 16));
        content.addView(hero);

        JSONObject open = r.optJSONObject("open");
        if (open != null) {
            LinearLayout o = Ui.row(a);
            o.setBackground(Ui.round(Ui.BRAND, 20, a));
            o.setPadding(dp(16), dp(14), dp(16), dp(14));
            o.addView(Ui.iconTile(a, "🛵", 0x33FFFFFF, 44, 22));
            LinearLayout tx = Ui.col(a);
            tx.setPadding(dp(12), 0, dp(12), 0);
            tx.addView(Ui.text(a, t("in_progress"), 12, Ui.INK, true));
            tx.addView(Ui.text(a, open.optString("label"), 16, Ui.INK, true));
            o.addView(tx, Ui.weight(1));
            o.addView(Ui.text(a, t("open") + " ›", 14, Ui.INK, true));
            Ui.pressable(o);
            o.setOnClickListener(web("customer/ride.php?id=" + open.optInt("id")));
            content.addView(o, Ui.matchWrap(a, 14));
        }

        h2(t("services"), 22);
        JSONArray svc = r.optJSONArray("services");
        LinearLayout grid = Ui.col(a);
        LinearLayout line = null;
        int n = svc == null ? 0 : svc.length();
        for (int i = 0; i < n; i++) {
            if (i % 4 == 0) {
                line = Ui.row(a);
                line.setGravity(Gravity.TOP);
                grid.addView(line, Ui.matchWrap(a, i == 0 ? 0 : 12));
            }
            JSONObject s = svc.optJSONObject(i);
            LinearLayout cell = Ui.col(a);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setPadding(dp(2), dp(4), dp(2), dp(4));
            TextView tile = Ui.iconTile(a, Ui.serviceEmoji(s.optString("icon")), Ui.TILES[i % Ui.TILES.length], 60, 26);
            cell.addView(tile);
            TextView lbl = Ui.text(a, s.optString("name"), 12, Ui.TEXT, true);
            lbl.setGravity(Gravity.CENTER);
            lbl.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            lbl.setMaxLines(2);
            cell.addView(lbl, Ui.matchWrap(a, 6));
            Ui.pressable(cell);
            cell.setOnClickListener(web("customer/request.php?cat=" + s.optInt("id")));
            line.addView(cell, Ui.weight(1));
        }
        if (line != null) for (int k = n % 4; k != 0 && k < 4; k++) line.addView(new View(a), Ui.weight(1));
        LinearLayout gcard = Ui.card(a);
        gcard.addView(grid);
        content.addView(gcard, Ui.matchWrap(a, 10));

        // quick links
        LinearLayout q = Ui.row(a);
        q.addView(quick("💳", t("wallet"), "customer/wallet.php"), Ui.weight(1));
        q.addView(space(10));
        q.addView(quick("❤️", t("favourites"), "customer/favourites.php"), Ui.weight(1));
        q.addView(space(10));
        q.addView(quick("🎁", t("rewards"), "customer/loyalty.php"), Ui.weight(1));
        q.addView(space(10));
        q.addView(quick("🆘", t("help"), "complaint.php"), Ui.weight(1));
        content.addView(q, Ui.matchWrap(a, 16));

        // promotions
        JSONArray promos = r.optJSONArray("promos");
        if (promos != null && promos.length() > 0) {
            HorizontalScrollView hs = new HorizontalScrollView(a);
            hs.setHorizontalScrollBarEnabled(false);
            LinearLayout strip = Ui.row(a);
            for (int i = 0; i < promos.length(); i++) {
                ImageView iv = new ImageView(a);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setBackground(Ui.round(0xFFE5E7EB, 20, a));
                iv.setClipToOutline(true);
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(290), dp(130));
                if (i > 0) p.setMarginStart(dp(12));
                strip.addView(iv, p);
                loadImage(iv, promos.optJSONObject(i).optString("image"));
            }
            hs.addView(strip);
            content.addView(hs, Ui.matchWrap(a, 18));
        } else {
            LinearLayout pb = Ui.col(a);
            pb.setBackground(Ui.gradient(0xFFF59E0B, 0xFFEF4444, 22, a));
            pb.setPadding(dp(20), dp(18), dp(20), dp(18));
            pb.addView(Ui.text(a, t("your_price").toUpperCase(java.util.Locale.ROOT), 12, 0xE6FFFFFF, true));
            pb.addView(Ui.text(a, t("your_price_sub"), 17, 0xFFFFFFFF, true), Ui.matchWrap(a, 4));
            content.addView(pb, Ui.matchWrap(a, 18));
        }
    }

    private View space(int w) {
        View v = new View(a);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(w), 1));
        return v;
    }

    private View quick(String emoji, String label, String path) {
        LinearLayout c = Ui.col(a);
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        c.setBackground(Ui.round(0xFFFFFFFF, 18, a));
        c.setElevation(dp(1));
        c.setPadding(dp(4), dp(12), dp(4), dp(12));
        TextView e = Ui.text(a, emoji, 22, Ui.TEXT, false);
        e.setGravity(Gravity.CENTER);
        c.addView(e);
        TextView l = Ui.text(a, label, 11, Ui.TEXT, true);
        l.setGravity(Gravity.CENTER);
        l.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        l.setMaxLines(1);
        c.addView(l, Ui.matchWrap(a, 4));
        Ui.pressable(c);
        c.setOnClickListener(web(path));
        return c;
    }

    private void loadImage(final ImageView iv, final String src) {
        if (src == null || src.isEmpty()) return;
        Api.bg(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection con = null;
                try {
                    String url = src;
                    if (!url.startsWith("http")) {
                        android.net.Uri b = android.net.Uri.parse(BuildConfig.BASE_URL);
                        url = url.startsWith("/") ? b.getScheme() + "://" + b.getHost() + url : BuildConfig.BASE_URL + url;
                    }
                    if (!MainActivity.isOwnUrl(android.net.Uri.parse(url))) return;
                    con = (HttpURLConnection) new URL(url).openConnection();
                    con.setConnectTimeout(15000);
                    con.setReadTimeout(20000);
                    BitmapFactory.Options o = new BitmapFactory.Options();
                    o.inSampleSize = 2;
                    final Bitmap bm;
                    try (InputStream is = con.getInputStream()) {
                        bm = BitmapFactory.decodeStream(is, null, o);
                    }
                    if (bm != null) Api.ui(new Runnable() {
                        @Override
                        public void run() {
                            iv.setImageBitmap(bm);
                        }
                    });
                } catch (Exception ignored) {
                    // banner stays empty
                } finally {
                    if (con != null) con.disconnect();
                }
            }
        });
    }

    // ------------------------------------------------------------------ technician home
    private boolean online;

    private void techHome(final JSONObject r) {
        String status = r.optString("status");
        if (r.isNull("active_job") == false && r.optInt("active_job") > 0) {
            LinearLayout j = Ui.row(a);
            j.setBackground(Ui.round(Ui.BRAND, 20, a));
            j.setPadding(dp(16), dp(16), dp(16), dp(16));
            j.addView(Ui.iconTile(a, "🛠️", 0x33FFFFFF, 44, 22));
            TextView tx = Ui.text(a, t("active_job"), 16, Ui.INK, true);
            tx.setPadding(dp(12), 0, dp(12), 0);
            j.addView(tx, Ui.weight(1));
            j.addView(Ui.text(a, t("open") + " ›", 14, Ui.INK, true));
            Ui.pressable(j);
            j.setOnClickListener(web("technician/job.php?id=" + r.optInt("active_job")));
            content.addView(j, Ui.matchWrap(a, 0));
        }
        if (!"approved".equals(status)) {
            LinearLayout v = Ui.card(a);
            v.addView(Ui.text(a, "⏳  " + t("not_approved"), 18, Ui.TEXT, true));
            v.addView(Ui.text(a, t("not_approved_sub"), 14, Ui.MUTED, false), Ui.matchWrap(a, 6));
            TextView b = Ui.button(a, "🪪  " + t("documents"), true);
            b.setOnClickListener(web("technician/index.php"));
            v.addView(b, Ui.matchWrap(a, 14));
            content.addView(v, Ui.matchWrap(a, 12));
            return;
        }
        online = r.optBoolean("online");

        // online switch card
        final LinearLayout sw = Ui.row(a);
        sw.setBackground(Ui.gradient(online ? 0xFF059669 : Ui.INK, online ? 0xFF10B981 : Ui.INK2, 24, a));
        sw.setPadding(dp(20), dp(20), dp(20), dp(20));
        LinearLayout st = Ui.col(a);
        st.addView(Ui.text(a, t(online ? "online" : "offline"), 20, 0xFFFFFFFF, true));
        st.addView(Ui.text(a, online ? r.optString("service") : t("go_online"), 13, 0xCCFFFFFF, false), Ui.matchWrap(a, 2));
        sw.addView(st, Ui.weight(1));
        final Switch toggle = new Switch(a);
        toggle.setChecked(online);
        toggle.setScaleX(1.3f);
        toggle.setScaleY(1.3f);
        toggle.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton b, boolean on) {
                setOnline(on, toggle);
            }
        });
        sw.addView(toggle);
        content.addView(sw, Ui.matchWrap(a, 12));
        if (r.optBoolean("fee_suspended") || r.optBoolean("fee_overdue")) {
            LinearLayout fee = Ui.row(a);
            fee.setBackground(Ui.round(0xFFFFE4E6, 18, a));
            fee.setPadding(dp(16), dp(12), dp(16), dp(12));
            TextView ft = Ui.text(a, "💰  " + t("fee_due") + ": " + r.optString("fee_due"), 14, 0xFFBE123C, true);
            fee.addView(ft, Ui.weight(1));
            fee.addView(Ui.text(a, "›", 18, 0xFFBE123C, true));
            Ui.pressable(fee);
            fee.setOnClickListener(web("technician/wallet.php"));
            content.addView(fee, Ui.matchWrap(a, 10));
        }
        String warn = r.optString("warning", "");
        if (!r.isNull("warning") && !warn.isEmpty()) {
            TextView wv = Ui.text(a, "⚠️  " + warn, 14, 0xFF92400E, true);
            wv.setBackground(Ui.round(0xFFFEF3C7, 16, a));
            wv.setPadding(dp(16), dp(12), dp(16), dp(12));
            content.addView(wv, Ui.matchWrap(a, 10));
        }

        // stats
        LinearLayout stats = Ui.row(a);
        stats.addView(stat(t("today"), r.optString("today_earned"), r.optInt("today_jobs") + " " + t("jobs")), Ui.weight(1));
        stats.addView(space(10));
        stats.addView(stat(t("earned"), r.optString("total_earned"), r.optInt("total_jobs") + " " + t("jobs")), Ui.weight(1));
        stats.addView(space(10));
        stats.addView(stat(t("rating"), "⭐ " + r.optDouble("rating", 0), r.optString("level")), Ui.weight(1));
        content.addView(stats, Ui.matchWrap(a, 12));

        // quick links
        LinearLayout q = Ui.row(a);
        q.addView(quick("💰", t("fees"), "technician/wallet.php"), Ui.weight(1));
        q.addView(space(10));
        q.addView(quick("📈", t("earnings"), "technician/earnings.php"), Ui.weight(1));
        q.addView(space(10));
        q.addView(quick("🪪", t("documents"), "technician/documents.php"), Ui.weight(1));
        q.addView(space(10));
        q.addView(quick("🎓", t("training"), "technician/training.php"), Ui.weight(1));
        content.addView(q, Ui.matchWrap(a, 12));

        LinearLayout hr = Ui.row(a);
        TextView h = Ui.text(a, t("requests"), 18, Ui.TEXT, true);
        hr.addView(h, Ui.weight(1));
        TextView map = Ui.pill(a, "🗺️ " + t("map_view"), Ui.BRAND_SOFT, Ui.INK);
        map.setTextSize(12);
        map.setOnClickListener(web("technician/index.php"));
        hr.addView(map);
        content.addView(hr, Ui.matchWrap(a, 22));
        final LinearLayout list = Ui.col(a);
        content.addView(list, Ui.matchWrap(a, 8));
        if (!online) {
            list.addView(empty("📡", t("no_requests_off")));
            return;
        }
        loadFeed(list);
    }

    private View stat(String label, String big, String small) {
        LinearLayout c = Ui.card(a);
        c.setPadding(dp(12), dp(12), dp(12), dp(12));
        c.addView(Ui.text(a, label, 12, Ui.MUTED, true));
        TextView b = Ui.text(a, big, 17, Ui.TEXT, true);
        b.setMaxLines(1);
        c.addView(b, Ui.matchWrap(a, 4));
        c.addView(Ui.text(a, small, 11, Ui.MUTED, false), Ui.matchWrap(a, 2));
        return c;
    }

    private View empty(String emoji, String msg) {
        LinearLayout e = Ui.col(a);
        e.setGravity(Gravity.CENTER_HORIZONTAL);
        e.setPadding(dp(16), dp(30), dp(16), dp(30));
        TextView ic = Ui.text(a, emoji, 44, Ui.TEXT, false);
        ic.setGravity(Gravity.CENTER);
        e.addView(ic);
        TextView m = Ui.text(a, msg, 15, Ui.MUTED, true);
        m.setGravity(Gravity.CENTER);
        m.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        e.addView(m, Ui.matchWrap(a, 10));
        return e;
    }

    private void setOnline(final boolean on, final Switch toggle) {
        if (on && !a.hasLocationPermission()) {
            toggle.setChecked(false);
            Toast.makeText(a, t("location_needed"), Toast.LENGTH_LONG).show();
            a.askLocation(new Runnable() {
                @Override
                public void run() {
                    if (a.hasLocationPermission()) toggle.setChecked(true);
                }
            });
            return;
        }
        toggle.setEnabled(false);
        Api.bg(new Runnable() {
            @Override
            public void run() {
                android.location.Location loc = on ? a.lastLocation() : null;
                java.util.Map<String, String> f = Api.form("action", "online", "online", on ? "1" : "0");
                if (loc != null) {
                    f.put("lat", String.valueOf(loc.getLatitude()));
                    f.put("lng", String.valueOf(loc.getLongitude()));
                }
                final Api.Res res = Api.call("api/technician.php", f);
                final JSONObject o = Api.json(res);
                Api.ui(new Runnable() {
                    @Override
                    public void run() {
                        toggle.setEnabled(true);
                        if (o != null && o.optBoolean("ok")) {
                            if (on) a.startTracking("", Api.csrf);
                            else a.stopTracking();
                            load();
                        } else {
                            String e = o != null ? o.optString("error", "") : "";
                            Toast.makeText(a, e.isEmpty() ? t(res.code == 0 ? "no_net" : "error") : e, Toast.LENGTH_LONG).show();
                            load();
                        }
                    }
                });
            }
        });
    }

    private void loadFeed(final LinearLayout list) {
        Api.go("api/technician.php?action=feed", null, new Api.Done() {
            @Override
            public void ok(JSONObject r) {
                list.removeAllViews();
                if (r.optInt("active_job", 0) > 0) {
                    a.openWeb("technician/job.php?id=" + r.optInt("active_job"));
                    return;
                }
                JSONArray reqs = r.optJSONArray("requests");
                if (reqs == null || reqs.length() == 0) {
                    list.addView(empty("🛎️", t(r.optBoolean("online", true) ? "no_requests_on" : "no_requests_off")));
                } else {
                    for (int i = 0; i < reqs.length(); i++) {
                        list.addView(requestCard(reqs.optJSONObject(i)), Ui.matchWrap(a, i == 0 ? 0 : 12));
                    }
                }
                JSONArray up = r.optJSONArray("upcoming");
                if (up != null && up.length() > 0) {
                    TextView h = Ui.text(a, t("upcoming"), 16, Ui.TEXT, true);
                    list.addView(h, Ui.matchWrap(a, 18));
                    for (int i = 0; i < up.length(); i++) {
                        JSONObject u = up.optJSONObject(i);
                        LinearLayout c = Ui.card(a);
                        c.addView(Ui.text(a, "📅  " + u.optString("when") + " · " + u.optString("customer"), 15, Ui.TEXT, true));
                        c.addView(Ui.text(a, u.optString("address"), 13, Ui.MUTED, false), Ui.matchWrap(a, 4));
                        Ui.pressable(c);
                        c.setOnClickListener(web("technician/job.php?id=" + u.optInt("id")));
                        list.addView(c, Ui.matchWrap(a, 8));
                    }
                }
            }

            @Override
            public void fail(int code, String error) {
                list.removeAllViews();
                list.addView(empty("⚠️", error == null || error.isEmpty() ? t(code == 0 ? "no_net" : "error") : error));
            }
        });
    }

    private View requestCard(final JSONObject q) {
        LinearLayout c = Ui.card(a);
        LinearLayout top = Ui.row(a);
        top.addView(Ui.iconTile(a, q.optInt("emergency") > 0 ? "🚨" : "👤", q.optInt("emergency") > 0 ? 0xFFFFE4E6 : Ui.BRAND_SOFT, 44, 20));
        LinearLayout who = Ui.col(a);
        who.setPadding(dp(12), 0, dp(12), 0);
        who.addView(Ui.text(a, q.optString("customer"), 16, Ui.TEXT, true));
        who.addView(Ui.text(a, q.optDouble("km") + " km · ~" + q.optInt("eta") + " min · " + q.optString("ago"), 12, Ui.MUTED, false));
        top.addView(who, Ui.weight(1));
        TextView price = Ui.text(a, "Rs " + Math.round(q.optDouble("price")), 18, 0xFF047857, true);
        top.addView(price);
        c.addView(top);
        TextView prob = Ui.text(a, q.optString("problem"), 14, Ui.TEXT, false);
        prob.setMaxLines(3);
        c.addView(prob, Ui.matchWrap(a, 10));
        TextView addr = Ui.text(a, "📍 " + q.optString("address"), 13, Ui.MUTED, false);
        addr.setMaxLines(2);
        c.addView(addr, Ui.matchWrap(a, 6));
        LinearLayout tags = Ui.row(a);
        if (q.optInt("emergency") > 0) tags.addView(Ui.pill(a, "🚨 " + t("emergency"), 0xFFFFE4E6, 0xFFBE123C));
        if (!q.isNull("scheduled") && !q.optString("scheduled").isEmpty()) tags.addView(Ui.pill(a, "📅 " + q.optString("scheduled"), 0xFFE0F2FE, 0xFF0369A1));
        if (!q.isNull("surge") && !q.optString("surge").isEmpty()) tags.addView(Ui.pill(a, "⚡ " + q.optString("surge"), 0xFFFEF3C7, 0xFF92400E));
        if (tags.getChildCount() > 0) c.addView(tags, Ui.matchWrap(a, 8));

        final int id = q.optInt("id");
        final JSONObject offer = q.optJSONObject("offer");
        LinearLayout btns = Ui.row(a);
        if (offer != null && "customer".equals(offer.optString("last_by")) && !offer.isNull("counter")) {
            final long counter = Math.round(offer.optDouble("counter"));
            c.addView(Ui.text(a, L.f(a, "counter", "Rs " + counter), 14, 0xFF92400E, true), Ui.matchWrap(a, 10));
            TextView acc = Ui.button(a, L.f(a, "accept_counter", "Rs " + counter), true);
            acc.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    act(Api.form("action", "accept_counter", "offer_id", String.valueOf(offer.optInt("id"))), true);
                }
            });
            btns.addView(acc, Ui.weight(1));
            btns.addView(space(8));
            TextView again = Ui.button(a, t("offer"), false);
            again.setOnClickListener(offerDialog(id, q.optDouble("price")));
            btns.addView(again, Ui.weight(1));
        } else if (offer != null) {
            c.addView(Ui.text(a, L.f(a, "waiting_customer", "Rs " + Math.round(offer.optDouble("price"))), 14, Ui.INK2, true), Ui.matchWrap(a, 10));
            TextView again = Ui.button(a, t("offer"), false);
            again.setOnClickListener(offerDialog(id, q.optDouble("price")));
            btns.addView(again, Ui.weight(1));
        } else {
            TextView acc = Ui.button(a, L.f(a, "accept_at", "Rs " + Math.round(q.optDouble("price"))), true);
            acc.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    act(Api.form("action", "offer", "booking_id", String.valueOf(id), "price", String.valueOf(Math.round(q.optDouble("price")))), false);
                }
            });
            btns.addView(acc, Ui.weight(1.4f));
            btns.addView(space(8));
            TextView off = Ui.button(a, t("offer"), false);
            off.setOnClickListener(offerDialog(id, q.optDouble("price")));
            btns.addView(off, Ui.weight(1));
        }
        btns.addView(space(8));
        TextView skip = Ui.text(a, t("decline"), 14, Ui.MUTED, true);
        skip.setPadding(dp(10), dp(14), dp(10), dp(14));
        Ui.pressable(skip);
        skip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act(Api.form("action", "decline", "booking_id", String.valueOf(id)), false);
            }
        });
        btns.addView(skip);
        c.addView(btns, Ui.matchWrap(a, 12));
        return c;
    }

    private View.OnClickListener offerDialog(final int bookingId, final double suggested) {
        return new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final EditText in = Ui.input(a, t("your_offer"), InputType.TYPE_CLASS_NUMBER);
                in.setText(String.valueOf(Math.round(suggested)));
                FrameLayout wrap = new FrameLayout(a);
                wrap.setPadding(dp(20), dp(8), dp(20), 0);
                wrap.addView(in);
                new AlertDialog.Builder(a).setTitle(t("your_offer")).setView(wrap)
                        .setPositiveButton(t("send"), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int w) {
                                String p = in.getText().toString().trim();
                                if (!p.isEmpty()) act(Api.form("action", "offer", "booking_id", String.valueOf(bookingId), "price", p), false);
                            }
                        })
                        .setNegativeButton(t("cancel"), null).show();
            }
        };
    }

    /** Runs a technician action and refreshes. */
    private void act(java.util.Map<String, String> form, final boolean openJob) {
        final String action = form.get("action");
        Api.go("api/technician.php", form, new Api.Done() {
            @Override
            public void ok(JSONObject r) {
                if ("offer".equals(action)) Toast.makeText(a, t("offer_sent"), Toast.LENGTH_SHORT).show();
                String redirect = r.optString("redirect", "");
                if (openJob && !redirect.isEmpty() && MainActivity.isOwnUrl(android.net.Uri.parse(redirect))) {
                    a.openWebUrl(redirect);
                    return;
                }
                load();
            }

            @Override
            public void fail(int code, String error) {
                Toast.makeText(a, error == null || error.isEmpty() ? t(code == 0 ? "no_net" : "error") : error, Toast.LENGTH_LONG).show();
                load();
            }
        });
    }

    // ------------------------------------------------------------------ orders
    private void orders(JSONObject r) {
        h2(t("orders"), 0);
        LinearLayout stats = Ui.row(a);
        stats.addView(stat(t("total_orders"), String.valueOf(r.optInt("count")), ""), Ui.weight(1));
        stats.addView(space(10));
        stats.addView(stat(t(tech ? "earned" : "spent"), r.optString("total"), ""), Ui.weight(1));
        content.addView(stats, Ui.matchWrap(a, 12));
        JSONArray list = r.optJSONArray("orders");
        if (list == null || list.length() == 0) {
            content.addView(empty("🧾", t("no_orders")));
            if (!tech) {
                TextView b = Ui.button(a, t("book_first"), true);
                b.setOnClickListener(web("customer/request.php"));
                content.addView(b, Ui.matchWrap(a, 8));
            }
            return;
        }
        for (int i = 0; i < list.length(); i++) {
            final JSONObject o = list.optJSONObject(i);
            LinearLayout c = Ui.card(a);
            c.setPadding(dp(14), dp(14), dp(14), dp(14));
            LinearLayout row = Ui.row(a);
            row.addView(Ui.iconTile(a, Ui.serviceEmoji(o.optString("icon")), Ui.TILES[i % Ui.TILES.length], 48, 22));
            LinearLayout mid = Ui.col(a);
            mid.setPadding(dp(12), 0, dp(12), 0);
            TextView ti = Ui.text(a, o.optString("title") + "  #" + o.optInt("id"), 15, Ui.TEXT, true);
            ti.setMaxLines(1);
            mid.addView(ti);
            String sub = o.optString("subtitle", "");
            if (!sub.isEmpty()) {
                TextView s = Ui.text(a, sub, 13, Ui.MUTED, false);
                s.setMaxLines(1);
                mid.addView(s);
            }
            mid.addView(Ui.text(a, o.optString("date"), 12, 0xFF9CA3AF, false));
            row.addView(mid, Ui.weight(1));
            LinearLayout right = Ui.col(a);
            right.setGravity(Gravity.END);
            right.addView(Ui.text(a, o.optString("price"), 15, Ui.TEXT, true));
            JSONObject st = o.optJSONObject("status");
            String code = st != null ? st.optString("code") : "";
            int[] col = Ui.statusColors(code);
            TextView pill = Ui.pill(a, st != null ? st.optString("label") : "", col[0], col[1]);
            pill.setMaxWidth(dp(130));
            LinearLayout.LayoutParams pl = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pl.topMargin = dp(4);
            right.addView(pill, pl);
            if (o.optInt("stars") > 0) right.addView(Ui.text(a, repeat("★", o.optInt("stars")), 12, Ui.AMBER, true));
            row.addView(right);
            c.addView(row);
            Ui.pressable(c);
            c.setOnClickListener(web(o.optString("link")));
            content.addView(c, Ui.matchWrap(a, 10));
        }
    }

    private static String repeat(String s, int n) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < n && i < 5; i++) b.append(s);
        return b.toString();
    }

    // ------------------------------------------------------------------ notifications
    private void alerts(JSONObject r) {
        LinearLayout hr = Ui.row(a);
        hr.addView(Ui.text(a, t("alerts"), 18, Ui.TEXT, true), Ui.weight(1));
        if (r.optInt("unread") > 0) {
            TextView mark = Ui.pill(a, "✓ " + t("mark_read"), Ui.BRAND_SOFT, Ui.INK);
            mark.setTextSize(12);
            mark.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Api.go("api/app.php?action=read_all", Api.form("csrf", Api.csrf), new Api.Done() {
                        @Override
                        public void ok(JSONObject r) {
                            load();
                        }

                        @Override
                        public void fail(int code, String error) {
                            load();
                        }
                    });
                }
            });
            hr.addView(mark);
        }
        content.addView(hr);
        JSONArray items = r.optJSONArray("items");
        if (items == null || items.length() == 0) {
            content.addView(empty("🔕", t("no_alerts")));
            return;
        }
        for (int i = 0; i < items.length(); i++) {
            final JSONObject n = items.optJSONObject(i);
            boolean read = n.optBoolean("read");
            LinearLayout c = Ui.row(a);
            c.setGravity(Gravity.TOP);
            c.setBackground(read ? Ui.round(0xFFFFFFFF, 18, a) : Ui.stroke(0xFFFFFBEB, 0xFFFDE68A, 18, a));
            c.setPadding(dp(14), dp(14), dp(14), dp(14));
            c.addView(Ui.iconTile(a, Ui.notifEmoji(n.optString("type")), read ? 0xFFF3F4F6 : 0xFFFFFFFF, 42, 19));
            LinearLayout tx = Ui.col(a);
            tx.setPadding(dp(12), 0, dp(4), 0);
            tx.addView(Ui.text(a, n.optString("title"), 15, Ui.TEXT, true));
            tx.addView(Ui.text(a, n.optString("message"), 14, 0xFF4B5563, false), Ui.matchWrap(a, 2));
            tx.addView(Ui.text(a, n.optString("ago"), 11, 0xFF9CA3AF, true), Ui.matchWrap(a, 4));
            c.addView(tx, Ui.weight(1));
            TextView speak = Ui.text(a, "🔊", 18, Ui.TEXT, false);
            speak.setPadding(dp(6), 0, 0, 0);
            Ui.pressable(speak);
            speak.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Speaker.sayNow(a, n.optString("title"), n.optString("message"));
                }
            });
            c.addView(speak);
            final String link = n.isNull("link") ? "" : n.optString("link");
            Ui.pressable(c);
            if (!link.isEmpty()) c.setOnClickListener(web(link));
            content.addView(c, Ui.matchWrap(a, 10));
        }
    }

    // ------------------------------------------------------------------ profile & settings
    private void profile(JSONObject r) {
        LinearLayout head = Ui.row(a);
        head.setBackground(Ui.gradient(Ui.INK, Ui.INK2, 24, a));
        head.setPadding(dp(20), dp(20), dp(20), dp(20));
        String name = r.optString("name");
        TextView av = Ui.iconTile(a, name.isEmpty() ? "🙂" : name.substring(0, 1).toUpperCase(java.util.Locale.ROOT), Ui.BRAND, 64, 26);
        av.setTypeface(Typeface.DEFAULT_BOLD);
        av.setTextColor(Ui.INK);
        head.addView(av);
        LinearLayout who = Ui.col(a);
        who.setPadding(dp(16), 0, dp(16), 0);
        who.addView(Ui.text(a, name, 20, 0xFFFFFFFF, true));
        who.addView(Ui.text(a, r.optString("phone"), 14, 0xCCFFFFFF, false));
        if (!r.optString("since").isEmpty()) who.addView(Ui.text(a, L.f(a, "member_since", r.optString("since")), 12, 0x99FFFFFF, false));
        head.addView(who, Ui.weight(1));
        content.addView(head);

        LinearLayout s1 = section();
        item(s1, "✏️", t("edit_profile"), null, tech ? "technician/profile.php" : "customer/profile.php");
        if (tech) {
            item(s1, "💰", t("fees"), null, "technician/wallet.php");
            item(s1, "📈", t("earnings"), null, "technician/earnings.php");
            item(s1, "🪪", t("documents"), null, "technician/documents.php");
            item(s1, "🎓", t("training"), null, "technician/training.php");
            item(s1, "⭐", t("plans"), null, "technician/plans.php");
        } else {
            item(s1, "💳", t("wallet"), r.isNull("wallet") ? null : r.optString("wallet"), "customer/wallet.php");
            item(s1, "❤️", t("favourites"), null, "customer/favourites.php");
            item(s1, "🎁", t("rewards"), null, "customer/loyalty.php");
        }

        LinearLayout s2 = section();
        // language
        LinearLayout lang = itemRow(s2, "🌐", t("language"));
        lang.addView(langChip(false));
        // read aloud
        LinearLayout ra = itemRow(s2, "🗣️", t("read_aloud"));
        Switch sw = new Switch(a);
        sw.setChecked(Speaker.enabled(a));
        sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton b, boolean on) {
                Speaker.setEnabled(a, on);
            }
        });
        ra.addView(sw);
        LinearLayout tv = itemRow(s2, "🔊", t("test_voice"));
        tv.addView(Ui.text(a, "▶", 16, Ui.INK, true));
        Ui.pressable(tv);
        tv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Speaker.sayNow(a, "BulaoJi", L.t(a, "test_line"));
            }
        });

        LinearLayout s3 = section();
        item(s3, "🆘", t("complaint"), null, "complaint.php");
        item(s3, "📞", t("contact"), null, "contact.php");
        item(s3, "🗑️", t("delete_acc"), null, "delete-account.php");
        LinearLayout out = itemRow(s3, "🚪", t("logout"));
        ((TextView) out.getChildAt(1)).setTextColor(Ui.RED);
        Ui.pressable(out);
        out.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(a).setMessage(t("logout_q"))
                        .setPositiveButton(t("yes"), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int w) {
                                logout();
                            }
                        })
                        .setNegativeButton(t("no"), null).show();
            }
        });
        TextView ver = Ui.text(a, L.f(a, "version", BuildConfig.VERSION_NAME), 12, 0xFF9CA3AF, false);
        ver.setGravity(Gravity.CENTER);
        content.addView(ver, Ui.matchWrap(a, 18));
    }

    private LinearLayout section() {
        LinearLayout s = Ui.card(a);
        s.setPadding(dp(4), dp(4), dp(4), dp(4));
        content.addView(s, Ui.matchWrap(a, 14));
        return s;
    }

    private LinearLayout itemRow(LinearLayout sec, String emoji, String label) {
        if (sec.getChildCount() > 0) sec.addView(Ui.divider(a));
        LinearLayout r = Ui.row(a);
        r.setPadding(dp(12), dp(12), dp(12), dp(12));
        r.addView(Ui.iconTile(a, emoji, 0xFFF3F4F6, 38, 17));
        TextView l = Ui.text(a, label, 15, Ui.TEXT, true);
        l.setPadding(dp(12), 0, dp(12), 0);
        r.addView(l, Ui.weight(1));
        sec.addView(r);
        return r;
    }

    private void item(LinearLayout sec, String emoji, String label, String value, String path) {
        LinearLayout r = itemRow(sec, emoji, label);
        if (value != null) r.addView(Ui.text(a, value, 14, Ui.MUTED, true));
        r.addView(Ui.text(a, L.ur(a) ? "  ‹" : "  ›", 18, 0xFFD1D5DB, true));
        Ui.pressable(r);
        r.setOnClickListener(web(path));
    }

    void logout() {
        a.stopTracking();
        stopPolling();
        Api.bg(new Runnable() {
            @Override
            public void run() {
                Api.call("logout.php", null);
                Api.ui(new Runnable() {
                    @Override
                    public void run() {
                        content = null;
                        showLogin();
                    }
                });
            }
        });
    }

    // ================================================================== live alerts while the native screens are open
    private final Runnable poll = new Runnable() {
        @Override
        public void run() {
            if (!polling) return;
            Api.bg(new Runnable() {
                @Override
                public void run() {
                    long since = Notifier.lastShownId(a);
                    Api.Res r = Api.call("api/poll.php?since=" + since, null);
                    final JSONObject o = Api.json(r);
                    if (o == null || !o.optBoolean("ok")) return;
                    JSONArray items = o.optJSONArray("items");
                    boolean fresh = false;
                    if (items != null) for (int i = 0; i < items.length(); i++) {
                        JSONObject n = items.optJSONObject(i);
                        if (n == null) continue;
                        long id = n.optLong("id");
                        if (since == 0 || "call".equals(n.optString("type"))) {
                            Notifier.markSeen(a, id);
                            continue;
                        }
                        Notifier.showServer(a, id, n.optString("title"), n.optString("message"), OrderCheckJob.linkOf(n), n.optString("type"));
                        fresh = true;
                    }
                    final boolean reload = fresh;
                    Api.ui(new Runnable() {
                        @Override
                        public void run() {
                            setUnread(o.optInt("unread"));
                            JSONObject call = o.optJSONObject("call");
                            if (call != null) incomingCall(call);
                            if (reload && ("alerts".equals(tab) || "home".equals(tab))) load();
                        }
                    });
                }
            });
            main.postDelayed(this, POLL_MS);
        }
    };

    void startPolling() {
        if (polling || !loggedIn) return;
        polling = true;
        main.postDelayed(poll, 1500);
    }

    void stopPolling() {
        polling = false;
        main.removeCallbacks(poll);
    }

    private void incomingCall(final JSONObject call) {
        final long id = call.optLong("id");
        if (callOpen || id == lastCallId) return;
        lastCallId = id;
        callOpen = true;
        CallRinger.start(a); // rings until the person answers or ignores the call
        new AlertDialog.Builder(a).setTitle("📞 " + t("incoming_call"))
                .setMessage(L.f(a, "calling_you", call.optString("name")))
                .setCancelable(false)
                .setPositiveButton(t("answer"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        callOpen = false;
                        CallRinger.stop();
                        a.openWeb("call.php?id=" + id);
                    }
                })
                .setNegativeButton(t("ignore"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        callOpen = false;
                        CallRinger.stop();
                    }
                }).show();
    }

    /** Called when the app returns to the native screens. */
    void resume() {
        if (loggedIn && content != null) {
            load();
            startPolling();
        } else if (!loggedIn) {
            start();
        }
    }

    boolean isLoggedIn() {
        return loggedIn;
    }

    boolean onBack() {
        if (loggedIn && content != null && !"home".equals(tab)) {
            select("home");
            return true;
        }
        return false;
    }
}
