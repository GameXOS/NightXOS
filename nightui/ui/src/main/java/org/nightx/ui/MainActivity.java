package org.nightx.ui;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.*;
import android.media.AudioManager;

public class MainActivity extends Activity {
 private LinearLayout body;
 private int theme;
 private final int[] backgrounds={0xff17152b,0xff071e30,0xff301a30,0xff000000};
 private final int[] accents={0xffb5a1ff,0xff80d9ff,0xffffa5cf,0xffdddddd};
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private GradientDrawable shape(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(22));return d;}
 private TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.WHITE);t.setPadding(dp(8),dp(8),dp(8),dp(8));return t;}
 private void button(String s,Runnable action){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackground(shape(0xff34314d));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(54));p.topMargin=dp(8);body.addView(b,p);b.setOnClickListener(v->action.run());}
 private void open(String action){try{startActivity(new Intent(action));}catch(Exception e){Toast.makeText(this,"Settings unavailable",Toast.LENGTH_SHORT).show();}}
 @Override public void onCreate(Bundle state){super.onCreate(state);theme=getPreferences(Context.MODE_PRIVATE).getInt("theme",0);render();}
 private void render(){ScrollView scroll=new ScrollView(this);body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(20),dp(36),dp(20),dp(32));body.setBackgroundColor(backgrounds[theme]);scroll.setFillViewport(true);scroll.addView(body);setContentView(scroll);
 TextView title=text("Night UI",32);title.setTypeface(Typeface.DEFAULT,Typeface.BOLD);body.addView(title);
 body.addView(text("Personalization • local interface preview",15));
 body.addView(text("Appearance",20));
 for(int i=0;i<backgrounds.length;i++){final int choice=i;button(new String[]{"Midnight Violet","Ocean Glass","Rose Night","AMOLED Black"}[i],()->{theme=choice;getPreferences(Context.MODE_PRIVATE).edit().putInt("theme",theme).apply();render();});}
 TextView sample=text("Night Design • Aa",28);sample.setTextColor(accents[theme]);sample.setBackground(shape(0xff34314d));body.addView(sample);
 button("Android wallpaper settings",()->open(Settings.ACTION_WALLPAPER_SETTINGS));
 button("Android display settings",()->open(Settings.ACTION_DISPLAY_SETTINGS));
 button("Accessibility settings",()->open(Settings.ACTION_ACCESSIBILITY_SETTINGS));
 
 body.addView(text("NightXOS • Developer Preview 0.1",13));}
}
