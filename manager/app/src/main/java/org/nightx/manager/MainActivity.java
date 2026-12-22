package org.nightx.manager;
import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.content.Intent;
import android.widget.*;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.Arrays;
public class MainActivity extends Activity {
 private TextView status;
 private static final String EXPECTED="4362ae40bb217d9a51934d5e48f6678d460c0152327f74db654f3c4f9930f7ca";
 @Override public void onCreate(Bundle b) {
 super.onCreate(b);
 getWindow().setStatusBarColor(0xff101321); getWindow().setNavigationBarColor(0xff101321);
 ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(0xff101321);
 LinearLayout layout=new LinearLayout(this); layout.setOrientation(1); layout.setPadding(24,48,24,32); scroll.addView(layout);
 TextView title=new TextView(this); title.setText("NightXOS"); title.setTextSize(34); title.setTextColor(0xffeeeaff); layout.addView(title);
 TextView sub=new TextView(this); sub.setText("SYSTEM MANAGER  •  EXPERIMENTAL"); sub.setTextColor(0xffa7a0cf); layout.addView(sub);
 LinearLayout card=new LinearLayout(this); card.setOrientation(1); card.setPadding(28,28,28,28);
 card.setBackgroundResource(R.drawable.nightx_tile_bg);
 LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); cp.topMargin=28; layout.addView(card,cp);
 TextView name=new TextView(this); name.setText("NightXOS 2.0"); name.setTextSize(26); name.setTextColor(0xffeeeaff); card.addView(name);
 TextView base=new TextView(this); base.setText("PixelOS 17  /  ARM64"); base.setTextColor(0xffb8b0ed); card.addView(base);
 status=new TextView(this); status.setPadding(0,20,0,20); status.setTextColor(0xffdeddf0); status.setText("Device: "+Build.MODEL+"\nAndroid: "+Build.VERSION.RELEASE+"\nABI: "+Arrays.toString(Build.SUPPORTED_ABIS)+"\nRuntime: not integrated\nGuest boot: not verified"); card.addView(status);
 Button pick=new Button(this); pick.setText("Verify base image SHA-256"); card.addView(pick);
 pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,1);});
 TextView components=new TextView(this); components.setPadding(0,32,0,12); components.setText("NightXOS components"); components.setTextSize(22); components.setTextColor(0xffeeeaff); layout.addView(components);
 for(String label:new String[]{"Night Launcher","Night UI","Night Control Center"}) {
 android.view.View item=getLayoutInflater().inflate(R.layout.nightx_row,layout,false);
 ((TextView)item.findViewById(R.id.nightx_row_title)).setText(label);
 TextView summary=item.findViewById(R.id.nightx_row_summary); summary.setText("Separate APK"); summary.setVisibility(android.view.View.VISIBLE);
 item.findViewById(R.id.nightx_row_icon).setVisibility(android.view.View.GONE);
 layout.addView(item);
 }
 TextView credits=new TextView(this); credits.setText("Interface inspired by the previous GameXOS Manager. Upstream credits retained. No privileged runtime included."); credits.setTextColor(0xffa7a0cf); credits.setPadding(0,28,0,0); layout.addView(credits);
 setContentView(scroll);
 }
 @Override protected void onActivityResult(int request,int result,Intent data){
 super.onActivityResult(request,result,data);
 if(request!=1||result!=RESULT_OK||data==null||data.getData()==null)return;
 final android.net.Uri uri=data.getData();
 status.append("\nChecking image...");
 new Thread(()->{String message;try(InputStream in=getContentResolver().openInputStream(uri)){
 if(in==null)throw new java.io.IOException("No input");
 MessageDigest md=MessageDigest.getInstance("SHA-256");byte[] buf=new byte[65536];int n;long total=0;
 while((n=in.read(buf))!=-1){total+=n;if(total>4L*1024*1024*1024)throw new java.io.IOException("Input too large");md.update(buf,0,n);}
 StringBuilder hex=new StringBuilder();for(byte x:md.digest())hex.append(String.format(java.util.Locale.ROOT,"%02x",x&255));
 message=EXPECTED.equals(hex.toString())?"Base image digest matches":"Image digest mismatch";
 }catch(Exception e){message="Verification failed: "+e.getClass().getSimpleName();}
 final String output=message;runOnUiThread(()->status.append("\n"+output));}).start();
 }
}