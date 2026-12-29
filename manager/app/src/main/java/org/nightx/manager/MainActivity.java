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
 private static final String CANDIDATE_RAW_SHA256="5b18d01294229b318e4bb9dea9f488da59dc580e02d2e4cccb8f1ca5f3476a0b";
 private static final String SWITCHER_RELEASE_URL="https://github.com/GameXOS/NightXOS/releases/tag/v0.6.0-experimental";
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
 TextView base=new TextView(this); base.setText("PixelOS 17 / 18  •  ARM64"); base.setTextColor(0xffb8b0ed); card.addView(base);
 status=new TextView(this); status.setPadding(0,20,0,20); status.setTextColor(0xffdeddf0); status.setText("Device: "+Build.MODEL+"\nAndroid: "+Build.VERSION.RELEASE+"\nABI: "+Arrays.toString(Build.SUPPORTED_ABIS)+"\nSwitcher: OneOS original app (separate APK)\nGuest boot: not verified"); card.addView(status);
 Button pick=new Button(this); pick.setText("Verify base image SHA-256"); card.addView(pick);
 pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,1);});
 Button switchBtn=new Button(this); switchBtn.setText("Open OneOS Switcher"); card.addView(switchBtn);
 switchBtn.setOnClickListener(v->openOneOsSwitcher());
 TextView components=new TextView(this); components.setPadding(0,32,0,12); components.setText("NightXOS components"); components.setTextSize(22); components.setTextColor(0xffeeeaff); layout.addView(components);
 for(String label:new String[]{"Night Launcher","Night UI","Night Control Center","OneOS Switcher (v0.6.0-experimental)"}) {
 android.view.View item=getLayoutInflater().inflate(R.layout.nightx_row,layout,false);
 ((TextView)item.findViewById(R.id.nightx_row_title)).setText(label);
 TextView summary=item.findViewById(R.id.nightx_row_summary); summary.setText("Separate APK"); summary.setVisibility(android.view.View.VISIBLE);
 item.findViewById(R.id.nightx_row_icon).setVisibility(android.view.View.GONE);
 layout.addView(item);
 }
 TextView credits=new TextView(this); credits.setText("Interface inspired by the previous GameXOS Manager. Upstream credits retained. Uses OneOS original switching app; no privileged runtime bundled."); credits.setTextColor(0xffa7a0cf); credits.setPadding(0,28,0,0); layout.addView(credits);
 setContentView(scroll);
 }
 private void openOneOsSwitcher(){
 for(String pkg:new String[]{"com.gamexos.nightxos","com.fahadali.oneos"}){
  Intent launch=getPackageManager().getLaunchIntentForPackage(pkg);
  if(launch!=null){startActivity(launch);return;}
 }
 status.append("\nOneOS switcher APK not installed. Opening v0.6.0-experimental release...");
 try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(SWITCHER_RELEASE_URL)));}
 catch(Exception e){Toast.makeText(this,"Install app-full-release.apk from v0.6.0-experimental",Toast.LENGTH_LONG).show();}
 }
 @Override protected void onActivityResult(int request,int result,Intent data){
 super.onActivityResult(request,result,data);
 if(request!=1||result!=RESULT_OK||data==null||data.getData()==null)return;
 final android.net.Uri uri=data.getData();
 status.append("\nChecking image...");
 new Thread(()->{String message;try(InputStream raw=getContentResolver().openInputStream(uri)){
 if(raw==null)throw new java.io.IOException("No input");
 java.io.BufferedInputStream bis=new java.io.BufferedInputStream(raw,65536);
 bis.mark(2);
 int b1=bis.read(),b2=bis.read();
 bis.reset();
 boolean isGzip=(b1==0x1f&&b2==0x8b);
 MessageDigest fileMd=MessageDigest.getInstance("SHA-256");
 java.security.DigestInputStream fileDis=new java.security.DigestInputStream(bis,fileMd);
 MessageDigest rawMd=isGzip?MessageDigest.getInstance("SHA-256"):fileMd;
 byte[] buf=new byte[65536];int n;long total=0;
 try(InputStream in=isGzip?new java.util.zip.GZIPInputStream(fileDis,65536):fileDis){
 while((n=in.read(buf))!=-1){total+=n;if(total>7L*1024*1024*1024)throw new java.io.IOException("Input too large");if(isGzip)rawMd.update(buf,0,n);}
 if(isGzip){while(fileDis.read(buf)!=-1){}}
 }
 String fileDigest=toHex(fileMd.digest());
 String rawDigest=isGzip?toHex(rawMd.digest()):fileDigest;
 if(EXPECTED.equals(fileDigest)||EXPECTED.equals(rawDigest))message="Base image digest matches ("+(isGzip?"img.gz":"raw")+")";
 else if(CANDIDATE_RAW_SHA256.equals(rawDigest))message="NightXOS 18 candidate raw image digest matches ("+(isGzip?"img.gz":"raw img")+"). Open OneOS Switcher to manage.";
 else message="Image digest mismatch";
 }catch(Exception e){message="Verification failed: "+e.getClass().getSimpleName();}
 final String output=message;runOnUiThread(()->status.append("\n"+output));}).start();
 }
 private static String toHex(byte[] bytes){
 StringBuilder hex=new StringBuilder(bytes.length*2);
 for(byte x:bytes)hex.append(String.format(java.util.Locale.ROOT,"%02x",x&255));
 return hex.toString();
 }
}