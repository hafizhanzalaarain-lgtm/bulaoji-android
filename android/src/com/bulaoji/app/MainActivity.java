package com.bulaoji.app;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.GeolocationPermissions;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ProgressBar;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    static final String EXTRA_LINK = "link";
    static final String EXTRA_NOTIF_ID = "notif_id";
    static final String ACTION_SPEAK_TOGGLE = "com.bulaoji.app.SPEAK_TOGGLE";

    private static final int RC_GEO = 11, RC_MEDIA = 12, RC_NOTIF = 13, RC_CAMERA = 14, RC_TRACK = 15, RC_FILE = 21, RC_NATIVE_LOC = 16;

    static boolean inForeground;

    private WebView web;
    private ProgressBar progress;
    private Bridge bridge;
    /** True while the main frame shows a BulaoJi https page (checked by the JavaScript bridge). */
    private volatile boolean ownPage;

    private GeolocationPermissions.Callback geoCallback;
    private String geoOrigin;
    private PermissionRequest mediaRequest;
    private ValueCallback<Uri[]> fileCallback;
    private WebChromeClient.FileChooserParams fileParams;
    private Uri cameraUri;
    private String pendingTrackBooking, pendingTrackCsrf;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        App.ctx = getApplicationContext();
        Notifier.ensureChannels(this);
        OrderCheckJob.schedule(this);
        WebView.setWebContentsDebuggingEnabled(false);

        FrameLayout root = new FrameLayout(this);
        web = new WebView(this);
        web.setFilterTouchesWhenObscured(true); // no tapjacking through overlay apps
        root.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFFFACC15));
        root.addView(progress, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(3)));
        root.setBackgroundColor(0xFF1E1B4B);
        nativeHost = new FrameLayout(this);
        nativeHost.setBackgroundColor(0xFFF4F5FA);
        root.addView(nativeHost, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        nat = new NativeApp(this, nativeHost);
        // Android 15+/target 35+: app draws edge-to-edge, so keep content clear of system bars and keyboard.
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { @Override public android.view.WindowInsets onApplyWindowInsets(View v, android.view.WindowInsets insets) {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets b = insets.getInsets(android.view.WindowInsets.Type.systemBars()
                        | android.view.WindowInsets.Type.displayCutout() | android.view.WindowInsets.Type.ime());
                v.setPadding(b.left, b.top, b.right, b.bottom);
            } else {
                v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        }});
        setContentView(root);
        if (Build.VERSION.SDK_INT >= 30 && getWindow().getInsetsController() != null) {
            getWindow().getInsetsController().setSystemBarsAppearance(0,
                    android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
        }

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setGeolocationEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setAllowFileAccessFromFileURLs(false);
        s.setAllowUniversalAccessFromFileURLs(false);
        s.setSupportMultipleWindows(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setSaveFormData(false);
        if (Build.VERSION.SDK_INT >= 26) s.setSafeBrowsingEnabled(true);
        s.setUserAgentString(s.getUserAgentString() + " BulaoJiApp/" + BuildConfig.VERSION_NAME + " (" + BuildConfig.ROLE + ")");

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(web, false);

        bridge = new Bridge(this);
        web.addJavascriptInterface(bridge, "BulaoJiApp");
        web.setWebViewClient(new Client());
        web.setWebChromeClient(new Chrome());

        if (!handleIntent(getIntent())) {
            showNative(null);
        }
        if (savedInstanceState == null) Splash.show(this, root);

        if (Build.VERSION.SDK_INT >= 33 && !Notifier.hasPermission(this)
                && !getPreferences(MODE_PRIVATE).getBoolean("asked_notif", false)) {
            getPreferences(MODE_PRIVATE).edit().putBoolean("asked_notif", true).apply();
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, RC_NOTIF);
        }
    }

    // ------------------------------------------------------------------ native screens <-> web screens
    private FrameLayout nativeHost;
    private NativeApp nat;
    private boolean webMode, resumedOnce;
    /** Site page the native screens opened on purpose; it is shown on the web even if it has a native twin. */
    private String webAllow = "";

    void openWeb(String path) {
        openWebUrl(BuildConfig.BASE_URL + path);
    }

    void openWebUrl(String url) {
        Uri u = Uri.parse(url);
        if (!isOwnUrl(u)) return;
        webAllow = AppPolicy.rel(u);
        webMode = true;
        nat.stopPolling();
        nativeHost.setVisibility(View.GONE);
        web.setVisibility(View.VISIBLE);
        web.loadUrl(url);
    }

    /** Back to the native screens, optionally on a given tab. */
    void showNative(String tab) {
        boolean wasWeb = webMode;
        webMode = false;
        webAllow = "";
        progress.setVisibility(View.GONE);
        web.stopLoading();
        web.setVisibility(View.GONE);
        web.loadUrl("about:blank"); // stops the page's own polling; native screens poll instead
        nativeHost.setVisibility(View.VISIBLE);
        getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        if (!wasWeb && !nat.isLoggedIn() && nativeHost.getChildCount() == 0) {
            nat.start();
        } else if (tab != null && nat.isLoggedIn()) {
            nat.select(tab);
        } else {
            nat.resume();
        }
    }

    /** Site pages that have a native screen: returns the tab ("home", "orders", "alerts", "profile", "login"), or null. */
    private String nativeTwin(Uri u) {
        if (!isOwnUrl(u)) return null;
        String p = AppPolicy.rel(u);
        if (p.equals(webAllow)) return null;
        String me = AppPolicy.isTech() ? "technician/" : "customer/";
        if (p.equals("login.php")) return "login";
        if (!AppPolicy.isTech() && (p.isEmpty() || p.equals("index.php"))) return "home";
        if (p.equals(me + "index.php")) return "home";
        if (p.equals(me + "notifications.php")) return "alerts";
        if (p.equals(me + "profile.php")) return "profile";
        if (p.equals(me + "history.php") && u.getQueryParameter("id") == null) return "orders";
        return null;
    }

    /** Hands a navigation to the native screens when it has a native twin. */
    private boolean toNative(Uri u) {
        String twin = nativeTwin(u);
        if (twin == null) return false;
        if (!webMode && web.getVisibility() != View.VISIBLE) return true;
        showNative("login".equals(twin) ? null : twin);
        return true;
    }

    void secure(boolean on) {
        if (on) getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        else getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
    }

    boolean hasLocationPermission() {
        return hasLocation();
    }

    private Runnable afterLocation;

    void askLocation(Runnable then) {
        afterLocation = then;
        requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, RC_NATIVE_LOC);
    }

    /** Best recent location, waiting up to 8 seconds for a fresh one. Worker thread only. */
    @SuppressLint("MissingPermission")
    android.location.Location lastLocation() {
        final android.location.LocationManager lm = (android.location.LocationManager) getSystemService(LOCATION_SERVICE);
        if (lm == null || !hasLocation()) return null;
        android.location.Location best = null;
        for (String prov : new String[]{"gps", "network", "passive"}) {
            try {
                android.location.Location l = lm.getLastKnownLocation(prov);
                if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
            } catch (Exception ignored) { }
        }
        if (best != null && System.currentTimeMillis() - best.getTime() < 10 * 60 * 1000L) return best;
        final android.location.Location[] got = {null};
        final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
        final android.location.LocationListener ll = new android.location.LocationListener() {
            @Override public void onLocationChanged(android.location.Location l) { got[0] = l; latch.countDown(); }
            @Override public void onStatusChanged(String p, int s, Bundle b) { }
            @Override public void onProviderEnabled(String p) { }
            @Override public void onProviderDisabled(String p) { }
        };
        try {
            String prov = lm.isProviderEnabled("network") ? "network" : "gps";
            lm.requestSingleUpdate(prov, ll, android.os.Looper.getMainLooper());
            latch.await(8, java.util.concurrent.TimeUnit.SECONDS);
            lm.removeUpdates(ll);
        } catch (Exception ignored) { }
        return got[0] != null ? got[0] : best;
    }

    static boolean isOwnUrl(Uri u) {
        Uri base = Uri.parse(BuildConfig.BASE_URL);
        return u != null && "https".equals(u.getScheme()) && base.getHost().equalsIgnoreCase(u.getHost());
    }

    private boolean speakerOn;

    /** Loudspeaker for in-app (WebRTC) calls. Any thread. */
    boolean setSpeaker(boolean on) {
        android.media.AudioManager am = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
        if (am == null) return false;
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                if (on) {
                    for (android.media.AudioDeviceInfo d : am.getAvailableCommunicationDevices()) {
                        if (d.getType() == android.media.AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) {
                            speakerOn = am.setCommunicationDevice(d);
                            return speakerOn;
                        }
                    }
                    return speakerOn = false;
                }
                am.clearCommunicationDevice();
            } else {
                am.setMode(android.media.AudioManager.MODE_IN_COMMUNICATION);
                am.setSpeakerphoneOn(on);
            }
            speakerOn = on;
        } catch (Exception e) {
            speakerOn = false;
        }
        return speakerOn;
    }

    private boolean isCallPage(String url) {
        Uri u = Uri.parse(url);
        return isOwnUrl(u) && u.getPath() != null && u.getPath().endsWith("/call.php");
    }

    boolean onOwnPage() {
        return ownPage;
    }

    /** Login, sign-up, OTP and payment screens cannot be screenshotted or recorded, and are blanked in Recents. */
    private void protectScreen(Uri u) {
        String p = u == null || u.getPath() == null ? "" : u.getPath().toLowerCase(java.util.Locale.ROOT);
        boolean secret = p.matches(".*(login|register|signup|otp|password|forgot|reset|delete-account|wallet|pay|fee)[^/]*$")
                || p.contains("/pay/");
        if (secret) getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        else getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    /** Opens what a notification points to. Returns true when it loaded something. */
    private boolean handleIntent(Intent intent) {
        if (intent == null) return false;
        if (ACTION_SPEAK_TOGGLE.equals(intent.getAction())) {
            boolean on = !Speaker.enabled(this);
            Speaker.setEnabled(this, on);
            android.widget.Toast.makeText(this, on ? "Messages ab bol kar sunaye jayenge" : "Messages ab bol kar nahi sunaye jayenge",
                    android.widget.Toast.LENGTH_LONG).show();
            if (on) Speaker.say(this, "BulaoJi", "Messages will now be read aloud");
            intent.setAction(Intent.ACTION_MAIN);
            return false;
        }
        String notifId = intent.getStringExtra(EXTRA_NOTIF_ID);
        String link = intent.getStringExtra(EXTRA_LINK);
        intent.removeExtra(EXTRA_NOTIF_ID);
        intent.removeExtra(EXTRA_LINK);
        if (link != null && isOwnUrl(Uri.parse(link))) {
            if (nativeTwin(Uri.parse(link)) != null) {
                String twin = nativeTwin(Uri.parse(link));
                showNative("login".equals(twin) ? null : twin);
            } else {
                openWebUrl(link);
            }
            return true;
        }
        if (notifId != null && webMode && web.getUrl() != null) {
            web.evaluateJavascript("window.__bjNotifClick&&window.__bjNotifClick(" + org.json.JSONObject.quote(notifId) + ")", null);
            return true;
        }
        return false;
    }


    @Override
    protected void onResume() {
        super.onResume();
        inForeground = true;
        if (resumedOnce && !webMode) nat.resume();
        resumedOnce = true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        inForeground = false;
        if (nat != null) nat.stopPolling();
        CookieManager.getInstance().flush();
        // WebView timers keep running on purpose, so new requests / calls still ring in the background.
    }

    @Override
    public void onBackPressed() {
        if (webMode) {
            if (web.canGoBack() && !"about:blank".equals(web.copyBackForwardList().getItemAtIndex(Math.max(0, web.copyBackForwardList().getCurrentIndex() - 1)).getUrl())) {
                web.goBack();
            } else {
                showNative(null);
            }
        } else if (!nat.onBack()) {
            moveTaskToBack(true);
        }
    }

    @Override
    protected void onDestroy() {
        inForeground = false;
        if (web != null) {
            web.removeJavascriptInterface("BulaoJiApp");
            web.destroy();
        }
        super.onDestroy();
    }

    // ------------------------------------------------------------------ called from Bridge (UI thread)
    void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && !Notifier.hasPermission(this)) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, RC_NOTIF);
        } else {
            notifyPermissionResult();
        }
    }

    private void notifyPermissionResult() {
        String p = Notifier.hasPermission(this) ? "granted" : "denied";
        web.evaluateJavascript("window.__bjPermCb&&window.__bjPermCb('" + p + "')", null);
    }

    void startTracking(String bookingId, String csrf) {
        if (!hasLocation()) {
            pendingTrackBooking = bookingId;
            pendingTrackCsrf = csrf;
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, RC_TRACK);
            return;
        }
        LiveService.start(this, bookingId, csrf);
    }

    /** Applies AppPolicy. Returns true when it sent the WebView somewhere else. */
    private boolean enforce(WebView view, Uri u) {
        if (AppPolicy.otherRoleArea(u)) {
            wrongRole();
            return true;
        }
        String to = AppPolicy.redirectFor(u);
        if (to == null) return false;
        view.loadUrl(to);
        return true;
    }

    private boolean loggingOut;

    /** Someone with the other role (or an admin) is logged in here: log them out and explain. */
    void wrongRole() {
        if (loggingOut) return;
        loggingOut = true;
        stopTracking();
        web.stopLoading();
        web.loadUrl(BuildConfig.BASE_URL + "logout.php");
        new android.app.AlertDialog.Builder(this)
                .setTitle(getString(R.string.app_name))
                .setMessage(AppPolicy.wrongRoleMessage())
                .setPositiveButton("Theek hai", null)
                .setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(android.content.DialogInterface d) {
                        loggingOut = false;
                        if (webMode) showNative(null);
                        else nat.showLogin();
                    }
                })
                .show();
    }

    void stopTracking() {
        LiveService.stop(this);
    }

    private boolean granted(String perm) {
        return checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasLocation() {
        return granted(Manifest.permission.ACCESS_FINE_LOCATION) || granted(Manifest.permission.ACCESS_COARSE_LOCATION);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        switch (requestCode) {
            case RC_GEO:
                if (geoCallback != null) {
                    geoCallback.invoke(geoOrigin, hasLocation(), false);
                    geoCallback = null;
                }
                break;
            case RC_MEDIA:
                grantMedia();
                break;
            case RC_NOTIF:
                notifyPermissionResult();
                break;
            case RC_CAMERA:
                launchFileChooser();
                break;
            case RC_NATIVE_LOC:
                if (afterLocation != null) afterLocation.run();
                afterLocation = null;
                break;
            case RC_TRACK:
                if (hasLocation() && pendingTrackCsrf != null) {
                    LiveService.start(this, pendingTrackBooking, pendingTrackCsrf);
                }
                pendingTrackCsrf = null;
                break;
            default:
                break;
        }
    }

    // ------------------------------------------------------------------ mic / camera for in-app calls
    private void grantMedia() {
        PermissionRequest req = mediaRequest;
        mediaRequest = null;
        if (req == null) return;
        List<String> ok = new ArrayList<String>();
        for (String r : req.getResources()) {
            if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(r) && granted(Manifest.permission.RECORD_AUDIO)) ok.add(r);
            if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(r) && granted(Manifest.permission.CAMERA)) ok.add(r);
        }
        if (ok.isEmpty()) req.deny();
        else req.grant(ok.toArray(new String[0]));
    }

    // ------------------------------------------------------------------ file upload (CNIC, photos, payment proof)
    private void launchFileChooser() {
        if (fileCallback == null) return;
        Intent content;
        try {
            content = fileParams != null ? fileParams.createIntent() : new Intent(Intent.ACTION_GET_CONTENT);
        } catch (Exception e) {
            content = new Intent(Intent.ACTION_GET_CONTENT);
        }
        content.addCategory(Intent.CATEGORY_OPENABLE);
        if (content.getType() == null || content.getType().isEmpty()) content.setType("*/*");
        if (fileParams != null && fileParams.getMode() == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE) {
            content.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        }
        List<Intent> extra = new ArrayList<Intent>();
        cameraUri = null;
        if (acceptsImages() && granted(Manifest.permission.CAMERA)) {
            try {
                File dir = new File(getCacheDir(), "camera");
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
                File f = File.createTempFile("photo_", ".jpg", dir);
                cameraUri = CameraProvider.uriFor(this, f);
                Intent cam = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                cam.putExtra(MediaStore.EXTRA_OUTPUT, cameraUri);
                cam.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                extra.add(cam);
            } catch (Exception ignored) {
                cameraUri = null;
            }
        }
        Intent chooser = Intent.createChooser(content, "Photo / file chunein");
        if (!extra.isEmpty()) chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, extra.toArray(new Intent[0]));
        try {
            startActivityForResult(chooser, RC_FILE);
        } catch (ActivityNotFoundException e) {
            fileCallback.onReceiveValue(null);
            fileCallback = null;
        }
    }

    private boolean acceptsImages() {
        if (fileParams == null) return true;
        String[] types = fileParams.getAcceptTypes();
        if (types == null || types.length == 0) return true;
        for (String t : types) {
            if (t == null || t.isEmpty() || t.startsWith("image") || t.equals("*/*") || t.contains(".jpg") || t.contains(".png") || t.contains(".jpeg")) return true;
        }
        return false;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != RC_FILE || fileCallback == null) return;
        Uri[] result = null;
        if (resultCode == RESULT_OK) {
            if (data != null && data.getClipData() != null) {
                int n = data.getClipData().getItemCount();
                result = new Uri[n];
                for (int i = 0; i < n; i++) result[i] = data.getClipData().getItemAt(i).getUri();
            } else if (data != null && data.getData() != null) {
                result = new Uri[]{data.getData()};
            } else if (cameraUri != null && CameraProvider.hasContent(this, cameraUri)) {
                result = new Uri[]{cameraUri};
            }
        }
        fileCallback.onReceiveValue(result);
        fileCallback = null;
    }

    // ------------------------------------------------------------------ WebView clients
    private class Client extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri u = request.getUrl();
            if (isOwnUrl(u)) {
                if (request.isForMainFrame() && toNative(u)) return true;
                return request.isForMainFrame() && enforce(view, u);
            }
            openExternal(u);
            return true;
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            if ("about:blank".equals(url)) return;
            if (toNative(Uri.parse(url))) {
                view.stopLoading();
                return;
            }
            progress.setVisibility(View.VISIBLE);
            ownPage = isOwnUrl(Uri.parse(url));
            protectScreen(Uri.parse(url));
            if (speakerOn && !isCallPage(url)) setSpeaker(false); // call screen left: back to earpiece
            if (enforce(view, Uri.parse(url))) {
                view.stopLoading();
                return;
            }
            if (isOwnUrl(Uri.parse(url))) view.evaluateJavascript(bridge.shim(), null);
        }

        @Override
        public void onPageCommitVisible(WebView view, String url) {
            if (isOwnUrl(Uri.parse(url))) {
                view.evaluateJavascript(bridge.shim(), null);
                view.evaluateJavascript(AppPolicy.cssJs(), null);
            }
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            progress.setVisibility(View.GONE);
            if ("about:blank".equals(url)) return;
            ownPage = isOwnUrl(Uri.parse(url));
            CookieManager.getInstance().flush();
            if (isOwnUrl(Uri.parse(url))) {
                view.evaluateJavascript(bridge.shim(), null);
                view.evaluateJavascript(AppPolicy.cssJs(), null);
                view.evaluateJavascript(Bridge.PAGE_STATE, null);
                if (isCallPage(url)) view.evaluateJavascript("window.__bjSpeakerBtn&&window.__bjSpeakerBtn()", null);
            }
        }

        @Override
        public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
            ownPage = isOwnUrl(Uri.parse(url));
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            if (request.isForMainFrame()) {
                ownPage = false;
                String retry = request.getUrl().toString();
                view.loadDataWithBaseURL(null, OfflinePage.html(retry), "text/html", "utf-8", null);
            }
        }
    }

    private static final java.util.Set<String> EXTERNAL_SCHEMES = new java.util.HashSet<String>(java.util.Arrays.asList(
            "https", "http", "tel", "mailto", "sms", "smsto", "geo", "whatsapp", "intent", "market"));

    private void openExternal(Uri u) {
        String scheme = u == null || u.getScheme() == null ? "" : u.getScheme().toLowerCase(java.util.Locale.ROOT);
        if (!EXTERNAL_SCHEMES.contains(scheme)) return; // no file:, content:, javascript: or app-internal links
        try {
            Intent i;
            if ("intent".equals(u.getScheme())) {
                i = Intent.parseUri(u.toString(), Intent.URI_INTENT_SCHEME);
                i.addCategory(Intent.CATEGORY_BROWSABLE);
                i.setComponent(null);
                i.setSelector(null);
                i.setPackage(null);
                i.removeFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
            } else {
                i = new Intent(Intent.ACTION_VIEW, u);
            }
            startActivity(i);
        } catch (Exception ignored) {
            // nothing on the phone can open it
        }
    }

    private class Chrome extends WebChromeClient {
        @Override
        public void onProgressChanged(WebView view, int newProgress) {
            progress.setProgress(newProgress);
        }

        @Override
        public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {
            if (!isOwnUrl(Uri.parse(origin + "/"))) {
                callback.invoke(origin, false, false);
                return;
            }
            if (hasLocation()) {
                callback.invoke(origin, true, false);
                return;
            }
            geoOrigin = origin;
            geoCallback = callback;
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, RC_GEO);
        }

        @Override
        public void onPermissionRequest(final PermissionRequest request) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (!isOwnUrl(Uri.parse(request.getOrigin().toString()))) {
                        request.deny();
                        return;
                    }
                    List<String> need = new ArrayList<String>();
                    for (String r : request.getResources()) {
                        if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(r) && !granted(Manifest.permission.RECORD_AUDIO)) need.add(Manifest.permission.RECORD_AUDIO);
                        if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(r) && !granted(Manifest.permission.CAMERA)) need.add(Manifest.permission.CAMERA);
                    }
                    mediaRequest = request;
                    if (need.isEmpty()) grantMedia();
                    else requestPermissions(need.toArray(new String[0]), RC_MEDIA);
                }
            });
        }

        @Override
        public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
            if (fileCallback != null) fileCallback.onReceiveValue(null);
            fileCallback = callback;
            fileParams = params;
            if (acceptsImages() && !granted(Manifest.permission.CAMERA)
                    && !getPreferences(MODE_PRIVATE).getBoolean("asked_camera", false)) {
                getPreferences(MODE_PRIVATE).edit().putBoolean("asked_camera", true).apply();
                requestPermissions(new String[]{Manifest.permission.CAMERA}, RC_CAMERA);
            } else {
                launchFileChooser();
            }
            return true;
        }
    }
}
