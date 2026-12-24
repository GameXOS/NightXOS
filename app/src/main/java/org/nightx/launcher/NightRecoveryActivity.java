package org.nightx.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.StatFs;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class NightRecoveryActivity extends Activity {
    private TextView status;
    private android.content.SharedPreferences appearance() {
        return getSharedPreferences("Home",MODE_PRIVATE);
    }
    private java.util.List<Integer> invalidSettings() {
        java.util.Map<String,?> all=appearance().getAll();
        java.util.List<Integer> bad=new java.util.ArrayList<>();
        for(int i=0;i<NightRecoverySettings.KEYS.length;i++){
            String key=NightRecoverySettings.KEYS[i];
            if(all.containsKey(key) && !NightRecoverySettings.valid(i,all.get(key)))bad.add(i);
        }
        return bad;
    }
    private void repairAppearance() {
        java.util.List<Integer> bad=invalidSettings();
        if(bad.isEmpty()){status.setText("No invalid appearance settings found.");return;}
        new android.app.AlertDialog.Builder(this).setTitle("Repair launcher appearance?")
            .setMessage("Reset only invalid appearance settings to defaults. Accounts, files and other settings remain unchanged.")
            .setNegativeButton("Cancel",null).setPositiveButton("Repair",(d,w)->{
                android.content.SharedPreferences.Editor edit=appearance().edit();
                for(int i:invalidSettings())edit.putInt(NightRecoverySettings.KEYS[i],NightRecoverySettings.DEFAULTS[i]);
                status.setText(edit.commit()?report():"Repair write failed.");
            }).show();
    }
    private String report() {
        StatFs fs = new StatFs(getFilesDir().getAbsolutePath());
        return "NightX Recovery diagnostics\nModel: " + Build.MODEL
            + "\nAndroid: " + Build.VERSION.RELEASE
            + "\nSecurity patch: " + Build.VERSION.SECURITY_PATCH
            + "\nAvailable storage: " + fs.getAvailableBytes() / 1048576 + " MiB"
            + "\nInvalid appearance settings: " + invalidSettings().size()
            + "\nStorage warning: " + (fs.getAvailableBytes()<268435456L?"Low free space":"None")
            + "\nHost recovery unchanged. No partition access.";
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(32,48,32,32);
        panel.setBackgroundColor(Color.rgb(16,18,26));
        scroll.addView(panel);
        TextView title = new TextView(this);
        title.setText("NightX Recovery");
        title.setTextSize(32);
        title.setTextColor(Color.WHITE);
        panel.addView(title);
        status = new TextView(this);
        status.setTextColor(Color.WHITE);
        status.setPadding(16,24,16,24);
        status.setText(report());
        panel.addView(status);
        add(panel,"Refresh diagnostics", () -> status.setText(report()));
        add(panel,"Verify signed OTA", () -> startActivity(new Intent(this,NightOtaActivity.class)));
        add(panel,"Export diagnostic backup", () -> {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_TITLE,"nightx-diagnostics.txt");
            startActivityForResult(i,901);
        });
        add(panel,"Back up launcher appearance", () -> {
            Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("application/json");
            i.putExtra(Intent.EXTRA_TITLE,"nightx-appearance.json");
            startActivityForResult(i,902);
        });
        add(panel,"Restore launcher appearance", () -> {
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("application/json");
            startActivityForResult(i,903);
        });
        add(panel,"Repair invalid appearance settings", this::repairAppearance);
        add(panel,"Repair guidance", () -> new android.app.AlertDialog.Builder(this)
            .setTitle("Safe repair")
            .setMessage("Verify the update in Night OTA. Back up personal files using Android settings. For boot failures use official Samsung support and recovery. This screen cannot repair partitions.")
            .setPositiveButton("OK",null).show());
        setContentView(scroll);
    }
    private void add(LinearLayout panel,String label,Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(44,48,65));
        bg.setCornerRadius(32);
        button.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,12,0,0);
        panel.addView(button,lp);
        button.setOnClickListener(v -> action.run());
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if(result!=RESULT_OK || data==null || data.getData()==null)return;
        android.content.SharedPreferences prefs=getSharedPreferences("Home",MODE_PRIVATE);
        if(request==902){
            try {
                int[] values=new int[NightRecoverySettings.KEYS.length];
                for(int i=0;i<values.length;i++)values[i]=prefs.getInt(NightRecoverySettings.KEYS[i],NightRecoverySettings.DEFAULTS[i]);
                byte[] bytes=NightRecoverySettings.encode(values).getBytes(StandardCharsets.UTF_8);
                try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){
                    if(out==null)throw new java.io.IOException("No output");
                    out.write(bytes);
                }
                status.setText("Appearance backup exported.");
            }catch(Exception e){status.setText("Backup failed.");}
            return;
        }
        if(request==903){
            try(java.io.InputStream in=getContentResolver().openInputStream(data.getData())){
                if(in==null)throw new java.io.IOException("No input");
                java.io.ByteArrayOutputStream buffer=new java.io.ByteArrayOutputStream();
                byte[] chunk=new byte[1024]; int n;
                while((n=in.read(chunk))!=-1){
                    if(n==0 || buffer.size()+n>8192)throw new java.io.IOException("Invalid size");
                    buffer.write(chunk,0,n);
                }
                int[] values=NightRecoverySettings.decode(new String(buffer.toByteArray(),StandardCharsets.UTF_8));
                new android.app.AlertDialog.Builder(this).setTitle("Restore appearance?")
                    .setMessage("Only four launcher appearance settings will be replaced. Personal files and accounts are unchanged.")
                    .setNegativeButton("Cancel",null).setPositiveButton("Restore",(d,w)->{
                        android.content.SharedPreferences.Editor edit=prefs.edit();
                        for(int i=0;i<values.length;i++)edit.putInt(NightRecoverySettings.KEYS[i],values[i]);
                        status.setText(edit.commit()?"Appearance restored. Reopen NightHome.":"Restore write failed.");
                    }).show();
            }catch(Exception e){status.setText("Invalid backup; no settings changed.");}
            return;
        }
        if(request!=901)return;
        try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")) {
            if(out==null)throw new java.io.IOException("No output");
            out.write(report().getBytes(StandardCharsets.UTF_8));
            status.setText("Diagnostic report exported. This is not a system backup.");
        }catch(Exception e){status.setText("Export failed.");}
    }
}
