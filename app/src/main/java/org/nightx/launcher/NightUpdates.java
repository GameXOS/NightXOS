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

/** Explicit, read-only release metadata check. Uses a temporary private cache file for verification; never installs an APK. */
final class NightUpdates {
    private static final String API = "https://api.github.com/repos/GameXOS/NightXOS/releases?per_page=30";
    private static final String PAGE = "https://github.com/GameXOS/NightXOS/releases";
    static void check(Home home) {
        new AlertDialog.Builder(home).setTitle("NightXOS Updates")
            .setMessage(home.t("Check public launcher releases on GitHub? New APK bytes may be downloaded for verification only. No installation or device data upload.",
                "GitHub üzerindeki başlatıcı sürümleri kontrol edilsin mi? Yeni APK yalnız doğrulama için indirilebilir. Kurulum veya cihaz verisi yükleme yapılmaz."))
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(home.t("Check", "Kontrol et"), (d,w) -> {
                new Thread(() -> {
                    String result;
                    try {
                        int installed = home.getPackageManager().getPackageInfo(home.getPackageName(), 0).versionCode;
                        int best = find(home, installed);
                        result = best > installed
                            ? home.t("New launcher release metadata found: ", "Yeni başlatıcı sürüm bilgisi bulundu: ") + best
                              + home.t("\nAPK digest, package, version and installed signing certificate verified. No system OTA is installed.",
                                "\nAPK özeti, paket adı, sürümü ve yüklü imza sertifikası doğrulandı. Sistem OTA kurulmaz.")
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
    private static int find(Home home, int installed) throws Exception {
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
            JSONObject selected = null;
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
                        && a.optLong("size") <= 67108864L
                        && a.optLong("id") > 0 && UpdatePolicy.validDigest(a.optString("digest"))) {
                        best = v; selected = a;
                    }
                }
            }
            if (selected != null) verifyAsset(home, selected, best);
            return best;
        } finally { c.disconnect(); }
    }
    private static void verifyAsset(Home home, JSONObject asset, int expectedVersion) throws Exception {
        long size = asset.getLong("size");
        URL url = new URL("https://api.github.com/repos/GameXOS/NightXOS/releases/assets/" + asset.getLong("id"));
        long deadline = android.os.SystemClock.elapsedRealtime() + 120000;
        for (int hop = 0; hop < 4; hop++) {
            String host = url.getHost();
            if (!"https".equals(url.getProtocol()) || url.getUserInfo() != null
                || (url.getPort() != -1 && url.getPort() != 443)
                || !("api.github.com".equals(host) || "release-assets.githubusercontent.com".equals(host)
                    || "objects.githubusercontent.com".equals(host)))
                throw new java.io.IOException("Untrusted asset URL");
            HttpsURLConnection c = (HttpsURLConnection) url.openConnection();
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(10000);
            c.setReadTimeout(10000);
            c.setRequestProperty("Accept", "application/octet-stream");
            c.setRequestProperty("User-Agent", "NightLauncher");
            try {
                int status = c.getResponseCode();
                if (status == 301 || status == 302 || status == 303 || status == 307 || status == 308) {
                    String location = c.getHeaderField("Location");
                    if (location == null) throw new java.io.IOException("Missing redirect");
                    url = new URL(url, location);
                    continue;
                }
                if (status != 200) throw new java.io.IOException("Asset HTTP");
                final long[] count = {0};
                java.io.File temp = java.io.File.createTempFile("night-update-", ".apk", home.getCacheDir());
                try {
                try (java.io.OutputStream out = new java.io.FileOutputStream(temp);
                     InputStream raw = c.getInputStream();
                     InputStream bounded = new java.io.FilterInputStream(raw) {
                         @Override public int read(byte[] b, int off, int len) throws java.io.IOException {
                             if (android.os.SystemClock.elapsedRealtime() > deadline)
                                 throw new java.io.IOException("Asset timeout");
                             int n = super.read(b, off, len);
                             if (n > 0 && (count[0] += n) > size)
                                 throw new java.io.IOException("Asset exceeds declared size");
                             if (n > 0) out.write(b, off, n);
                             return n;
                         }
                     }) {
                    if (!UpdatePolicy.verifyDigest(bounded, asset.getString("digest")) || count[0] != size)
                        throw new java.io.IOException("Asset integrity mismatch");
                }
                verifyPackage(home, temp, expectedVersion);
                } finally { if (!temp.delete()) temp.deleteOnExit(); }
                return;
            } finally { c.disconnect(); }
        }
        throw new java.io.IOException("Too many asset redirects");
    }
    @SuppressWarnings("deprecation")
    private static void verifyPackage(Home home, java.io.File file, int expectedVersion) throws Exception {
        android.content.pm.PackageManager pm = home.getPackageManager();
        int flags = android.os.Build.VERSION.SDK_INT >= 28
            ? android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
            : android.content.pm.PackageManager.GET_SIGNATURES;
        android.content.pm.PackageInfo candidate = pm.getPackageArchiveInfo(file.getAbsolutePath(), flags);
        android.content.pm.PackageInfo installed = pm.getPackageInfo(home.getPackageName(), flags);
        if (candidate == null || !home.getPackageName().equals(candidate.packageName)
            || candidate.versionCode != expectedVersion || candidate.versionCode <= installed.versionCode)
            throw new java.io.IOException("Package or version mismatch");
        android.content.pm.Signature[] a, b;
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            if (candidate.signingInfo == null || installed.signingInfo == null)
                throw new java.io.IOException("Missing signing information");
            a = candidate.signingInfo.getApkContentsSigners();
            b = installed.signingInfo.getApkContentsSigners();
        } else { a = candidate.signatures; b = installed.signatures; }
        if (a == null || b == null || a.length == 0 || a.length != b.length ||
            !new java.util.HashSet<>(java.util.Arrays.asList(a)).equals(new java.util.HashSet<>(java.util.Arrays.asList(b))))
            throw new java.io.IOException("Signing certificate mismatch");
    }
}
