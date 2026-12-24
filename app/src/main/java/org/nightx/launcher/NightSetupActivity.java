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
    private String token,uid;
    private boolean busy, restoring;
    private static final java.util.concurrent.ExecutorService SESSION_QUEUE = java.util.concurrent.Executors.newSingleThreadExecutor();
    private NightSessionStore sessions;
    private void resumeSession(){
        if(busy)return;busy=true;restoring=true;
        SESSION_QUEUE.execute(()->{
            try{
                String saved=sessions.load();
                if(saved==null){runOnUiThread(()->{if(!isDestroyed()){busy=false;restoring=false;render();}});return;}
                org.json.JSONObject r=NightCloudClient.refresh(saved);
                String access=r.getString("access_token"),id=r.getJSONObject("user").getString("id");
                sessions.save(r.getString("refresh_token"));
                runOnUiThread(()->{if(!isDestroyed()){busy=false;restoring=false;token=access;uid=id;render();}});
            }catch(Exception e){runOnUiThread(()->{if(!isDestroyed()){busy=false;restoring=false;render();Toast.makeText(this,"Session unavailable. Sign in again.",Toast.LENGTH_LONG).show();}});}
        });
    }
    private void signOut(){
        if(busy||token==null)return;busy=true;String access=token;
        SESSION_QUEUE.execute(()->{
            try{NightCloudClient.logout(access);sessions.clear();
                runOnUiThread(()->{if(!isDestroyed()){busy=false;token=null;uid=null;render();}});
            }catch(Exception e){runOnUiThread(()->{if(!isDestroyed()){busy=false;Toast.makeText(this,"Server logout failed. Retry online.",Toast.LENGTH_LONG).show();}});}
        });
    }
    private void account(boolean signup){
        if(busy)return;
        LinearLayout form=new LinearLayout(this);form.setOrientation(1);
        EditText email=new EditText(this);email.setHint("NightID email");email.setInputType(33);email.setSaveEnabled(false);form.addView(email);
        EditText pass=new EditText(this);pass.setHint("NightID password");pass.setInputType(129);pass.setSaveEnabled(false);form.addView(pass);
        new android.app.AlertDialog.Builder(this).setTitle(signup?"Create NightID":"Sign in to NightID").setView(form)
            .setNegativeButton("Cancel",null).setPositiveButton("Continue",(d,w)->{
                String e=email.getText().toString().trim(),p=pass.getText().toString();pass.setText("");
                if(e.isEmpty()||p.isEmpty()||busy)return;
                busy=true;
                SESSION_QUEUE.execute(()->{
                    try{
                        org.json.JSONObject result=NightCloudClient.authenticate(e,p,signup);
                        String access=result.optString("access_token","");
                        String id=access.isEmpty()?null:result.getJSONObject("user").getString("id");
                        if(!access.isEmpty())sessions.save(result.getString("refresh_token"));
                        runOnUiThread(()->{if(isDestroyed())return;busy=false;token=access.isEmpty()?null:access;uid=id;render();Toast.makeText(this,token==null?"Check your email to verify NightID, then sign in.":"NightID signed in",Toast.LENGTH_LONG).show();});
                    }catch(Exception ex){runOnUiThread(()->{if(!isDestroyed()){busy=false;Toast.makeText(this,"NightID request failed",Toast.LENGTH_LONG).show();}});}
                });
            }).show();
    }
    private void sync(boolean upload){
        if(busy||token==null)return;
        busy=true;String access=token,id=uid;boolean language=tr;int appearance=theme;
        SESSION_QUEUE.execute(()->{
            try{
                org.json.JSONObject row=null;
                String saved=sessions.load();
                if(saved==null)throw new java.io.IOException("No session");
                org.json.JSONObject fresh=NightCloudClient.refresh(saved);
                String current=fresh.getString("access_token");
                if(!id.equals(fresh.getJSONObject("user").getString("id")))throw new java.io.IOException("Account changed");
                sessions.save(fresh.getString("refresh_token"));
                runOnUiThread(()->{if(!isDestroyed())token=current;});
                if(upload)NightCloudClient.save(current,id,language,appearance);else row=NightCloudClient.load(current);
                final org.json.JSONObject result=row;
                runOnUiThread(()->{if(isDestroyed())return;busy=false;if(result!=null){tr="tr".equals(result.optString("language"));theme="sapphire".equals(result.optString("theme"))?1:0;}render();Toast.makeText(this,upload?"Preferences saved":result==null?"No cloud preferences":"Preferences loaded",Toast.LENGTH_LONG).show();});
            }catch(Exception ex){runOnUiThread(()->{if(!isDestroyed()){busy=false;Toast.makeText(this,"Sync failed. Sign in again if needed.",Toast.LENGTH_LONG).show();}});}
        });
    }
    private boolean tr;
    private int theme;
    private LinearLayout panel;
    private SharedPreferences prefs;
    private String t(String en,String tur){return tr?tur:en;}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        prefs=getSharedPreferences("NightSetup",MODE_PRIVATE);
        sessions=new NightSessionStore(this);
        tr=state==null?prefs.getBoolean("turkish",false):state.getBoolean("tr");
        theme=state==null?prefs.getInt("theme",0):state.getInt("theme");
        step=state==null?(prefs.getBoolean("completed",false)?0:NightSetupPolicy.clampStep(prefs.getInt("pending_step",0))):NightSetupPolicy.clampStep(state.getInt("step"));
        render();
        resumeSession();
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
        if(!prefs.getBoolean("completed",false))prefs.edit().putInt("pending_step",step).putBoolean("turkish",tr).putInt("theme",theme).apply();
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
            case 4:text("NightID & NightCloud",30);
                if(restoring)text(t("Restoring session… You may continue offline.","Oturum yenileniyor… Çevrimdışı devam edebilirsiniz."),16);
                text(t("Optional account. Only theme and language are synced on request.","İsteğe bağlı hesap. Yalnızca tema ve dil isteğinizle eşitlenir."),18);
                if(token==null){button(t("Sign in","Giriş yap"),()->account(false));button(t("Create NightID","NightID oluştur"),()->account(true));}
                else{button(t("Load cloud preferences","Bulut tercihlerini yükle"),()->sync(false));button(t("Save cloud preferences","Bulut tercihlerini kaydet"),()->sync(true));button(t("Sign out","Çıkış yap"),this::signOut);}break;
            case 5:text(t("Privacy & security","Gizlilik ve güvenlik"),30);text(t("Setup saves local preferences. Optional NightCloud sync sends theme and language only. Device security remains unchanged.","Kurulum yerel tercihleri kaydeder. İsteğe bağlı NightCloud yalnızca tema ve dili gönderir. Cihaz güvenliği korunur."),18);
                button(t("Android security settings","Android güvenlik ayarları"),()->external(new Intent(Settings.ACTION_SECURITY_SETTINGS)));break;
            case 6:text(t("Choose appearance","Görünüm seçin"),30);
                button((theme==0?"✓ ":"")+"Liquid Glass",()->{theme=0;render();});
                button((theme==1?"✓ ":"")+"Sapphire",()->{theme=1;render();});if(token!=null)button(t("Save cloud preferences","Bulut tercihlerini kaydet"),()->sync(true));break;
            case 7:text(t("Welcome to NightXOS","NightXOS'a hoş geldiniz"),32);text((tr?"Türkçe":"English")+" • "+(theme==1?"Sapphire":"Liquid Glass"),18);text(t("Ready to personalize your launcher.","Ana ekranınızı kişiselleştirmeye hazırsınız."),18);break;
        }
        button(step==7?t("Finish","Bitir"):t("Continue","Devam"),()->{
            if(!NightSetupPolicy.canNavigate(busy,restoring))return;if(step<7){step++;render();return;}
            boolean saved=getSharedPreferences("Home",MODE_PRIVATE).edit().putInt("wall",theme==1?0xff254e9a:0xff8678c9).commit();
            if(saved)saved=prefs.edit().remove("pending_step").putBoolean("completed",true).putBoolean("turkish",tr).putInt("theme",theme).commit();
            if(saved){setResult(RESULT_OK);finish();}else Toast.makeText(this,t("Could not save setup","Kurulum kaydedilemedi"),Toast.LENGTH_LONG).show();
        });
        if(step>0)button(t("Back","Geri"),()->{if(NightSetupPolicy.canNavigate(busy,restoring)){step--;render();}});
    }
}
