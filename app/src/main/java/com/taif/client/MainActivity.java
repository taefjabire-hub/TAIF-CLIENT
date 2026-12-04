package com.taif.client;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
public class MainActivity extends Activity {
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    LinearLayout root = new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setGravity(Gravity.CENTER);
    root.setBackgroundColor(Color.parseColor("#0B0B12"));
    TextView logo = new TextView(this);
    logo.setText("TAIF CLIENT");
    logo.setTextColor(Color.parseColor("#9B5CFF"));
    logo.setTextSize(36);
    logo.setTypeface(Typeface.DEFAULT_BOLD);
    logo.setGravity(Gravity.CENTER);
    Button go = new Button(this);
    go.setText("LAUNCH");
    go.setTextColor(Color.WHITE);
    go.setBackgroundColor(Color.parseColor("#7C3AED"));
    go.setOnClickListener(v -> launchMc());
    root.addView(logo);
    root.addView(go);
    setContentView(root);
  }
  private void launchMc() {
    Intent i = getPackageManager().getLaunchIntentForPackage("com.mojang.minecraftpe");
    if (i != null) startActivity(i);
    else Toast.makeText(this, "Minecraft not installed", Toast.LENGTH_LONG).show();
  }
}
