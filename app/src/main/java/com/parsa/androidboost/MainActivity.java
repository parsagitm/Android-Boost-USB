package com.parsa.androidboost;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.*;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import java.io.File;
import java.util.*;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(7, 12, 27);
    private static final int PANEL = Color.rgb(20, 32, 57);
    private static final int BLUE = Color.rgb(93, 196, 255);
    private static final int PURPLE = Color.rgb(166, 133, 255);
    private static final int GOLD = Color.rgb(255, 211, 112);
    private static final int WHITE = Color.rgb(244, 248, 255);
    private static final int MUTED = Color.rgb(157, 177, 205);
    private LinearLayout root, content;
    private String currentPage = "home";
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(7, 12, 27));
        getWindow().setNavigationBarColor(Color.rgb(7, 12, 27));
        getWindow().getDecorView().setSystemUiVisibility(0);
        render("home");
    }

    @Override protected void onResume() { super.onResume(); }

    private void render(String page) {
        currentPage = page;
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(gradient(new int[]{Color.rgb(7,12,27), Color.rgb(15,22,48), Color.rgb(8,14,31)}, 0, 0));
        setContentView(root);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(14), dp(18), dp(24));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        addHeader();
        switch (page) {
            case "ram": showRam(); break;
            case "cleaner": showCleaner(); break;
            case "games": showGames(); break;
            case "battery": showBattery(); break;
            case "system": showSystem(); break;
            case "apps": showApps(); break;
            default: showHome(); break;
        }
        addBottomNav();
    }

    private void addHeader() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = label("◈", 27, BLUE, true);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(glass(42, BLUE));
        row.addView(logo, new LinearLayout.LayoutParams(dp(46), dp(46)));
        LinearLayout names = new LinearLayout(this);
        names.setOrientation(LinearLayout.VERTICAL);
        names.setPadding(dp(10), 0, 0, 0);
        names.addView(label("ANDROID BOOST", 17, WHITE, true));
        names.addView(label("SMART DEVICE OPTIMIZER  •  v2.0.0", 9, MUTED, true));
        row.addView(names, new LinearLayout.LayoutParams(0, -2, 1));
        TextView refresh = label("⟳", 25, GOLD, true);
        refresh.setGravity(Gravity.CENTER);
        refresh.setBackground(glass(42, GOLD));
        refresh.setOnClickListener(v -> render(currentPage));
        row.addView(refresh, new LinearLayout.LayoutParams(dp(44), dp(44)));
        content.addView(row);
        space(12);
    }

    private void showHome() {
        TextView welcome = label("سلام! وضعیت گوشی آماده بررسی است.", 17, WHITE, true);
        content.addView(welcome);
        content.addView(label("نمای زنده از حافظه، فضای ذخیره‌سازی و باتری", 12, MUTED, false));
        space(10);
        addDeviceCard();
        LinearLayout boost = card();
        boost.setGravity(Gravity.CENTER);
        TextView bolt = label("⚡", 30, GOLD, true); bolt.setGravity(Gravity.CENTER);
        boost.addView(bolt);
        TextView bt = label("SMART BOOST", 23, WHITE, true); bt.setGravity(Gravity.CENTER);
        boost.addView(bt);
        TextView bd = label("بررسی سریع و پاک‌سازی امن فایل‌های موقت خود برنامه", 11, MUTED, false); bd.setGravity(Gravity.CENTER);
        boost.addView(bd);
        Button run = actionButton("اجرای بهینه‌سازی امن", BLUE);
        run.setOnClickListener(v -> runSafeBoost());
        boost.addView(run);
        content.addView(boost);
        section("ابزارهای هوشمند", "همه امکانات در یک جا");
        feature("◉", "مدیریت RAM", "مصرف حافظه و وضعیت سیستم", BLUE, "ram");
        feature("▤", "پاک‌سازی حافظه", "بررسی فضای ذخیره‌سازی و کش", PURPLE, "cleaner");
        feature("🎮", "Game Booster", "پیدا کردن و اجرای بازی‌ها", GOLD, "games");
        feature("▱", "مدیریت باتری", "دما، شارژ و وضعیت باتری", BLUE, "battery");
        feature("▦", "اطلاعات سیستم", "پردازنده، اندروید و سخت‌افزار", PURPLE, "system");
        feature("▣", "برنامه‌های نصب‌شده", "فهرست برنامه‌ها و مدیریت آن‌ها", GOLD, "apps");
        addNote("شفافیت مهم است", "اندروید به برنامه‌های عادی اجازه بستن اجباری برنامه‌های دیگر یا پاک‌کردن کش آن‌ها را نمی‌دهد. این ابزار فقط کارهای مجاز و قابل‌تأیید را انجام می‌دهد.");
    }

    private void addDeviceCard() {
        LinearLayout p = card();
        p.addView(label("وضعیت دستگاه شما", 16, GOLD, true));
        long total = totalRam(), avail = availableRam();
        long used = Math.max(0, total - avail);
        int pct = percent(used, total);
        p.addView(label(Build.MANUFACTURER + "  " + Build.MODEL, 13, WHITE, true));
        p.addView(label("Android " + Build.VERSION.RELEASE + "  •  API " + Build.VERSION.SDK_INT, 11, MUTED, false));
        addMeter(p, "RAM", pct, BLUE, human(used) + " / " + human(total));
        long st = storageTotal(), sf = storageFree();
        addMeter(p, "حافظه داخلی", percent(st - sf, st), PURPLE, human(sf) + " آزاد از " + human(st));
        Battery b = battery();
        addMeter(p, "باتری", b.level, GOLD, b.level + "%  •  " + (b.temp >= 0 ? String.format(Locale.US, "%.1f°C", b.temp / 10f) : "دمای نامشخص"));
        content.addView(p);
    }

    private void showRam() {
        pageTitle("مدیریت حافظه RAM", "آمار حافظه در دسترس سیستم");
        long total = totalRam(), avail = availableRam(), used = Math.max(0, total - avail);
        LinearLayout p = card();
        p.addView(label(percent(used, total) + "%", 38, BLUE, true));
        p.addView(label("میزان استفاده از RAM", 13, MUTED, false));
        addMeter(p, "مصرف‌شده", percent(used,total), BLUE, human(used));
        addMeter(p, "آزاد و در دسترس", percent(avail,total), PURPLE, human(avail));
        p.addView(label("مجموع حافظه: " + human(total), 12, WHITE, false));
        content.addView(p);
        addNote("نکته", "RAM آزاد بیشتر همیشه به معنی سرعت بالاتر نیست. اندروید از حافظه آزاد برای نگه‌داشتن برنامه‌های پرکاربرد استفاده می‌کند.");
        addActionCard("تنظیمات برنامه‌ها", "برنامه‌های پرمصرف را بررسی و در صورت نیاز محدود کن.", Settings.ACTION_APPLICATION_SETTINGS);
        addActionCard("تنظیمات باتری", "محدودیت فعالیت پس‌زمینه را برای برنامه‌های غیرضروری بررسی کن.", Settings.ACTION_BATTERY_SAVER_SETTINGS);
    }

    private void showCleaner() {
        pageTitle("پاک‌سازی هوشمند", "بررسی امن فضای ذخیره‌سازی");
        long total = storageTotal(), free = storageFree(), used = Math.max(0,total-free);
        LinearLayout p = card();
        p.addView(label(human(free), 32, BLUE, true));
        p.addView(label("فضای خالی از " + human(total), 12, MUTED, false));
        addMeter(p, "فضای اشغال‌شده", percent(used,total), PURPLE, human(used));
        addMeter(p, "فضای آزاد", percent(free,total), BLUE, human(free));
        p.addView(label("کش اختصاصی Android Boost: " + human(folderSize(getCacheDir())), 12, WHITE, false));
        content.addView(p);
        Button clear = actionButton("پاک‌سازی کش خود برنامه", GOLD);
        clear.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
            .setTitle("پاک‌سازی کش Android Boost")
            .setMessage("فقط فایل‌های موقت همین برنامه حذف می‌شوند. فایل‌های شخصی و کش برنامه‌های دیگر دست‌نخورده می‌مانند.")
            .setNegativeButton("لغو", null)
            .setPositiveButton("پاک‌سازی", (d,w) -> { deleteContents(getCacheDir()); render("cleaner"); Toast.makeText(this,"کش موقت برنامه پاک شد",Toast.LENGTH_SHORT).show(); })
            .show());
        content.addView(clear);
        addActionCard("مدیریت فضای ذخیره‌سازی", "بررسی فایل‌های حجیم و پاک‌سازی توسط ابزار خود اندروید.", Settings.ACTION_INTERNAL_STORAGE_SETTINGS);
        addActionCard("مدیریت برنامه‌ها", "برای پاک‌کردن کش برنامه‌های دیگر از صفحه اطلاعات همان برنامه استفاده کن.", Settings.ACTION_APPLICATION_SETTINGS);
        addNote("محدودیت اندروید", "این برنامه بدون دسترسی ویژه نمی‌تواند کش یا فایل‌های خصوصی برنامه‌های دیگر را حذف کند. هیچ فایل شخصی به‌صورت خودکار پاک نمی‌شود.");
    }

    private void showGames() {
        pageTitle("Game Booster", "بازی‌های قابل اجرا روی دستگاه");
        List<ApplicationInfo> games = new ArrayList<>();
        PackageManager pm = getPackageManager();
        try {
            for (ApplicationInfo ai : pm.getInstalledApplications(PackageManager.GET_META_DATA)) {
                if (!ai.enabled || (ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0) continue;
                boolean game = Build.VERSION.SDK_INT >= 26 && ai.category == ApplicationInfo.CATEGORY_GAME;
                String n = String.valueOf(pm.getApplicationLabel(ai)).toLowerCase(Locale.ROOT);
                if (game || n.contains("game") || n.contains("racing") || n.contains("pubg") || n.contains("free fire")) games.add(ai);
            }
        } catch (Exception ignored) {}
        addNote("حالت بازی", "این بخش بازی‌ها را پیدا و اجرا می‌کند. کنترل FPS، فرکانس CPU یا بستن اجباری برنامه‌های دیگر بدون پشتیبانی سازنده یا دسترسی سیستمی ممکن نیست.");
        if (games.isEmpty()) addNote("بازی‌ای پیدا نشد", "ممکن است بعضی بازی‌ها در فهرست عمومی اندروید با دسته‌بندی بازی ثبت نشده باشند.");
        for (ApplicationInfo ai : games) {
            String name = String.valueOf(pm.getApplicationLabel(ai));
            LinearLayout p = card();
            p.addView(label("🎮  " + name, 15, WHITE, true));
            p.addView(label(ai.packageName, 10, MUTED, false));
            Button launch = actionButton("اجرای بازی", GOLD);
            launch.setOnClickListener(v -> { Intent i = pm.getLaunchIntentForPackage(ai.packageName); if (i != null) startActivity(i); else Toast.makeText(this,"اجرای این بازی ممکن نیست",Toast.LENGTH_SHORT).show(); });
            p.addView(launch);
            content.addView(p);
        }
        addActionCard("مزاحم نشوید", "تنظیمات اعلان‌ها را برای زمان بازی شخصی‌سازی کن.", Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
        addActionCard("تنظیمات نمایشگر", "نرخ نوسازی و روشنایی را از تنظیمات دستگاه بررسی کن.", Settings.ACTION_DISPLAY_SETTINGS);
    }

    private void showBattery() {
        pageTitle("مدیریت باتری", "اطلاعات دریافتی از سیستم اندروید");
        Battery b = battery();
        LinearLayout p = card();
        p.addView(label(b.level + "%", 40, GOLD, true));
        p.addView(label("سطح شارژ", 12, MUTED, false));
        p.addView(label("دما: " + (b.temp >= 0 ? String.format(Locale.US,"%.1f°C",b.temp/10f) : "نامشخص"), 14, WHITE, true));
        p.addView(label("ولتاژ: " + (b.voltage > 0 ? b.voltage + " mV" : "نامشخص"), 12, MUTED, false));
        p.addView(label("وضعیت: " + b.status, 12, MUTED, false));
        p.addView(label("سلامت گزارش‌شده: " + b.health, 12, MUTED, false));
        content.addView(p);
        addActionCard("تنظیمات باتری", "مصرف برنامه‌ها و حالت ذخیره انرژی را بررسی کن.", Settings.ACTION_BATTERY_SAVER_SETTINGS);
        addNote("درباره سلامت باتری", "درصد سلامت دقیق باتری در همه گوشی‌ها از API عمومی اندروید قابل دریافت نیست. این صفحه فقط اطلاعاتی را نشان می‌دهد که خود سیستم گزارش می‌کند.");
    }

    private void showSystem() {
        pageTitle("اطلاعات سیستم", "مشخصات سخت‌افزاری و نرم‌افزاری");
        LinearLayout p = card();
        info(p,"سازنده",Build.MANUFACTURER);
        info(p,"مدل",Build.MODEL);
        info(p,"نام دستگاه",Build.DEVICE);
        info(p,"نسخه اندروید",Build.VERSION.RELEASE);
        info(p,"سطح API",String.valueOf(Build.VERSION.SDK_INT));
        info(p,"شماره ساخت",Build.DISPLAY);
        info(p,"معماری CPU",Arrays.toString(Build.SUPPORTED_ABIS));
        info(p,"تعداد هسته‌های قابل مشاهده",String.valueOf(Runtime.getRuntime().availableProcessors()));
        info(p,"RAM کل",human(totalRam()));
        info(p,"فضای ذخیره‌سازی کل",human(storageTotal()));
        info(p,"فضای خالی",human(storageFree()));
        content.addView(p);
    }

    private void showApps() {
        pageTitle("برنامه‌های نصب‌شده", "برنامه‌های دارای آیکون اجرا");
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps = new ArrayList<>();
        try { for (ApplicationInfo ai : pm.getInstalledApplications(0)) if (pm.getLaunchIntentForPackage(ai.packageName) != null) apps.add(ai); }
        catch (Exception ignored) {}
        Collections.sort(apps, (a,b) -> String.valueOf(pm.getApplicationLabel(a)).compareToIgnoreCase(String.valueOf(pm.getApplicationLabel(b))));
        content.addView(label("تعداد برنامه‌های قابل اجرا: " + apps.size(), 13, MUTED, true));
        for (ApplicationInfo ai : apps) {
            LinearLayout p = card();
            p.addView(label(String.valueOf(pm.getApplicationLabel(ai)), 14, WHITE, true));
            p.addView(label(ai.packageName, 10, MUTED, false));
            LinearLayout buttons = new LinearLayout(this);
            Button open = actionButton("اجرا", BLUE);
            open.setOnClickListener(v -> { Intent i=pm.getLaunchIntentForPackage(ai.packageName); if(i!=null) startActivity(i); });
            Button details = actionButton("اطلاعات برنامه", PURPLE);
            details.setOnClickListener(v -> { Intent i=new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:"+ai.packageName)); startActivity(i); });
            buttons.addView(open,new LinearLayout.LayoutParams(0,-2,1));
            buttons.addView(details,new LinearLayout.LayoutParams(0,-2,1));
            p.addView(buttons);
            content.addView(p);
        }
    }

    private void runSafeBoost() {
        long before = folderSize(getCacheDir());
        deleteContents(getCacheDir());
        long after = folderSize(getCacheDir());
        new android.app.AlertDialog.Builder(this)
            .setTitle("بررسی و بهینه‌سازی انجام شد")
            .setMessage("کش اختصاصی برنامه بررسی شد.\nحجم کش پیش از عملیات: " + human(before) + "\nحجم پس از عملیات: " + human(after) + "\n\nاندروید مدیریت حافظه سایر برنامه‌ها را خودش انجام می‌دهد؛ هیچ برنامه‌ای به‌اجبار بسته نشد.")
            .setPositiveButton("متوجه شدم", (d,w) -> render("home"))
            .show();
    }

    private void feature(String icon,String title,String desc,int color,String page) {
        LinearLayout p = card(); p.setOrientation(LinearLayout.HORIZONTAL); p.setGravity(Gravity.CENTER_VERTICAL);
        TextView ic=label(icon,25,color,true); ic.setGravity(Gravity.CENTER); ic.setBackground(glass(48,color));
        p.addView(ic,new LinearLayout.LayoutParams(dp(48),dp(48)));
        LinearLayout txt=new LinearLayout(this); txt.setOrientation(LinearLayout.VERTICAL); txt.setPadding(dp(12),0,0,0);
        txt.addView(label(title,14,WHITE,true)); txt.addView(label(desc,11,MUTED,false));
        p.addView(txt,new LinearLayout.LayoutParams(0,-2,1));
        p.addView(label("›",26,color,true)); p.setOnClickListener(v->render(page));
        content.addView(p);
    }

    private void section(String title,String sub) { space(8); content.addView(label(title,18,WHITE,true)); content.addView(label(sub,11,MUTED,false)); }
    private void pageTitle(String title,String sub) { space(5); content.addView(label(title,22,WHITE,true)); content.addView(label(sub,12,MUTED,false)); space(8); }
    private void addNote(String title,String body) { LinearLayout p=card(); p.addView(label(title,14,GOLD,true)); p.addView(label(body,12,WHITE,false)); content.addView(p); }
    private void addActionCard(String title,String desc,String action) { LinearLayout p=card(); p.addView(label(title,14,WHITE,true)); p.addView(label(desc,11,MUTED,false)); Button b=actionButton("باز کردن تنظیمات",BLUE); b.setOnClickListener(v->{try{startActivity(new Intent(action));}catch(Exception e){startActivity(new Intent(Settings.ACTION_SETTINGS));}}); p.addView(b); content.addView(p); }
    private void info(LinearLayout p,String k,String v) { TextView t=label(k+"\n"+v,13,WHITE,false); t.setPadding(0,dp(7),0,dp(7)); p.addView(t); View line=new View(this); line.setBackgroundColor(Color.argb(35,255,255,255)); p.addView(line,new LinearLayout.LayoutParams(-1,dp(1))); }

    private void addMeter(LinearLayout parent,String name,int value,int color,String detail) {
        LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(label(name,12,WHITE,true),new LinearLayout.LayoutParams(0,-2,1));
        row.addView(label(value+"%",12,color,true)); parent.addView(row);
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100); bar.setProgress(Math.max(0,Math.min(100,value)));
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(color));
        bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.argb(55,255,255,255)));
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(7)); bp.topMargin=dp(5); bp.bottomMargin=dp(3); parent.addView(bar,bp);
        parent.addView(label(detail,10,MUTED,false)); space(8);
    }

    private void addBottomNav() {
        LinearLayout nav=new LinearLayout(this); nav.setGravity(Gravity.CENTER); nav.setPadding(dp(5),dp(7),dp(5),dp(7));
        nav.setBackground(gradient(new int[]{Color.rgb(16,25,48),Color.rgb(10,17,35)},dp(18),Color.argb(100,110,170,230)));
        String[][] items={{"⌂","خانه","home"},{"◉","RAM","ram"},{"▤","پاک‌سازی","cleaner"},{"🎮","بازی","games"},{"▱","باتری","battery"}};
        for(String[] item:items) {
            LinearLayout cell=new LinearLayout(this); cell.setOrientation(LinearLayout.VERTICAL); cell.setGravity(Gravity.CENTER);
            int c=currentPage.equals(item[2])?BLUE:MUTED;
            cell.addView(label(item[0],19,c,true)); cell.addView(label(item[1],9,c,true));
            cell.setOnClickListener(v->render(item[2])); nav.addView(cell,new LinearLayout.LayoutParams(0,dp(48),1));
        }
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(dp(10),dp(5),dp(10),dp(7)); root.addView(nav,lp);
    }

    private LinearLayout card() { LinearLayout p=new LinearLayout(this); p.setOrientation(LinearLayout.VERTICAL); p.setPadding(dp(15),dp(13),dp(15),dp(13)); p.setBackground(glass(20,BLUE)); p.setElevation(dp(3)); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,dp(7),0,dp(4)); p.setLayoutParams(lp); p.setAlpha(0f); p.setTranslationY(dp(8)); p.animate().alpha(1f).translationY(0).setDuration(260).setInterpolator(new DecelerateInterpolator()).start(); return p; }
    private Button actionButton(String text,int accent) { Button b=new Button(this); b.setText(text); b.setAllCaps(false); b.setTextSize(12); b.setTypeface(null,Typeface.BOLD); b.setTextColor(Color.rgb(8,17,34)); b.setBackground(gradient(new int[]{accent,Color.rgb(170,220,255)},dp(14),Color.argb(100,255,255,255))); b.setPadding(dp(8),0,dp(8),0); return b; }
    private TextView label(String s,int size,int color,boolean bold) { TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); t.setGravity(Gravity.CENTER_VERTICAL); t.setTextDirection(View.TEXT_DIRECTION_LOCALE); if(bold)t.setTypeface(null,Typeface.BOLD); t.setPadding(0,dp(3),0,dp(3)); return t; }
    private GradientDrawable glass(int radius,int accent) { return gradient(new int[]{Color.argb(205,30,48,78),Color.argb(175,15,27,51)},dp(radius),Color.argb(115,Color.red(accent),Color.green(accent),Color.blue(accent))); }
    private GradientDrawable gradient(int[] colors,int radius,int stroke) { GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,colors); d.setCornerRadius(radius); if(stroke!=0)d.setStroke(dp(1),stroke); return d; }
    private void space(int h) { View v=new View(this); content.addView(v,new LinearLayout.LayoutParams(1,dp(h))); }
    private int dp(int n) { return (int)(n*getResources().getDisplayMetrics().density+0.5f); }
    private long totalRam() { ActivityManager m=(ActivityManager)getSystemService(ACTIVITY_SERVICE); if(m==null)return 0; ActivityManager.MemoryInfo i=new ActivityManager.MemoryInfo();m.getMemoryInfo(i);return i.totalMem; }
    private long availableRam() { ActivityManager m=(ActivityManager)getSystemService(ACTIVITY_SERVICE); if(m==null)return 0; ActivityManager.MemoryInfo i=new ActivityManager.MemoryInfo();m.getMemoryInfo(i);return i.availMem; }
    private long storageTotal() { StatFs s=new StatFs(Environment.getDataDirectory().getPath()); return s.getBlockSizeLong()*s.getBlockCountLong(); }
    private long storageFree() { StatFs s=new StatFs(Environment.getDataDirectory().getPath()); return s.getBlockSizeLong()*s.getAvailableBlocksLong(); }
    private int percent(long value,long total) { return total<=0?0:(int)Math.max(0,Math.min(100,value*100/total)); }
    private String human(long bytes) { if(bytes<0)return "نامشخص"; if(bytes>=1073741824L)return String.format(Locale.US,"%.2f GB",bytes/1073741824.0); if(bytes>=1048576L)return String.format(Locale.US,"%.1f MB",bytes/1048576.0); return String.format(Locale.US,"%.0f KB",bytes/1024.0); }
    private long folderSize(File f) { if(f==null||!f.exists())return 0; if(f.isFile())return f.length(); long n=0; File[] files=f.listFiles(); if(files!=null)for(File x:files)n+=folderSize(x); return n; }
    private void deleteContents(File f) { if(f==null||!f.exists())return; File[] files=f.listFiles(); if(files!=null)for(File x:files){ if(x.isDirectory())deleteContents(x); try{x.delete();}catch(Exception ignored){} } }

    private static class Battery { int level=-1,temp=-1,voltage=-1; String status="نامشخص",health="نامشخص"; }
    private Battery battery() {
        Battery b=new Battery(); Intent i=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED)); if(i==null)return b;
        int level=i.getIntExtra(BatteryManager.EXTRA_LEVEL,-1), scale=i.getIntExtra(BatteryManager.EXTRA_SCALE,-1);
        if(level>=0&&scale>0)b.level=level*100/scale;
        b.temp=i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1); b.voltage=i.getIntExtra(BatteryManager.EXTRA_VOLTAGE,-1);
        int st=i.getIntExtra(BatteryManager.EXTRA_STATUS,-1); if(st==BatteryManager.BATTERY_STATUS_CHARGING)b.status="در حال شارژ"; else if(st==BatteryManager.BATTERY_STATUS_FULL)b.status="کامل"; else if(st==BatteryManager.BATTERY_STATUS_DISCHARGING)b.status="در حال مصرف"; else if(st==BatteryManager.BATTERY_STATUS_NOT_CHARGING)b.status="شارژ نمی‌شود";
        int h=i.getIntExtra(BatteryManager.EXTRA_HEALTH,-1); if(h==BatteryManager.BATTERY_HEALTH_GOOD)b.health="خوب"; else if(h==BatteryManager.BATTERY_HEALTH_OVERHEAT)b.health="بیش از حد گرم"; else if(h==BatteryManager.BATTERY_HEALTH_DEAD)b.health="پایان عمر گزارش‌شده"; else if(h==BatteryManager.BATTERY_HEALTH_COLD)b.health="سرد"; else if(h==BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE)b.health="ولتاژ بالا";
        return b;
    }
}
