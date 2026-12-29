package org.nightx.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import android.text.*;
import java.util.*;

public class NightDesktop extends Activity {
    private final ArrayList<ResolveInfo> apps = new ArrayList<>();
    private GridLayout grid;
    private String t(String en,String tr){return Locale.getDefault().getLanguage().equals("tr")?tr:en;}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(1); root.setBackgroundColor(0xff101c36);
        EditText search=new EditText(this);
        search.setSingleLine(true);search.setHint(t("Search desktop apps","Masaüstü uygulamalarını ara"));
        root.addView(search);
        ScrollView scroll=new ScrollView(this);
        grid=new GridLayout(this);grid.setColumnCount(5);grid.setPadding(dp(8),dp(8),dp(8),dp(8));
        scroll.addView(grid);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setBackgroundColor(0xff233454);
        Button start=new Button(this);start.setText(t("Apps","Uygulamalar"));start.setOnClickListener(v->{search.requestFocus();((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(search,0);});bar.addView(start);
        Button settings=new Button(this);settings.setText(t("Settings","Ayarlar"));settings.setOnClickListener(v->launch(new Intent(android.provider.Settings.ACTION_SETTINGS)));bar.addView(settings);
        TextClock clock=new TextClock(this);clock.setTextColor(Color.WHITE);clock.setGravity(Gravity.CENTER);bar.addView(clock,new LinearLayout.LayoutParams(0,-2,1));
        Button exit=new Button(this);exit.setText(t("Exit desktop","Masaüstünden çık"));exit.setOnClickListener(v->finish());bar.addView(exit);
        root.addView(bar);setContentView(root);
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int b,int c){render(s.toString());}
            public void afterTextChanged(Editable e){}
        });
        apps.addAll(getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0));
        apps.sort(new ResolveInfo.DisplayNameComparator(getPackageManager()));
        render("");
    }
    private void render(String term){
        grid.removeAllViews();
        String q=term.toLowerCase(Locale.ROOT);
        for(ResolveInfo r:apps){
            if(r.activityInfo.packageName.equals(getPackageName()))continue;
            String label=String.valueOf(r.loadLabel(getPackageManager()));
            if(!label.toLowerCase(Locale.ROOT).contains(q))continue;
            Button tile=new Button(this);tile.setText(label);tile.setAllCaps(false);tile.setMaxLines(2);
            android.graphics.drawable.Drawable icon=r.loadIcon(getPackageManager());
            icon.setBounds(0,0,dp(36),dp(36));tile.setCompoundDrawables(null,icon,null,null);
            GridLayout.LayoutParams p=new GridLayout.LayoutParams();p.width=dp(110);p.height=dp(90);grid.addView(tile,p);
            tile.setOnClickListener(v->launch(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setClassName(r.activityInfo.packageName,r.activityInfo.name)));
        }
    }
    private void launch(Intent i){try{startActivity(i);}catch(RuntimeException e){Toast.makeText(this,t("App unavailable","Uygulama kullanılamıyor"),0).show();}}
}
