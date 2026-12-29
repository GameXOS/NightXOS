package org.nightxos.aurora;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class Setup extends Activity {
    SharedPreferences prefs;
    int step;
    FrameLayout canvas;
    String[] titles={"Hoş geldin","Bağlantını kur","Tarzını seç","Hesabını ekle","Masaüstün hazır"};
    String[] notes={"Birkaç adımda sana uygun bir masaüstü hazırlayalım.",
        "Wi-Fi ayarlarını açabilir veya çevrimdışı devam edebilirsin.",
        "Renkleri ve masaüstündeki canlı durum göstergesini seç.",
        "Hesap ekleme Android ayarlarında yapılır. Aurora parolanı görmez. Bu adım isteğe bağlıdır.",
        "Uygulamaları dock’a sabitlemek için simgelerine basılı tut. Denetimler için Ctrl + K kullan."};
    int dp(int n){return Math.round(getResources().getDisplayMetrics().density*n);}
    GradientDrawable bg(int c,int r){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(r));return g;}
    TextView label(String msg,int size,int color){
        TextView v=new TextView(this);v.setText(msg);v.setTextColor(color);v.setTextSize(size);
        v.setGravity(Gravity.CENTER);v.setPadding(dp(8),dp(7),dp(8),dp(7));return v;
    }
    void button(LinearLayout parent,String msg,boolean primary,Runnable click){
        TextView v=label(msg,15,primary?-1:0xff253a61);v.setFocusable(true);
        v.setBackground(bg(primary?0xff2856c9:0xffe6edff,14));
        v.setOnClickListener(x->click.run());
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(dp(4),dp(5),dp(4),dp(5));v.setMinHeight(dp(48));parent.addView(v,lp);
    }
    void system(String action){
        try{startActivity(new Intent(action));}catch(RuntimeException e){Toast.makeText(this,"Bu sistemde kullanılamıyor",Toast.LENGTH_SHORT).show();}
    }
    public void onCreate(Bundle b){
        super.onCreate(b);prefs=getSharedPreferences("desktop",0);
        step=prefs.getInt("setupStep",0);
        canvas=new FrameLayout(this);
        canvas.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
        setContentView(canvas);showStep();
    }
    void showStep(){
        canvas.removeAllViews();
        boolean cool=prefs.getBoolean("cool",false);
        canvas.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,cool?
            new int[]{0xffd5fbff,0xff87d7e5,0xff526bad}:new int[]{0xffdcefff,0xffbac2ff,0xffffc5cc}));
        ScrollView scroll=new ScrollView(this);
        int width=Math.min(dp(570),getResources().getDisplayMetrics().widthPixels-dp(32));
        canvas.addView(scroll,new FrameLayout.LayoutParams(width,-2,Gravity.CENTER));
        LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);card.setPadding(dp(22),dp(25),dp(22),dp(25));
        card.setBackground(bg(0xf5ffffff,30));scroll.addView(card);
        ImageView logo=new ImageView(this);logo.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
        card.addView(logo,dp(68),dp(68));
        card.addView(label("N I G H T X O S     /     "+(step+1)+"  ·  5",12,0xff4966ae));
        TextView title=label(titles[step],28,0xff142855);title.setTypeface(Typeface.DEFAULT_BOLD);card.addView(title);
        card.addView(label(notes[step],16,0xff516381));
        if(step==1)button(card,"Wi-Fi ağları",false,()->system(Settings.ACTION_WIFI_SETTINGS));
        if(step==2){
            button(card,cool?"Okyanus  ✓   ·   Gün batımına geç":"Gün batımı  ✓   ·   Okyanusa geç",false,()->{
                prefs.edit().putBoolean("cool",!cool).apply();showStep();
            });
            Switch sw=new Switch(this);sw.setText("Canlı ada");sw.setTextColor(0xff234578);
            sw.setChecked(prefs.getBoolean("island",true));sw.setOnCheckedChangeListener((v,a)->prefs.edit().putBoolean("island",a).apply());
            card.addView(sw,-1,dp(50));
        }
        if(step==3)button(card,"Android’de hesap ekle",false,()->system(Settings.ACTION_ADD_ACCOUNT));
        if(step==4)card.addView(label((cool?"Okyanus":"Gün batımı")+"   ·   Canlı ada "+(prefs.getBoolean("island",true)?"açık":"kapalı"),14,0xff354c85));
        button(card,step==4?"Masaüstünü aç":"Devam",true,()->{
            if(step==4){done();return;}
            prefs.edit().putInt("setupStep",++step).apply();showStep();
        });
        if(step>0)button(card,"Geri",false,this::back);
        if(step<4)button(card,"Kurulumu atla",false,this::done);
        card.setAlpha(0);card.setTranslationY(dp(20));card.animate().translationY(0).alpha(1).setDuration(280).start();
    }
    void back(){if(step>0){prefs.edit().putInt("setupStep",--step).apply();showStep();}else done();}
    public void onBackPressed(){back();}
    void done(){prefs.edit().putBoolean("setupDone",true).remove("setupStep").apply();finish();}
}
