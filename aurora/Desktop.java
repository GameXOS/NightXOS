package org.nightxos.aurora;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.AudioManager;
import android.os.*;
import android.provider.Settings;
import android.text.*;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.*;

public class Desktop extends Activity {
    FrameLayout root, surface;
    LinearLayout dock;
    Dialog dialog;
    SharedPreferences prefs;
    List<ResolveInfo> apps;
    PackageManager pm;
    int width, height;
    int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    int wrap=-2, fill=-1;
    GradientDrawable glass(int tint,int radius){
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(tint);bg.setCornerRadius(dp(radius));bg.setStroke(1,0x65ffffff);return bg;
    }
    TextView text(String title,int size){
        TextView t=new TextView(this);
        t.setGravity(Gravity.CENTER);t.setText(title);t.setTextSize(size);
        t.setTextColor(Color.WHITE);t.setSingleLine();t.setEllipsize(TextUtils.TruncateAt.END);
        t.setShadowLayer(dp(3),0,dp(1),0x66000000);return t;
    }
    LinearLayout row(boolean vertical){
        LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER);
        if(vertical)l.setOrientation(LinearLayout.VERTICAL);return l;
    }
    void place(View v,int w,int h,int gravity,int x,int y){
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(w,h,gravity);
        p.setMargins(x,y,x,y);surface.addView(v,p);
    }
    void start(Intent i){
        try{startActivity(i);if(dialog!=null)dialog.dismiss();}
        catch(RuntimeException e){Toast.makeText(this,"Uygulama açılamadı",Toast.LENGTH_SHORT).show();}
    }
    void settings(String action){start(new Intent(action));}
    String key(ResolveInfo r){return new ComponentName(r.activityInfo.packageName,r.activityInfo.name).flattenToString();}
    String label(ResolveInfo r){return r.loadLabel(pm).toString();}
    ResolveInfo find(String keywords){
        for(String k:keywords.split(","))for(ResolveInfo r:apps)
            if(r.activityInfo.packageName.toLowerCase(Locale.ROOT).contains(k))return r;
        return null;
    }
    void files(){
        ResolveInfo r=find("documentsui,filemanager,filesbygoogle,myfiles");
        if(r!=null)launch(r);else start(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE));
    }
    void launch(ResolveInfo r){start(Intent.makeMainActivity(ComponentName.unflattenFromString(key(r))));}
    List<String> pinned(){
        List<String> list=new ArrayList<>();
        if(!prefs.contains("pins")){
            for(String q:new String[]{"chrome,browser,firefox","gallery,photos","camera","vending","settings","telegram,messaging","calculator"}){
                ResolveInfo r=find(q);if(r!=null&&!list.contains(key(r)))list.add(key(r));
            }
        }else for(String s:prefs.getString("pins","").split(";"))if(!s.isEmpty())list.add(s);
        list.removeIf(k->apps.stream().noneMatch(r->key(r).equals(k)));
        return list;
    }
    void toggle(ResolveInfo r){
        List<String> pins=pinned();
        boolean remove=pins.remove(key(r));
        if(!remove)pins.add(0,key(r));
        prefs.edit().putString("pins",String.join(";",pins)).apply();
        buildDock();
        Toast.makeText(this,label(r)+(remove?" dock’tan kaldırıldı":" dock’a eklendi"),Toast.LENGTH_SHORT).show();
    }
    class Sky extends View{
        Sky(){super(Desktop.this);}
        protected void onDraw(Canvas c){
            int w=getWidth(),h=getHeight();
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            boolean cool=prefs.getBoolean("cool",false);
            c.scale(w/1000f,h/1000f);
            p.setShader(new LinearGradient(0,0,660,960,cool?
                new int[]{0xff081d42,0xff0079a9,0xff8dece2}:new int[]{0xff212263,0xff9066c9,0xffffab98},null,Shader.TileMode.CLAMP));
            c.drawRect(0,0,1000,1000,p);
            p.setShader(new RadialGradient(820,404,540,cool?0xffbdfff2:0xffffe4b5,0x00ffcabe,Shader.TileMode.CLAMP));
            c.drawCircle(820,404,540,p);
            int[] colors=cool?new int[]{0xffcbfff7,0xff20c2da,0xff1556a4,0xff113879,0xff071838}:
                new int[]{0xffffdabe,0xffff7898,0xffaf51af,0xff513ba4,0xff181754};
            for(int i=0;i<4;i++){
                Path path=new Path();path.moveTo(0,365+142*i);
                path.cubicTo(370,765+65*i,600,120+225*i,1000,368+93*i);
                path.lineTo(1000,1000);path.lineTo(0,1000);path.close();
                p.setShader(new LinearGradient(280,360+123*i,500,590+112*i,colors[i],colors[i+1],Shader.TileMode.CLAMP));
                c.drawPath(path,p);
            }
        }
    }
    public void onCreate(Bundle b){
        super.onCreate(b);pm=getPackageManager();prefs=getSharedPreferences("desktop",0);
        root=new FrameLayout(this);root.addView(new Sky(),fill,fill);
        surface=new FrameLayout(this);root.addView(surface,fill,fill);
        root.setOnApplyWindowInsetsListener((v,i)->{
            FrameLayout.LayoutParams f=(FrameLayout.LayoutParams)surface.getLayoutParams();
            f.setMargins(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            surface.setLayoutParams(f);return i;});
        surface.addOnLayoutChangeListener((v,l,t,r,bt,ol,ot,or,ob)->{
            if(width!=r-l||height!=bt-t){width=r-l;height=bt-t;render();}
        });
        setContentView(root);
    }
    protected void onResume(){
        super.onResume();
        apps=new ArrayList<>(pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0));
        apps.removeIf(r->getPackageName().equals(r.activityInfo.packageName));
        apps.sort(new ResolveInfo.DisplayNameComparator(pm));render();
    }
    protected void onNewIntent(Intent i){super.onNewIntent(i);if(dialog!=null)dialog.dismiss();}
    TextView action(String title,Runnable task){
        TextView t=text(title,14);t.setOnClickListener(v->task.run());t.setFocusable(true);return t;
    }
    void render(){
        if(width<=0||height<=0||apps==null)return;
        surface.removeAllViews();
        surface.setOnLongClickListener(v->{wallpaper();return true;});
        LinearLayout bar=row(false);bar.setBackgroundColor(0x55101b3c);
        TextView brand=action("◒  Aurora",this::controls);brand.setTypeface(Typeface.DEFAULT_BOLD);
        bar.addView(brand,dp(92),fill);
        bar.addView(action("Dosya",this::files),dp(62),fill);
        if(width>=dp(470))bar.addView(action("Görünüm",this::wallpaper),dp(90),fill);
        if(width>=dp(610))bar.addView(action("Uygulamalar",this::drawer),dp(104),fill);
        bar.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));
        TextView search=action("⌕",this::drawer);search.setTextSize(26);search.setContentDescription("Ara");
        bar.addView(search,dp(44),fill);
        TextView cc=action("☷",this::controls);cc.setTextSize(23);cc.setContentDescription("Kontroller");
        bar.addView(cc,dp(44),fill);
        if(width>dp(540)){
            TextClock date=new TextClock(this);date.setFormat12Hour("EEE d MMM");date.setFormat24Hour("EEE d MMM");
            date.setGravity(Gravity.CENTER);date.setTextColor(-1);bar.addView(date,dp(112),fill);
        }
        place(bar,fill,dp(42),Gravity.TOP,0,0);
        if(height>dp(286)&&width>dp(265)){
            LinearLayout card=row(true);card.setBackground(glass(0x48232250,24));card.setElevation(dp(3));
            TextClock time=new TextClock(this);time.setFormat12Hour("h:mm a");time.setFormat24Hour("HH:mm");
            time.setTextSize(43);time.setTypeface(Typeface.create("sans-serif-light",0));time.setTextColor(-1);
            time.setGravity(Gravity.CENTER);card.addView(time,fill,wrap);
            TextClock day=new TextClock(this);day.setFormat12Hour("d MMMM · EEEE");day.setFormat24Hour("d MMMM · EEEE");
            day.setTextColor(0xfffbecff);day.setTextSize(13);day.setGravity(Gravity.CENTER);card.addView(day,fill,wrap);
            card.setOnClickListener(v->start(new Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS)));
            place(card,dp(172),dp(115),Gravity.TOP|Gravity.LEFT,dp(18),dp(64));
            shortcut("Dosyalar",this::files,64);
            if(height>dp(358))shortcut("Uygulamalar",this::drawer,161);
        }
        dock=row(false);dock.setBackground(glass(0x68e7ecff,26));dock.setElevation(dp(9));
        place(dock,wrap,dp(64),Gravity.CENTER_HORIZONTAL|Gravity.BOTTOM,0,dp(12));buildDock();
    }
    class Symbol extends View{
        boolean folder;
        Symbol(boolean f){super(Desktop.this);folder=f;}
        protected void onDraw(Canvas c){
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);c.scale(getWidth()/48f,getHeight()/48f);
            if(folder){
                p.setColor(0xff4097ee);c.drawRoundRect(1,6,23,26,4,4,p);c.drawRoundRect(1,10,47,42,5,5,p);
                p.setColor(0xffdffaff);c.drawRoundRect(4,13,44,36,3,3,p);
                p.setShader(new LinearGradient(0,16,0,43,0xff8deaff,0xff37a5f5,Shader.TileMode.CLAMP));
                c.drawRoundRect(0,16,48,43,5,5,p);
            }else{
                p.setColor(0xffeef2ff);c.drawRoundRect(1,1,47,47,12,12,p);
                int[] colors={0xff238bff,0xffec5b8f,0xff8c66ed,0xff19bfaa,0xffffaa42,0xff3775dd};
                for(int j=0;j<9;j++){int x=7+j%3*12,y=7+j/3*12;p.setColor(colors[j%6]);c.drawRoundRect(x,y,x+10,y+10,3,3,p);}
            }
        }
    }
    void shortcut(String label,Runnable task,int top){
        LinearLayout l=row(true);l.addView(new Symbol(label.equals("Dosyalar")),dp(48),dp(48));
        l.addView(text(label,12),fill,dp(26));l.setOnClickListener(v->task.run());
        place(l,dp(92),dp(80),Gravity.TOP|Gravity.RIGHT,dp(5),dp(top));
    }
    void buildDock(){
        dock.removeAllViews();int size=Math.min(dp(56),Math.max(dp(37),(width-dp(30))/6));
        int capacity=Math.max(0,Math.min(10,(width-dp(30))/size-2));
        dock.setPadding(dp(8),0,dp(8),0);
        for(int i=0;i<2;i++){
            Symbol s=new Symbol(i==0);s.setContentDescription(i==0?"Dosyalar":"Uygulamalar");
            s.setOnClickListener(v->{if(s.folder)files();else drawer();});
            FrameLayout holder=new FrameLayout(this);holder.addView(s,new FrameLayout.LayoutParams(size-dp(10),size-dp(10),Gravity.CENTER));
            dock.addView(holder,size,size);
        }
        View line=new View(this);line.setBackgroundColor(0x78ffffff);dock.addView(line,dp(1),dp(34));
        for(String k:pinned()){
            if(capacity--<=0)break;
            ResolveInfo r=apps.stream().filter(x->key(x).equals(k)).findFirst().get();
            ImageView item=new ImageView(this);item.setImageDrawable(r.loadIcon(pm));item.setContentDescription(label(r));
            int pad=dp(4);item.setPadding(pad,pad,pad,pad);item.setOnClickListener(v->launch(r));
            item.setOnLongClickListener(v->{toggle(r);return true;});dock.addView(item,size,size);
        }
    }
    void wallpaper(){prefs.edit().putBoolean("cool",!prefs.getBoolean("cool",false)).apply();root.getChildAt(0).invalidate();}
    LinearLayout window(String title,int maxW,int maxH){
        if(dialog!=null)dialog.dismiss();
        dialog=new Dialog(this);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout body=row(true);body.setGravity(Gravity.TOP);
        body.setBackground(glass(0xf2262645,24));body.setPadding(dp(12),dp(8),dp(12),dp(12));
        LinearLayout header=row(false);
        for(int color:new int[]{0xffff655e,0xffffc046,0xff48d47c}){
            TextView dot=text("●",16);dot.setTextColor(color);
            dot.setOnClickListener(v->{
                if(color==0xff48d47c)dialog.getWindow().setLayout(width,height);
                else dialog.dismiss();
            });
            header.addView(dot,dp(28),dp(40));
        }
        header.addView(text(title,16),new LinearLayout.LayoutParams(0,dp(42),1));
        header.addView(action("Kapat",()->dialog.dismiss()),dp(60),dp(42));
        body.addView(header,fill,dp(42));
        dialog.setContentView(body);dialog.setCanceledOnTouchOutside(true);
        Window w=dialog.getWindow();w.setBackgroundDrawable(new ColorDrawable(0));w.setDimAmount(.32f);
        w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.show();w.setLayout(Math.min(width-dp(18),dp(maxW)),Math.min(height-dp(18),dp(maxH)));
        return body;
    }
    void drawer(){
        LinearLayout body=window("Uygulamalar",790,620);
        EditText query=new EditText(this);query.setHint("Uygulama ara");query.setSingleLine();
        query.setHintTextColor(0xffbabbd5);query.setTextColor(-1);query.setTextSize(16);
        query.setBackground(glass(0x26ffffff,14));query.setPadding(dp(14),0,dp(14),0);
        body.addView(query,fill,dp(44));
        body.addView(text("Dock’a eklemek veya çıkarmak için basılı tut",12),fill,dp(30));
        GridView grid=new GridView(this);grid.setNumColumns(GridView.AUTO_FIT);grid.setColumnWidth(dp(90));
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);grid.setVerticalSpacing(dp(4));
        List<ResolveInfo> shown=new ArrayList<>(apps);
        BaseAdapter adapter=new BaseAdapter(){
            public int getCount(){return shown.size();}
            public ResolveInfo getItem(int i){return shown.get(i);}
            public long getItemId(int i){return i;}
            public View getView(int i,View old,ViewGroup parent){
                ResolveInfo r=getItem(i);TextView t=text(label(r),12);
                Drawable icon=r.loadIcon(pm);icon.setBounds(0,0,dp(47),dp(47));
                t.setCompoundDrawables(null,icon,null,null);t.setCompoundDrawablePadding(dp(6));
                t.setPadding(dp(3),dp(9),dp(3),dp(9));return t;
            }
        };
        grid.setAdapter(adapter);grid.setOnItemClickListener((p,v,i,id)->launch(shown.get(i)));
        grid.setOnItemLongClickListener((p,v,i,id)->{toggle(shown.get(i));return true;});
        body.addView(grid,new LinearLayout.LayoutParams(fill,0,1));
        query.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){}
            public void afterTextChanged(Editable s){
                shown.clear();String q=s.toString().trim().toLowerCase();
                for(ResolveInfo r:apps)if(label(r).toLowerCase().contains(q))shown.add(r);
                adapter.notifyDataSetChanged();
            }
        });
        query.setOnEditorActionListener((v,a,e)->{if(!shown.isEmpty())launch(shown.get(0));return true;});
    }
    void slider(LinearLayout l,String name,int max,int value,java.util.function.IntConsumer change){
        l.addView(text(name,14),fill,dp(30));
        SeekBar b=new SeekBar(this);b.setMax(max);b.setProgress(value);
        b.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int v,boolean user){if(user)change.accept(v);}
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){}
        });
        l.addView(b,fill,dp(40));
    }
    void controls(){
        LinearLayout body=window("Denetim",420,378);
        ScrollView scroll=new ScrollView(this);body.addView(scroll,fill,fill);
        LinearLayout l=row(true);scroll.addView(l);
        LinearLayout pair=row(false);l.addView(pair,fill,dp(58));
        for(String title:new String[]{"Wi-Fi","Bluetooth"}){
            TextView item=action(title,()->settings(title.equals("Wi-Fi")?Settings.Panel.ACTION_INTERNET_CONNECTIVITY:Settings.ACTION_BLUETOOTH_SETTINGS));
            item.setBackground(glass(0xaa4a64ae,18));
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(48),1);p.setMargins(dp(3),0,dp(3),0);
            pair.addView(item,p);
        }
        AudioManager a=getSystemService(AudioManager.class);
        slider(l,"Medya sesi",a.getStreamMaxVolume(3),a.getStreamVolume(3),v->a.setStreamVolume(3,v,0));
        float light=getWindow().getAttributes().screenBrightness;
        slider(l,"Masaüstü parlaklığı",100,light<0?Settings.System.getInt(getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,128)*100/255:Math.round(light*100),v->{
            for(Window w:new Window[]{getWindow(),dialog.getWindow()}){
                WindowManager.LayoutParams p=w.getAttributes();p.screenBrightness=Math.max(.03f,v/100f);w.setAttributes(p);
            }
        });
        l.addView(action("Duvar kâğıdını değiştir",()->{wallpaper();dialog.dismiss();}),fill,dp(48));
        l.addView(action("Varsayılan ana ekranı seç",()->settings(Settings.ACTION_HOME_SETTINGS)),fill,dp(48));
    }
    public boolean dispatchKeyEvent(KeyEvent e){
        if(e.getAction()==KeyEvent.ACTION_DOWN&&e.isCtrlPressed()&&e.getKeyCode()==KeyEvent.KEYCODE_SPACE){drawer();return true;}
        return super.dispatchKeyEvent(e);
    }
}
