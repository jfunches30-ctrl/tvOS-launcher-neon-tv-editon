package com.neontv.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(7, 8, 35);
    private static final int CYAN = Color.rgb(0, 220, 255);
    private static final int PURPLE = Color.rgb(190, 45, 255);
    private LinearLayout root;
    private int focused = 0;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        showHome();
    }

    private GradientDrawable panel(int color, int stroke) {
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR, new int[]{color, BG});
        d.setCornerRadius(24);
        d.setStroke(3, stroke);
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        t.setPadding(18, 12, 18, 12);
        return t;
    }

    private Button tile(String label, int color, Runnable action) {
        Button b = new Button(this);
        b.setText(label); b.setTextSize(19); b.setAllCaps(false);
        b.setTextColor(Color.WHITE); b.setFocusable(true);
        b.setBackground(panel(color, CYAN));
        b.setOnClickListener(v -> action.run());
        b.setOnFocusChangeListener((v, has) -> {
            v.setScaleX(has ? 1.07f : 1f); v.setScaleY(has ? 1.07f : 1f);
            v.setBackground(panel(has ? PURPLE : color, has ? Color.WHITE : CYAN));
        });
        return b;
    }

    private void base(String heading) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 18, 28, 20);
        root.setBackgroundColor(BG);
        setContentView(root);
        TextView title = text("  " + heading + "                                      NEON TV  •  1.6.0", 24, CYAN);
        root.addView(title, new LinearLayout.LayoutParams(-1, 58));
    }

    private void showHome() {
        base("tvOS Launcher");
        TextView hero = text("GOOD THINGS AHEAD\nNEON CITY • YOUR TV, YOUR APPS", 30, Color.WHITE);
        hero.setGravity(Gravity.CENTER);
        hero.setBackground(panel(Color.rgb(30, 15, 100), PURPLE));
        root.addView(hero, new LinearLayout.LayoutParams(-1, 0, 1.25f));

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(row, new LinearLayout.LayoutParams(-1, 0, 1f));
        row.addView(tile("▶  Apps", 0xff075bbd, this::showApps), weight());
        row.addView(tile("▦  All Apps", 0xff6514a8, this::showApps), weight());
        row.addView(tile("⌕  Browser", 0xff006b9c, this::showBrowser), weight());
        row.addView(tile("⚙  Settings", 0xff3d286c, this::showAbout), weight());
        row.getChildAt(0).requestFocus();
    }

    private LinearLayout.LayoutParams weight() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1f);
        p.setMargins(8, 10, 8, 10); return p;
    }

    private void showApps() {
        base("Your Apps");
        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list); root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        Collections.sort(apps, new Comparator<ApplicationInfo>() {
            public int compare(ApplicationInfo a, ApplicationInfo b) {
                return pm.getApplicationLabel(a).toString().compareToIgnoreCase(pm.getApplicationLabel(b).toString());
            }
        });
        int count = 0;
        for (ApplicationInfo app : apps) {
            if (app.packageName.equals(getPackageName())) continue;
            Intent launch = pm.getLaunchIntentForPackage(app.packageName);
            if (launch == null) continue;
            Button b = tile(pm.getApplicationLabel(app).toString(), 0xff102c78, () -> {
                try { startActivity(launch); } catch (Exception ignored) {}
            });
            list.addView(b, new LinearLayout.LayoutParams(-1, 76));
            count++;
        }
        if (count == 0) list.addView(text("No launchable apps were found.", 20, Color.WHITE));
        root.addView(tile("⌂  Home", 0xff6514a8, this::showHome), new LinearLayout.LayoutParams(-1, 66));
    }

    private void showBrowser() {
        base("Neon Browser");
        LinearLayout addressRow = new LinearLayout(this);
        addressRow.setOrientation(LinearLayout.HORIZONTAL);
        EditText address = new EditText(this);
        address.setSingleLine(true); address.setText("https://www.google.com");
        address.setTextColor(Color.WHITE); address.setHintTextColor(CYAN);
        address.setHint("Enter website address");
        addressRow.addView(address, new LinearLayout.LayoutParams(0, 64, 1));
        Button go = tile("Go", 0xff075bbd, () -> {});
        addressRow.addView(go, new LinearLayout.LayoutParams(110, 64));
        root.addView(addressRow);
        WebView web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        go.setOnClickListener(v -> {
            String u = address.getText().toString().trim();
            if (!u.matches("(?i)^https?://.*")) u = "https://" + u;
            web.loadUrl(u);
        });
        address.setOnEditorActionListener((v, id, event) -> { go.performClick(); return true; });
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(tile("⌂  Home", 0xff6514a8, this::showHome), new LinearLayout.LayoutParams(-1, 60));
        web.loadUrl("https://www.google.com");
    }

    private void showAbout() {
        base("Settings");
        root.addView(text("tvOS Launcher – Neon TV Edition\nVersion 1.6.0\nMinimum Android: 4.4 (API 19)\nRemote navigation: D-pad / select\nBrowser: built-in WebView\n\nFire OS compatibility must be tested on each target device and release.", 22, Color.WHITE),
            new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(tile("⌂  Home", 0xff6514a8, this::showHome), new LinearLayout.LayoutParams(-1, 66));
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            showHome(); return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
