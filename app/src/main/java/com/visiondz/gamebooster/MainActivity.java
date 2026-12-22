
package com.visiondz.gamebooster;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.RectF;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN
        );
        setContentView(new TargetView());
    }

    class TargetView extends View {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float[] x = {100, 250, 400, 180, 350};
        float[] y = {150, 300, 200, 450, 550};
        float[] dx = {4, -3, 5, -4, 3};
        float[] dy = {3, 4, -3, 2, -4};
        int[] colors = {
            Color.GREEN, Color.CYAN,
            Color.GREEN, Color.WHITE, Color.CYAN
        };

        TargetView() {
            super(MainActivity.this);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(Color.rgb(5, 12, 15));

            for (int i = 0; i < x.length; i++) {
                paint.setColor(colors[i]);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(5);

                canvas.drawCircle(x[i], y[i], 35, paint);
                canvas.drawCircle(x[i], y[i], 17, paint);

                x[i] += dx[i];
                y[i] += dy[i];

                if (x[i] < 40 || x[i] > getWidth() - 40)
                    dx[i] = -dx[i];

                if (y[i] < 40 || y[i] > getHeight() - 40)
                    dy[i] = -dy[i];
            }

            postInvalidateDelayed(16);
        }
    }
}
