package com.lifecalendar.free;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class LifeWallpaperService extends WallpaperService {
    @Override public Engine onCreateEngine() { return new CalendarEngine(); }

    private class CalendarEngine extends Engine {
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean visible;
        private final Runnable drawTask = new Runnable() {
            @Override public void run() {
                drawFrame();
                if (visible) handler.postDelayed(this, 60L * 60L * 1000L);
            }
        };
        @Override public void onVisibilityChanged(boolean v) {
            visible = v;
            handler.removeCallbacks(drawTask);
            if (v) drawTask.run();
        }
        @Override public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            drawFrame();
        }
        @Override public void onSurfaceDestroyed(SurfaceHolder holder) {
            visible = false; handler.removeCallbacks(drawTask); super.onSurfaceDestroyed(holder);
        }
        private void drawFrame() {
            SurfaceHolder holder = getSurfaceHolder();
            Canvas c = null;
            try {
                c = holder.lockCanvas();
                if (c == null) return;
                String theme = getSharedPreferences("life_calendar", MODE_PRIVATE).getString("theme", "dark");
                int bg = Color.BLACK, done = Color.rgb(75,75,80), future = Color.rgb(30,30,34), current = Color.WHITE;
                if ("blue".equals(theme)) { bg = Color.rgb(3,8,22); done = Color.rgb(55,83,130); future = Color.rgb(20,31,52); current = Color.rgb(110,190,255); }
                if ("amber".equals(theme)) { bg = Color.rgb(12,8,2); done = Color.rgb(105,75,35); future = Color.rgb(38,28,16); current = Color.rgb(255,190,75); }
                c.drawColor(bg);
                float w = c.getWidth(), h = c.getHeight();
                LocalDate dob = LocalDate.of(2004, 8, 18);
                long elapsed = Math.max(0, ChronoUnit.WEEKS.between(dob, LocalDate.now()));
                int cols = 52, rows = 90;
                float side = Math.min(w * .88f, h * .72f);
                float spacing = side / cols;
                float radius = Math.max(1.0f, Math.min(3.1f, spacing * .19f));
                float left = (w - side) / 2f;
                float top = (h - side * rows / cols) / 2f;
                paint.setStyle(Paint.Style.FILL);
                for (int i = 0; i < rows * cols; i++) {
                    int row = i / cols, col = i % cols;
                    paint.setColor(i == elapsed ? current : (i < elapsed ? done : future));
                    float x = left + col * spacing + spacing / 2f;
                    float y = top + row * spacing + spacing / 2f;
                    c.drawCircle(x, y, i == elapsed ? radius * 1.65f : radius, paint);
                }
                paint.setColor(Color.WHITE); paint.setTextAlign(Paint.Align.CENTER); paint.setTextSize(Math.max(12f, w * .035f));
                c.drawText("YOUR LIFE IN WEEKS", w/2f, top - 30f, paint);
                paint.setColor(Color.GRAY); paint.setTextSize(Math.max(10f, w * .025f));
                c.drawText("18 AUG 2004  •  90 YEARS", w/2f, Math.min(h - 30f, top + side * rows / cols + 28f), paint);
            } catch (Exception ignored) {
            } finally { if (c != null) holder.unlockCanvasAndPost(c); }
        }
    }
}
