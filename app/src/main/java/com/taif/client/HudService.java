package com.taif.client;

import android.app.ActivityManager;
import android.app.Service;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.TextView;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class HudService extends Service {
    static final String PREFS = "taif_hud";
    static final int[] COLORS = {0xFFFFFFFF, 0xFF9B5CFF, 0xFF00FF88, 0xFF00E5FF, 0xFFFF4D4D, 0xFFFFD54F};
    static final String[] COLOR_NAMES = {"White", "Purple", "Green", "Cyan", "Red", "Yellow"};
    static boolean alive = false;

    private WindowManager wm;
    private TextView hud;
    private WindowManager.LayoutParams lp;
    private SharedPreferences sp;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat fmt = new SimpleDateFormat("HH:mm:ss", Locale.US);
    private final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private volatile int ping = -1;
    private volatile boolean running = true;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            ArrayList<String> parts = new ArrayList<>();
            Intent b = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));

            if (sp.getBoolean("clock", true)) {
                parts.add(fmt.format(new Date()));
            }
            if (sp.getBoolean("battery", true)) {
                int pct = -1;
                if (b != null) {
                    int level = b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                    int scale = b.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                    pct = level * 100 / scale;
                }
                parts.add(pct + "%");
            }
            if (sp.getBoolean("temp", false) && b != null) {
                float c = b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f;
                parts.add(String.format(Locale.US, "%.0f\u00B0C", c));
            }
            if (sp.getBoolean("ram", false)) {
                ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
                ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
                am.getMemoryInfo(mi);
                int used = (int) (100 - mi.availMem * 100 / mi.totalMem);
                parts.add("RAM " + used + "%");
            }
            if (sp.getBoolean("ping", false)) {
                parts.add(ping < 0 ? "-- ms" : ping + " ms");
            }
            if (sp.getBoolean("cps", false)) {
                long now = System.currentTimeMillis();
                while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) {
                    clicks.pollFirst();
                }
                parts.add(clicks.size() + " CPS");
            }
            hud.setText(parts.isEmpty() ? "TAIF" : String.join(" | ", parts));
            handler.postDelayed(this, 250);
        }
    };

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        alive = true;
        sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        hud = new TextView(this);
        hud.setPadding(16, 8, 16, 8);
        hud.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_OUTSIDE) {
                clicks.addLast(System.currentTimeMillis());
            }
            return false;
        });

        lp = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT);
        lp.x = 20;
        lp.y = 40;
        applyStyle();
        wm.addView(hud, lp);
        handler.post(tick);

        new Thread(() -> {
            while (running) {
                if (sp.getBoolean("ping", false)) {
                    long t = System.nanoTime();
                    try (Socket s = new Socket()) {
                        s.connect(new InetSocketAddress("1.1.1.1", 53), 2000);
                        ping = (int) ((System.nanoTime() - t) / 1000000);
                    } catch (Exception e) {
                        ping = -1;
                    }
                }
                try { Thread.sleep(3000); } catch (InterruptedException e) { return; }
            }
        }).start();
    }

    private void applyStyle() {
        hud.setTextSize(sp.getInt("size", 13));
        hud.setTextColor(COLORS[sp.getInt("tcolor", 0) % COLORS.length]);
        int alpha = sp.getInt("alpha", 60);
        hud.setBackgroundColor((alpha * 255 / 100) << 24);
        int corner = sp.getInt("corner", 0);
        int h = (corner % 2 == 0) ? Gravity.START : Gravity.END;
        int v = (corner < 2) ? Gravity.TOP : Gravity.BOTTOM;
        lp.gravity = h | v;
    }

    @Override public int onStartCommand(Intent i, int flags, int id) {
        applyStyle();
        try { wm.updateViewLayout(hud, lp); } catch (Exception ignored) { }
        return START_NOT_STICKY;
    }

    @Override public void onDestroy() {
        alive = false;
        running = false;
        handler.removeCallbacks(tick);
        if (hud != null) wm.removeView(hud);
        super.onDestroy();
    }
}
