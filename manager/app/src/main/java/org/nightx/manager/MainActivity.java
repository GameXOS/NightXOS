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
 LinearLayout layout=new LinearLayout(this); layout.setOrientation(1); layout.setPadding(32,64,32,32);
 TextView title=new TextView(this); title.setText("NightXOS Manager"); title.setTextSize(28); layout.addView(title);
 status=new TextView(this); status.setText("PixelOS 17 | Experimental\nModel: "+Build.MODEL+"\nAndroid: "+Build.VERSION.RELEASE+"\nABI: "+Arrays.toString(Build.SUPPORTED_ABIS)+"\nRuntime: not integrated\nGuest boot: not verified"); layout.addView(status);
 Button pick=new Button(this); pick.setText("Verify base image SHA-256"); layout.addView(pick);
 pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,1);});
 setContentView(layout);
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