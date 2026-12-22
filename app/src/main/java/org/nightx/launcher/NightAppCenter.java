package org.nightx.launcher;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.provider.Settings;
import android.widget.*;
import android.text.*;
import java.util.*;

final class NightAppCenter {
    private NightAppCenter() {}
    static void open(Home home) {
        android.content.pm.PackageManager pm = home.getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        TreeMap<String,String> apps = new TreeMap<>();
        for (ResolveInfo info : pm.queryIntentActivities(query,0)) {
            String pkg = info.activityInfo.packageName;
            apps.put(pkg, String.valueOf(info.loadLabel(pm)));
        }
        ArrayList<String> packages = new ArrayList<>(apps.keySet());
        packages.sort((a,b) -> apps.get(a).compareToIgnoreCase(apps.get(b)));
        LinearLayout body = new LinearLayout(home);
        body.setOrientation(1);
        EditText search = new EditText(home);
        search.setSingleLine(true);
        search.setHint(home.t("Search installed apps","Yüklü uygulamaları ara"));
        body.addView(search);
        ListView list = new ListView(home);
        body.addView(list,new LinearLayout.LayoutParams(-1,home.dp(320)));
        ArrayList<String> visible = new ArrayList<>();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(home,android.R.layout.simple_list_item_1,new ArrayList<String>());
        list.setAdapter(adapter);
        Runnable refresh = () -> {
            String term = search.getText().toString().toLowerCase(Locale.ROOT);
            visible.clear();
            adapter.clear();
            for (String pkg : packages) {
                String label = apps.get(pkg);
                if ((label+" "+pkg).toLowerCase(Locale.ROOT).contains(term)) {
                    visible.add(pkg);
                    adapter.add(label+"\n"+pkg);
                }
            }
        };
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) { refresh.run(); }
            public void afterTextChanged(Editable e) {}
        });
        list.setOnItemClickListener((parent,view,pos,id) -> {
            if (pos >= visible.size()) return;
            String pkg = visible.get(pos);
            new AlertDialog.Builder(home).setTitle(apps.get(pkg))
                .setItems(new String[]{home.t("Launch","Başlat"),home.t("App information","Uygulama bilgileri")},(d,i)->{
                    Intent action = i==0 ? pm.getLaunchIntentForPackage(pkg) :
                        new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.fromParts("package",pkg,null));
                    try { if(action!=null) home.startActivity(action); else throw new IllegalStateException(); }
                    catch(RuntimeException e) { Toast.makeText(home,home.t("App unavailable","Uygulama kullanılamıyor"),0).show(); }
                }).show();
        });
        refresh.run();
        new AlertDialog.Builder(home).setTitle("Night App Center").setView(body)
            .setPositiveButton(android.R.string.ok,null).show();
    }
}
