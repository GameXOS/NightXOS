package org.nightx.launcher;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Explicit, read-only release metadata check. Never downloads or installs an APK. */
final class NightUpdates {
    private static final String API = "https://api.github.com/repos/GameXOS/NightXOS/releases?per_page=30";
    private static final String PAGE = "https://github.com/GameXOS/NightXOS/releases";
    static void check(Home home) {
        new AlertDialog.Builder(home).setTitle("NightXOS Updates")
            .setMessage(home.t("Check public launcher releases on GitHub? No installation or device data upload.",
                "GitHub üzerindeki başlatıcı sürümleri kontrol edilsin mi? Kurulum veya cihaz verisi yükleme yapılmaz."))
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(home.t("Check", "Kontrol et"), (d,w) -> {
                new Thread(() -> {
                    String result;
                    try {
                        int installed = home.getPackageManager().getPackageInfo(home.getPackageName(), 0).versionCode;
                        int best = find(installed);
                        result = best > installed
                            ? home.t("New launcher release metadata found: ", "Yeni başlatıcı sürüm bilgisi bulundu: ") + best
                              + home.t("\nAPK bytes and signing certificate are not verified. No system OTA is installed.",
                                "\nAPK içeriği ve imza sertifikası doğrulanmadı. Sistem OTA kurulmaz.")
                            : home.t("No newer matching release in the latest 30 entries.", "Son 30 kayıtta uygun yeni sürüm bulunamadı.");
                    } catch (Exception e) {
                        result = home.t("Update check failed. Try again later.", "Güncelleme kontrolü başarısız. Daha sonra tekrar deneyin.");
                    }
                    final String message = result;
                    home.runOnUiThread(() -> {
                        if (home.isFinishing() || home.isDestroyed()) return;
                        new AlertDialog.Builder(home).setTitle("NightXOS Updates").setMessage(message)
                            .setNegativeButton(android.R.string.ok, null)
                            .setNeutralButton("GitHub", (a,b) -> {
                                try { home.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(PAGE))); }
                                catch (android.content.ActivityNotFoundException e) { }
                            }).show();
                    });
                }, "night-update-check").start();
            }).show();
    }
    private static int find(int installed) throws Exception {
        HttpsURLConnection c = (HttpsURLConnection) new URL(API).openConnection();
        c.setInstanceFollowRedirects(false);
        c.setConnectTimeout(10000);
        c.setReadTimeout(10000);
        c.setRequestProperty("Accept", "application/vnd.github+json");
        c.setRequestProperty("User-Agent", "NightLauncher");
        try {
            if (c.getResponseCode() != 200) throw new java.io.IOException("HTTP");
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (InputStream in = c.getInputStream()) {
                byte[] buf = new byte[4096]; int n;
                while ((n = in.read(buf)) != -1) {
                    if (bytes.size() + n > 2097152) throw new java.io.IOException("Response too large");
                    bytes.write(buf, 0, n);
                }
            }
            JSONArray releases = new JSONArray(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
            int best = installed;
            for (int i=0; i<releases.length(); i++) {
                JSONObject r = releases.getJSONObject(i);
                if (r.optBoolean("draft", true) || r.optBoolean("prerelease", true)) continue;
                int v = UpdatePolicy.version(r.optString("tag_name"));
                if (v <= best) continue;
                JSONArray assets = r.optJSONArray("assets");
                if (assets == null) continue;
                for (int j=0; j<assets.length(); j++) {
                    JSONObject a = assets.getJSONObject(j);
                    if ("NightLauncher.apk".equals(a.optString("name")) && a.optLong("size") > 0
                        && UpdatePolicy.validDigest(a.optString("digest"))) best = v;
                }
            }
            return best;
        } finally { c.disconnect(); }
    }
}
