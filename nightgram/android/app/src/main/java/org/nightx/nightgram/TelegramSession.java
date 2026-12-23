package org.nightx.nightgram;
import android.app.*;
import android.widget.*;
import android.text.InputType;
import org.drinkless.tdlib.Client;
import org.drinkless.tdlib.TdApi;
import java.util.*;
final class TelegramSession {
 private final Activity activity;
 private final TextView body;
 private Client client;
 private TdApi.AuthorizationState state;
 private AlertDialog dialog;
 private String status="Connecting to Telegram…";
 private final TreeMap<Long,String> titles=new TreeMap<>();
 TelegramSession(Activity a,TextView b){activity=a;body=b;}
 void start(){
  if(client!=null){showState();return;}
  if(BuildConfig.TELEGRAM_ID<=0||BuildConfig.TELEGRAM_HASH.length()!=32){body.setText("Telegram API configuration missing");return;}
  try{
   Client.execute(new TdApi.SetLogVerbosityLevel(0));
   client=Client.create(o->{if(o instanceof TdApi.UpdateAuthorizationState){TdApi.AuthorizationState next=((TdApi.UpdateAuthorizationState)o).authorizationState;activity.runOnUiThread(()->{state=next;showState();});}},null,null);
   refresh();
  }catch(RuntimeException|LinkageError e){body.setText("TDLib initialization failed");}
 }
 void refresh(){body.setText(status);}
 private void send(TdApi.Function<?> request){
  client.send(request,result->{if(result instanceof TdApi.Error)activity.runOnUiThread(()->{status="Telegram request failed ("+((TdApi.Error)result).code+"). Tap Connect Telegram to retry.";refresh();});});
 }
 private void showState(){
  if(activity.isFinishing()||state==null)return;
  if(dialog!=null){dialog.dismiss();dialog=null;}
  if(state instanceof TdApi.AuthorizationStateWaitTdlibParameters){
   TdApi.SetTdlibParameters p=new TdApi.SetTdlibParameters();
   p.databaseDirectory=new java.io.File(activity.getFilesDir(),"telegram").getAbsolutePath();
   p.filesDirectory=new java.io.File(activity.getFilesDir(),"telegram-files").getAbsolutePath();
   p.databaseEncryptionKey=new byte[0];p.useFileDatabase=true;p.useChatInfoDatabase=true;p.useMessageDatabase=false;p.useSecretChats=false;
   p.apiId=BuildConfig.TELEGRAM_ID;p.apiHash=BuildConfig.TELEGRAM_HASH;p.systemLanguageCode="en";p.deviceModel="Android";p.systemVersion=android.os.Build.VERSION.RELEASE;p.applicationVersion="1.1";
   send(p);
  }else if(state instanceof TdApi.AuthorizationStateWaitPhoneNumber){
   prompt("Telegram phone number","International format (+country code)",InputType.TYPE_CLASS_PHONE,v->send(new TdApi.SetAuthenticationPhoneNumber(v,null)));
  }else if(state instanceof TdApi.AuthorizationStateWaitCode){
   prompt("Telegram verification code","Enter the code sent by Telegram",InputType.TYPE_CLASS_NUMBER,v->send(new TdApi.CheckAuthenticationCode(v)));
  }else if(state instanceof TdApi.AuthorizationStateWaitPassword){
   prompt("Telegram two-step verification","Enter your Telegram password",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD,v->send(new TdApi.CheckAuthenticationPassword(v)));
  }else if(state instanceof TdApi.AuthorizationStateReady){
   status="Connected. Loading chats…";refresh();load();
  }else{status="Additional Telegram authorization required. This state is not supported in this experimental version.";refresh();}
 }
 private interface Submit{void accept(String v);}
 private void prompt(String title,String hint,int type,Submit submit){
  EditText input=new EditText(activity);input.setHint(hint);input.setInputType(type);input.setSingleLine(true);input.setSaveEnabled(false);
  dialog=new AlertDialog.Builder(activity).setTitle(title).setView(input).setNegativeButton("Cancel",null).setPositiveButton("Continue",(d,w)->{String v=input.getText().toString();input.setText("");if(!v.isEmpty())submit.accept(v);}).create();dialog.getWindow();dialog.show();dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
 }
 private void load(){
  client.send(new TdApi.LoadChats(new TdApi.ChatListMain(),30),r->client.send(new TdApi.GetChats(new TdApi.ChatListMain(),30),o->{
   if(!(o instanceof TdApi.Chats)){activity.runOnUiThread(()->{status="Could not load chats. Tap Connect Telegram to retry.";refresh();});return;}
   long[] ids=((TdApi.Chats)o).chatIds;
   activity.runOnUiThread(()->{titles.clear();status=ids.length==0?"No chats loaded":"Loading chat titles…";refresh();});
   for(long id:ids)client.send(new TdApi.GetChat(id),c->{if(c instanceof TdApi.Chat){TdApi.Chat chat=(TdApi.Chat)c;activity.runOnUiThread(()->{titles.put(chat.id,chat.title);status=android.text.TextUtils.join("\n\n",titles.values());refresh();});}});
  }));
 }
}
