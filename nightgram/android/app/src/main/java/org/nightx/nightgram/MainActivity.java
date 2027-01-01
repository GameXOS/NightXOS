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
 private LinearLayout root, tasks, chatRows;
 private ScrollView chatScroll;
 private Button connect;
 private EditText search;
 private TelegramSession session;
 private TextView heading, body, brand;
 private Button importTheme, resetTheme;
 private int color(String key,int fallback){return getPreferences(0).getInt("theme."+key,fallback);}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==43){if(session!=null)session.attachmentResult(result==RESULT_OK?data:null);return;}if(request!=42||result!=RESULT_OK||data==null||data.getData()==null)return;try(java.io.InputStream in=getContentResolver().openInputStream(data.getData())){if(in==null)throw new java.io.IOException("Cannot read theme");java.util.Map<String,Integer> colors=Attheme.read(in);android.content.SharedPreferences.Editor e=getPreferences(0).edit();for(String k:Attheme.KEYS)e.remove("theme."+k);for(java.util.Map.Entry<String,Integer> entry:colors.entrySet())e.putInt("theme."+entry.getKey(),entry.getValue());e.apply();render();Toast.makeText(this,"Theme applied",Toast.LENGTH_SHORT).show();}catch(java.io.IOException|SecurityException ex){Toast.makeText(this,"Theme could not be imported",Toast.LENGTH_SHORT).show();}}
 private boolean sapphire;
 private int selected;
 private final String[] labels={"Chats","Calls","Contacts","Settings","Cloud"};
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 @Override public void onCreate(Bundle state){
 super.onCreate(state);
 getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
 sapphire=getPreferences(0).getBoolean("sapphire",false);
 selected=state==null?0:state.getInt("page",0);
 root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
 root.setPadding(dp(16),dp(12),dp(16),dp(12));
 root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(dp(16)+i.getSystemWindowInsetLeft(),dp(12)+i.getSystemWindowInsetTop(),dp(16)+i.getSystemWindowInsetRight(),dp(12)+i.getSystemWindowInsetBottom());return i;});
 brand=new TextView(this);brand.setText("NIGHTGRAM");brand.setTextSize(25);brand.setTextColor(Color.WHITE);brand.setTypeface(null,Typeface.BOLD);root.addView(brand);
 heading=new TextView(this);heading.setTextSize(22);heading.setTextColor(Color.WHITE);heading.setPadding(0,dp(24),0,dp(12));root.addView(heading);
 body=new TextView(this);body.setTextColor(Color.LTGRAY);body.setTextSize(16);root.addView(body,new LinearLayout.LayoutParams(-1,-2));
 search=new EditText(this);search.setSingleLine(true);search.setHint("Search loaded chats");search.setSaveEnabled(false);root.addView(search);search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){if(session!=null)session.search(s.toString());}public void afterTextChanged(android.text.Editable e){}});
 chatScroll=new ScrollView(this);chatRows=new LinearLayout(this);chatRows.setOrientation(LinearLayout.VERTICAL);chatScroll.addView(chatRows);root.addView(chatScroll,new LinearLayout.LayoutParams(-1,0,1));
 importTheme=new Button(this);importTheme.setText("Import .attheme");root.addView(importTheme);importTheme.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);try{startActivityForResult(i,42);}catch(android.content.ActivityNotFoundException e){Toast.makeText(this,"No file picker available",Toast.LENGTH_SHORT).show();}});
 resetTheme=new Button(this);resetTheme.setText("Reset imported theme");root.addView(resetTheme);resetTheme.setOnClickListener(v->{android.content.SharedPreferences.Editor e=getPreferences(0).edit();for(String k:Attheme.KEYS)e.remove("theme."+k);e.apply();render();});
 connect=new Button(this);connect.setText("Connect Telegram");root.addView(connect);connect.setOnClickListener(v->{if(session==null)session=new TelegramSession(this,body,chatRows,connect);session.search(search.getText().toString());session.start();if(selected==2)session.showContacts();else if(selected==1)session.showCalls();});
 tasks=new LinearLayout(this);tasks.setGravity(Gravity.CENTER);root.addView(tasks,new LinearLayout.LayoutParams(-1,-2));
 setContentView(root);render();
 }
 @Override protected void onSaveInstanceState(Bundle b){b.putInt("page",selected);super.onSaveInstanceState(b);}
 private void render(){
 root.setBackgroundColor(color("windowBackgroundWhite",Color.parseColor(sapphire?"#101C36":"#111111")));
 brand.setTextColor(color("actionBarDefaultTitle",Color.WHITE));brand.setBackgroundColor(color("actionBarDefault",Color.TRANSPARENT));heading.setTextColor(color("windowBackgroundWhiteBlackText",Color.WHITE));body.setTextColor(color("windowBackgroundWhiteGrayText",Color.LTGRAY));importTheme.setVisibility(selected==3?android.view.View.VISIBLE:android.view.View.GONE);resetTheme.setVisibility(selected==3?android.view.View.VISIBLE:android.view.View.GONE);
 heading.setText(labels[selected]);search.setVisibility(selected==0?android.view.View.VISIBLE:android.view.View.GONE);search.setTextColor(body.getCurrentTextColor());search.setHintTextColor(body.getCurrentTextColor());
 connect.setVisibility((selected==0||selected==1||selected==2)?android.view.View.VISIBLE:android.view.View.GONE);
 String[] details={"Telegram transport is not connected yet. No conversations have been loaded.","Connect Telegram to view call history. New calls require the native media engine.","Contacts will appear after authenticated Telegram synchronization.","Tap here to switch between Sapphire and monochrome.","Tap here to open NightX Cloud in your browser. Telegram and Cloud accounts remain separate."};
 body.setText(details[selected]);chatRows.removeAllViews();if(session!=null){session.setVisible(selected==0);if(selected==2)session.showContacts();else if(selected==1)session.showCalls();}body.setOnClickListener(null);body.setClickable(false);
 if(selected==3)body.setOnClickListener(v->{sapphire=!sapphire;getPreferences(0).edit().putBoolean("sapphire",sapphire).apply();render();});
 if(selected==4)body.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://gamexos.github.io/NightXOS/")));}catch(android.content.ActivityNotFoundException e){Toast.makeText(this,"No browser available",Toast.LENGTH_SHORT).show();}});
 tasks.removeAllViews();
 for(int n=0;n<labels.length;n++){final int page=n;TextView b=new TextView(this);b.setText(new String[]{"◉","☎","♙","⚙","☁"}[n]+"\n"+labels[n]);b.setTextSize(12);b.setGravity(Gravity.CENTER);b.setTextColor(color(n==selected?"chats_actionIcon":"chats_menuItemText",Color.WHITE));b.setContentDescription(labels[n]);b.setSelected(n==selected);GradientDrawable bg=new GradientDrawable();bg.setCornerRadius(dp(18));bg.setColor(color(n==selected?"chats_actionBackground":"chats_menuBackground",Color.parseColor(n==selected?(sapphire?"#3858A8":"#444444"):"#242424")));b.setBackground(bg);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(52),1);p.setMargins(dp(2),0,dp(2),0);tasks.addView(b,p);b.setOnClickListener(v->{selected=page;render();});}
 }
}
