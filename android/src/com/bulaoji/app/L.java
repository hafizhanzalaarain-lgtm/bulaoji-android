package com.bulaoji.app;

import android.content.Context;

import java.util.HashMap;
import java.util.Map;

/** App language for the native screens: English or Urdu (اردو, right-to-left). */
final class L {
    private L() {}

    private static final Map<String, String[]> S = new HashMap<String, String[]>();

    private static void p(String key, String en, String ur) {
        S.put(key, new String[]{en, ur});
    }

    static {
        p("welcome", "Welcome back!", "خوش آمدید!");
        p("login_sub_c", "Log in with your phone number to book a technician.", "ٹیکنیشن بلانے کے لیے اپنے فون نمبر سے لاگ ان کریں۔");
        p("login_sub_t", "Log in to your partner account and start earning.", "اپنے پارٹنر اکاؤنٹ میں لاگ ان کریں اور کمائی شروع کریں۔");
        p("phone", "Phone number (03xx…)", "فون نمبر (03xx…)");
        p("password", "Password", "پاس ورڈ");
        p("login", "Log in", "لاگ ان");
        p("login_otp", "Log in with OTP code", "او ٹی پی کوڈ سے لاگ ان");
        p("forgot", "Forgot password?", "پاس ورڈ بھول گئے؟");
        p("new_account", "New here? Create an account", "نئے ہیں؟ اکاؤنٹ بنائیں");
        p("new_partner", "Become a BulaoJi partner", "بلاؤ جی پارٹنر بنیں");
        p("fill_both", "Enter your phone number and password.", "فون نمبر اور پاس ورڈ لکھیں۔");
        p("wrong_login", "Phone number or password is wrong.", "فون نمبر یا پاس ورڈ غلط ہے۔");
        p("no_net", "No internet. Check your connection and try again.", "انٹرنیٹ نہیں ہے۔ کنکشن چیک کر کے دوبارہ کوشش کریں۔");
        p("retry", "Try again", "دوبارہ کوشش کریں");
        p("tab_home", "Home", "ہوم");
        p("tab_orders", "Orders", "آرڈرز");
        p("tab_alerts", "Alerts", "اطلاعات");
        p("tab_profile", "Profile", "پروفائل");
        p("hello", "Hello, %s 👋", "السلام علیکم، %s 👋");
        p("need_today", "What do you need fixed today?", "آج کیا ٹھیک کروانا ہے؟");
        p("search", "Describe the problem and post a request…", "مسئلہ لکھیں اور درخواست بھیجیں…");
        p("services", "Services", "سروسز");
        p("in_progress", "Your order is in progress", "آپ کا آرڈر جاری ہے");
        p("open", "Open", "کھولیں");
        p("wallet", "Wallet", "والٹ");
        p("favourites", "Favourites", "پسندیدہ");
        p("rewards", "Rewards", "انعامات");
        p("help", "Help", "مدد");
        p("your_price", "Your price, your choice", "آپ کی قیمت، آپ کی مرضی");
        p("your_price_sub", "Don't like an offer? Send your own price.", "آفر پسند نہیں؟ اپنی قیمت بھیجیں۔");
        p("orders", "My orders", "میرے آرڈرز");
        p("total_orders", "Orders", "آرڈرز");
        p("spent", "Spent", "خرچ");
        p("earned", "Earned", "کمائی");
        p("no_orders", "No orders yet", "ابھی کوئی آرڈر نہیں");
        p("book_first", "Book your first service", "پہلی سروس بک کریں");
        p("alerts", "Notifications", "اطلاعات");
        p("mark_read", "Mark all read", "سب پڑھ لیے");
        p("no_alerts", "No notifications yet", "ابھی کوئی اطلاع نہیں");
        p("profile", "Profile", "پروفائل");
        p("member_since", "Member since %s", "%s سے ممبر");
        p("edit_profile", "Edit profile", "پروفائل تبدیل کریں");
        p("language", "Language", "زبان");
        p("read_aloud", "Read messages aloud", "پیغامات بول کر سنائیں");
        p("test_voice", "Test the voice", "آواز چیک کریں");
        p("test_line", "Main aa raha hoon. Bas das minute mein pohanch jaunga.", "میں آ رہا ہوں۔ بس دس منٹ میں پہنچ جاؤں گا۔");
        p("complaint", "Complaint / help", "شکایت / مدد");
        p("contact", "Contact us", "رابطہ کریں");
        p("delete_acc", "Delete account", "اکاؤنٹ ختم کریں");
        p("logout", "Log out", "لاگ آؤٹ");
        p("logout_q", "Log out of BulaoJi?", "بلاؤ جی سے لاگ آؤٹ کریں؟");
        p("yes", "Yes", "جی ہاں");
        p("no", "No", "نہیں");
        p("cancel", "Cancel", "منسوخ");
        p("ok", "OK", "ٹھیک ہے");
        p("version", "Version %s", "ورژن %s");
        p("online", "You are online", "آپ آن لائن ہیں");
        p("offline", "You are offline", "آپ آف لائن ہیں");
        p("go_online", "Go online to get requests", "درخواستیں لینے کے لیے آن لائن ہوں");
        p("today", "Today", "آج");
        p("jobs", "Jobs", "کام");
        p("rating", "Rating", "ریٹنگ");
        p("fee_due", "Platform fee due", "پلیٹ فارم فیس باقی");
        p("requests", "New requests", "نئی درخواستیں");
        p("no_requests_on", "No requests nearby right now. New ones will ring.", "ابھی قریب کوئی درخواست نہیں۔ نئی آئے گی تو گھنٹی بجے گی۔");
        p("no_requests_off", "Go online to see requests near you.", "قریب کی درخواستیں دیکھنے کے لیے آن لائن ہوں۔");
        p("map_view", "Open map view", "نقشہ کھولیں");
        p("accept_at", "Accept %s", "%s پر قبول کریں");
        p("offer", "Offer price", "قیمت دیں");
        p("decline", "Skip", "چھوڑیں");
        p("your_offer", "Your offer (Rs)", "آپ کی قیمت (روپے)");
        p("send", "Send", "بھیجیں");
        p("offer_sent", "Offer sent", "آفر بھیج دی گئی");
        p("waiting_customer", "Your offer %s · waiting for customer", "آپ کی آفر %s · کسٹمر کا انتظار");
        p("counter", "Customer asks %s", "کسٹمر %s مانگ رہا ہے");
        p("accept_counter", "Accept %s", "%s قبول کریں");
        p("active_job", "You have a job in progress", "آپ کا ایک کام جاری ہے");
        p("not_approved", "Your account is being verified", "آپ کا اکاؤنٹ چیک ہو رہا ہے");
        p("not_approved_sub", "Upload your documents. You can take jobs after approval.", "اپنے کاغذات اپلوڈ کریں۔ منظوری کے بعد کام ملیں گے۔");
        p("documents", "Documents", "کاغذات");
        p("earnings", "Earnings", "کمائی");
        p("fees", "Wallet & fees", "والٹ اور فیس");
        p("training", "Training", "ٹریننگ");
        p("plans", "Plans", "پلانز");
        p("emergency", "Emergency", "ایمرجنسی");
        p("scheduled", "Scheduled", "شیڈول");
        p("location_needed", "Turn on location so customers near you can find you.", "لوکیشن آن کریں تاکہ قریب کے کسٹمر آپ کو ڈھونڈ سکیں۔");
        p("incoming_call", "Incoming call", "آنے والی کال");
        p("calling_you", "%s is calling you", "%s آپ کو کال کر رہا ہے");
        p("answer", "Answer", "سنیں");
        p("ignore", "Ignore", "چھوڑیں");
        p("upcoming", "Upcoming", "آنے والے");
        p("back_to_app", "Back", "واپس");
        p("error", "Something went wrong. Try again.", "کچھ غلط ہو گیا۔ دوبارہ کوشش کریں۔");
        p("wrong_app_c", "This app is for customers. Technicians please use the \"BulaoJi Partner\" app.", "یہ ایپ کسٹمرز کے لیے ہے۔ ٹیکنیشن \"بلاؤ جی پارٹنر\" ایپ استعمال کریں۔");
        p("wrong_app_t", "This app is for technicians (partners). Customers please use the \"BulaoJi\" app.", "یہ ایپ ٹیکنیشنز کے لیے ہے۔ کسٹمر \"بلاؤ جی\" ایپ استعمال کریں۔");
    }

    private static String lang = null;

    static String lang(Context c) {
        if (lang == null) lang = c.getSharedPreferences("app", Context.MODE_PRIVATE).getString("lang", "en");
        return lang;
    }

    static boolean ur(Context c) {
        return "ur".equals(lang(c));
    }

    static void set(Context c, String code) {
        lang = "ur".equals(code) ? "ur" : "en";
        c.getSharedPreferences("app", Context.MODE_PRIVATE).edit().putString("lang", lang).apply();
    }

    static String t(Context c, String key) {
        String[] v = S.get(key);
        if (v == null) return key;
        return ur(c) ? v[1] : v[0];
    }

    static String f(Context c, String key, Object arg) {
        return String.format(t(c, key), arg);
    }
}
