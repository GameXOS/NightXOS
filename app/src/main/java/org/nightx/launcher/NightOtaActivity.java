package org.nightx.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.content.Intent;
import android.net.Uri;
import android.widget.*;
import java.io.*;
import java.util.Properties;

/** Local, read-only verification screen. No installation capability. */
public final class NightOtaActivity extends Activity {
    private final Uri[] files = new Uri[3];
    private final Button[] pickers = new Button[3];
    private TextView status;
    private Button verify, online;
    private boolean busy;
    private final String[] labels = {"Signed manifest", "Detached signature", "System image"};
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32,32,32,32);
        TextView title = new TextView(this);
        title.setText("Night OTA");
        title.setTextSize(28);
        layout.addView(title);
        status = new TextView(this);
        status.setText("Read-only verification. Installation is disabled.");
        layout.addView(status);
        for(int i=0;i<3;i++) {
            final int index=i;
            pickers[i]=new Button(this);
            pickers[i].setText(labels[i]);
            pickers[i].setOnClickListener(v -> {
                Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                startActivityForResult(intent, 700+index);
            });
            layout.addView(pickers[i]);
        }
        verify=new Button(this);
        verify.setText("Verify update");
        verify.setOnClickListener(v -> check());
        layout.addView(verify);
        online=new Button(this);online.setText("Check and download update");online.setOnClickListener(v -> download());layout.addView(online);
        setContentView(layout);
        refresh();
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if(request>=700 && request<703 && result==RESULT_OK && data!=null && data.getData()!=null) {
            int i=request-700;
            files[i]=data.getData();
            pickers[i].setText(labels[i]+" selected");
            status.setText("Selection changed. Verification required.");
            refresh();
        }
    }
    private void refresh() {
        online.setEnabled(!busy);
        for(Button b:pickers) b.setEnabled(!busy);
        verify.setEnabled(!busy && files[0]!=null && files[1]!=null && files[2]!=null);
    }
    private static byte[] bounded(InputStream in,int max) throws IOException {
        if(in==null) throw new IOException("Missing stream");
        try(InputStream source=in; ByteArrayOutputStream out=new ByteArrayOutputStream()) {
            byte[] buffer=new byte[4096]; int n;
            while((n=source.read(buffer))!=-1) {
                if(n==0 || out.size()+n>max) throw new IOException("Invalid size");
                out.write(buffer,0,n);
            }
            return out.toByteArray();
        }
    }
    private void download() {
        if(busy || Build.VERSION.SDK_INT<33)return;
        busy=true;refresh();status.setText("Checking GitHub Releases...");
        new Thread(() -> {
            String result;
            try {
                byte[] key=bounded(getAssets().open("ota/trusted-ed25519.pub"),32);
                Properties config=new Properties();
                try(InputStream in=getAssets().open("ota/installed.properties")){config.load(in);}
                String model=config.getProperty("model");
                long version=Long.parseLong(config.getProperty("version"));
                if(!Build.MODEL.equals(model)||version<=0)throw new IOException("Invalid build configuration");
                File file=NightOtaRelease.download(getFilesDir(),key,model,version);
                result=file==null?"No compatible signed update found.":"Verified download saved. Installation disabled.";
            }catch(Exception e){result="Update unavailable or rejected.";}
            final String message=result;
            runOnUiThread(()->{if(!isDestroyed()){busy=false;status.setText(message);refresh();}});
        },"night-ota-download").start();
    }
    private void check() {
        if(busy) return;
        if(Build.VERSION.SDK_INT<33) {status.setText("Unsupported Android version.");return;}
        busy=true;refresh();status.setText("Verifying...");
        Uri[] selected=files.clone();
        new Thread(() -> {
            String result;
            try {
                byte[] key=bounded(getAssets().open("ota/trusted-ed25519.pub"),32);
                Properties config=new Properties();
                try(InputStream in=getAssets().open("ota/installed.properties")) {config.load(in);}
                long version=Long.parseLong(config.getProperty("version"));
                String model=config.getProperty("model");
                if(!Build.MODEL.equals(model)) throw new IOException("Device mismatch");
                byte[] manifest=bounded(getContentResolver().openInputStream(selected[0]),65536);
                byte[] signature=bounded(getContentResolver().openInputStream(selected[1]),64);
                try(InputStream image=getContentResolver().openInputStream(selected[2])) {
                    result=NightOtaVerifier.verify(manifest,signature,key,image,model,version)
                        ? "Signature and image verified. Installation remains disabled."
                        : "Verification rejected.";
                }
            } catch(Exception e) {result="Verification unavailable or rejected. Trusted build configuration and valid files are required.";}
            final String message=result;
            runOnUiThread(() -> {if(!isDestroyed()){busy=false;status.setText(message);refresh();}});
        },"night-ota-verify").start();
    }
}
