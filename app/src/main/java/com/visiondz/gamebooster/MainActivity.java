
package com.visiondz.gamebooster;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Button;

public class MainActivity extends Activity {

    LinearLayout layout;
    TextView ramText, batteryText, tempText, timerText, statusText;
    Handler handler = new Handler();
    long endTime = 0;
    boolean running = false;

    Runnable monitor = new Runnable() {
        @Override
        public void run() {
            updateStats();

            if (running) {
                long remaining = Math.max(0, endTime - System.currentTimeMillis());
                timerText.setText("الوقت المتبقي: " +
                    (remaining / 60000) + " دقيقة و" +
                    ((remaining / 1000) % 60) + " ثانية");

                if (remaining <= 0) {
                    running = false;
                    statusText.setText("انتهت جلسة اللعب");
                }
            }

            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(10, 15, 20));
        getWindow().setNavigationBarColor(Color.rgb(10, 15, 20));

        ScrollView scroll = new ScrollView(this);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 35, 20, 30);
        layout.setBackgroundColor(Color.rgb(10, 15, 20));

        scroll.addView(layout);
        setContentView(scroll);

        TextView title = text("VISION DZ", 30, Color.GREEN);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = text("GAME BOOSTER", 17, Color.WHITE);
        subtitle.setGravity(Gravity.CENTER);
        layout.addView(subtitle);

        addSpace(25);

        ramText = addCard("استهلاك الذاكرة RAM");
        batteryText = addCard("مستوى البطارية");
        tempText = addCard("حرارة البطارية");

        addSpace(20);

        TextView heading = text("جلسة اللعب", 22, Color.WHITE);
        layout.addView(heading);

        timerText = addCard("لم تبدأ الجلسة بعد");
        statusText = text("الحالة: جاهز", 16, Color.GREEN);
        layout.addView(statusText);

        Button start = button("بدء جلسة اللعب - 15 دقيقة");
        layout.addView(start);

        Button stop = button("إيقاف الجلسة");
        layout.addView(stop);

        start.setOnClickListener(v -> {
            running = true;
            endTime = System.currentTimeMillis() + 15 * 60 * 1000;
            statusText.setText("الحالة: جلسة اللعب نشطة");
        });

        stop.setOnClickListener(v -> {
            running = false;
            timerText.setText("تم إيقاف الجلسة");
            statusText.setText("الحالة: متوقف");
        });

        addSpace(20);

        TextView note = text(
            "VISION DZ - مراقبة الأداء\n" +
            "بدون Root وبدون Shizuku",
            14, Color.LTGRAY
        );
        note.setGravity(Gravity.CENTER);
        layout.addView(note);

        updateStats();
        handler.post(monitor);
    }

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(8, 12, 8, 12);
        return t;
    }

    TextView addCard(String name) {
        TextView t = text(name, 18, Color.WHITE);
        t.setGravity(Gravity.CENTER);
        t.setBackground(background());
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 7, 0, 7);
        layout.addView(t, p);
        return t;
    }

    Button button(String name) {
        Button b = new Button(this);
        b.setText(name);
        b.setTextColor(Color.WHITE);
        b.setBackground(background());
        return b;
    }

    GradientDrawable background() {
        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.rgb(25, 35, 40));
        d.setCornerRadius(18);
        d.setStroke(2, Color.rgb(0, 190, 90));
        return d;
    }

    void addSpace(int height) {
        TextView s = new TextView(this);
        s.setHeight(height);
        layout.addView(s);
    }

    void updateStats() {
        ActivityManager manager =
            (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);

        ActivityManager.MemoryInfo info =
            new ActivityManager.MemoryInfo();

        manager.getMemoryInfo(info);

        long total = info.totalMem / (1024 * 1024);
        long used = (info.totalMem - info.availMem) / (1024 * 1024);

        ramText.setText("RAM المستخدم: " + used +
            " MB من " + total + " MB");

        Intent battery = registerReceiver(
            null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));

        if (battery != null) {
            int level = battery.getIntExtra("level", 0);
            int temp = battery.getIntExtra("temperature", -1);

            batteryText.setText("البطارية: " + level + "%");

            if (temp >= 0) {
                tempText.setText("حرارة البطارية: " +
                    (temp / 10.0) + "°C");
            } else {
                tempText.setText("حرارة البطارية: غير متاحة");
            }
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(monitor);
        super.onDestroy();
    }
}
