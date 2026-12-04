package com.taif.client;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    static final int BG = Color.parseColor("#0B0B12");
    static final int CARD = Color.parseColor("#161622");
    static final int PURPLE = Color.parseColor("#7C3AED");
    static final int LIGHT = Color.parseColor("#9B5CFF");
    static final int GRAY = Color.parseColor("#8888AA");

    FrameLayout content;
    LinearLayout tabs;
    String[] names = {"HOME", "HUD", "PVP", "VISUALS", "PERFORMANCE", "TOOLS", "SETTINGS"};
    TextView[] tabViews = new TextView[7];

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        TextView title = new TextView(this);
        title.setText("TAIF CLIENT");
        title.setTextColor(LIGHT);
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
        show(0);
    }

    void show(int idx) {
        for (int i = 0; i < tabViews.length; i++) {
            tabViews[i].setTextColor(i == idx ? LIGHT : GRAY);
        }
        content.removeAllViews();
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setPadding(40, 40, 40, 40);

        if (idx == 0) {
            page.addView(text("Welcome to TAIF CLIENT", 20, Color.WHITE));
            page.addView(text("Version 0.3  |  Bedrock Edition", 13, GRAY));
            page.addView(button("LAUNCH", v -> launchMc()));
            page.addView(button("CLIENT INFORMATION", v ->
                    Toast.makeText(this, "TAIF CLIENT v0.3", Toast.LENGTH_SHORT).show()));
            page.addView(button("CHECK FOR UPDATES", v ->
                    Toast.makeText(this, "You are on the latest version", Toast.LENGTH_SHORT).show()));
        } else if (idx == 1) {
            page.addView(text("HUD", 22, LIGHT));
            page.addView(text("Clock + Battery overlay", 13, GRAY));
            page.addView(button("START HUD", v -> startHud()));
            page.addView(button("STOP HUD", v ->
                    stopService(new Intent(this, HudService.class))));
        } else {
            page.addView(text(names[idx], 22, LIGHT));
            page.addView(text("Coming soon", 14, GRAY));
        }
        content.addView(page);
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
        g.setColor(PURPLE);
        g.setCornerRadius(40);
        bt.setBackground(g);
        bt.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 150);
        lp.setMargins(0, 20, 0, 0);
        bt.setLayoutParams(lp);
        return bt;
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
        Intent i = getPackageManager().getLaunchIntentForPackage("com.mojang.minecraftpe");
        if (i != null) startActivity(i);
        else Toast.makeText(this, "Minecraft not installed", Toast.LENGTH_LONG).show();
    }
}
