package org.nightx.launcher;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.Gravity;
import android.view.Window;
import android.widget.*;
import android.content.ActivityNotFoundException;
import android.view.ViewGroup;

/** App-local control panel. System controls are delegated to Android Settings. */
final class NightPanel {
    private NightPanel() {}
    static void show(Home home) {
        Dialog dialog = new Dialog(home);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout body = new LinearLayout(home);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(home.dp(20), home.dp(20), home.dp(20), home.dp(20));
        body.setBackground(home.glass(0xff191b32, 28));
        TextView heading = home.label("Night UI", 26);
        body.addView(heading);
        body.addView(home.label(home.t("Launcher controls • system shortcuts",
                "Başlatıcı kontrolleri • sistem kısayolları"), 13));
        TextClock clock = new TextClock(home);
        clock.setFormat24Hour("HH:mm");
        clock.setFormat12Hour("h:mm a");
        clock.setGravity(Gravity.CENTER);
        clock.setTextSize(36);
        clock.setTextColor(Color.WHITE);
        body.addView(clock);
        add(home, body, home.t("Internet settings", "İnternet ayarları"),
                () -> open(home, Settings.ACTION_WIRELESS_SETTINGS));
        add(home, body, home.t("Bluetooth settings", "Bluetooth ayarları"),
                () -> open(home, Settings.ACTION_BLUETOOTH_SETTINGS));
        add(home, body, home.t("Display settings", "Ekran ayarları"),
                () -> open(home, Settings.ACTION_DISPLAY_SETTINGS));
        add(home, body, home.t("Sound settings", "Ses ayarları"),
                () -> open(home, Settings.ACTION_SOUND_SETTINGS));
        add(home, body, home.t("Launcher colors", "Başlatıcı renkleri"),
                () -> { dialog.dismiss(); home.wallpaper(); });
        add(home, body, "Night Settings", () -> { dialog.dismiss(); NightSettings.show(home); });
        add(home, body, home.t("Close", "Kapat"), dialog::dismiss);
        ScrollView scroll = new ScrollView(home);
        scroll.addView(body);
        dialog.setContentView(scroll);
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setLayout((int)(home.getResources().getDisplayMetrics().widthPixels * .92),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
    private static void add(Home home, LinearLayout body, String label, Runnable action) {
        Button button = new Button(home);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setBackground(home.glass(0xff343653, 18));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = home.dp(8);
        button.setMinHeight(home.dp(48));
        body.addView(button, p);
        button.setOnClickListener(v -> action.run());
    }
    private static void open(Home home, String action) {
        try { home.startActivity(new Intent(action)); }
        catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(home, home.t("Settings unavailable", "Ayarlar kullanılamıyor"),
                    Toast.LENGTH_SHORT).show();
        }
    }
}

/** Launcher-local settings; no privileged system writes. */
final class NightSettings {
    private NightSettings() {}
    static void show(Home home) {
        Dialog dialog = new Dialog(home);
        LinearLayout body = new LinearLayout(home);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(home.dp(20), home.dp(20), home.dp(20), home.dp(20));
        body.setBackground(home.glass(0xff191b32, 24));
        body.addView(home.label("Night Settings", 26));
        body.addView(home.label(home.t("Launcher preferences", "Başlatıcı tercihleri"), 15));
        RadioGroup group = new RadioGroup(home);
        for (int count = 4; count <= 5; count++) {
            RadioButton option = new RadioButton(home);
            option.setId(count);
            option.setText(count + home.t(" columns", " sütun"));
            option.setTextColor(Color.WHITE);
            group.addView(option);
        }
        group.check(home.columns == 5 ? 5 : 4);
        body.addView(group);
        group.setOnCheckedChangeListener((g, id) -> {
            if (id != 4 && id != 5) return;
            home.columns = id;
            home.page = 0;
            home.getPreferences(0).edit().putInt("columns", id).apply();
            home.render();
        });
        row(home, body, home.t("Colors", "Renkler"), () -> { dialog.dismiss(); home.wallpaper(); });
        row(home, body, home.t("Customize dock", "Dock düzenle"), () -> { dialog.dismiss(); home.editDock(); });
        row(home, body, home.t("Android settings", "Android ayarları"), () -> {
            try { home.startActivity(new Intent(Settings.ACTION_SETTINGS)); }
            catch (ActivityNotFoundException | SecurityException e) {
                Toast.makeText(home, home.t("Settings unavailable", "Ayarlar kullanılamıyor"), Toast.LENGTH_SHORT).show();
            }
        });
        row(home, body, home.t("Check launcher updates", "Başlatıcı güncellemelerini kontrol et"), () -> NightUpdates.check(home));
        body.addView(home.label("NightXOS 0.1 • Experimental", 16));
        body.addView(home.label(home.t("Reported device: ", "Bildirilen cihaz: ") + android.os.Build.MODEL, 14));
        body.addView(home.label("Android " + android.os.Build.VERSION.RELEASE + " / API " + android.os.Build.VERSION.SDK_INT, 14));
        body.addView(home.label(home.t("Device identity is not a compatibility test.", "Cihaz kimliği uyumluluk testi değildir."), 13));
        row(home, body, home.t("Close", "Kapat"), dialog::dismiss);
        ScrollView scroll = new ScrollView(home);
        scroll.addView(body);
        dialog.setContentView(scroll);
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setLayout((int)(home.getResources().getDisplayMetrics().widthPixels * .92), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
    private static void row(Home home, LinearLayout body, String text, Runnable action) {
        Button button = new Button(home);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setBackground(home.glass(0xff343653, 18));
        button.setMinHeight(home.dp(48));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = home.dp(8);
        body.addView(button, p);
        button.setOnClickListener(v -> action.run());
    }
}
