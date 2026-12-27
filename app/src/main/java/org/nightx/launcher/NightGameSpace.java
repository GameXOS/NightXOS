package org.nightx.launcher;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.widget.Toast;
import java.util.*;

final class NightGameSpace {
    private NightGameSpace() {}
    static void open(Home home) {
        PackageManager pm = home.getPackageManager();
        SharedPreferences prefs = home.getSharedPreferences("night_games",0);
        Set<String> saved = new HashSet<>(prefs.getStringSet("selected",Collections.emptySet()));
        Map<String,String> apps = new TreeMap<>();
        Set<String> detected = new HashSet<>();
        for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)) {
            ApplicationInfo info = r.activityInfo.applicationInfo;
            if (info.packageName.equals(home.getPackageName())) continue;
            apps.put(info.packageName,String.valueOf(r.loadLabel(pm)));
            if (info.category == ApplicationInfo.CATEGORY_GAME || (info.flags & ApplicationInfo.FLAG_IS_GAME)!=0) detected.add(info.packageName);
        }
        ArrayList<String> all = new ArrayList<>(apps.keySet());
        all.sort((a,b)->apps.get(a).compareToIgnoreCase(apps.get(b)));
        ArrayList<String> games = new ArrayList<>();
        for(String pkg:all) if(saved.contains(pkg)||detected.contains(pkg)) games.add(pkg);
        String[] labels = new String[games.size()];
        for(int i=0;i<games.size();i++) labels[i]=apps.get(games.get(i));
        AlertDialog.Builder dialog = new AlertDialog.Builder(home).setTitle("Night Game Space")
            .setPositiveButton(home.t("Manage library","Kitaplığı yönet"),(d,w)->manage(home,prefs,all,apps,saved,detected))
            .setNeutralButton(home.t("Performance","Performans"),(d,w)->showPerformance(home))
            .setNegativeButton(android.R.string.cancel,null);
        if(games.isEmpty()) dialog.setMessage(home.t("No games detected. Add installed games to your library.","Oyun algılanmadı. Yüklü oyunları kitaplığa ekleyin."));
        else dialog.setItems(labels,(d,i)->{
            Intent launch=pm.getLaunchIntentForPackage(games.get(i));
            try { if(launch==null) throw new IllegalStateException(); home.startActivity(launch); }
            catch(RuntimeException e){Toast.makeText(home,home.t("Game unavailable","Oyun kullanılamıyor"),0).show();}
        });
        dialog.show();
    }
    private static void showPerformance(Home home) {
        android.app.ActivityManager manager = home.getSystemService(android.app.ActivityManager.class);
        String memory = home.t("Unavailable","Kullanılamıyor");
        if (manager != null) {
            try {
                android.app.ActivityManager.MemoryInfo info = new android.app.ActivityManager.MemoryInfo();
                manager.getMemoryInfo(info);
                int used = NightEngine.memoryUsedPercent(info.totalMem, info.availMem);
                if (used >= 0) {
                    memory = android.text.format.Formatter.formatFileSize(home, info.availMem)
                        + " / " + android.text.format.Formatter.formatFileSize(home, info.totalMem)
                        + " (" + used + "% " + home.t("estimated used","tahmini kullanım") + ")";
                }
            } catch (RuntimeException ignored) { }
        }
        String gl = NightGraphics.reportedOpenGl(home);
        if (gl == null) gl = home.t("Unavailable","Kullanılamıyor");
        String vk = NightGraphics.reportedVulkan(home);
        if (vk == null) vk = home.t("Not reported","Bildirilmedi");
        String thermal = home.t("Unavailable","Kullanılamıyor");
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            try {
                android.os.PowerManager power = home.getSystemService(android.os.PowerManager.class);
                if (power != null) {
                    int status = power.getCurrentThermalStatus();
                    String[] levels = {"None","Light","Moderate","Severe","Critical","Emergency","Shutdown"};
                    String[] trLevels = {"Yok","Hafif","Orta","Ciddi","Kritik","Acil","Kapanma"};
                    if (status >= 0 && status < levels.length) thermal = home.t(levels[status],trLevels[status]);
                }
            } catch (RuntimeException ignored) { }
        }
        String refresh = home.t("Unavailable","Kullanılamıyor");
        try {
            android.view.Display display = home.getWindowManager().getDefaultDisplay();
            java.util.TreeSet<Float> rates = new java.util.TreeSet<>();
            for (android.view.Display.Mode mode : display.getSupportedModes()) {
                float hz = mode.getRefreshRate();
                if (Float.isFinite(hz) && hz > 0) rates.add(hz);
            }
            if (!rates.isEmpty()) refresh = rates.toString() + " Hz";
        } catch (RuntimeException ignored) { }
        String batteryTemperature = home.t("Unavailable","Kullanılamıyor");
        try {
            Intent battery = home.registerReceiver(null, new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (battery != null && battery.hasExtra(android.os.BatteryManager.EXTRA_TEMPERATURE)) {
                int tenths = battery.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, Integer.MIN_VALUE);
                if (tenths != Integer.MIN_VALUE) {
                    batteryTemperature = String.format(java.util.Locale.getDefault(), "%.1f °C", tenths / 10.0);
                }
            }
        } catch (RuntimeException ignored) { }
        String details = android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL
            + "\nAndroid API: " + android.os.Build.VERSION.SDK_INT
            + "\n" + home.t("Available CPU processors","Erişilebilir işlemci sayısı") + ": " + Runtime.getRuntime().availableProcessors()
            + "\n" + home.t("Available / total RAM","Kullanılabilir / toplam RAM") + ": " + memory
            + "\n" + home.t("Supported display refresh rates (not FPS)","Desteklenen ekran yenileme hızları (FPS değil)") + ": " + refresh
            + "\n" + home.t("Battery temperature (not CPU/GPU)","Batarya sıcaklığı (CPU/GPU değil)") + ": " + batteryTemperature
            + "\nOpenGL ES (" + home.t("reported","bildirilen") + "): " + gl
            + "\nVulkan (" + home.t("reported","bildirilen") + "): " + vk
            + "\n" + home.t("Thermal status (not temperature)","Termal durum (sıcaklık değil)") + ": " + thermal;
        SharedPreferences profilePrefs = home.getSharedPreferences("night_performance", 0);
        NightPerformanceProfile selected = NightPerformanceProfile.fromStored(
            profilePrefs.getString("profile", null));
        details += "\n" + home.t("Saved profile (panel preference)", "Kayıtlı profil (panel tercihi)")
            + ": " + selected.name();
        details += "\n" + home.t("Display preference applies only to this panel; Android may override it.",
            "Ekran tercihi yalnızca bu panel için geçerlidir; Android değiştirebilir.");
        AlertDialog panel = new AlertDialog.Builder(home).setTitle("Night Performance Center")
            .setMessage(details)
            .setNeutralButton(home.t("Profile","Profil"), (d,w)->chooseProfile(home, profilePrefs))
            .setPositiveButton(home.t("Frame timing","Kare süresi"),null)
            .setNegativeButton(android.R.string.cancel,null).create();
        android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        Runnable update = new Runnable() {
            @Override public void run() {
                if (!panel.isShowing()) return;
                applyPanelRate(home, panel, selected);
                handler.postDelayed(this, 1000L);
            }
        };
        // FrameMetrics measures rendered frames in this dialog, not external games.
        final long[] frameCount = {0};
        final long[] totalNanos = {0};
        final long[] previousVsync = {0};
        final long[] cadenceCount = {0};
        final long[] cadenceNanos = {0};
        final String baseDetails = details;
        // CPU time belongs to this process only, not the entire device.
        final long[] cpuSample = {android.os.Process.getElapsedCpuTime(), android.os.SystemClock.elapsedRealtime()};
        android.view.Window.OnFrameMetricsAvailableListener listener = (window, metrics, dropped) -> {
            // VSYNC timestamps measure cadence, unlike reciprocal render duration.
            long stamp = metrics.getMetric(android.view.FrameMetrics.VSYNC_TIMESTAMP);
            if (dropped > 0 || stamp <= 0 || metrics.getMetric(android.view.FrameMetrics.FIRST_DRAW_FRAME) == 1) {
                previousVsync[0] = 0;
                cadenceCount[0] = 0;
                cadenceNanos[0] = 0;
            } else {
                long delta = stamp - previousVsync[0];
                if (previousVsync[0] > 0 && delta > 0 && delta <= 250000000L) {
                    cadenceCount[0]++;
                    cadenceNanos[0] += delta;
                } else {
                    cadenceCount[0] = 0;
                    cadenceNanos[0] = 0;
                }
                previousVsync[0] = stamp;
            }
            long duration = metrics.getMetric(android.view.FrameMetrics.TOTAL_DURATION);
            if (duration > 0 && totalNanos[0] <= Long.MAX_VALUE - duration) {
                frameCount[0]++;
                totalNanos[0] += duration;
            }
        };
        panel.show();
        android.view.Window measuredWindow = panel.getWindow();
        boolean registered = false;
        if (measuredWindow != null) {
            try {
                measuredWindow.addOnFrameMetricsAvailableListener(listener, handler);
                registered = true;
            } catch (RuntimeException ignored) { }
        }
        final boolean observing = registered;
        // Publish a snapshot only on demand, avoiding a self-generated animation loop.
        panel.setOnDismissListener(d -> {
            handler.removeCallbacks(update);
            if (observing) {
                try { measuredWindow.removeOnFrameMetricsAvailableListener(listener); }
                catch (RuntimeException ignored) { }
            }
        });
        panel.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String timing = home.t("Unavailable", "Kullanılamıyor");
            if (frameCount[0] > 0) {
                timing = String.format(Locale.getDefault(), "%.2f ms (%d)", 
                    totalNanos[0] / (double) frameCount[0] / 1000000.0, frameCount[0]);
            }
            String cadence = home.t("Unavailable", "Kullanılamıyor");
            if (cadenceCount[0] >= 5 && cadenceNanos[0] > 0
                    && System.nanoTime() - previousVsync[0] < 1000000000L) {
                cadence = String.format(Locale.getDefault(), "%.1f fps (%d intervals)",
                    cadenceCount[0] * 1000000000.0 / cadenceNanos[0], cadenceCount[0]);
            }
            long cpuNow = android.os.Process.getElapsedCpuTime();
            long wallNow = android.os.SystemClock.elapsedRealtime();
            long cpuDelta = cpuNow - cpuSample[0];
            long wallDelta = wallNow - cpuSample[1];
            String cpu = home.t("Unavailable", "Kullanılamıyor");
            if (wallDelta >= 250 && cpuDelta >= 0) {
                cpu = String.format(Locale.getDefault(), "%.1f%%", 100.0 * cpuDelta / wallDelta);
                cpuSample[0] = cpuNow;
                cpuSample[1] = wallNow;
            }
            panel.setMessage(baseDetails + "\n" + home.t(
                "Launcher process CPU (100% = one core; not system/game CPU)",
                "Launcher işlem CPU (100% = bir çekirdek; sistem/oyun CPU değil)") + ": " + cpu + "\n" + home.t(
                "Recent panel VSYNC cadence (not presented/game FPS)",
                "Son panel VSYNC kare ritmi (gösterilen/oyun FPS değil)") + ": " + cadence + "\n" + home.t(
                "Panel mean rendered frame duration (samples; not game FPS)",
                "Panel ortalama kare süresi (örnek sayısı; oyun FPS değil)") + ": " + timing);
        });
        update.run();
    }

    // Only this dialog's window is affected; no global settings or game windows.
    private static void applyPanelRate(Home home, AlertDialog panel, NightPerformanceProfile profile) {
        android.view.Window window = panel.getWindow();
        if (window == null) return;
        float preferred = 0f;
        try {
            android.os.PowerManager power = home.getSystemService(android.os.PowerManager.class);
            if (android.os.Build.VERSION.SDK_INT >= 29 && power != null) {
                android.view.Display display = window.getWindowManager().getDefaultDisplay();
                android.view.Display.Mode active = display.getMode();
                java.util.ArrayList<Float> rates = new java.util.ArrayList<>();
                for (android.view.Display.Mode mode : display.getSupportedModes()) {
                    if (mode.getPhysicalWidth() == active.getPhysicalWidth()
                            && mode.getPhysicalHeight() == active.getPhysicalHeight()) {
                        rates.add(mode.getRefreshRate());
                    }
                }
                float[] supported = new float[rates.size()];
                for (int i = 0; i < supported.length; i++) supported[i] = rates.get(i);
                preferred = profile.preferredRate(supported, power.getCurrentThermalStatus(), power.isPowerSaveMode());
            }
        } catch (RuntimeException ignored) { preferred = 0f; }
        try {
            android.view.WindowManager.LayoutParams params = window.getAttributes();
            if (params.preferredRefreshRate != preferred) {
                params.preferredRefreshRate = preferred;
                window.setAttributes(params);
            }
        } catch (RuntimeException ignored) { }

    }
    private static void chooseProfile(Home home, SharedPreferences prefs) {
        NightPerformanceProfile[] profiles = NightPerformanceProfile.values();
        String[] labels = {"Eco", "Balanced", "Ultra", "Extreme"};
        NightPerformanceProfile current = NightPerformanceProfile.fromStored(prefs.getString("profile", null));
        int[] selection = {current.ordinal()};
        new AlertDialog.Builder(home)
            .setTitle(home.t("Display preference (panel only)", "Ekran tercihi (yalnızca panel)"))
            .setSingleChoiceItems(labels, selection[0], (d,i)->selection[0]=i)
            .setPositiveButton(home.t("Save","Kaydet"), (d,w)->{
                prefs.edit().putString("profile", profiles[selection[0]].name()).apply();
                showPerformance(home);
            })
            .setNegativeButton(android.R.string.cancel, (d,w)->showPerformance(home))
            .show();
    }
    private static void manage(Home home,SharedPreferences prefs,ArrayList<String> all,Map<String,String> apps,Set<String> saved,Set<String> detected){
        String[] labels=new String[all.size()];
        boolean[] checked=new boolean[all.size()];
        Set<String> selected=new HashSet<>(saved);
        for(int i=0;i<all.size();i++){
            String pkg=all.get(i);
            labels[i]=apps.get(pkg)+(detected.contains(pkg)?" • "+home.t("Detected game","Algılanan oyun"):"");
            checked[i]=saved.contains(pkg);
        }
        new AlertDialog.Builder(home).setTitle(home.t("Add games manually","Elle oyun ekle"))
            .setMultiChoiceItems(labels,checked,(d,i,on)->{if(on)selected.add(all.get(i));else selected.remove(all.get(i));})
            .setPositiveButton(home.t("Save","Kaydet"),(d,w)->{prefs.edit().putStringSet("selected",selected).apply();open(home);})
            .setNegativeButton(android.R.string.cancel,null).show();
    }
}
