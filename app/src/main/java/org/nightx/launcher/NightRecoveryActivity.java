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
    private String report() {
        StatFs fs = new StatFs(getFilesDir().getAbsolutePath());
        return "NightX Recovery diagnostics\nModel: " + Build.MODEL
            + "\nAndroid: " + Build.VERSION.RELEASE
            + "\nSecurity patch: " + Build.VERSION.SECURITY_PATCH
            + "\nAvailable storage: " + fs.getAvailableBytes() / 1048576 + " MiB"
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
        if(request!=901 || result!=RESULT_OK || data==null || data.getData()==null)return;
        try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")) {
            if(out==null)throw new java.io.IOException("No output");
            out.write(report().getBytes(StandardCharsets.UTF_8));
            status.setText("Diagnostic report exported. This is not a system backup.");
        }catch(Exception e){status.setText("Export failed.");}
    }
}
