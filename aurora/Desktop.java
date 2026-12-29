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
    TextView island;
    final Handler main=new Handler(Looper.getMainLooper());
    boolean expanded;
    int lastVolume=-1;
    long volumeUntil;
    final Runnable refresh=new Runnable(){
        public void run(){
            if(island!=null){
                BatteryManager bm=getSystemService(BatteryManager.class);
                AudioManager audio=getSystemService(AudioManager.class);
                int battery=bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                String power=(bm.isCharging()?"↯ ":"")+(battery>=0&&battery<=100?battery+"%":"—");
                int volume=audio.getStreamVolume(AudioManager.STREAM_MUSIC);
                if(lastVolume>=0&&volume!=lastVolume)volumeUntil=SystemClock.uptimeMillis()+2500;
                lastVolume=volume;
                String media=audio.isMusicActive()?"♫ ":"";
                String value=SystemClock.uptimeMillis()<volumeUntil?"Ses "+volume:
                    (expanded?"♫  "+volume+"   ·   "+power:media+power);
                if(!value.contentEquals(island.getText())){
                    island.setText(value);island.setTextColor(bm.isCharging()?0xff83f9bf:-1);
                    island.setScaleX(.8f);island.setScaleY(.85f);
                    island.animate().scaleX(1).scaleY(1).setDuration(330)
                        .setInterpolator(new android.view.animation.OvershootInterpolator()).start();
                }
            }
            main.postDelayed(this,1000);
        }
    };
    void preferences(){
        LinearLayout body=window("Ayarlar",510,620);if(body==null)return;
        ScrollView scroll=new ScrollView(this);body.addView(scroll,fill,fill);
        LinearLayout list=row(true);scroll.addView(list);
        list.addView(text("NIGHTXOS   /   Aurora 0.3",18),fill,dp(54));
        option(list,"Masaüstü ve hesap kurulumu",()->{
            prefs.edit().remove("setupStep").apply();
            start(new Intent(this,Setup.class));
        });
        option(list,"Duvar kâğıdını değiştir",this::wallpaper);
        option(list,"Canlı ada   ·   "+(prefs.getBoolean("island",true)?"Açık":"Kapalı"),()->{
            prefs.edit().putBoolean("island",!prefs.getBoolean("island",true)).apply();render();preferences();
        });
        option(list,"Kablosuz ağlar",()->settings(Settings.ACTION_WIFI_SETTINGS));
        option(list,"Bluetooth",()->settings(Settings.ACTION_BLUETOOTH_SETTINGS));
        option(list,"Hesaplar",()->settings(Settings.ACTION_SYNC_SETTINGS));
        option(list,"Ekran ve parlaklık",()->settings(Settings.ACTION_DISPLAY_SETTINGS));
        option(list,"Ses ve titreşim",()->settings(Settings.ACTION_SOUND_SETTINGS));
        option(list,"Uygulamalar",()->settings(Settings.ACTION_APPLICATION_SETTINGS));
        option(list,"Depolama",()->settings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS));
        option(list,"Aurora güncellemeleri",this::update);
        option(list,"Sistem paketleri · GitHub",()->start(new Intent(Intent.ACTION_VIEW,
            android.net.Uri.parse("https://github.com/GameXOS/NightXOS/releases"))));
        option(list,"Tüm Android ayarları",()->settings(Settings.ACTION_SETTINGS));
    }
    void option(LinearLayout list,String name,Runnable click){
        TextView item=action(name,click);item.setBackground(glass(0x22c6d8ff,14));
        item.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);item.setPadding(dp(15),0,dp(12),0);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(fill,dp(48));
        lp.setMargins(dp(5),dp(3),dp(5),dp(3));list.addView(item,lp);
    }
    LinearLayout dock;
    final ArrayList<View> panels=new ArrayList<>();
    int cascade;
    GridView shortcuts;
    int panelCount(){return panels.size();}
    void close(View card){
        if(!panels.remove(card))return;
        if(card.findFocus()!=null)getSystemService(InputMethodManager.class).hideSoftInputFromWindow(card.getWindowToken(),0);
        card.animate().cancel();
        card.animate().scaleX(.92f).scaleY(.92f).alpha(0).translationY(dp(16)).setDuration(165)
            .withEndAction(()->surface.removeView(card)).start();
    }
    void closeAll(){for(View v:new ArrayList<>(panels))close(v);}
    void front(View v){panels.remove(v);panels.add(v);v.bringToFront();}
    void interactive(View v){
        v.setFocusable(true);
        v.setPointerIcon(PointerIcon.getSystemIcon(this,PointerIcon.TYPE_HAND));
        v.setOnHoverListener((item,event)->{
            if(event.getActionMasked()==MotionEvent.ACTION_HOVER_ENTER)
                item.animate().scaleX(1.08f).scaleY(1.08f).translationY(-dp(2)).setDuration(120).start();
            if(event.getActionMasked()==MotionEvent.ACTION_HOVER_EXIT)
                item.animate().scaleX(1).scaleY(1).translationY(0).setDuration(140).start();
            return false;
        });
        v.setOnTouchListener((item,event)->{
            boolean pressed=event.getActionMasked()==MotionEvent.ACTION_DOWN;
            if(event.getActionMasked()!=MotionEvent.ACTION_MOVE)
                item.animate().scaleX(pressed?.91f:1).scaleY(pressed?.91f:1).setDuration(115).start();
            return false;
        });
    }
    void notice(String msg){Toast.makeText(this,msg,Toast.LENGTH_LONG).show();}
    void cast(){
        LinearLayout body=window("Ekran",410,320);
        if(body==null)return;
        ScrollView scroll=new ScrollView(this);body.addView(scroll,fill,fill);
        LinearLayout l=row(true);scroll.addView(l);
        l.addView(action("TV ve kablosuz yansıtma",()->{
            Intent i=new Intent(Settings.ACTION_CAST_SETTINGS);
            if(i.resolveActivity(pm)!=null)start(i);else settings(Settings.ACTION_DISPLAY_SETTINGS);
        }),fill,dp(52));
        l.addView(action("Ekran ayarları",()->settings(Settings.ACTION_DISPLAY_SETTINGS)),fill,dp(50));
        android.hardware.display.DisplayManager m=getSystemService(android.hardware.display.DisplayManager.class);
        Display[] screens=m.getDisplays(android.hardware.display.DisplayManager.DISPLAY_CATEGORY_PRESENTATION);
        if(screens.length==0)l.addView(text("Bağlı sunum ekranı yok",14),fill,dp(46));
        for(Display d:screens)l.addView(action("Aurora · "+d.getName(),()->{
            try{
                ActivityOptions opts=ActivityOptions.makeBasic().setLaunchDisplayId(d.getDisplayId());
                startActivity(new Intent(this,Monitor.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_MULTIPLE_TASK),opts.toBundle());
            }catch(RuntimeException e){notice("Bu ekranda ayrı masaüstü desteklenmiyor");}
        }),fill,dp(52));
    }
    public static class Monitor extends Desktop {}
    void update(){
        TextView status=text("Sürüm denetleniyor…",14);
        LinearLayout body=window("Güncelleme",420,220);
        if(body==null)return;
        body.addView(status,fill,dp(54));
        String base="https://raw.githubusercontent.com/GameXOS/NightXOS/nightxos-oneos/aurora/";
        new Thread(()->{
            try{
                java.net.HttpURLConnection c=(java.net.HttpURLConnection)new java.net.URL(base+"version.txt").openConnection();
                c.setUseCaches(false);c.setConnectTimeout(7000);c.setReadTimeout(7000);
                int latest;
                try(java.io.BufferedReader in=new java.io.BufferedReader(new java.io.InputStreamReader(c.getInputStream()))){
                    latest=Integer.parseInt(in.readLine().trim());
                }finally{c.disconnect();}
                long installed=pm.getPackageInfo(getPackageName(),0).getLongVersionCode();
                runOnUiThread(()->{
                    status.setText(latest>installed?"Yeni Aurora sürümü · "+latest:"Aurora güncel · "+installed);
                    if(latest>installed)body.addView(action("APK indir",()->start(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(base+"Aurora.apk")))),fill,dp(48));
                });
            }catch(Exception e){runOnUiThread(()->status.setText("Sürüm denetlenemedi"));}
        }).start();
    }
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
        try{startActivity(i);closeAll();}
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
    void launch(ResolveInfo r){launch(r,dock);}
    void launch(ResolveInfo r,View origin){
        Intent i=Intent.makeMainActivity(ComponentName.unflattenFromString(key(r)));
        if(r.activityInfo.packageName.equals("com.android.settings")){preferences();return;}
        ActivityOptions opts=ActivityOptions.makeScaleUpAnimation(origin,0,0,Math.max(1,origin.getWidth()),Math.max(1,origin.getHeight()));
        if(width>=dp(720)&&pm.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)
                &&prefs.getBoolean("freeform",true)){
            int offset=dp(22)*(cascade++%5);
            opts.setLaunchBounds(new Rect(dp(26)+offset,dp(46)+offset,width*2/3+offset,height*2/3+offset));
        }
        try{
            if(surface.getDisplay()!=null)opts.setLaunchDisplayId(surface.getDisplay().getDisplayId());
            startActivity(i,opts.toBundle());closeAll();
        }catch(RuntimeException e){start(i);}
    }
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
        if(b==null&&getClass()==Desktop.class&&!prefs.getBoolean("setupDone",false))
            startActivity(new Intent(this,Setup.class));
    }
    protected void onResume(){
        super.onResume();
        apps=new ArrayList<>(pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0));
        apps.removeIf(r->getPackageName().equals(r.activityInfo.packageName));
        apps.sort(new ResolveInfo.DisplayNameComparator(pm));render();main.post(refresh);
    }
    protected void onPause(){main.removeCallbacks(refresh);super.onPause();}
    protected void onNewIntent(Intent i){super.onNewIntent(i);closeAll();}
    TextView action(String title,Runnable task){
        TextView t=text(title,14);t.setOnClickListener(v->task.run());interactive(t);return t;
    }
    void render(){
        if(width<=0||height<=0||apps==null)return;
        panels.clear();surface.removeAllViews();
        surface.setOnClickListener(v->closeAll());
        surface.setOnLongClickListener(v->{wallpaper();return true;});
        LinearLayout bar=row(false);bar.setBackgroundColor(0x55101b3c);
        TextView brand=action("◒  Aurora",this::controls);brand.setTypeface(Typeface.DEFAULT_BOLD);
        bar.addView(brand,dp(92),fill);
        if(width>=dp(375))bar.addView(action("Dosya",this::files),dp(62),fill);
        if(width>=dp(510))bar.addView(action("Görünüm",this::wallpaper),dp(90),fill);
        if(width>=dp(745))bar.addView(action("Uygulamalar",this::drawer),dp(104),fill);
        LinearLayout middle=row(false);
        bar.addView(middle,new LinearLayout.LayoutParams(0,fill,1));
        island=null;
        if(prefs.getBoolean("island",true)){
            island=action("●",()->{
                if(middle.getWidth()<dp(145)){controls();return;}
                expanded=!expanded;island.setText("");
                android.transition.TransitionManager.beginDelayedTransition(middle);
                island.getLayoutParams().width=dp(expanded?140:82);island.requestLayout();
                main.removeCallbacks(refresh);main.post(refresh);
            });
            island.setOnLongClickListener(v->{preferences();return true;});
            island.setBackground(glass(0xf5070812,20));island.setTextSize(13);
            middle.addView(island,dp(expanded?140:82),dp(33));
            main.removeCallbacks(refresh);main.post(refresh);
        }
        TextView search=action("⌕",this::drawer);search.setTextSize(26);search.setContentDescription("Ara");
        bar.addView(search,dp(44),fill);
        TextView cast=action("▣",this::cast);cast.setContentDescription("TV ve monitör");cast.setTextSize(21);
        cast.setBackground(glass(0x32b3e9ff,14));bar.addView(cast,dp(42),dp(34));
        TextView cc=action("☷",this::controls);cc.setTextSize(23);cc.setContentDescription("Kontroller");
        cc.setBackground(glass(0x2affffff,14));bar.addView(cc,dp(44),dp(34));
        if(width>dp(620)){
            TextClock date=new TextClock(this);date.setFormat12Hour("EEE d MMM");date.setFormat24Hour("EEE d MMM");
            date.setGravity(Gravity.CENTER);date.setTextColor(-1);bar.addView(date,dp(112),fill);
        }
        place(bar,fill,dp(42),Gravity.TOP,0,0);
        boolean wide=width>=dp(670);
        int top=height>dp(380)?dp(195):dp(52);
        int available=height-top-dp(96);
        if(wide){top=dp(54);available=height-top-dp(94);}
        if(available>=dp(76)){
            shortcuts=new GridView(this);
            int space=width-(wide?dp(218):dp(24));
            int rows=Math.max(1,available/dp(82));
            int cols=Math.max(1,Math.min(space/dp(80),(apps.size()+rows-1)/rows));
            cols=Math.max(cols,Math.min(space/dp(100),wide?6:3));
            shortcuts.setNumColumns(cols);
            shortcuts.setVerticalSpacing(dp(2));
            shortcuts.setAdapter(new BaseAdapter(){
                public int getCount(){return apps.size();}
                public ResolveInfo getItem(int i){return apps.get(i);}
                public long getItemId(int i){return i;}
                public View getView(int i,View old,ViewGroup parent){
                    ResolveInfo r=getItem(i);
                    TextView t=text(label(r),12);t.setTextColor(-1);
                    t.setShadowLayer(dp(4),0,dp(1),0xff151736);
                    Drawable icon=r.loadIcon(pm);
                    icon.setBounds(0,0,dp(43),dp(43));t.setCompoundDrawables(null,icon,null,null);
                    t.setCompoundDrawablePadding(dp(4));t.setPadding(dp(3),dp(6),dp(3),dp(7));
                    t.setBackground(glass(0x1c27274c,16));interactive(t);t.setFocusable(false);
                    return t;
                }
            });
            shortcuts.setOnItemClickListener((p,v,i,id)->launch(apps.get(i),v));
            shortcuts.setOnItemLongClickListener((p,v,i,id)->{toggle(apps.get(i));return true;});
            FrameLayout.LayoutParams gridPos=new FrameLayout.LayoutParams(space,available,Gravity.RIGHT|Gravity.TOP);
            gridPos.rightMargin=dp(12);gridPos.topMargin=top;surface.addView(shortcuts,gridPos);
        }
        if((wide||height>dp(380))&&width>dp(265)){
            LinearLayout card=row(true);card.setBackground(glass(0x48232250,24));card.setElevation(dp(3));
            TextClock time=new TextClock(this);time.setFormat12Hour("h:mm a");time.setFormat24Hour("HH:mm");
            time.setTextSize(43);time.setTypeface(Typeface.create("sans-serif-light",0));time.setTextColor(-1);
            time.setGravity(Gravity.CENTER);card.addView(time,fill,wrap);
            TextClock day=new TextClock(this);day.setFormat12Hour("d MMMM · EEEE");day.setFormat24Hour("d MMMM · EEEE");
            day.setTextColor(0xfffbecff);day.setTextSize(13);day.setGravity(Gravity.CENTER);card.addView(day,fill,wrap);
            card.setOnClickListener(v->start(new Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS)));
            place(card,dp(172),dp(115),Gravity.TOP|Gravity.LEFT,dp(18),dp(64));
            if(!wide)shortcut("Dosyalar",this::files,64);
            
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
        l.addView(text(label,12),fill,dp(26));interactive(l);l.setOnClickListener(v->task.run());
        place(l,dp(92),dp(80),Gravity.TOP|Gravity.RIGHT,dp(5),dp(top));
    }
    void buildDock(){
        dock.removeAllViews();int size=Math.min(dp(56),Math.max(dp(37),(width-dp(30))/6));
        int capacity=Math.max(0,Math.min(10,(width-dp(30))/size-2));
        dock.setPadding(dp(8),0,dp(8),0);
        for(int i=0;i<2;i++){
            Symbol s=new Symbol(i==0);s.setContentDescription(i==0?"Dosyalar":"Uygulamalar");
            interactive(s);s.setOnClickListener(v->{if(s.folder)files();else drawer();});
            FrameLayout holder=new FrameLayout(this);holder.addView(s,new FrameLayout.LayoutParams(size-dp(10),size-dp(10),Gravity.CENTER));
            dock.addView(holder,size,size);
        }
        View line=new View(this);line.setBackgroundColor(0x78ffffff);dock.addView(line,dp(1),dp(34));
        for(String k:pinned()){
            if(capacity--<=0)break;
            ResolveInfo r=apps.stream().filter(x->key(x).equals(k)).findFirst().get();
            ImageView item=new ImageView(this);item.setImageDrawable(r.loadIcon(pm));item.setContentDescription(label(r));
            int pad=dp(4);item.setPadding(pad,pad,pad,pad);interactive(item);item.setOnClickListener(v->launch(r,v));
            item.setOnLongClickListener(v->{toggle(r);return true;});dock.addView(item,size,size);
        }
    }
    void wallpaper(){prefs.edit().putBoolean("cool",!prefs.getBoolean("cool",false)).apply();root.getChildAt(0).invalidate();}
    LinearLayout window(String title,int maxW,int maxH){
        for(View existing:panels)if(title.equals(existing.getTag())){close(existing);return null;}
        if(width<dp(620))closeAll();
        LinearLayout body=row(true);body.setGravity(Gravity.TOP);
        body.setTag(title);body.setClickable(true);
        GradientDrawable pane=glass(0xe2262645,24);
        pane.setColors(new int[]{0xeb434a70,0xe823203c});body.setBackground(pane);body.setElevation(dp(20));body.setPadding(dp(12),dp(8),dp(12),dp(12));
        LinearLayout header=row(false);
        for(int color:new int[]{0xffff655e,0xffffc046,0xff48d47c}){
            TextView dot=text("●",16);dot.setTextColor(color);
            dot.setOnClickListener(v->{
                if(color==0xff48d47c){
                    FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)body.getLayoutParams();
                    boolean full=lp.width==width;
                    lp.width=full?Math.min(width-dp(18),dp(maxW)):width;
                    lp.height=full?Math.min(height-dp(18),dp(maxH)):height;
                    body.setX(0);body.setY(0);body.setLayoutParams(lp);
                }else close(body);
            });
            header.addView(dot,dp(28),dp(40));
        }
        TextView handle=text(title,16);
        header.addView(handle,new LinearLayout.LayoutParams(0,dp(42),1));
        handle.setOnTouchListener(new View.OnTouchListener(){
            float dx,dy;
            public boolean onTouch(View v,MotionEvent e){
                if(e.getActionMasked()==MotionEvent.ACTION_DOWN){
                    front(body);dx=body.getX()-e.getRawX();dy=body.getY()-e.getRawY();
                }else if(e.getActionMasked()==MotionEvent.ACTION_MOVE){
                    body.setX(Math.max(0,Math.min(width-body.getWidth(),e.getRawX()+dx)));
                    body.setY(Math.max(0,Math.min(height-body.getHeight(),e.getRawY()+dy)));
                }
                return true;
            }
        });
        header.addView(action("Kapat",()->close(body)),dp(60),dp(42));
        body.addView(header,fill,dp(42));
        int w=Math.min(width-dp(18),dp(maxW)),h=Math.min(height-dp(18),dp(maxH));
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(w,h,Gravity.LEFT|Gravity.TOP);
        lp.leftMargin=width>=dp(620)&&title.equals("Denetim")?width-w-dp(12):(width-w)/2;
        lp.topMargin=Math.min((height-h)/2,dp(54+18*panelCount()));
        surface.addView(body,lp);panels.add(body);
        body.setScaleX(.88f);body.setScaleY(.88f);body.setAlpha(0f);body.setTranslationY(-dp(12));
        body.animate().scaleX(1).scaleY(1).translationY(0).alpha(1).setDuration(240)
            .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
        return body;
    }
    void drawer(){
        LinearLayout body=window("Uygulamalar",790,620);if(body==null)return;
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
        grid.setAdapter(adapter);grid.setOnItemClickListener((p,v,i,id)->launch(shown.get(i),v));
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
        LinearLayout body=window("Denetim",420,520);if(body==null)return;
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
            for(Window w:new Window[]{getWindow()}){
                WindowManager.LayoutParams p=w.getAttributes();p.screenBrightness=Math.max(.03f,v/100f);w.setAttributes(p);
            }
        });
        option(l,"NIGHTXOS Ayarları",this::preferences);
        l.addView(action("Duvar kâğıdını değiştir",()->{wallpaper();close(body);}),fill,dp(48));
        l.addView(action("TV / Monitör",this::cast),fill,dp(48));
        l.addView(action("Aurora güncellemeleri",this::update),fill,dp(48));
        if(pm.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)){
            Switch free=new Switch(this);free.setText("Pencereli açılış iste");free.setTextColor(-1);
            free.setChecked(prefs.getBoolean("freeform",true));
            free.setOnCheckedChangeListener((v,on)->prefs.edit().putBoolean("freeform",on).apply());
            l.addView(free,fill,dp(50));
        }else l.addView(text("Serbest pencere modu sistemde kapalı",14),fill,dp(40));
        l.addView(action("Varsayılan ana ekranı seç",()->settings(Settings.ACTION_HOME_SETTINGS)),fill,dp(48));
    }
    public void onBackPressed(){if(!panels.isEmpty())close(panels.get(panelCount()-1));else super.onBackPressed();}
    public boolean dispatchKeyEvent(KeyEvent e){
        if(e.getAction()==KeyEvent.ACTION_DOWN&&e.getRepeatCount()==0){
            if(e.getKeyCode()==KeyEvent.KEYCODE_ESCAPE){closeAll();return true;}
            if(e.isCtrlPressed()&&e.getKeyCode()==KeyEvent.KEYCODE_COMMA){preferences();return true;}
            if(e.isCtrlPressed()&&e.getKeyCode()==KeyEvent.KEYCODE_M){cast();return true;}
            if(e.isCtrlPressed()&&e.getKeyCode()==KeyEvent.KEYCODE_K){controls();return true;}
        }
        if(e.getAction()==KeyEvent.ACTION_DOWN&&e.isCtrlPressed()&&e.getKeyCode()==KeyEvent.KEYCODE_SPACE){drawer();return true;}
        return super.dispatchKeyEvent(e);
    }
}
