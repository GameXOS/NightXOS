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
 private final LinearLayout rows;
 private final Button connect;
 private boolean visible=true;
 private final Map<Long,Integer> unread=new HashMap<>();
 private long activeChat;
 private Runnable activeRefresh;
 private String filter="";
 void search(String value){filter=value.toLowerCase(java.util.Locale.ROOT);refresh();}
 private int dp(int n){return Math.round(n*activity.getResources().getDisplayMetrics().density);}
 void setVisible(boolean v){visible=v;if(v)refresh();}
 private android.graphics.drawable.GradientDrawable bg(int color,int radius){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 private Client client;
 private TdApi.AuthorizationState state;
 private android.app.Dialog dialog;
 private String status="Connecting to Telegram…";
 private final TreeMap<Long,String> titles=new TreeMap<>();
 TelegramSession(Activity a,TextView b,LinearLayout list,Button button){activity=a;body=b;rows=list;connect=button;}
 void start(){
  if(client!=null){if(state instanceof TdApi.AuthorizationStateReady)load();else showState();return;}
  if(BuildConfig.TELEGRAM_ID<=0||BuildConfig.TELEGRAM_HASH.length()!=32){body.setText("Telegram API configuration missing");return;}
  try{
   Client.execute(new TdApi.SetLogVerbosityLevel(0));
   client=Client.create(o->{if(o instanceof TdApi.UpdateAuthorizationState){TdApi.AuthorizationState next=((TdApi.UpdateAuthorizationState)o).authorizationState;activity.runOnUiThread(()->{state=next;showState();});}else if(o instanceof TdApi.UpdateNewMessage){TdApi.Message m=((TdApi.UpdateNewMessage)o).message;activity.runOnUiThread(()->{if(activeChat==m.chatId&&activeRefresh!=null)activeRefresh.run();});}else if(o instanceof TdApi.UpdateChatReadInbox){TdApi.UpdateChatReadInbox u=(TdApi.UpdateChatReadInbox)o;activity.runOnUiThread(()->{unread.put(u.chatId,u.unreadCount);refresh();});}},null,null);
   refresh();
  }catch(Client.ExecutionException|RuntimeException|LinkageError e){body.setText("TDLib initialization failed");}
 }
 void refresh(){if(!visible)return;boolean ready=state instanceof TdApi.AuthorizationStateReady;connect.setText(ready?"Refresh chats":"Connect Telegram");body.setText(ready&&!titles.isEmpty()?"Your chats":status);rows.removeAllViews();if(!ready)return;for(Map.Entry<Long,String> entry:titles.entrySet()){long id=entry.getKey();String name=entry.getValue();if(!name.toLowerCase(java.util.Locale.ROOT).contains(filter))continue;LinearLayout row=new LinearLayout(activity);row.setGravity(android.view.Gravity.CENTER_VERTICAL);row.setPadding(dp(8),dp(8),dp(8),dp(8));TextView avatar=new TextView(activity);avatar.setGravity(android.view.Gravity.CENTER);avatar.setTextColor(-1);avatar.setTextSize(20);avatar.setText(name.isEmpty()?"?":new String(Character.toChars(name.codePointAt(0))));avatar.setBackground(bg(0xff3858a8,28));row.addView(avatar,new LinearLayout.LayoutParams(dp(48),dp(48)));TextView label=new TextView(activity);label.setText(name+(unread.getOrDefault(id,0)>0?"  • "+unread.get(id):""));label.setTextColor(body.getCurrentTextColor());label.setTextSize(17);label.setPadding(dp(12),0,0,0);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));row.setOnClickListener(v->openChat(id,name));rows.addView(row);}}
 private void send(TdApi.Function<?> request){
  client.send(request,result->{if(result instanceof TdApi.Error)activity.runOnUiThread(()->{status="Telegram request failed ("+((TdApi.Error)result).code+"). Tap Connect Telegram to retry.";refresh();if(dialog!=null&&dialog.isShowing())Toast.makeText(activity,"Verification failed. Check your entry and retry.",Toast.LENGTH_LONG).show();});});
 }
 private void showState(){
  if(activity.isFinishing()||state==null)return;
  if(dialog!=null){dialog.dismiss();dialog=null;}
  if(state instanceof TdApi.AuthorizationStateWaitTdlibParameters){
   TdApi.SetTdlibParameters p=new TdApi.SetTdlibParameters();
   p.databaseDirectory=new java.io.File(activity.getFilesDir(),"telegram").getAbsolutePath();
   p.filesDirectory=new java.io.File(activity.getFilesDir(),"telegram-files").getAbsolutePath();
   p.databaseEncryptionKey=new byte[0];p.useFileDatabase=true;p.useChatInfoDatabase=true;p.useMessageDatabase=false;p.useSecretChats=false;
   p.apiId=BuildConfig.TELEGRAM_ID;p.apiHash=BuildConfig.TELEGRAM_HASH;p.systemLanguageCode="en";p.deviceModel="Android";p.systemVersion=android.os.Build.VERSION.RELEASE;p.applicationVersion="2.0";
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
  boolean phone=type==InputType.TYPE_CLASS_PHONE;
  dialog=new android.app.Dialog(activity,android.R.style.Theme_Material_NoActionBar);
  LinearLayout panel=new LinearLayout(activity);panel.setOrientation(1);panel.setGravity(android.view.Gravity.CENTER_HORIZONTAL);panel.setPadding(dp(24),dp(32),dp(24),dp(24));panel.setBackgroundColor(0xff111111);
  ScrollView page=new ScrollView(activity);page.setFillViewport(true);page.addView(panel);
  ImageView logo=new ImageView(activity);logo.setImageResource(R.drawable.nightgram_icon);panel.addView(logo,new LinearLayout.LayoutParams(dp(88),dp(88)));
  TextView heading=new TextView(activity);heading.setText(phone?"Your phone number":title);heading.setTextColor(-1);heading.setTextSize(26);heading.setGravity(17);heading.setPadding(0,dp(24),0,dp(12));panel.addView(heading);
  TextView description=new TextView(activity);description.setText(phone?"Confirm your country code and enter your phone number.":hint);description.setTextColor(0xffbbbbbb);description.setGravity(17);description.setTextSize(16);panel.addView(description);
  EditText prefix=new EditText(activity);prefix.setSingleLine(true);prefix.setInputType(InputType.TYPE_CLASS_PHONE);prefix.setHint("+90");prefix.setSaveEnabled(false);
  EditText input=new EditText(activity);input.setHint(phone?"Phone number":hint);input.setInputType(type);input.setSingleLine(true);input.setSaveEnabled(false);
  LinearLayout fields=new LinearLayout(activity);fields.setPadding(0,dp(24),0,dp(16));if(phone)fields.addView(prefix,new LinearLayout.LayoutParams(dp(88),-2));fields.addView(input,new LinearLayout.LayoutParams(0,-2,1));panel.addView(fields,new LinearLayout.LayoutParams(-1,-2));
  Button next=new Button(activity);next.setText("Continue  →");next.setTextColor(-1);next.setBackground(bg(0xff3858a8,24));panel.addView(next,new LinearLayout.LayoutParams(-1,dp(52)));
  next.setOnClickListener(v->{String value=input.getText().toString();if(phone){value=prefix.getText().toString().trim()+value.replaceAll("[ ()-]","");if(!value.matches("[+][1-9][0-9]{6,14}")){input.setError("Enter country code and phone number");return;}}if(value.isEmpty()){input.setError("Required");return;}input.setText("");submit.accept(value);});
  Button cancel=new Button(activity);cancel.setText("Back");panel.addView(cancel);cancel.setOnClickListener(v->dialog.dismiss());
  dialog.setContentView(page);dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);dialog.show();dialog.getWindow().setLayout(-1,-1);
 }
 private void chooseChat(){
  if(!(state instanceof TdApi.AuthorizationStateReady))return;
  if(titles.isEmpty()){load();return;}
  Long[] ids=titles.keySet().toArray(new Long[0]);
  String[] names=titles.values().toArray(new String[0]);
  new AlertDialog.Builder(activity).setTitle("Select chat").setItems(names,(d,w)->openChat(ids[w],names[w])).setNegativeButton("Cancel",null).show();
 }
 private void openChat(long id,String name){
  if(!(state instanceof TdApi.AuthorizationStateReady)||activity.isFinishing())return;
  LinearLayout panel=new LinearLayout(activity);panel.setOrientation(1);panel.setPadding(24,16,24,16);
  ScrollView scroll=new ScrollView(activity);LinearLayout history=new LinearLayout(activity);history.setOrientation(1);scroll.addView(history);
  panel.addView(scroll,new LinearLayout.LayoutParams(-1,(int)(300*activity.getResources().getDisplayMetrics().density)));
  EditText draft=new EditText(activity);draft.setHint("Write a message");draft.setSaveEnabled(false);panel.addView(draft);
  Button sendButton=new Button(activity);sendButton.setText("Send");panel.addView(sendButton);
  Button reload=new Button(activity);reload.setText("Refresh messages");panel.addView(reload);
  AlertDialog chatDialog=new AlertDialog.Builder(activity).setTitle(name).setView(panel).setNegativeButton("Close",null).create();
  chatDialog.show();chatDialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
  Runnable fetch=()->{
   if(!(state instanceof TdApi.AuthorizationStateReady)||!chatDialog.isShowing())return;
   client.send(new TdApi.GetChatHistory(id,0,0,50,false),o->activity.runOnUiThread(()->{
    if(!chatDialog.isShowing()||!(state instanceof TdApi.AuthorizationStateReady))return;
    if(!(o instanceof TdApi.Messages)){history.removeAllViews();TextView error=new TextView(activity);error.setText("Unable to load messages");history.addView(error);return;}
    TdApi.Message[] messages=((TdApi.Messages)o).messages;
    history.removeAllViews();
    for(int i=messages.length-1;i>=0;i--){TdApi.Message m=messages[i];if(m==null)continue;TextView bubble=new TextView(activity);bubble.setText(m.content instanceof TdApi.MessageText?((TdApi.MessageText)m.content).text.text:"[Non-text message]");bubble.setTextColor(-1);bubble.setTextIsSelectable(true);bubble.setPadding(dp(12),dp(9),dp(12),dp(9));bubble.setMaxWidth(dp(240));bubble.setBackground(bg(m.isOutgoing?0xff3858a8:0xff333333,16));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,-2);bp.gravity=m.isOutgoing?android.view.Gravity.END:android.view.Gravity.START;bp.setMargins(0,dp(4),0,dp(4));history.addView(bubble,bp);}
    if(messages.length==0){TextView empty=new TextView(activity);empty.setText("No messages");history.addView(empty);}scroll.post(()->scroll.fullScroll(android.view.View.FOCUS_DOWN));
   }));
  };
  activeChat=id;activeRefresh=fetch;chatDialog.setOnDismissListener(d->{activeChat=0;activeRefresh=null;});
  reload.setOnClickListener(v->fetch.run());
  sendButton.setOnClickListener(v->{
   if(!(state instanceof TdApi.AuthorizationStateReady))return;
   String value=draft.getText().toString();if(value.trim().isEmpty())return;
   sendButton.setEnabled(false);
   TdApi.InputMessageText content=new TdApi.InputMessageText(new TdApi.FormattedText(value,new TdApi.TextEntity[0]),null,true);
   client.send(new TdApi.SendMessage(id,null,null,null,null,content),o->activity.runOnUiThread(()->{
    if(!chatDialog.isShowing())return;
    sendButton.setEnabled(true);
    if(o instanceof TdApi.Message){if(draft.getText().toString().equals(value))draft.setText("");Toast.makeText(activity,"Message submitted",Toast.LENGTH_SHORT).show();fetch.run();}
    else Toast.makeText(activity,"Message not sent",Toast.LENGTH_SHORT).show();
   }));
  });
  fetch.run();
 }
 private void load(){
  client.send(new TdApi.LoadChats(new TdApi.ChatListMain(),30),r->client.send(new TdApi.GetChats(new TdApi.ChatListMain(),30),o->{
   if(!(o instanceof TdApi.Chats)){activity.runOnUiThread(()->{status="Could not load chats. Tap Connect Telegram to retry.";refresh();});return;}
   long[] ids=((TdApi.Chats)o).chatIds;
   activity.runOnUiThread(()->{titles.clear();status=ids.length==0?"No chats loaded":"Loading chat titles…";refresh();});
   for(long id:ids)client.send(new TdApi.GetChat(id),c->{if(c instanceof TdApi.Chat){TdApi.Chat chat=(TdApi.Chat)c;activity.runOnUiThread(()->{titles.put(chat.id,chat.title);unread.put(chat.id,chat.unreadCount);status=android.text.TextUtils.join("\n\n",titles.values())+"\n\nTap Connect Telegram to select a chat.";refresh();});}});
  }));
 }
}
