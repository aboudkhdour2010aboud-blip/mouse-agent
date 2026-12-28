package com.abboud.mouse;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.LinearLayout;

public class MouseService extends AccessibilityService {
    private WindowManager wm;
    private View arrow;
    private LinearLayout panel;
    private WindowManager.LayoutParams arrowParams;
    private int width, height;

    @Override
    protected void onServiceConnected() {
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        DisplayMetrics m = new DisplayMetrics();
        wm.getDefaultDisplay().getRealMetrics(m);
        width = m.widthPixels;
        height = m.heightPixels;

        arrow = new ArrowView(this);
        arrowParams = params(100, 130,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        arrowParams.gravity = Gravity.TOP | Gravity.LEFT;
        arrowParams.layoutInDisplayCutoutMode =
                Build.VERSION.SDK_INT >= 28 ? 1 : 0;
        arrowParams.x = width / 2;
        arrowParams.y = height / 2;
        wm.addView(arrow, arrowParams);

        panel = new LinearLayout(this);
        panel.setBackgroundColor(Color.argb(200, 0, 0, 0));
        add("◀", () -> move(-100, 0));
        add("▲", () -> move(0, -100));
        add("▼", () -> move(0, 100));
        add("▶", () -> move(100, 0));
        add("كبس", this::tap);
        add("✖", this::disableSelf);
        WindowManager.LayoutParams p = params(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT, 0);
        p.gravity = Gravity.BOTTOM;
        p.y = 150;
        wm.addView(panel, p);
    }

    private WindowManager.LayoutParams params(int w, int h, int flags) {
        return new WindowManager.LayoutParams(w, h,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                flags | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
    }

    private void add(String text, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(v -> action.run());
        panel.addView(b, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
    }

    private void move(int dx, int dy) {
        arrowParams.x = Math.max(0, Math.min(width - 1, arrowParams.x + dx));
        arrowParams.y = Math.max(0, Math.min(height - 1, arrowParams.y + dy));
        wm.updateViewLayout(arrow, arrowParams);
    }

    private void tap() {
        int[] tip = new int[2];
        arrow.getLocationOnScreen(tip);
        Path path = new Path();
        path.moveTo(Math.max(0, tip[0]), Math.max(0, tip[1]));
        GestureDescription g = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, 0, 60))
                .build();
        dispatchGesture(g, null, null);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) { }

    @Override
    public void onInterrupt() { }

    @Override
    public void onDestroy() {
        if (arrow != null) wm.removeView(arrow);
        if (panel != null) wm.removeView(panel);
        super.onDestroy();
    }

    private static class ArrowView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path shape = new Path();

        ArrowView(Context c) {
            super(c);
            shape.moveTo(0, 0);
            shape.lineTo(0, 100);
            shape.lineTo(28, 75);
            shape.lineTo(48, 118);
            shape.lineTo(68, 108);
            shape.lineTo(48, 68);
            shape.lineTo(85, 66);
            shape.close();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.RED);
            canvas.drawPath(shape, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(5);
            paint.setColor(Color.WHITE);
            canvas.drawPath(shape, paint);
        }
    }
}
