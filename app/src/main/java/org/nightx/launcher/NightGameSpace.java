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
        String details = android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL
            + "\nAndroid API: " + android.os.Build.VERSION.SDK_INT
            + "\n" + home.t("Available CPU processors","Erişilebilir işlemci sayısı") + ": " + Runtime.getRuntime().availableProcessors()
            + "\n" + home.t("Available / total RAM","Kullanılabilir / toplam RAM") + ": " + memory;
        new AlertDialog.Builder(home).setTitle("Night Performance Center")
            .setMessage(details)
            .setPositiveButton(home.t("Refresh","Yenile"),(d,w)->showPerformance(home))
            .setNegativeButton(android.R.string.cancel,null).show();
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
