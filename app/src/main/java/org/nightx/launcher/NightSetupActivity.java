package org.nightx.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;

public final class NightSetupActivity extends Activity {
    private int step;
    private boolean tr;
    private int theme;
    private LinearLayout panel;
    private SharedPreferences prefs;
    private String t(String en,String tur){return tr?tur:en;}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        prefs=getSharedPreferences("NightSetup",MODE_PRIVATE);
        tr=state==null?prefs.getBoolean("turkish",false):state.getBoolean("tr");
        theme=state==null?prefs.getInt("theme",0):state.getInt("theme");
        step=state==null?0:Math.max(0,Math.min(7,state.getInt("step")));
        render();
    }
    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);out.putInt("step",step);out.putBoolean("tr",tr);out.putInt("theme",theme);
    }
    private void external(Intent intent){
        try{startActivity(intent);}catch(android.content.ActivityNotFoundException|SecurityException e){
            Toast.makeText(this,t("Not available on this system","Bu sistemde kullanılamıyor"),Toast.LENGTH_LONG).show();
        }
    }
    private void text(String value,int size){
        TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(Color.WHITE);
        v.setGravity(Gravity.CENTER);v.setPadding(0,dp(12),0,dp(12));panel.addView(v);
        if(step==0 && size==48){v.setAlpha(0);v.setTranslationY(dp(12));v.animate().alpha(1).translationY(0).setDuration(900).start();}
    }
    private void button(String label,Runnable action){
        Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextColor(Color.WHITE);
        GradientDrawable bg=new GradientDrawable();bg.setColor(0xff343c65);bg.setCornerRadius(dp(24));b.setBackground(bg);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(52));lp.setMargins(0,dp(8),0,0);panel.addView(b,lp);b.setOnClickListener(v->action.run());
    }
    private void render(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        panel=new LinearLayout(this);panel.setOrientation(1);panel.setGravity(Gravity.CENTER);panel.setPadding(dp(24),dp(32),dp(24),dp(32));
        panel.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff101222,0xff283b65}));scroll.addView(panel);setContentView(scroll);
        text("NightXOS  •  "+(step+1)+"/8",14);
        switch(step){
            case 0:text(t("Hello.","Merhaba."),48);text(t("Welcome to NightXOS","NightXOS'a hoş geldiniz"),20);break;
            case 1:text(t("Language & region","Dil ve bölge"),30);
                button("English",()->{tr=false;render();});button("Türkçe",()->{tr=true;render();});
                button(t("System language settings","Sistem dil ayarları"),()->external(new Intent(Settings.ACTION_LOCALE_SETTINGS)));break;
            case 2:text("Wi-Fi",30);text(t("Connect using Android settings.","Android ayarları üzerinden bağlanın."),18);
                button(t("Open Wi-Fi settings","Wi-Fi ayarlarını aç"),()->external(new Intent(Settings.ACTION_WIFI_SETTINGS)));break;
            case 3:text(t("Google account","Google hesabı"),30);text(t("Sign in only through the official system account screen. Optional.","Yalnızca resmi sistem hesap ekranından giriş yapın. İsteğe bağlı."),18);
                button(t("Add Google account","Google hesabı ekle"),()->external(new Intent(Settings.ACTION_ADD_ACCOUNT).putExtra(Settings.EXTRA_ACCOUNT_TYPES,new String[]{"com.google"})));break;
            case 4:text("NightID & NightCloud",30);text(t("Account and cloud integration are not available in this build. No credentials are collected.","Hesap ve bulut bağlantısı bu derlemede hazır değil. Kimlik bilgisi alınmaz."),18);break;
            case 5:text(t("Privacy & security","Gizlilik ve güvenlik"),30);text(t("Setup saves local appearance preferences only. Existing device security and recovery remain unchanged.","Kurulum yalnızca yerel görünüm tercihlerini kaydeder. Cihaz güvenliği ve recovery korunur."),18);
                button(t("Android security settings","Android güvenlik ayarları"),()->external(new Intent(Settings.ACTION_SECURITY_SETTINGS)));break;
            case 6:text(t("Choose appearance","Görünüm seçin"),30);
                button((theme==0?"✓ ":"")+"Liquid Glass",()->{theme=0;render();});
                button((theme==1?"✓ ":"")+"Sapphire",()->{theme=1;render();});break;
            case 7:text(t("Welcome to NightXOS","NightXOS'a hoş geldiniz"),32);text(t("Ready to personalize your launcher.","Ana ekranınızı kişiselleştirmeye hazırsınız."),18);break;
        }
        button(step==7?t("Finish","Bitir"):t("Continue","Devam"),()->{
            if(step<7){step++;render();return;}
            boolean saved=getSharedPreferences("Home",MODE_PRIVATE).edit().putInt("wall",theme==1?0xff254e9a:0xff8678c9).commit();
            if(saved)saved=prefs.edit().putBoolean("completed",true).putBoolean("turkish",tr).putInt("theme",theme).commit();
            if(saved){setResult(RESULT_OK);finish();}else Toast.makeText(this,t("Could not save setup","Kurulum kaydedilemedi"),Toast.LENGTH_LONG).show();
        });
        if(step>0)button(t("Back","Geri"),()->{step--;render();});
    }
}
