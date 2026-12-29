package org.nightxos.desktop;

import android.app.Activity;
import android.content.*;
import android.content.pm.*;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;

public class Desktop extends Activity {
    LinearLayout page, dock, panel;
    GridLayout grid;
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    GradientDrawable tile(int color,int radius){
        GradientDrawable d=new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    TextView label(String text,int size){
        TextView t=new TextView(this);
        t.setText(text); t.setTextSize(size); t.setTextColor(0xfff4f7ff);
        t.setGravity(Gravity.CENTER); t.setSingleLine(); return t;
    }
    void open(Intent i){
        try{startActivity(i);}catch(ActivityNotFoundException|SecurityException e){
            Toast.makeText(this,"Bu özellik cihazda kullanılamıyor",Toast.LENGTH_SHORT).show();
        }
    }
    void button(LinearLayout row,String text,String action,int color){
        TextView v=label(text,14); v.setBackground(tile(color,22));
        v.setOnClickListener(x->open(new Intent(action)));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(44),1);
        p.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(v,p);
    }
    void slider(String title,int max,int value,java.util.function.IntConsumer change){
        panel.addView(label(title,13));
        SeekBar bar=new SeekBar(this); bar.setMax(max);bar.setProgress(value);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int v,boolean user){if(user)change.accept(v);}
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){}
        });
        panel.addView(bar,-1,dp(42));
    }
    void toggle(){
        panel.setVisibility(panel.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE);
    }
    public void onCreate(Bundle state){
        super.onCreate(state);
        FrameLayout frame=new FrameLayout(this);
        frame.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xff23486c,0xff131c3a,0xff342453}));
        frame.setOnApplyWindowInsetsListener((v,in)->{
            v.setPadding(in.getSystemWindowInsetLeft(),in.getSystemWindowInsetTop(),
                in.getSystemWindowInsetRight(),in.getSystemWindowInsetBottom());return in;});
        page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);page.setPadding(dp(12),dp(8),dp(12),dp(10));
        frame.addView(page,-1,-1);
        LinearLayout top=new LinearLayout(this);
        top.addView(label("NIGHTXOS",16),new LinearLayout.LayoutParams(0,dp(44),1));
        TextClock clock=new TextClock(this);clock.setGravity(Gravity.CENTER);clock.setTextColor(-1);
        top.addView(clock,new LinearLayout.LayoutParams(0,dp(44),1));
        TextView controls=label("Kontroller",14);controls.setBackground(tile(0x44ffffff,24));
        controls.setOnClickListener(v->toggle());top.addView(controls,dp(98),dp(42));
        page.addView(top,-1,dp(52));
        ScrollView scroll=new ScrollView(this);grid=new GridLayout(this);scroll.addView(grid);
        page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        dock=new LinearLayout(this);dock.setGravity(Gravity.CENTER);dock.setBackground(tile(0x39ffffff,28));
        page.addView(dock,-1,dp(52));
        ScrollView overlay=new ScrollView(this);
        panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(12),dp(12),dp(12),dp(12));panel.setBackground(tile(0xfa202b44,30));
        overlay.addView(panel);panel.setVisibility(View.GONE);
        FrameLayout.LayoutParams box=new FrameLayout.LayoutParams(-1,-2,Gravity.END|Gravity.TOP);
        box.setMargins(dp(8),dp(62),dp(8),dp(8));frame.addView(overlay,box);
        LinearLayout radios=new LinearLayout(this);panel.addView(radios);
        button(radios,"Wi-Fi",Settings.Panel.ACTION_INTERNET_CONNECTIVITY,0xff3668ce);
        button(radios,"Bluetooth",Settings.ACTION_BLUETOOTH_SETTINGS,0xff526383);
        AudioManager a=getSystemService(AudioManager.class);
        slider("Ses",a.getStreamMaxVolume(3),a.getStreamVolume(3),v->a.setStreamVolume(3,v,0));
        slider("Masaüstü parlaklığı",100,Settings.System.getInt(getContentResolver(),
            Settings.System.SCREEN_BRIGHTNESS,128)*100/255,v->{
            WindowManager.LayoutParams p=getWindow().getAttributes();
            p.screenBrightness=Math.max(.03f,v/100f);getWindow().setAttributes(p);});
        LinearLayout shortcuts=new LinearLayout(this);panel.addView(shortcuts);
        button(shortcuts,"Ekran",Settings.ACTION_DISPLAY_SETTINGS,0xff445472);
        button(shortcuts,"Ayarlar",Settings.ACTION_SETTINGS,0xff445472);
        page.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
            if(r-l!=or-ol){
                box.width=Math.min(dp(360),r-l-dp(16));overlay.setLayoutParams(box);
                populate(r-l-dp(24));
            }
        });
        setContentView(frame);
    }
    protected void onResume(){super.onResume();if(page.getWidth()>dp(24))populate(page.getWidth()-dp(24));}
    void populate(int w){
        PackageManager pm=getPackageManager();
        List<ResolveInfo> apps=new ArrayList<>(pm.queryIntentActivities(
            new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0));
        apps.removeIf(r->getPackageName().equals(r.activityInfo.packageName));
        apps.sort(new ResolveInfo.DisplayNameComparator(pm));
        grid.removeAllViews();dock.removeAllViews();
        int cols=Math.max(1,w/dp(110));grid.setColumnCount(cols);
        int width=Math.min(dp(680),Math.round(w*.86f));
        dock.getLayoutParams().width=width;
        for(ResolveInfo r:apps){
            String name=r.loadLabel(pm).toString();
            Intent launch=Intent.makeMainActivity(new ComponentName(r.activityInfo.packageName,r.activityInfo.name));
            TextView cell=label(name,13);
            android.graphics.drawable.Drawable icon=r.loadIcon(pm);
            icon.setBounds(0,0,dp(46),dp(46));cell.setCompoundDrawables(null,icon,null,null);
            cell.setCompoundDrawablePadding(dp(7));cell.setOnClickListener(v->open(launch));
            GridLayout.LayoutParams slot=new GridLayout.LayoutParams(); slot.width=w/cols; slot.height=dp(100); grid.addView(cell,slot);
            if(dock.getChildCount()<Math.min(9,width/dp(48))){
                ImageButton item=new ImageButton(this);item.setImageDrawable(icon);
                item.setScaleType(ImageView.ScaleType.FIT_CENTER);item.setBackgroundColor(0);
                item.setPadding(dp(5),dp(5),dp(5),dp(5));item.setContentDescription(name);
                item.setOnClickListener(v->open(launch));
                dock.addView(item,new LinearLayout.LayoutParams(0,dp(46),1));
            }
        }
    }
}
