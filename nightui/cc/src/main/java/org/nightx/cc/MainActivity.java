package org.nightx.cc;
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
 private SeekBar volume;
 private TextView volumeLabel;
 private AudioManager audio;
 private boolean tr=java.util.Locale.getDefault().getLanguage().equals("tr");
 private String t(String en,String tur){return tr?tur:en;}
 private final int[] backgrounds={0xff17152b,0xff071e30,0xff301a30,0xff000000};
 private final int[] accents={0xffb5a1ff,0xff80d9ff,0xffffa5cf,0xffdddddd};
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private GradientDrawable shape(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(22));return d;}
 private TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.WHITE);t.setPadding(dp(8),dp(8),dp(8),dp(8));return t;}
 private void button(String s,Runnable action){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackground(shape(0xff34314d));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(54));p.topMargin=dp(8);body.addView(b,p);b.setOnClickListener(v->action.run());}
 private void open(String action){try{startActivity(new Intent(action));}catch(Exception e){Toast.makeText(this,"Settings unavailable",Toast.LENGTH_SHORT).show();}}
 @Override public void onCreate(Bundle state){super.onCreate(state);theme=Math.max(0,Math.min(backgrounds.length-1,getPreferences(Context.MODE_PRIVATE).getInt("theme",0)));audio=(AudioManager)getSystemService(Context.AUDIO_SERVICE);render();}
 private void render(){ScrollView scroll=new ScrollView(this);body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(20),dp(36),dp(20),dp(32));body.setBackgroundColor(backgrounds[theme]);scroll.setFillViewport(true);scroll.addView(body);setContentView(scroll);
 TextView title=text("Night CC",32);title.setTypeface(Typeface.DEFAULT,Typeface.BOLD);body.addView(title);
 body.addView(text("Control Center • Android shortcuts",15));
 TextClock clock=new TextClock(this);clock.setTextSize(44);clock.setTextColor(accents[theme]);clock.setFormat24Hour("HH:mm");clock.setFormat12Hour("h:mm a");clock.setGravity(Gravity.CENTER);body.addView(clock);
 button("Wi-Fi / Internet",()->open(Settings.ACTION_WIFI_SETTINGS));
 button("Bluetooth",()->open(Settings.ACTION_BLUETOOTH_SETTINGS));
 button("Airplane mode",()->open(Settings.ACTION_AIRPLANE_MODE_SETTINGS));
 button("Sound settings",()->open(Settings.ACTION_SOUND_SETTINGS));
 button("Display settings",()->open(Settings.ACTION_DISPLAY_SETTINGS));
 button("Battery settings",()->open(Settings.ACTION_BATTERY_SAVER_SETTINGS));
 body.addView(text("Preview brightness • this app only",16));
 SeekBar brightness=new SeekBar(this);brightness.setMax(100);float current=getWindow().getAttributes().screenBrightness;brightness.setProgress(current<0?100:Math.round(current*100));brightness.setProgressTintList(ColorStateList.valueOf(accents[theme]));body.addView(brightness);
 brightness.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar b){} public void onStopTrackingTouch(SeekBar b){} public void onProgressChanged(SeekBar b,int p,boolean user){if(user){WindowManager.LayoutParams w=getWindow().getAttributes();w.screenBrightness=Math.max(.1f,p/100f);getWindow().setAttributes(w);}}});
 addVolume();
 button("System volume controls",()->{AudioManager a=(AudioManager)getSystemService(Context.AUDIO_SERVICE);if(a!=null)a.adjustVolume(AudioManager.ADJUST_SAME,AudioManager.FLAG_SHOW_UI);});
 button("Cycle panel theme",()->{theme=(theme+1)%backgrounds.length;getPreferences(Context.MODE_PRIVATE).edit().putInt("theme",theme).apply();render();});
 body.addView(text("NightXOS • Control Center Preview",13));}
 private void addVolume(){if(audio==null)return;volumeLabel=text(t("Media volume","Medya sesi"),16);body.addView(volumeLabel);volume=new SeekBar(this);volume.setMax(audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));volume.setProgressTintList(ColorStateList.valueOf(accents[theme]));body.addView(volume);syncVolume();volume.setEnabled(!audio.isVolumeFixed());volume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar b){} public void onStopTrackingTouch(SeekBar b){syncVolume();} public void onProgressChanged(SeekBar b,int p,boolean user){if(user){try{audio.setStreamVolume(AudioManager.STREAM_MUSIC,p,0);}catch(SecurityException e){Toast.makeText(MainActivity.this,t("Volume unavailable","Ses ayarı kullanılamıyor"),Toast.LENGTH_SHORT).show();}syncVolume();}}});}
 private void syncVolume(){if(audio==null||volume==null||volumeLabel==null)return;int value=audio.getStreamVolume(AudioManager.STREAM_MUSIC);volume.setProgress(value);volumeLabel.setText(t("Media volume","Medya sesi")+" • "+value+" / "+volume.getMax());}
 @Override protected void onResume(){super.onResume();syncVolume();}
}
