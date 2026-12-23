package org.nightx.nightgram;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;

public final class MainActivity extends Activity {
 private LinearLayout root, tasks;
 private TextView heading, body;
 private boolean sapphire;
 private int selected;
 private final String[] labels={"Chats","Calls","Contacts","Settings","Cloud"};
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 @Override public void onCreate(Bundle state){
 super.onCreate(state);
 sapphire=getPreferences(0).getBoolean("sapphire",false);
 selected=state==null?0:state.getInt("page",0);
 root=new LinearLayout(this);root.setOrientation(1);
 root.setPadding(dp(16),dp(12),dp(16),dp(12));
 root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(dp(16)+i.getSystemWindowInsetLeft(),dp(12)+i.getSystemWindowInsetTop(),dp(16)+i.getSystemWindowInsetRight(),dp(12)+i.getSystemWindowInsetBottom());return i;});
 TextView brand=new TextView(this);brand.setText("NIGHTGRAM");brand.setTextSize(25);brand.setTextColor(Color.WHITE);brand.setTypeface(null,Typeface.BOLD);root.addView(brand);
 heading=new TextView(this);heading.setTextSize(22);heading.setTextColor(Color.WHITE);heading.setPadding(0,dp(24),0,dp(12));root.addView(heading);
 body=new TextView(this);body.setTextColor(Color.LTGRAY);body.setTextSize(16);root.addView(body,new LinearLayout.LayoutParams(-1,0,1));
 tasks=new LinearLayout(this);tasks.setGravity(Gravity.CENTER);root.addView(tasks,new LinearLayout.LayoutParams(-1,-2));
 setContentView(root);render();
 }
 @Override protected void onSaveInstanceState(Bundle b){b.putInt("page",selected);super.onSaveInstanceState(b);}
 private void render(){
 root.setBackgroundColor(Color.parseColor(sapphire?"#101C36":"#111111"));
 heading.setText(labels[selected]);
 String[] details={"Telegram transport is not connected yet. No conversations have been loaded.","Calling requires the Telegram transport integration.","Contacts will appear after authenticated Telegram synchronization.","Tap here to switch between Sapphire and monochrome.","Tap here to open NightX Cloud in your browser. Telegram and Cloud accounts remain separate."};
 body.setText(details[selected]);body.setOnClickListener(null);body.setClickable(false);
 if(selected==3)body.setOnClickListener(v->{sapphire=!sapphire;getPreferences(0).edit().putBoolean("sapphire",sapphire).apply();render();});
 if(selected==4)body.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://gamexos.github.io/NightXOS/")));}catch(android.content.ActivityNotFoundException e){Toast.makeText(this,"No browser available",Toast.LENGTH_SHORT).show();}});
 tasks.removeAllViews();
 for(int n=0;n<labels.length;n++){final int page=n;TextView b=new TextView(this);b.setText(labels[n]);b.setTextSize(12);b.setGravity(Gravity.CENTER);b.setTextColor(Color.WHITE);b.setContentDescription(labels[n]);b.setSelected(n==selected);GradientDrawable bg=new GradientDrawable();bg.setCornerRadius(dp(18));bg.setColor(Color.parseColor(n==selected?(sapphire?"#3858A8":"#444444"):"#242424"));b.setBackground(bg);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(52),1);p.setMargins(dp(2),0,dp(2),0);tasks.addView(b,p);b.setOnClickListener(v->{selected=page;render();});}
 }
}
