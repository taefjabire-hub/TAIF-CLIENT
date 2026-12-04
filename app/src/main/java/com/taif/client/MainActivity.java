package com.taif.client;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

public class MainActivity extends Activity {

    static final int BG = Color.parseColor("#0B0B12");
    static final int CARD = Color.parseColor("#161622");
    static final int GRAY = Color.parseColor("#8888AA");
    static final int[] ACC = {0xFF7C3AED, 0xFF2563EB, 0xFF059669, 0xFFDC2626, 0xFFEA580C};
    static final int[] ACC_L = {0xFF9B5CFF, 0xFF60A5FA, 0xFF34D399, 0xFFF87171, 0xFFFB923C};
    static final String[] ACC_N = {"Purple", "Blue", "Green", "Red", "Orange"};
    static final String[] CORNERS = {"Top-Left", "Top-Right", "Bottom-Left", "Bottom-Right"};

    FrameLayout content;
    LinearLayout tabs;
    String[] names = {"HOME", "HUD", "PVP", "VISUALS", "PERFORMANCE", "TOOLS", "SETTINGS"};
    TextView[] tabViews = new TextView[7];
    int curTab = 0;

    int testTaps = 0;
    boolean testRunning = false;
    CountDownTimer testTimer;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        TextView title = new TextView(this);
        title.setText("TAIF CLIENT");
        title.setTextColor(light());
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(40, 60, 40, 0);

        TextView sub = new TextView(this);
        sub.setText("BEDROCK EDITION");
        sub.setTextColor(GRAY);
        sub.setTextSize(12);
        sub.setPadding(40, 0, 40, 20);

        content = new FrameLayout(this);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setBackgroundColor(CARD);
        tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < names.length; i++) {
            final int idx = i;
            TextView t = new TextView(this);
            t.setText(names[i]);
            t.setTextSize(13);
            t.setTypeface(Typeface.DEFAULT_BOLD);
            t.setPadding(40, 40, 40, 40);
            t.setGravity(Gravity.CENTER);
            t.setOnClickListener(v -> show(idx));
            tabViews[i] = t;
            tabs.addView(t);
        }
        scroll.addView(tabs);

        root.addView(title);
        root.addView(sub);
        root.addView(content, cp);
        root.addView(scroll);
        setContentView(root);

        int startTab = sp().getInt("tab", 0);
        sp().edit().putInt("tab", 0).apply();
        show(startTab);
    }

    // ---------- colors / prefs ----------

    SharedPreferences sp() {
        return getSharedPreferences(HudService.PREFS, MODE_PRIVATE);
    }

    int accent() {
        return ACC[sp().getInt("theme", 0) % ACC.length];
    }

    int light() {
        return ACC_L[sp().getInt("theme", 0) % ACC_L.length];
    }

    void refreshHud() {
        if (HudService.alive) startService(new Intent(this, HudService.class));
    }

    String fmt1(float f) {
        return String.format(Locale.US, "%.1f", f);
    }

    // ---------- navigation ----------

    void show(int idx) {
        if (testTimer != null) {
            testTimer.cancel();
            testTimer = null;
        }
        testRunning = false;
        curTab = idx;

        for (int i = 0; i < tabViews.length; i++) {
            tabViews[i].setTextColor(i == idx ? light() : GRAY);
        }
        content.removeAllViews();
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setPadding(40, 40, 40, 40);

        if (idx == 0) buildHome(page);
        else if (idx == 1) buildHud(page);
        else if (idx == 2) buildPvp(page);
        else if (idx == 3) buildVisuals(page);
        else if (idx == 4) buildPerf(page);
        else if (idx == 5) buildTools(page);
        else buildSettings(page);

        if (idx == 0) {
            content.addView(page);
        } else {
            ScrollView sv = new ScrollView(this);
            sv.addView(page);
            content.addView(sv);
        }
    }

    // ---------- tabs ----------

    void buildHome(LinearLayout page) {
        page.addView(text("Welcome to TAIF CLIENT", 20, Color.WHITE));
        page.addView(text("Version 0.6  |  Bedrock Edition", 13, GRAY));
        page.addView(button("LAUNCH", v -> launchMc()));
        page.addView(button("CLIENT INFORMATION", v ->
                Toast.makeText(this, "TAIF CLIENT v0.6", Toast.LENGTH_SHORT).show()));
        page.addView(button("CHECK FOR UPDATES", v ->
                Toast.makeText(this, "You are on the latest version", Toast.LENGTH_SHORT).show()));
    }

    void buildHud(LinearLayout page) {
        page.addView(text("HUD", 22, light()));
        page.addView(button("START HUD", v -> startHud()));
        page.addView(button("STOP HUD", v ->
                stopService(new Intent(this, HudService.class))));
        page.addView(toggle("Clock", "clock", true));
        page.addView(toggle("Battery", "battery", true));
        page.addView(toggle("Temp", "temp", false));
        page.addView(toggle("RAM", "ram", false));
        page.addView(toggle("Ping", "ping", false));
        page.addView(toggle("CPS", "cps", false));
        page.addView(cornerButton());
        page.addView(cycle("Size", "size", new int[]{11, 13, 16, 20}, 13));
        page.addView(cycle("Opacity %", "alpha", new int[]{0, 30, 60, 100}, 60));
    }

    void buildPvp(LinearLayout page) {
        page.addView(text("PVP", 22, light()));
        page.addView(button("PVP MODE (HUD preset)", v -> pvpPreset()));
        page.addView(button("RESET HUD", v -> resetHud()));
        page.addView(text("CPS TEST", 16, Color.WHITE));

        final TextView best = text("Best CPS: " + fmt1(sp().getFloat("best_cps", 0f)), 16, light());
        final TextView info = text("Tap the button for 10 seconds", 14, GRAY);
        page.addView(best);
        page.addView(info);

        Button tap = button("TAP HERE", null);
        tap.getLayoutParams().height = 400;
        tap.setOnClickListener(v -> {
            if (!testRunning) {
                testRunning = true;
                testTaps = 0;
                testTimer = new CountDownTimer(10000, 100) {
                    @Override public void onTick(long ms) {
                        info.setText("Taps: " + testTaps + "  |  " + fmt1(ms / 1000f) + "s left");
                    }
                    @Override public void onFinish() {
                        testRunning = false;
                        float cps = testTaps / 10f;
                        float prev = sp().getFloat("best_cps", 0f);
                        if (cps > prev) sp().edit().putFloat("best_cps", cps).apply();
                        info.setText("Result: " + fmt1(cps) + " CPS");
                        best.setText("Best CPS: " + fmt1(Math.max(cps, prev)));
                    }
                }.start();
            }
            testTaps++;
        });
        page.addView(tap);

        page.addView(button("RESET BEST", v -> {
            sp().edit().putFloat("best_cps", 0f).apply();
            show(2);
        }));
    }

    void buildVisuals(LinearLayout page) {
        page.addView(text("VISUALS", 22, light()));
        page.addView(themeButton());
        page.addView(colorButton());
        page.addView(cornerButton());
        page.addView(cycle("HUD Size", "size", new int[]{11, 13, 16, 20}, 13));
        page.addView(cycle("HUD Opacity %", "alpha", new int[]{0, 30, 60, 100}, 60));
    }

    void buildPerf(LinearLayout page) {
        page.addView(text("PERFORMANCE", 22, light()));

        ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        long totalMb = mi.totalMem / (1024 * 1024);
        long freeMb = mi.availMem / (1024 * 1024);

        Intent bat = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        float temp = bat == null ? 0f : bat.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f;
        int level = bat == null ? -1 : bat.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);

        page.addView(text("RAM used: " + (totalMb - freeMb) + " / " + totalMb + " MB", 15, Color.WHITE));
        page.addView(text("RAM free: " + freeMb + " MB", 15, Color.WHITE));
        page.addView(text("Battery: " + level + "%   Temp: " + fmt1(temp) + " \u00B0C", 15, Color.WHITE));
        page.addView(text("CPU cores: " + Runtime.getRuntime().availableProcessors(), 15, Color.WHITE));
        page.addView(button("REFRESH", v -> show(4)));
        page.addView(toggle("HUD: RAM", "ram", false));
        page.addView(toggle("HUD: Temp", "temp", false));
        page.addView(button("BATTERY SAVER", v -> openSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS)));
        page.addView(button("DISPLAY (REFRESH RATE)", v -> openSettings(Settings.ACTION_DISPLAY_SETTINGS)));
    }

    void buildTools(LinearLayout page) {
        page.addView(text("TOOLS", 22, light()));
        page.addView(button("MINECRAFT APP INFO", v -> {
            try {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:com.mojang.minecraftpe")));
            } catch (Exception e) {
                Toast.makeText(this, "Not available", Toast.LENGTH_SHORT).show();
            }
        }));
        page.addView(button("WI-FI SETTINGS", v -> openSettings(Settings.ACTION_WIFI_SETTINGS)));
        page.addView(button("SOUND SETTINGS", v -> openSettings(Settings.ACTION_SOUND_SETTINGS)));
        page.addView(button("DO NOT DISTURB",
                v -> openSettings(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)));
        page.addView(button("OVERLAY PERMISSION", v -> {
            try {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
            } catch (Exception e) {
                Toast.makeText(this, "Not available", Toast.LENGTH_SHORT).show();
            }
        }));
    }

    void buildSettings(LinearLayout page) {
        page.addView(text("SETTINGS", 22, light()));
        page.addView(toggle("Auto-start HUD on LAUNCH", "autohud", false));
        page.addView(button("RESET ALL SETTINGS", v -> {
            sp().edit().clear().apply();
            refreshHud();
            Toast.makeText(this, "All settings reset", Toast.LENGTH_SHORT).show();
            recreate();
        }));
        page.addView(text("TAIF CLIENT v0.6", 13, GRAY));
    }

    // ---------- actions ----------

    void pvpPreset() {
        sp().edit()
                .putBoolean("clock", false)
                .putBoolean("battery", false)
                .putBoolean("temp", false)
                .putBoolean("ram", false)
                .putBoolean("ping", true)
                .putBoolean("cps", true)
                .putInt("size", 16)
                .putInt("alpha", 30)
                .putInt("corner", 1)
                .apply();
        if (HudService.alive) refreshHud(); else startHud();
        Toast.makeText(this, "PVP MODE ON", Toast.LENGTH_SHORT).show();
    }

    void resetHud() {
        sp().edit()
                .putBoolean("clock", true)
                .putBoolean("battery", true)
                .putBoolean("temp", false)
                .putBoolean("ram", false)
                .putBoolean("ping", false)
                .putBoolean("cps", false)
                .putInt("size", 13)
                .putInt("alpha", 60)
                .putInt("corner", 0)
                .putInt("tcolor", 0)
                .apply();
        refreshHud();
        Toast.makeText(this, "HUD reset", Toast.LENGTH_SHORT).show();
    }

    void openSettings(String action) {
        try {
            startActivity(new Intent(action));
        } catch (Exception e) {
            Toast.makeText(this, "Not available on this phone", Toast.LENGTH_SHORT).show();
        }
    }

    void startHud() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Allow 'Display over other apps', then press START HUD again",
                    Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
        } else {
            startService(new Intent(this, HudService.class));
        }
    }

    void launchMc() {
        if (sp().getBoolean("autohud", false) && Settings.canDrawOverlays(this)) {
            startService(new Intent(this, HudService.class));
        }
        Intent i = getPackageManager().getLaunchIntentForPackage("com.mojang.minecraftpe");
        if (i != null) startActivity(i);
        else Toast.makeText(this, "Minecraft not installed", Toast.LENGTH_LONG).show();
    }

    // ---------- widgets ----------

    Button toggle(String label, String key, boolean def) {
        final boolean on = sp().getBoolean(key, def);
        return button(label + ": " + (on ? "ON" : "OFF"), v -> {
            sp().edit().putBoolean(key, !on).apply();
            refreshHud();
            show(curTab);
        });
    }

    Button cycle(String label, String key, int[] vals, int def) {
        final int cur = sp().getInt(key, def);
        return button(label + ": " + cur, v -> {
            int next = vals[0];
            for (int i = 0; i < vals.length; i++) {
                if (vals[i] == cur) {
                    next = vals[(i + 1) % vals.length];
                    break;
                }
            }
            sp().edit().putInt(key, next).apply();
            refreshHud();
            show(curTab);
        });
    }

    Button cornerButton() {
        final int cur = sp().getInt("corner", 0) % 4;
        return button("HUD Position: " + CORNERS[cur], v -> {
            sp().edit().putInt("corner", (cur + 1) % 4).apply();
            refreshHud();
            show(curTab);
        });
    }

    Button themeButton() {
        final int cur = sp().getInt("theme", 0) % ACC.length;
        return button("App Theme: " + ACC_N[cur], v -> {
            sp().edit().putInt("theme", (cur + 1) % ACC.length).putInt("tab", 3).apply();
            recreate();
        });
    }

    Button colorButton() {
        final int cur = sp().getInt("tcolor", 0) % HudService.COLORS.length;
        return button("HUD Text Color: " + HudService.COLOR_NAMES[cur], v -> {
            sp().edit().putInt("tcolor", (cur + 1) % HudService.COLORS.length).apply();
            refreshHud();
            show(curTab);
        });
    }

    TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, 10, 0, 10);
        return t;
    }

    Button button(String s, View.OnClickListener l) {
        Button bt = new Button(this);
        bt.setText(s);
        bt.setTextColor(Color.WHITE);
        GradientDrawable g = new GradientDrawable();
        g.setColor(accent());
        g.setCornerRadius(40);
        bt.setBackground(g);
        bt.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 150);
        lp.setMargins(0, 20, 0, 0);
        bt.setLayoutParams(lp);
        return bt;
    }
}
