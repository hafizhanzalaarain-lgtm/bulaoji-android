package com.bulaoji.app;

import android.os.Handler;
import android.os.Looper;
import android.webkit.CookieManager;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Native screens talk to the website's JSON endpoints with the same login cookie as the in-app web screens,
 * so a user logged in natively is also logged in on the web screens (map, chat, call) and the other way round.
 */
final class Api {
    private Api() {}

    interface Done {
        void ok(JSONObject r);

        void fail(int code, String error);
    }

    static final class Res {
        int code;
        String body = "";
        String location;
    }

    private static final ExecutorService POOL = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    static volatile String csrf = "";

    static String ua() {
        return "BulaoJiApp/" + BuildConfig.VERSION_NAME + " (" + BuildConfig.ROLE + "; native)";
    }

    /** Blocking request. form == null means GET. Worker threads only. */
    static Res call(String path, Map<String, String> form) {
        Res res = new Res();
        HttpURLConnection con = null;
        try {
            String url = BuildConfig.BASE_URL + path;
            con = (HttpURLConnection) new URL(url).openConnection();
            con.setConnectTimeout(15000);
            con.setReadTimeout(20000);
            con.setInstanceFollowRedirects(false);
            con.setUseCaches(false);
            con.setRequestProperty("User-Agent", ua());
            con.setRequestProperty("Accept", "application/json, text/html;q=0.8");
            con.setRequestProperty("Accept-Language", L.ur(App.ctx) ? "ur,en;q=0.5" : "en");
            String cookies = CookieManager.getInstance().getCookie(url);
            if (cookies != null) con.setRequestProperty("Cookie", cookies);
            if (form != null) {
                StringBuilder sb = new StringBuilder();
                for (Map.Entry<String, String> e : form.entrySet()) {
                    if (sb.length() > 0) sb.append('&');
                    sb.append(URLEncoder.encode(e.getKey(), "UTF-8")).append('=')
                            .append(URLEncoder.encode(e.getValue() == null ? "" : e.getValue(), "UTF-8"));
                }
                byte[] body = sb.toString().getBytes(StandardCharsets.UTF_8);
                con.setRequestMethod("POST");
                con.setDoOutput(true);
                con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
                con.setRequestProperty("X-CSRF-Token", csrf == null ? "" : csrf);
                try (OutputStream os = con.getOutputStream()) {
                    os.write(body);
                }
            }
            res.code = con.getResponseCode();
            res.location = con.getHeaderField("Location");
            List<String> set = con.getHeaderFields().get("Set-Cookie");
            if (set == null) set = con.getHeaderFields().get("set-cookie");
            if (set != null) {
                CookieManager cm = CookieManager.getInstance();
                for (String s : set) cm.setCookie(BuildConfig.BASE_URL, s);
                cm.flush();
            }
            InputStream is = res.code < 400 ? con.getInputStream() : con.getErrorStream();
            if (is != null) {
                try (InputStream in = is) {
                    ByteArrayOutputStream bo = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0 && bo.size() < 4_000_000) bo.write(buf, 0, n);
                    res.body = new String(bo.toByteArray(), StandardCharsets.UTF_8);
                }
            }
        } catch (Exception e) {
            res.code = 0;
        } finally {
            if (con != null) con.disconnect();
        }
        return res;
    }

    static JSONObject json(Res r) {
        try {
            JSONObject o = new JSONObject(r.body);
            String c = o.optString("csrf", "");
            if (!c.isEmpty()) csrf = c;
            return o;
        } catch (Exception e) {
            return null;
        }
    }

    /** Async JSON request; callbacks on the main thread. */
    static void go(final String path, final Map<String, String> form, final Done done) {
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                final Res r = call(path, form);
                final JSONObject o = json(r);
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        if (o != null && o.optBoolean("ok")) done.ok(o);
                        else done.fail(r.code, o != null ? o.optString("error", "") : "");
                    }
                });
            }
        });
    }

    static void bg(Runnable r) {
        POOL.execute(r);
    }

    static void ui(Runnable r) {
        MAIN.post(r);
    }

    static Map<String, String> form(String... kv) {
        Map<String, String> m = new java.util.LinkedHashMap<String, String>();
        for (int i = 0; i + 1 < kv.length; i += 2) m.put(kv[i], kv[i + 1]);
        return m;
    }

    /** Result of a sign-in attempt. */
    static final class Login {
        boolean ok, wrongRole, network;
        String error;
    }

    /** Signs in through the website's normal login form, so all the site's rules (lockout, blocked accounts) apply. */
    static Login login(String phone, String password) {
        Login out = new Login();
        Res s = call("api/app.php?action=session", null);
        JSONObject so = json(s);
        if (so == null) {
            out.network = s.code == 0;
            out.error = s.code == 0 ? null : "HTTP " + s.code;
            return out;
        }
        Res r = call("login.php", form("csrf", csrf, "as", BuildConfig.ROLE, "phone", phone, "password", password));
        if (r.code == 0) {
            out.network = true;
            return out;
        }
        String loc = r.location == null ? "" : r.location;
        if (r.code >= 300 && r.code < 400) {
            boolean mine = loc.contains(BuildConfig.ROLE.equals("technician") ? "technician/" : "customer/");
            if (!mine && (loc.contains("admin") || loc.contains("technician/") || loc.contains("customer/"))) {
                out.wrongRole = true;
                call("logout.php", null);
                return out;
            }
            out.ok = true;
            return out;
        }
        out.error = pageError(r.body);
        if (out.error == null) {
            // No error box on the page: say so, instead of showing "wrong password" for something else (e.g. an expired session).
            out.error = "Login did not go through (server code " + r.code + "). Close the app, open it again and retry.";
        }
        return out;
    }

    /** The red error box text of the login page, if any. */
    static String pageError(String html) {
        if (html == null) return null;
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("text-rose-700[^>]*>(?:\\s*<i[^>]*></i>)?\\s*([^<]{3,200})<", java.util.regex.Pattern.DOTALL).matcher(html);
        if (m.find()) return android.text.Html.fromHtml(m.group(1).trim()).toString();
        return null;
    }
}
