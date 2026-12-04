package com.visiondz.gamebooster;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.BatteryManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.util.Locale;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(16,25,35);
    private final int PANEL = Color.rgb(27,45,58);
    private final int GREEN = Color.rgb(57,217,138);
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView sessionText, batteryText, memoryText, thermalText, statusText;
    private long sessionStart = 0;
    private boolean running = false;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        buildScreen();
        refreshStats();
        handler.postDelayed(ticker, 1000);
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(20), dp(18), dp(24));
        page.setBackgroundColor(BG);
        scroll.addView(page);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = text("⚡  VISION DZ", 22, GREEN, true);
        header.addView(logo, new LinearLayout.LayoutParams(0, -2, 1));
        header.addView(text("GAME BOOSTER", 11, Color.LTGRAY, true));
        page.addView(header);

        page.addView(space(24));
        page.addView(text("أداء الهاتف", 29, Color.WHITE, true));
        page.addView(text("مركز مراقبة وتحسين تجربة اللعب", 14, 0xFF9FB2C1, false));
        page.addView(space(18));

        LinearLayout hero = card();
        hero.addView(text("WAR THUNDER MOBILE", 13, GREEN, true));
        hero.addView(space(7));
        hero.addView(text("جلسة لعب أكثر استقراراً", 20, Color.WHITE, true));
        hero.addView(text("راقب موارد جهازك قبل وأثناء اللعب", 13, 0xFFB5C5D1, false));
        hero.addView(space(14));
        sessionText = text("مدة الجلسة: لم تبدأ بعد", 14, Color.WHITE, true);
        hero.addView(sessionText);
        hero.addView(space(12));
        Button start = button("بدء مراقبة جلسة اللعب");
        start.setOnClickListener(v -> startSession());
        hero.addView(start);
        Button launch = button("فتح War Thunder Mobile");
        launch.setOnClickListener(v -> launchGame());
        hero.addView(space(8));
        hero.addView(launch);
        page.addView(hero);

        page.addView(space(18));
        page.addView(text("مراقبة الجهاز", 19, Color.WHITE, true));
        page.addView(space(10));

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        memoryText = addStat(row1, "RAM", "جارٍ القياس…");
        thermalText = addStat(row1, "الحرارة", "غير متاحة");
        page.addView(row1);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        batteryText = addStat(row2, "البطارية", "جارٍ القياس…");
        statusText = addStat(row2, "حالة الجلسة", "جاهز");
        page.addView(row2);

        page.addView(space(18));
        LinearLayout tools = card();
        tools.addView(text("أدوات مفيدة", 18, Color.WHITE, true));
        tools.addView(space(8));
        addTool(tools, "⚙  إعدادات البطارية", "افتح إعدادات البطارية لإدارة الاستهلاك", v -> openSettings("android.settings.BATTERY_SAVER_SETTINGS"));
        addTool(tools, "📱  إعدادات الشاشة", "راجع معدل التحديث والسطوع", v -> openSettings("android.settings.DISPLAY_SETTINGS"));
        addTool(tools, "🌡  معلومات الجهاز", "راجع حالة الجهاز من إعدادات أندرويد", v -> openSettings("android.settings.SETTINGS"));
        page.addView(tools);

        page.addView(space(14));
        TextView note = text("ملاحظة: التطبيق يراقب معلومات النظام ويوفر اختصارات آمنة. أندرويد لا يسمح لتطبيق عادي برفع تردد المعالج أو إغلاق عمليات التطبيقات الأخرى بالقوة، لذلك لا نعد بزيادة FPS غير مضمونة.", 12, 0xFF9FB2C1, false);
        note.setPadding(dp(4), dp(4), dp(4), dp(4));
        page.addView(note);
        setContentView(scroll);
    }

    private TextView addStat(LinearLayout row, String title, String value) {
        LinearLayout box = card();
        box.setPadding(dp(14), dp(14), dp(14), dp(14));
        TextView t = text(title, 13, GREEN, true);
        TextView v = text(value, 17, Color.WHITE, true);
        box.addView(t); box.addView(space(8)); box.addView(v);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(100), 1);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        row.addView(box, lp);
        return v;
    }

    private void addTool(LinearLayout parent, String title, String desc, View.OnClickListener listener) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setPadding(0, dp(10), 0, dp(10));
        TextView a = text(title, 15, Color.WHITE, true);
        TextView b = text(desc, 12, 0xFF9FB2C1, false);
        item.addView(a); item.addView(b);
        item.setOnClickListener(listener);
        parent.addView(item);
        View line = new View(this);
        line.setBackgroundColor(0x334A6170);
        parent.addView(line, new LinearLayout.LayoutParams(-1, dp(1)));
    }

    private void refreshStats() {
        try {
            android.app.ActivityManager am = (android.app.ActivityManager)getSystemService(ACTIVITY_SERVICE);
            android.app.ActivityManager.MemoryInfo mi = new android.app.ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            long used = mi.totalMem - mi.availMem;
            int percent = (int)(used * 100 / Math.max(1, mi.totalMem));
            memoryText.setText(percent + "% مستخدمة");
        } catch (Exception e) { memoryText.setText("غير متاح"); }

        try {
            Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            batteryText.setText((level >= 0 ? (level * 100 / Math.max(1, scale)) + "%" : "غير متاح"));
            int temp = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
            thermalText.setText(temp >= 0 ? String.format(Locale.US, "%.1f°C", temp / 10.0) : "غير متاحة");
        } catch (Exception e) {
            batteryText.setText("غير متاح");
            thermalText.setText("غير متاحة");
        }
    }

    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            refreshStats();
            if (running) {
                long seconds = (System.currentTimeMillis() - sessionStart) / 1000;
                sessionText.setText(String.format(Locale.US, "مدة الجلسة: %02d:%02d", seconds / 60, seconds % 60));
                statusText.setText(seconds >= 900 ? "15 دقيقة+" : "مراقبة نشطة");
            }
            handler.postDelayed(this, 1000);
        }
    };

    private void startSession() {
        sessionStart = System.currentTimeMillis();
        running = true;
        statusText.setText("مراقبة نشطة");
        sessionText.setText("مدة الجلسة: 00:00");
        Toast.makeText(this, "بدأت مراقبة جلسة اللعب", Toast.LENGTH_SHORT).show();
    }

    private void launchGame() {
        String[] packages = {"com.gaijin.wtm", "com.gaijingames.wtm"};
        for (String pkg : packages) {
            Intent intent = getPackageManager().getLaunchIntentForPackage(pkg);
            if (intent != null) { startActivity(intent); return; }
        }
        Toast.makeText(this, "لم أتمكن من العثور على اللعبة تلقائياً. افتحها من قائمة التطبيقات.", Toast.LENGTH_LONG).show();
    }

    private void openSettings(String action) {
        try { startActivity(new Intent(action)); }
        catch (Exception e) { startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS)); }
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(PANEL); bg.setCornerRadius(dp(18));
        box.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(5), 0, dp(5));
        box.setLayoutParams(lp);
        return box;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.rgb(10,30,22));
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GREEN));
        return b;
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private View space(int h) { View v = new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(h))); return v; }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
}
