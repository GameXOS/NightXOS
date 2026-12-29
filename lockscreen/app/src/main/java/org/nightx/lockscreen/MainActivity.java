package org.nightx.lockscreen;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
 private final int[][] palettes={{0xff15152b,0xff6553a0},{0xff071c2c,0xff246a89},{0xff301529,0xffa45c73},{0xff000000,0xff000000}};
 private int palette, clockStyle;
 private TextView clock,date;
 private LinearLayout root,glass;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable tick=new Runnable(){public void run(){refresh();handler.postDelayed(this,60000L-System.currentTimeMillis()%60000L);}};
 private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private GradientDrawable rounded(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 private GradientDrawable background(){return new GradientDrawable(GradientDrawable.Orientation.TL_BR,palettes[palette]);}
 private TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(0xfffaf7ff);t.setGravity(Gravity.CENTER);return t;}
 private void refresh(){if(clock==null)return;Date now=new Date();clock.setText(new SimpleDateFormat(clockStyle==1?"hh:mm a":"HH:mm",Locale.getDefault()).format(now));date.setText(new SimpleDateFormat("EEEE, d MMMM",Locale.getDefault()).format(now));}
 private void save(){getPreferences(Context.MODE_PRIVATE).edit().putInt("palette",palette).putInt("clock",clockStyle).apply();}
 private void action(String name,Runnable run){Button b=new Button(this);b.setText(name);b.setAllCaps(false);b.setTextColor(0xffffffff);b.setBackground(rounded(0x553f385c,22));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52));p.topMargin=dp(10);glass.addView(b,p);b.setOnClickListener(v->run.run());}
 @Override public void onCreate(Bundle b){super.onCreate(b);palette=getPreferences(Context.MODE_PRIVATE).getInt("palette",0);clockStyle=getPreferences(Context.MODE_PRIVATE).getInt("clock",0)==1?1:0;palette=Math.max(0,Math.min(palettes.length-1,palette));
 getWindow().setStatusBarColor(0xff15152b);getWindow().setNavigationBarColor(0xff15152b);
 ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
 root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setGravity(Gravity.CENTER_HORIZONTAL);root.setPadding(dp(24),dp(48),dp(24),dp(32));root.setBackground(background());scroll.addView(root);setContentView(scroll);
 root.addView(label("NIGHT LOCKSCREEN  •  PREVIEW",13));date=label("",18);root.addView(date);
 clock=label("",72);clock.setTypeface(Typeface.create("sans-serif-light",Typeface.NORMAL));root.addView(clock);
 TextView hint=label("Your night. Your style.",16);root.addView(hint);
 glass=new LinearLayout(this);glass.setOrientation(LinearLayout.VERTICAL);glass.setPadding(dp(18),dp(18),dp(18),dp(18));glass.setBackground(rounded(0x33ffffff,28));LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,-2);gp.topMargin=dp(48);root.addView(glass,gp);
 glass.addView(label("Personalize",22));
 action("Change wallpaper palette",()->{palette=(palette+1)%palettes.length;root.setBackground(background());save();});
 action("Switch clock format",()->{clockStyle=1-clockStyle;save();refresh();});
 action("Apply lock screen wallpaper",()->new AlertDialog.Builder(this).setTitle("Apply wallpaper?").setMessage("Only the system lock screen wallpaper changes. Android PIN and biometrics stay unchanged.").setNegativeButton("Cancel",null).setPositiveButton("Apply",(d,w)->applyWallpaper()).show());
 action("Android lock screen settings",()->{try{startActivity(new Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS));}catch(Exception e){Toast.makeText(this,"Settings unavailable",Toast.LENGTH_SHORT).show();}});
 glass.addView(label("Preview only • Android security remains active",13));refresh();}
 private boolean applyingWallpaper;
 private void applyWallpaper(){if(applyingWallpaper)return;applyingWallpaper=true;final int[] colors=palettes[palette].clone();new Thread(()->{Bitmap b=null;try{b=Bitmap.createBitmap(1080,1920,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);Paint p=new Paint();p.setShader(new LinearGradient(0,0,1080,1920,colors,null,Shader.TileMode.CLAMP));c.drawRect(0,0,1080,1920,p);WallpaperManager.getInstance(this).setBitmap(b,null,true,WallpaperManager.FLAG_LOCK);runOnUiThread(()->Toast.makeText(this,"Lock wallpaper applied",Toast.LENGTH_SHORT).show());}catch(Exception e){runOnUiThread(()->Toast.makeText(this,"Wallpaper unavailable on this device",Toast.LENGTH_LONG).show());}finally{if(b!=null)b.recycle();runOnUiThread(()->applyingWallpaper=false);}}).start();}
 @Override protected void onStart(){super.onStart();handler.removeCallbacks(tick);handler.post(tick);}
 @Override protected void onStop(){handler.removeCallbacks(tick);super.onStop();}
}
