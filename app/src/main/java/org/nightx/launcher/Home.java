package org.nightx.launcher;
import android.app.*; import android.os.*; import android.content.*; import android.content.pm.*; import android.graphics.Color; import android.graphics.drawable.GradientDrawable; import android.view.*; import android.widget.*; import android.text.*; import java.util.*;
public class Home extends Activity {
 LinearLayout root; GridLayout grid; boolean drawer=false; boolean editMode=false; int columns=4; ArrayList<ResolveInfo> apps=new ArrayList<>(); float startY,startX; int page=0; android.appwidget.AppWidgetHost widgetHost; android.appwidget.AppWidgetManager widgetManager; boolean tr=Locale.getDefault().getLanguage().equals("tr"); String t(String en,String tur){return tr?tur:en;}
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 GradientDrawable glass(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.WHITE);t.setGravity(Gravity.CENTER);return t;}
 public void onCreate(Bundle b){super.onCreate(b);widgetHost=new android.appwidget.AppWidgetHost(this,1024);widgetManager=android.appwidget.AppWidgetManager.getInstance(this);columns=Math.max(4,Math.min(5,getPreferences(0).getInt("columns",4))); home();if(!getSharedPreferences("NightSetup",MODE_PRIVATE).getBoolean("completed",false))startActivityForResult(new Intent(this,NightSetupActivity.class),950);}
 final android.util.LruCache<String,android.graphics.drawable.Drawable.ConstantState> iconCache=new android.util.LruCache<>(96);
 android.graphics.drawable.Drawable appIcon(ResolveInfo a){String key=component(a);android.graphics.drawable.Drawable.ConstantState state=iconCache.get(key);if(state!=null)return state.newDrawable(getResources()).mutate();android.graphics.drawable.Drawable icon=a.loadIcon(getPackageManager());if(icon!=null&&icon.getConstantState()!=null)iconCache.put(key,icon.getConstantState());return icon;}
 final Handler searchHandler=new Handler(Looper.getMainLooper());
 Runnable pendingSearch;
 void cancelSearch(){if(pendingSearch!=null){searchHandler.removeCallbacks(pendingSearch);pendingSearch=null;}}
 @Override public void onTrimMemory(int level){super.onTrimMemory(level);if(level>=android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW)iconCache.evictAll();}
 final Map<String,String> appLabels=new HashMap<>();
 String appLabel(ResolveInfo a){String key=component(a);String name=appLabels.get(key);if(name==null){name=a.loadLabel(getPackageManager()).toString();appLabels.put(key,name);}return name;}
 void load(){appLabels.clear();iconCache.evictAll();apps=new ArrayList<>(getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0));apps.removeIf(a->a.activityInfo.packageName.equals(getPackageName()));apps.sort(Comparator.comparing(a->appLabel(a).toLowerCase(Locale.ROOT)));if(!drawer)applyHomeOrder();}
 void home(){drawer=false;page=0;load();render();} void all(){editMode=false;drawer=true;load();render();}
 void render(){stopJiggle();stopPageSpring();cancelSearch();page=Math.max(-1,Math.min(page,pageCount()));root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(16),dp(24),dp(16),dp(16));root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff183c78,getPreferences(0).getInt("wall",0xff8678c9),0xffe3a5b9,0xff405b9b}));setContentView(root);if(!drawer&&(page==-1||page==pageCount())){renderEdge();return;}TextView title=label(drawer?t("All apps","Tüm uygulamalar"):"NIGHT  /  HOME",14);root.addView(title);if(!drawer){TextView editModeButton=label(editMode?t("Done","Bitti"):t("Edit home","Düzenle"),14);root.addView(editModeButton,new LinearLayout.LayoutParams(-1,dp(40)));editModeButton.setOnClickListener(v->{editMode=!editMode;render();});}if(!drawer)addNightIsland();title.setOnLongClickListener(v->{new AlertDialog.Builder(this).setTitle("Home layout").setItems(new String[]{t("4 columns","4 sütun"),t("5 columns","5 sütun"),t("Wallpaper colors","Duvar kağıdı renkleri"),t("Add widget","Widget ekle"),t("Remove widget","Widget kaldır"),t("Night UI","Night UI"),t("Widget size","Widget boyutu"),t("Icon style","Simge stili"),t("Night Files","Night Dosyalar"),t("Night Gallery","Night Galeri"),t("Night Music","Night Müzik"),t("Night App Center","Night Uygulama Merkezi"),t("Night Game Space","Night Oyun Alanı"),t("Night Desktop","Night Masaüstü"),"Night OTA","NightX Recovery","Night Setup","Night Performance Center"},(d,i)->{if(i==17){NightPerformanceCenter.open(this);return;}if(i==16){startActivityForResult(new Intent(this,NightSetupActivity.class),950);return;}if(i==15){startActivity(new Intent(this,NightRecoveryActivity.class));return;}if(i==14){startActivity(new Intent(this,NightOtaActivity.class));return;}if(i==13){startActivity(new Intent(this,NightDesktop.class));return;}if(i==12){NightGameSpace.open(this);return;}if(i==11){NightAppCenter.open(this);return;}if(i==10){NightMusic.open(this);return;}if(i==9){NightGallery.open(this);return;}if(i==8){NightFiles.open(this);return;}if(i==7){iconStyle();return;}if(i==6){resizeWidget();return;}if(i==5){NightPanel.show(this);return;}if(i==3){pickWidget();return;}if(i==4){removeWidget();return;}if(i==2){wallpaper();return;}columns=i+4;page=0;getPreferences(0).edit().putInt("columns",columns).apply();render();}).show();return true;});if(!drawer&&page==0){TextClock clock=new TextClock(this);clock.setFormat24Hour("HH:mm");clock.setFormat12Hour("h:mm");clock.setTextColor(-1);clock.setTextSize(42);clock.setGravity(Gravity.CENTER);root.addView(clock);TextClock date=new TextClock(this);date.setFormat12Hour("EEEE, d MMMM");date.setFormat24Hour("EEEE, d MMMM");date.setTextColor(0xffddd9f5);date.setGravity(Gravity.CENTER);root.addView(date);showWidget();TextView searchHome=label(t("⌕   Search apps","⌕   Uygulama ara"),15);searchHome.setBackground(glass(0x334f527e,24));LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,dp(44));sp.setMargins(0,dp(14),0,dp(12));root.addView(searchHome,sp);searchHome.setOnClickListener(v->all());}else if(drawer){EditText search=new EditText(this);search.setSingleLine(true);search.setHint(t("Search apps","Uygulama ara"));search.setTextColor(-1);search.setHintTextColor(0xffccccdd);root.addView(search);search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){} public void onTextChanged(CharSequence s,int a,int b,int c){cancelSearch();String query=s.toString();pendingSearch=()->{pendingSearch=null;if(drawer&&!isFinishing())fill(query);};searchHandler.postDelayed(pendingSearch,120);}public void afterTextChanged(Editable e){}});}
 ScrollView scroll=new ScrollView(this);grid=new GridLayout(this);grid.setColumnCount(columns);scroll.addView(grid);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));fill("");if(!drawer){TextView dots=label("‹   "+(page+1)+" / "+pageCount()+"   ›",13);root.addView(dots);dots.setOnClickListener(v->nextPage(1));addDock();}TextView dock=label(drawer?t("⌄  Home","⌄  Ana ekran"):t("⌃  All apps","⌃  Tüm uygulamalar"),14);dock.setBackground(glass(0x553f426e,28));root.addView(dock,new LinearLayout.LayoutParams(-1,dp(40)));dock.setOnClickListener(v->{if(drawer)home();else all();});}
 @Override protected void onDestroy(){stopPageSpring();clearPageVelocity();stopNightMusic();cancelSearch();iconCache.evictAll();super.onDestroy();}
 android.media.MediaPlayer nightMusicPlayer;
 void stopNightMusic(){android.media.MediaPlayer p=nightMusicPlayer;nightMusicPlayer=null;if(p!=null)p.release();}
 void addNightIsland(){
  LinearLayout island=new LinearLayout(this);island.setOrientation(1);island.setGravity(Gravity.CENTER);island.setPadding(dp(16),dp(8),dp(16),dp(8));island.setBackground(glass(0xff090a12,28));
  LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-2,-2);ip.gravity=Gravity.CENTER_HORIZONTAL;ip.setMargins(0,dp(8),0,dp(8));root.addView(island,ip);
  TextView summary=label("",13);island.addView(summary);TextView details=label("",12);details.setVisibility(View.GONE);island.addView(details);
  Runnable refresh=()->{Intent battery=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));int level=battery==null?-1:battery.getIntExtra(BatteryManager.EXTRA_LEVEL,-1);int scale=battery==null?-1:battery.getIntExtra(BatteryManager.EXTRA_SCALE,-1);int status=battery==null?-1:battery.getIntExtra(BatteryManager.EXTRA_STATUS,-1);boolean charging=status==BatteryManager.BATTERY_STATUS_CHARGING||status==BatteryManager.BATTERY_STATUS_FULL;String percent=level>=0&&scale>0?Math.round(100f*level/scale)+"%":"—";summary.setText("NIGHT  •  "+percent+(charging?"  ⚡":""));details.setText(charging?t("Charging","Şarj oluyor"):t("Battery status","Pil durumu"));};
  refresh.run();island.setContentDescription(t("Night Island battery details","Night Island pil ayrıntıları"));island.setOnClickListener(v->{refresh.run();boolean expand=details.getVisibility()!=View.VISIBLE;details.setVisibility(expand?View.VISIBLE:View.GONE);if(expand){details.setAlpha(0f);details.animate().alpha(1f).setDuration(180).start();}});
  island.setOnLongClickListener(v->{try{startActivity(new Intent(android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS));}catch(ActivityNotFoundException e){Toast.makeText(this,t("Settings unavailable","Ayarlar kullanılamıyor"),Toast.LENGTH_SHORT).show();}return true;});
 }
 protected void onStart(){super.onStart();widgetHost.startListening();if(editMode&&!drawer&&page>=0&&page<pageCount())startJiggle(null);}
 protected void onStop(){stopJiggle();stopPageSpring();clearPageVelocity();pagingGesture=false;gridGestureEligible=false;pagingOriginX=0;if(grid!=null)grid.setTranslationX(0f);stopNightMusic();widgetHost.stopListening();super.onStop();}
 void pickWidget(){if(getPreferences(0).getInt("pending_widget",-1)>=0){Toast.makeText(this,t("Widget selection already pending","Widget seçimi zaten bekliyor"),0).show();return;}if(getPreferences(0).getInt("widget",-1)!=-1){Toast.makeText(this,t("Remove current widget first","Önce mevcut widgetı kaldır"),0).show();return;}int id=widgetHost.allocateAppWidgetId();getPreferences(0).edit().putInt("pending_widget",id).apply();Intent pick=new Intent(android.appwidget.AppWidgetManager.ACTION_APPWIDGET_PICK);pick.putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID,id);try{startActivityForResult(pick,101);}catch(ActivityNotFoundException e){widgetHost.deleteAppWidgetId(id);getPreferences(0).edit().remove("pending_widget").apply();Toast.makeText(this,"Widget picker unavailable",0).show();}}
 protected void onActivityResult(int request,int result,Intent data){if(request==950){super.onActivityResult(request,result,data);if(result==RESULT_OK)home();return;}super.onActivityResult(request,result,data);if(request==NightMusic.PICK){NightMusic.result(this,result,data);return;}if(request==NightGallery.PICK){NightGallery.result(this,result,data);return;}if(request==NightFiles.PICK){NightFiles.result(this,result,data);return;}if(request!=101&&request!=102)return;int id=getPreferences(0).getInt("pending_widget",-1);if(id<0)return;if(result!=RESULT_OK){widgetHost.deleteAppWidgetId(id);getPreferences(0).edit().remove("pending_widget").apply();return;}android.appwidget.AppWidgetProviderInfo info=widgetManager.getAppWidgetInfo(id);if(info==null){widgetHost.deleteAppWidgetId(id);getPreferences(0).edit().remove("pending_widget").apply();return;}if(request==101&&info.configure!=null){Intent cfg=new Intent(android.appwidget.AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).setComponent(info.configure).putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID,id);try{startActivityForResult(cfg,102);return;}catch(ActivityNotFoundException e){widgetHost.deleteAppWidgetId(id);getPreferences(0).edit().remove("pending_widget").apply();return;}}getPreferences(0).edit().putInt("widget",id).remove("pending_widget").apply();render();}
 void showWidget(){int id=getPreferences(0).getInt("widget",-1);if(id<0||(page!=0&&page!=-1))return;android.appwidget.AppWidgetProviderInfo info=widgetManager.getAppWidgetInfo(id);if(info==null){widgetHost.deleteAppWidgetId(id);getPreferences(0).edit().remove("widget").apply();return;}android.appwidget.AppWidgetHostView view=widgetHost.createView(this,id,info);int height=Math.max(90,Math.min(220,getPreferences(0).getInt("widget_height",110)));root.addView(view,new LinearLayout.LayoutParams(-1,dp(height)));view.post(()->{if(view.isAttachedToWindow()){int width=Math.round(view.getWidth()/getResources().getDisplayMetrics().density);if(width>0)view.updateAppWidgetSize(null,width,height,width,height);}});}
 void resizeWidget(){if(getPreferences(0).getInt("widget",-1)<0){Toast.makeText(this,t("Add a widget first","Önce widget ekle"),0).show();return;}new AlertDialog.Builder(this).setTitle(t("Widget size","Widget boyutu")).setItems(new String[]{t("Compact","Küçük"),t("Medium","Orta"),t("Large","Büyük")},(d,i)->{getPreferences(0).edit().putInt("widget_height",new int[]{90,150,220}[i]).apply();page=0;render();}).show();}
 void removeWidget(){int id=getPreferences(0).getInt("widget",-1);if(id>=0)widgetHost.deleteAppWidgetId(id);getPreferences(0).edit().remove("widget").apply();render();}
 int pageCount(){return Math.max(1,(apps.size()+1+columns*4-1)/(columns*4));}
 void nextPage(int delta){int max=pageCount();int next=Math.max(-1,Math.min(max,page+delta));if(next==page)return;page=next;render();if(!motionEnabled())return;grid.setTranslationX(dp(delta>0?35:-35));settlePage(grid,0,0,0);}
 void renderEdge(){
  boolean today=page==-1;
  root.addView(label(today?t("Today","Bugün"):t("App Library","Uygulama Arşivi"),26));
  ScrollView scroll=new ScrollView(this);grid=new GridLayout(this);grid.setColumnCount(1);scroll.addView(grid);
  root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  if(today){
   TextClock clock=new TextClock(this);clock.setFormat24Hour("HH:mm");clock.setFormat12Hour("h:mm");clock.setTextColor(-1);clock.setTextSize(48);clock.setGravity(Gravity.CENTER);grid.addView(clock,new ViewGroup.LayoutParams(-1,dp(100)));
   TextClock date=new TextClock(this);date.setFormat24Hour("EEEE, d MMMM");date.setFormat12Hour("EEEE, d MMMM");date.setTextColor(-1);date.setGravity(Gravity.CENTER);grid.addView(date,new ViewGroup.LayoutParams(-1,dp(50)));
   TextView add=label(t("Add widget","Widget ekle"),18);add.setBackground(glass(0x55ffffff,24));grid.addView(add,new ViewGroup.LayoutParams(-1,dp(60)));add.setOnClickListener(v->pickWidget());
   showWidget();
  }else{
   TextView search=label(t("Search apps","Uygulama ara"),18);grid.addView(search,new ViewGroup.LayoutParams(-1,dp(48)));search.setOnClickListener(v->all());
   Map<String,ArrayList<ResolveInfo>> groups=new LinkedHashMap<>();
   for(ResolveInfo a:apps){int cat=Build.VERSION.SDK_INT>=26?a.activityInfo.applicationInfo.category:-1;String name=cat==0?t("Games","Oyunlar"):cat==1?t("Audio","Müzik"):cat==2||cat==3?t("Media","Medya"):cat==4?t("Social","Sosyal"):cat==7?t("Productivity","Üretkenlik"):t("Other","Diğer");groups.computeIfAbsent(name,k->new ArrayList<>()).add(a);}
   for(Map.Entry<String,ArrayList<ResolveInfo>> entry:groups.entrySet()){
    LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(12),dp(8),dp(12),dp(8));card.setBackground(glass(0x55ffffff,24));card.addView(label(entry.getKey(),16));
    LinearLayout icons=new LinearLayout(this);icons.setGravity(Gravity.CENTER);card.addView(icons);
    for(ResolveInfo a:entry.getValue().subList(0,Math.min(4,entry.getValue().size()))){ImageView icon=new ImageView(this);icon.setImageDrawable(appIcon(a));icon.setContentDescription(appLabel(a));icons.addView(icon,new LinearLayout.LayoutParams(0,dp(54),1));icon.setOnClickListener(v->launch(a,icon));icon.setOnLongClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);showAppActions(a);return true;});}
    TextView more=label(t("Open category","Kategoriyi aç"),13);card.addView(more);more.setOnClickListener(v->{String[] names=new String[entry.getValue().size()];for(int i=0;i<names.length;i++)names[i]=appLabel(entry.getValue().get(i));new AlertDialog.Builder(this).setTitle(entry.getKey()).setItems(names,(d,i)->launch(entry.getValue().get(i))).show();});
    GridLayout.LayoutParams lp=new GridLayout.LayoutParams();lp.width=getResources().getDisplayMetrics().widthPixels-dp(32);lp.setMargins(0,dp(5),0,dp(5));grid.addView(card,lp);
   }
  }
  TextView back=label(t("Home","Ana ekran"),16);root.addView(back,new LinearLayout.LayoutParams(-1,dp(48)));back.setOnClickListener(v->home());
 }
 void wallpaper(){new AlertDialog.Builder(this).setTitle(t("Wallpaper colors","Duvar kağıdı renkleri")).setItems(new String[]{"Midnight Purple","Ocean Blue","Forest Green","Graphite","Sapphire","Rose Night","AMOLED Black"},(d,i)->{int[] colors={0xff37205b,0xff124c75,0xff17594b,0xff333740,0xff193d91,0xff75345c,0xff000000};getPreferences(0).edit().putInt("wall",colors[i]).apply();render();}).show();}
 void iconStyle(){new AlertDialog.Builder(this).setTitle(t("Icon style","Simge stili")).setSingleChoiceItems(new String[]{t("Original","Orijinal"),t("Rounded glass","Yuvarlak cam"),t("Circle glass","Dairesel cam")},Math.max(0,Math.min(2,getPreferences(0).getInt("icon_style",0))),(d,i)->{getPreferences(0).edit().putInt("icon_style",i).apply();d.dismiss();render();}).show();}
 void styleIcon(ImageView icon){int style=getPreferences(0).getInt("icon_style",0);if(style!=1&&style!=2)return;GradientDrawable bg=glass(0x664f527e,style==2?32:13);bg.setStroke(dp(1),0x55ffffff);icon.setBackground(bg);icon.setPadding(dp(5),dp(5),dp(5),dp(5));icon.setScaleType(ImageView.ScaleType.FIT_CENTER);}
 void addDock(){LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER);bar.setPadding(dp(8),dp(8),dp(8),dp(8));bar.setBackground(glass(0x66ffffff,32));ArrayList<ResolveInfo> picks=new ArrayList<>();Set<String> pinned=getPreferences(0).getStringSet("dock",Collections.emptySet());for(ResolveInfo a:apps)if(pinned.contains(component(a)))picks.add(a);if(picks.isEmpty()&&!getPreferences(0).contains("dock")){String[] hints={"dialer","contacts","messaging","camera","browser","chrome"};for(String h:hints){for(ResolveInfo a:apps)if(a.activityInfo.packageName.toLowerCase(Locale.ROOT).contains(h)&&!picks.contains(a)){picks.add(a);break;}if(picks.size()==4)break;}}String savedOrder=getPreferences(0).getString("dock_order","");List<String> ordered=Arrays.asList(savedOrder.split("\\|"));picks.sort(Comparator.comparingInt(a->{int i=ordered.indexOf(component(a));return i<0?999:i;}));for(ResolveInfo a:picks){ImageView icon=new ImageView(this);icon.setImageDrawable(appIcon(a));icon.setContentDescription(a.loadLabel(getPackageManager()));icon.setScaleType(ImageView.ScaleType.FIT_CENTER);icon.setPadding(dp(8),dp(4),dp(8),dp(4));bar.addView(icon,new LinearLayout.LayoutParams(0,dp(52),1));icon.setOnClickListener(v->launch(a,icon));icon.setOnLongClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);return v.startDragAndDrop(ClipData.newPlainText("night-dock",component(a)),new View.DragShadowBuilder(v),component(a),0);});icon.setOnDragListener((v,event)->{if(event.getAction()==DragEvent.ACTION_DROP&&event.getLocalState() instanceof String){String source=(String)event.getLocalState();ArrayList<String> order=new ArrayList<>();for(ResolveInfo item:picks)order.add(component(item));int from=order.indexOf(source),to=order.indexOf(component(a));if(from>=0&&to>=0){Collections.swap(order,from,to);getPreferences(0).edit().putString("dock_order",String.join("|",order)).putStringSet("dock",new HashSet<>(order)).apply();render();}}return true;});}TextView edit=label("+",24);bar.addView(edit,new LinearLayout.LayoutParams(dp(40),dp(52)));edit.setContentDescription("Customize dock");edit.setOnClickListener(v->editDock());LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(68));bp.setMargins(0,dp(6),0,dp(8));root.addView(bar,bp);}
 void editDock(){Set<String> chosen=new HashSet<>(getPreferences(0).getStringSet("dock",Collections.emptySet()));Dialog dialog=new Dialog(this);LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(20),dp(20),dp(20),dp(16));panel.setBackground(glass(0xff25233e,30));panel.addView(label(t("Customize dock","Dock düzenle"),22));EditText search=new EditText(this);search.setSingleLine(true);search.setHint(t("Search apps","Uygulama ara"));panel.addView(search);ScrollView scroll=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(1);scroll.addView(list);panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));Runnable refresh=()->{list.removeAllViews();String q=search.getText().toString().toLowerCase(Locale.ROOT);for(ResolveInfo app:apps){String name=app.loadLabel(getPackageManager()).toString();if(!name.toLowerCase(Locale.ROOT).contains(q))continue;LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);ImageView icon=new ImageView(this);icon.setImageDrawable(appIcon(app));row.addView(icon,new LinearLayout.LayoutParams(dp(36),dp(36)));CheckBox check=new CheckBox(this);check.setText(name);check.setTextColor(-1);check.setChecked(chosen.contains(component(app)));row.addView(check,new LinearLayout.LayoutParams(0,dp(52),1));check.setOnCheckedChangeListener((v,on)->{String key=component(app);if(on&&chosen.size()>=4&&!chosen.contains(key)){check.setChecked(false);return;}if(on)chosen.add(key);else chosen.remove(key);});list.addView(row);}};search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){refresh.run();}public void afterTextChanged(Editable e){}});refresh.run();TextView save=label(t("Save","Kaydet"),17);save.setBackground(glass(0xff60549a,24));panel.addView(save,new LinearLayout.LayoutParams(-1,dp(48)));save.setOnClickListener(v->{getPreferences(0).edit().putStringSet("dock",new HashSet<>(chosen)).apply();dialog.dismiss();render();});dialog.setContentView(panel);dialog.show();dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);dialog.getWindow().setLayout((int)(getResources().getDisplayMetrics().widthPixels*.9), (int)(getResources().getDisplayMetrics().heightPixels*.72));}
 String component(ResolveInfo a){return new ComponentName(a.activityInfo.packageName,a.activityInfo.name).flattenToString();}
 Set<String> folder(){return new HashSet<>(getPreferences(0).getStringSet("night_folder",Collections.emptySet()));}
 void toggleFolder(ResolveInfo a){Set<String> f=folder();String key=component(a);boolean added=f.add(key);if(!added)f.remove(key);getPreferences(0).edit().putStringSet("night_folder",f).apply();Toast.makeText(this,added?"Added to Night folder":"Removed from Night folder",Toast.LENGTH_SHORT).show();if(!drawer)fill("");}
 void openFolder(){Set<String> f=folder();ArrayList<ResolveInfo> members=new ArrayList<>();for(ResolveInfo a:apps)if(f.contains(component(a)))members.add(a);String[] names=new String[members.size()];for(int i=0;i<names.length;i++)names[i]=members.get(i).loadLabel(getPackageManager()).toString();AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("Night folder").setNegativeButton("Close",null);if(names.length==0)b.setMessage("Long press an app to add it to this folder.");else b.setItems(names,(d,i)->launch(members.get(i)));b.show();}
 void showAppActions(ResolveInfo app){
  LauncherApps service=(LauncherApps)getSystemService(Context.LAUNCHER_APPS_SERVICE);
  UserHandle user=android.os.Process.myUserHandle();
  ArrayList<ShortcutInfo> shortcuts=new ArrayList<>();
  if(Build.VERSION.SDK_INT>=25&&service!=null){
   try{
    if(service.hasShortcutHostPermission()){
     LauncherApps.ShortcutQuery query=new LauncherApps.ShortcutQuery()
      .setPackage(app.activityInfo.packageName)
      .setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC|LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST|LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED);
     List<ShortcutInfo> found=service.getShortcuts(query,user);
     if(found!=null)for(ShortcutInfo item:found)if(item.isEnabled())shortcuts.add(item);
    }
   }catch(SecurityException|IllegalStateException ignored){}
  }
  ArrayList<String> labels=new ArrayList<>();
  for(ShortcutInfo item:shortcuts)labels.add(item.getShortLabel().toString());
  labels.add(t("Toggle Night folder","Night klasörüne ekle/çıkar"));
  if(!drawer&&page>=0&&page<pageCount())labels.add(t("Edit home","Ana ekranı düzenle"));
  new AlertDialog.Builder(this).setTitle(appLabel(app)).setItems(labels.toArray(new String[0]),(dialog,index)->{
   if(index==shortcuts.size()){toggleFolder(app);return;}
   if(index==shortcuts.size()+1){editMode=true;render();return;}
   try{service.startShortcut(shortcuts.get(index),null,null);}
   catch(ActivityNotFoundException|SecurityException|IllegalStateException e){Toast.makeText(this,t("Shortcut unavailable","Kısayol kullanılamıyor"),Toast.LENGTH_SHORT).show();}
  }).show();
 }
 void launch(ResolveInfo a){launch(a,null);}
 boolean motionEnabled(){return android.animation.ValueAnimator.areAnimatorsEnabled();}
 void launch(ResolveInfo a,View source){
  try{
   Intent intent=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setClassName(a.activityInfo.packageName,a.activityInfo.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
   if(motionEnabled()&&source!=null&&source.isAttachedToWindow()&&source.getWidth()>0&&source.getHeight()>0){
    startActivity(intent,ActivityOptions.makeScaleUpAnimation(source,0,0,source.getWidth(),source.getHeight()).toBundle());
   }else startActivity(intent);
  }catch(ActivityNotFoundException|SecurityException e){Toast.makeText(this,t("App unavailable","Uygulama kullanılamıyor"),Toast.LENGTH_SHORT).show();}
 }
 void fill(String query){stopJiggle();String normalizedQuery=query.toLowerCase(Locale.ROOT);grid.removeAllViews();int count=0;int index=0;if(!drawer&&page==0){LinearLayout folderTile=new LinearLayout(this);folderTile.setOrientation(1);folderTile.setGravity(Gravity.CENTER);LinearLayout preview=new LinearLayout(this);preview.setGravity(Gravity.CENTER);int shown=0;Set<String> members=folder();for(ResolveInfo a:apps){if(members.contains(component(a))&&shown++<3){ImageView mini=new ImageView(this);mini.setImageDrawable(appIcon(a));preview.addView(mini,new LinearLayout.LayoutParams(dp(19),dp(19)));}}if(shown==0)preview.addView(label("▦",20));folderTile.addView(preview);folderTile.addView(label(t("Night folder","Night klasörü"),12));folderTile.setBackground(glass(0x554f527e,20));GridLayout.LayoutParams fp=new GridLayout.LayoutParams();fp.width=(getResources().getDisplayMetrics().widthPixels-dp(32))/columns;fp.height=dp(86);grid.addView(folderTile,fp);folderTile.setOnClickListener(v->openFolder());folderTile.setOnDragListener((v,e)->{if(!(e.getLocalState() instanceof HomeDrag))return false;if(e.getAction()==DragEvent.ACTION_DROP){Set<String> membersNow=folder();membersNow.add(((HomeDrag)e.getLocalState()).key);getPreferences(0).edit().putStringSet("night_folder",membersNow).apply();v.post(()->fill(""));}return true;});count++;}for(ResolveInfo a:apps){String name=appLabel(a);if(!name.toLowerCase(Locale.ROOT).contains(normalizedQuery))continue;if(!drawer&&index++<Math.max(0,page*columns*4-1))continue;if(!drawer&&count>=columns*4)break;count++;LinearLayout tile=new LinearLayout(this);tile.setOrientation(1);tile.setGravity(Gravity.CENTER);ImageView icon=new ImageView(this);icon.setImageDrawable(appIcon(a));styleIcon(icon);tile.addView(icon,new LinearLayout.LayoutParams(dp(58),dp(58)));TextView text=label(name,12);text.setMaxLines(1);tile.addView(text,new LinearLayout.LayoutParams(-1,dp(24)));GridLayout.LayoutParams p=new GridLayout.LayoutParams();p.width=(getResources().getDisplayMetrics().widthPixels-dp(32))/columns;p.height=dp(94);grid.addView(tile,p);if(!drawer)tile.setOnDragListener((v,e)->{if(!(e.getLocalState() instanceof HomeDrag))return false;if(e.getAction()==DragEvent.ACTION_DRAG_ENDED){boolean source=v.getAlpha()<.99f;v.animate().cancel();if(motionEnabled())v.animate().alpha(1f).setDuration(120).start();else v.setAlpha(1f);if(source&&editMode)v.post(()->{if(editMode)render();});return true;}if(e.getAction()==DragEvent.ACTION_DROP){reorderHome(((HomeDrag)e.getLocalState()).key,component(a));v.post(()->fill(""));}return true;});tile.setOnClickListener(v->{if(editMode&&!drawer)return;stopScale(v);v.animate().cancel();v.setScaleX(1f);v.setScaleY(1f);launch(a,icon);});tile.setOnTouchListener((v,event)->{
 int action=event.getActionMasked();
 if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_MOVE){v.setTag(android.R.id.custom,new float[]{event.getX(),event.getY()});}
 if(!motionEnabled()){stopScale(v);v.animate().cancel();v.setScaleX(1f);v.setScaleY(1f);return false;}
 if(action==MotionEvent.ACTION_DOWN){springScale(v,.94f);}
 else if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){springScale(v,1f);}
 return false;
});tile.setOnLongClickListener(v->{
 v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
 stopScale(v);v.animate().cancel();v.setScaleX(1f);v.setScaleY(1f);
 if(drawer||!editMode){gridGestureEligible=false;showAppActions(a);return true;}
 gridGestureEligible=false;
 Object touch=v.getTag(android.R.id.custom);
 float[] point=touch instanceof float[]?(float[])touch:new float[]{v.getWidth()/2f,v.getHeight()/2f};
 boolean started=v.startDragAndDrop(ClipData.newPlainText("night-home",component(a)),new View.DragShadowBuilder(v){
  @Override public void onProvideShadowMetrics(android.graphics.Point size,android.graphics.Point hotspot){
   super.onProvideShadowMetrics(size,hotspot);
   hotspot.set(Math.max(0,Math.min(size.x,Math.round(point[0]))),Math.max(0,Math.min(size.y,Math.round(point[1]))));
  }
 },new HomeDrag(component(a)),0);
 if(started){editMode=true;v.animate().cancel();v.setAlpha(.35f);startJiggle(v);}
 return started;
});}if(editMode&&!drawer)startJiggle(null);}
 // Frame-clock driven, critically damped scale with continuous velocity on retarget.
 final Map<View,ScaleSpring> scaleSprings=new WeakHashMap<>();
 void stopScale(View v){ScaleSpring spring=scaleSprings.remove(v);if(spring!=null)spring.stop();}
 void springScale(View v,float target){
  v.animate().cancel();
  if(!motionEnabled()){stopScale(v);v.setScaleX(1f);v.setScaleY(1f);return;}
  ScaleSpring spring=scaleSprings.get(v);
  if(spring==null){spring=new ScaleSpring(v);scaleSprings.put(v,spring);}
  spring.retarget(target);
 }
 final class ScaleSpring implements Choreographer.FrameCallback {
  final java.lang.ref.WeakReference<View> view;
  float position,velocity,target; long last; boolean running;
  ScaleSpring(View v){view=new java.lang.ref.WeakReference<>(v);position=v.getScaleX();}
  void retarget(float value){target=value;if(!running){running=true;last=0;Choreographer.getInstance().postFrameCallback(this);}}
  void stop(){running=false;Choreographer.getInstance().removeFrameCallback(this);}
  public void doFrame(long now){
   View v=view.get();if(!running||v==null||!v.isAttachedToWindow()){stop();return;}
   if(!motionEnabled()){v.setScaleX(1f);v.setScaleY(1f);stop();scaleSprings.remove(v);return;}
   if(last!=0){
    double dt=Math.min(.05,Math.max(0,(now-last)*1e-9));
    double omega=24, displacement=position-target, b=velocity+omega*displacement, decay=Math.exp(-omega*dt);
    position=(float)(target+(displacement+b*dt)*decay);
    velocity=(float)((velocity-omega*b*dt)*decay);
   }
   last=now;
   if(Math.abs(position-target)<.0005f&&Math.abs(velocity)<.005f){position=target;v.setScaleX(position);v.setScaleY(position);stop();scaleSprings.remove(v);return;}
   v.setScaleX(position);v.setScaleY(position);Choreographer.getInstance().postFrameCallback(this);
  }
 }
 final ArrayList<View> jiggleTiles=new ArrayList<>();
 long jiggleStart;
 final Choreographer.FrameCallback jiggleFrame=new Choreographer.FrameCallback(){
  public void doFrame(long now){
   if(!motionEnabled()||isFinishing()||jiggleTiles.isEmpty()){stopJiggle();return;}
   if(jiggleStart==0)jiggleStart=now;
   double seconds=(now-jiggleStart)*1e-9;
   for(int i=0;i<jiggleTiles.size();i++){
    View tile=jiggleTiles.get(i);
    if(tile.isAttachedToWindow())tile.setRotation((float)(1.6*Math.sin(seconds*18+i*1.7)));
   }
   Choreographer.getInstance().postFrameCallback(this);
  }
 };
 void startJiggle(View source){
  stopJiggle();
  if(!motionEnabled()||drawer||grid==null)return;
  for(int i=0;i<grid.getChildCount();i++){
   View tile=grid.getChildAt(i);
   if(tile!=source&&tile.getTag(android.R.id.custom)!=null)jiggleTiles.add(tile);
   else if(tile!=source&&tile instanceof LinearLayout&&((LinearLayout)tile).getChildCount()>0&&((LinearLayout)tile).getChildAt(0) instanceof ImageView)jiggleTiles.add(tile);
  }
  if(!jiggleTiles.isEmpty())Choreographer.getInstance().postFrameCallback(jiggleFrame);
 }
 void stopJiggle(){
  Choreographer.getInstance().removeFrameCallback(jiggleFrame);
  for(View tile:jiggleTiles)tile.setRotation(0f);
  jiggleTiles.clear();jiggleStart=0;
 }
 static final class HomeDrag {final String key;HomeDrag(String key){this.key=key;}}
 void applyHomeOrder(){
  List<String> order=Arrays.asList(getPreferences(0).getString("home_order","").split("\\|"));
  Map<String,Integer> ranks=new HashMap<>();for(int i=0;i<order.size();i++)ranks.put(order.get(i),i);
  apps.sort(Comparator.comparingInt(a->ranks.getOrDefault(component(a),Integer.MAX_VALUE)));
 }
 void reorderHome(String source,String target){
  if(source.equals(target))return;
  int from=-1,to=-1;for(int i=0;i<apps.size();i++){String key=component(apps.get(i));if(key.equals(source))from=i;if(key.equals(target))to=i;}
  if(from<0||to<0)return;
  apps.add(to,apps.remove(from));ArrayList<String> order=new ArrayList<>();for(ResolveInfo a:apps)order.add(component(a));
  getPreferences(0).edit().putString("home_order",String.join("|",order)).apply();
 }
 PageSpring pageSpring;
 void stopPageSpring(){if(pageSpring!=null){Choreographer.getInstance().removeFrameCallback(pageSpring);pageSpring=null;}}
 void settlePage(GridLayout view,float target,float velocity,int delta){
  stopPageSpring();
  if(!motionEnabled()){view.setTranslationX(target);if(delta!=0)nextPage(delta);return;}
  pageSpring=new PageSpring(view,target,velocity,delta);
  Choreographer.getInstance().postFrameCallback(pageSpring);
 }
 final class PageSpring implements Choreographer.FrameCallback {
  final GridLayout view; final float target; final int delta;
  double position,velocity; long last;
  PageSpring(GridLayout v,float t,float speed,int d){view=v;target=t;delta=d;position=v.getTranslationX();velocity=speed;}
  public void doFrame(long now){
   if(pageSpring!=this)return;
   if(grid!=view||!view.isAttachedToWindow()||isFinishing()){stopPageSpring();return;}
   if(last!=0){
    double dt=Math.min(.05,Math.max(0,(now-last)*1e-9)),omega=18;
    double x=position-target,b=velocity+omega*x,decay=Math.exp(-omega*dt);
    position=target+(x+b*dt)*decay;velocity=(velocity-omega*b*dt)*decay;
   }
   last=now;
   if(!motionEnabled()||(Math.abs(position-target)<.5&&Math.abs(velocity)<5)){
    view.setTranslationX(target);stopPageSpring();if(delta!=0)nextPage(delta);return;
   }
   view.setTranslationX((float)position);
   Choreographer.getInstance().postFrameCallback(this);
  }
 }
 VelocityTracker pageVelocity;
 void clearPageVelocity(){if(pageVelocity!=null){pageVelocity.recycle();pageVelocity=null;}}
 boolean pagingGesture=false;
 float pagingOriginX=0;
 boolean gridGestureEligible=false;
 public boolean dispatchTouchEvent(MotionEvent e){
  int action=e.getActionMasked();
  if(action==MotionEvent.ACTION_DOWN){
   clearPageVelocity();pageVelocity=VelocityTracker.obtain();
   startX=e.getX();startY=e.getY();pagingGesture=false;
   android.graphics.Rect bounds=new android.graphics.Rect();
   gridGestureEligible=!drawer&&grid!=null&&grid.getGlobalVisibleRect(bounds)&&bounds.contains((int)e.getRawX(),(int)e.getRawY());
   if(grid!=null&&gridGestureEligible){stopPageSpring();grid.animate().cancel();pagingOriginX=grid.getTranslationX();}else pagingOriginX=0;
  }
  if(pageVelocity!=null)pageVelocity.addMovement(e);
  float dx=e.getX()-startX,dy=e.getY()-startY;
  if(action==MotionEvent.ACTION_MOVE&&gridGestureEligible&&e.getPointerCount()==1){
   int slop=ViewConfiguration.get(this).getScaledTouchSlop();
   if(!pagingGesture&&((Math.abs(dx)>slop&&Math.abs(dx)>Math.abs(dy)*1.5f)||Math.abs(pagingOriginX)>1f)){
    MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();pagingGesture=true;
   }
   if(pagingGesture){
    boolean edge=(dx>0&&page==-1)||(dx<0&&page>=pageCount());
    grid.setTranslationX(pagingOriginX+(edge?dx*.25f:dx));return true;
   }
  }
  if(pagingGesture&&(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_POINTER_DOWN)){
   pagingGesture=false;gridGestureEligible=false;
   float velocity=0f;
   if(pageVelocity!=null){pageVelocity.computeCurrentVelocity(1000,ViewConfiguration.get(this).getScaledMaximumFlingVelocity());velocity=pageVelocity.getXVelocity();}
   float displacement=grid.getTranslationX();
   boolean fling=Math.abs(velocity)>=Math.max(dp(400),ViewConfiguration.get(this).getScaledMinimumFlingVelocity())&&Math.abs(dx)>ViewConfiguration.get(this).getScaledTouchSlop()&&Math.signum(velocity)==Math.signum(dx);
   clearPageVelocity();
   int delta=(fling?velocity:displacement)<0?1:-1;
   if(action==MotionEvent.ACTION_UP&&(fling||Math.abs(displacement)>Math.max(dp(56),grid.getWidth()*.25f))&&page+delta>=-1&&page+delta<=pageCount()){
    final GridLayout outgoing=grid;
    settlePage(outgoing,delta>0?-outgoing.getWidth():outgoing.getWidth(),velocity,delta);
   }else settlePage(grid,0,action==MotionEvent.ACTION_UP?velocity:0,0);
   return true;
  }
  if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_POINTER_DOWN)clearPageVelocity();
  if(gridGestureEligible&&Math.abs(pagingOriginX)>1f&&(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_POINTER_DOWN)){gridGestureEligible=false;settlePage(grid,0,0,0);}
  if(action==MotionEvent.ACTION_UP&&dy>dp(65)&&startY<dp(110)&&startX>root.getWidth()*.65f&&!drawer&&!editMode){MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();NightPanel.show(this);return true;}
  if(action==MotionEvent.ACTION_UP&&startY-e.getY()>dp(110)&&!drawer&&!editMode){MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();all();return true;}
  return super.dispatchTouchEvent(e);
 } public void onBackPressed(){if(editMode){editMode=false;render();return;}if(drawer||page!=0)home();}
}
