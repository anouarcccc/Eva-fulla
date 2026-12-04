package com.visiondz.gamebooster;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(24, 24, 24, 24);
        layout.setBackgroundColor(Color.rgb(15, 20, 30));

        TextView title = new TextView(this);
        title.setText("VISION DZ GAME BOOSTER");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);

        TextView info = new TextView(this);
        info.setText("مرحباً بك\nتحسين تجربة اللعب ومراقبة الأداء");
        info.setTextColor(Color.WHITE);
        info.setTextSize(18);
        info.setGravity(Gravity.CENTER);

        Button button = new Button(this);
        button.setText("بدء جلسة اللعب");
        button.setOnClickListener(v ->
            info.setText("جلسة اللعب بدأت")
        );

        layout.addView(title);
        layout.addView(info);
        layout.addView(button);

        setContentView(layout);
    }
}
