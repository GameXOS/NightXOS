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
 private boolean contactsVisible=false;
 private boolean callsVisible=false;
 private int callsGeneration=0;
 private int contactsGeneration=0;
 private final Map<Long,Integer> unread=new HashMap<>();
 private long activeChat;
 private long attachmentChat;
 private final Map<Long,Integer> photoIds=new HashMap<>();
 private final Map<Integer,String> photoPaths=new HashMap<>();
 private final Set<Integer> photoRequests=new HashSet<>();
 private ImageView headerPhoto;
 private void avatarPhoto(long id,ImageView view){Integer file=photoIds.get(id);if(file==null)return;String path=photoPaths.get(file);if(path!=null){android.graphics.BitmapFactory.Options opts=new android.graphics.BitmapFactory.Options();opts.inSampleSize=2;android.graphics.Bitmap bitmap=android.graphics.BitmapFactory.decodeFile(path,opts);if(bitmap!=null){view.setImageBitmap(bitmap);view.setVisibility(android.view.View.VISIBLE);}}else if(photoRequests.add(file)){TdApi.DownloadFile request=new TdApi.DownloadFile();request.fileId=file;request.priority=16;request.synchronous=true;client.send(request,o->activity.runOnUiThread(()->{photoRequests.remove(file);if(o instanceof TdApi.File){TdApi.File result=(TdApi.File)o;if(result.local.isDownloadingCompleted){photoPaths.put(file,result.local.path);refresh();if(activeChat==id&&headerPhoto!=null)avatarPhoto(id,headerPhoto);}}}));}}
 private android.widget.FrameLayout avatarFrame(long id,TextView fallback,int size,boolean header){android.widget.FrameLayout frame=new android.widget.FrameLayout(activity);frame.addView(fallback,new android.widget.FrameLayout.LayoutParams(-1,-1));ImageView photo=new ImageView(activity);photo.setScaleType(ImageView.ScaleType.CENTER_CROP);photo.setBackground(bg(0xff6556bb,size/2));photo.setClipToOutline(true);photo.setVisibility(android.view.View.GONE);frame.addView(photo,new android.widget.FrameLayout.LayoutParams(-1,-1));if(header)headerPhoto=photo;avatarPhoto(id,photo);return frame;}
 private final Map<String,java.io.File> pendingUploads=new HashMap<>();
 private final Set<String> finishedUploads=new HashSet<>();
 private String uploadKey(long chat,long message){return chat+":"+message;}
 private void finishUpload(long chat,long oldId){String key=uploadKey(chat,oldId);java.io.File file=pendingUploads.remove(key);if(file!=null)file.delete();else if(finishedUploads.size()<1024)finishedUploads.add(key);}
 private android.graphics.Bitmap preview(java.io.File file,String mime){
  try{if(mime.startsWith("image/")){android.graphics.BitmapFactory.Options bounds=new android.graphics.BitmapFactory.Options();bounds.inJustDecodeBounds=true;android.graphics.BitmapFactory.decodeFile(file.getPath(),bounds);android.graphics.BitmapFactory.Options opts=new android.graphics.BitmapFactory.Options();opts.inSampleSize=1;while(Math.max(bounds.outWidth,bounds.outHeight)/opts.inSampleSize>640)opts.inSampleSize*=2;return android.graphics.BitmapFactory.decodeFile(file.getPath(),opts);}if(mime.startsWith("video/")){android.media.MediaMetadataRetriever retriever=new android.media.MediaMetadataRetriever();try{retriever.setDataSource(file.getPath());if(android.os.Build.VERSION.SDK_INT>=27){return retriever.getScaledFrameAtTime(0,android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC,320,180);}android.graphics.Bitmap frame=retriever.getFrameAtTime(0,android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC);if(frame==null)return null;android.graphics.Bitmap scaled=android.graphics.Bitmap.createScaledBitmap(frame,320,180,true);if(scaled!=frame)frame.recycle();return scaled;}finally{retriever.release();}}}catch(Exception ignored){}return null;
 }
 private TdApi.InputMessageContent mediaContent(java.io.File file,String mime){
  TdApi.InputFileLocal local=new TdApi.InputFileLocal(file.getAbsolutePath());TdApi.FormattedText caption=new TdApi.FormattedText("",new TdApi.TextEntity[0]);
  if(mime.equals("image/jpeg")||mime.equals("image/png")){android.graphics.BitmapFactory.Options bounds=new android.graphics.BitmapFactory.Options();bounds.inJustDecodeBounds=true;android.graphics.BitmapFactory.decodeFile(file.getPath(),bounds);if(bounds.outWidth>0&&bounds.outHeight>0){TdApi.InputPhoto photo=new TdApi.InputPhoto();photo.photo=local;photo.width=bounds.outWidth;photo.height=bounds.outHeight;photo.addedStickerFileIds=new int[0];TdApi.InputMessagePhoto content=new TdApi.InputMessagePhoto();content.photo=photo;content.caption=caption;return content;}}
  if(mime.equals("video/mp4")){android.media.MediaMetadataRetriever retriever=new android.media.MediaMetadataRetriever();try{retriever.setDataSource(file.getPath());TdApi.InputVideo video=new TdApi.InputVideo();video.video=local;video.addedStickerFileIds=new int[0];video.width=Integer.parseInt(retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));video.height=Integer.parseInt(retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));video.duration=(int)(Long.parseLong(retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION))/1000);TdApi.InputMessageVideo content=new TdApi.InputMessageVideo();content.video=video;content.caption=caption;return content;}catch(Exception ignored){}finally{try{retriever.release();}catch(Exception ignored){}}}
  TdApi.InputDocument document=new TdApi.InputDocument();document.document=local;TdApi.InputMessageDocument content=new TdApi.InputMessageDocument();content.document=document;content.caption=caption;return content;
 }
 void attachmentResult(android.content.Intent data){
  long id=attachmentChat;attachmentChat=0;if(id==0||data==null||data.getData()==null||!(state instanceof TdApi.AuthorizationStateReady))return;
  android.net.Uri uri=data.getData();new Thread(()->{java.io.File target=null;try{
   String mime=activity.getContentResolver().getType(uri);final String type=mime==null?"application/octet-stream":mime;
   String name="attachment";try(android.database.Cursor c=activity.getContentResolver().query(uri,new String[]{android.provider.OpenableColumns.DISPLAY_NAME},null,null,null)){if(c!=null&&c.moveToFirst())name=c.getString(0);}if(name==null)name="attachment";name=name.replaceAll("[^a-zA-Z0-9._-]","_");if(name.length()>100)name=name.substring(0,100);
   target=java.io.File.createTempFile("upload-","-"+name,activity.getCacheDir());try(java.io.InputStream in=activity.getContentResolver().openInputStream(uri);java.io.OutputStream out=new java.io.FileOutputStream(target)){if(in==null)throw new java.io.IOException();byte[] buf=new byte[65536];long total=0;int n;while((n=in.read(buf))!=-1){total+=n;if(total>50L*1024*1024)throw new java.io.IOException();out.write(buf,0,n);}}
   final java.io.File upload=target;final String displayName=name;final android.graphics.Bitmap thumbnail=preview(upload,type);final TdApi.InputMessageContent content=mediaContent(upload,type);
   activity.runOnUiThread(()->{if(activity.isFinishing()||activeChat!=id||!(state instanceof TdApi.AuthorizationStateReady)){upload.delete();return;}
    LinearLayout panel=new LinearLayout(activity);panel.setOrientation(LinearLayout.VERTICAL);TextView label=new TextView(activity);label.setText(displayName);panel.addView(label);if(thumbnail!=null){ImageView image=new ImageView(activity);image.setImageBitmap(thumbnail);image.setScaleType(ImageView.ScaleType.FIT_CENTER);panel.addView(image,new LinearLayout.LayoutParams(-1,dp(220)));}
    AlertDialog confirm=new AlertDialog.Builder(activity).setTitle("Send attachment?").setView(panel).setNegativeButton("Cancel",(d,w)->upload.delete()).setOnCancelListener(d->upload.delete()).setPositiveButton("Send",(d,w)->{if(activeChat!=id||!(state instanceof TdApi.AuthorizationStateReady)){upload.delete();return;}client.send(new TdApi.SendMessage(id,null,null,null,null,content),o->activity.runOnUiThread(()->{if(o instanceof TdApi.Message){TdApi.Message message=(TdApi.Message)o;String key=uploadKey(message.chatId,message.id);if(message.sendingState==null||finishedUploads.remove(key))upload.delete();else pendingUploads.put(key,upload);Toast.makeText(activity,"Attachment submitted",Toast.LENGTH_SHORT).show();if(activeChat==id&&activeRefresh!=null)activeRefresh.run();}else{upload.delete();Toast.makeText(activity,"Attachment not sent",Toast.LENGTH_SHORT).show();}}));}).create();confirm.show();confirm.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
   });
  }catch(Exception e){if(target!=null)target.delete();activity.runOnUiThread(()->Toast.makeText(activity,"Cannot read attachment (50 MB limit)",Toast.LENGTH_SHORT).show());}}).start();
 }
 private Runnable activeRefresh;
 private String filter="";
 void search(String value){filter=value.toLowerCase(java.util.Locale.ROOT);refresh();}
 private int dp(int n){return Math.round(n*activity.getResources().getDisplayMetrics().density);}
 void setVisible(boolean v){visible=v;contactsVisible=false;contactsGeneration++;callsVisible=false;callsGeneration++;if(v)refresh();}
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
   client=Client.create(o->{if(o instanceof TdApi.UpdateAuthorizationState){TdApi.AuthorizationState next=((TdApi.UpdateAuthorizationState)o).authorizationState;activity.runOnUiThread(()->{state=next;showState();});}else if(o instanceof TdApi.UpdateMessageSendSucceeded){TdApi.UpdateMessageSendSucceeded u=(TdApi.UpdateMessageSendSucceeded)o;activity.runOnUiThread(()->finishUpload(u.message.chatId,u.oldMessageId));}else if(o instanceof TdApi.UpdateMessageSendFailed){TdApi.UpdateMessageSendFailed u=(TdApi.UpdateMessageSendFailed)o;activity.runOnUiThread(()->finishUpload(u.message.chatId,u.oldMessageId));}else if(o instanceof TdApi.UpdateNewMessage){TdApi.Message m=((TdApi.UpdateNewMessage)o).message;activity.runOnUiThread(()->{if(activeChat==m.chatId&&activeRefresh!=null)activeRefresh.run();});}else if(o instanceof TdApi.UpdateChatReadInbox){TdApi.UpdateChatReadInbox u=(TdApi.UpdateChatReadInbox)o;activity.runOnUiThread(()->{unread.put(u.chatId,u.unreadCount);refresh();});}},null,null);
   refresh();
  }catch(Client.ExecutionException|RuntimeException|LinkageError e){body.setText("TDLib initialization failed");}
 }
 void refresh(){if(!visible||contactsVisible||callsVisible)return;boolean ready=state instanceof TdApi.AuthorizationStateReady;connect.setText(ready?"Refresh chats":"Connect Telegram");body.setText(ready&&!titles.isEmpty()?"Your chats":status);rows.removeAllViews();if(!ready)return;for(Map.Entry<Long,String> entry:titles.entrySet()){long id=entry.getKey();String name=entry.getValue();if(!name.toLowerCase(java.util.Locale.ROOT).contains(filter))continue;LinearLayout row=new LinearLayout(activity);row.setGravity(android.view.Gravity.CENTER_VERTICAL);row.setPadding(dp(8),dp(8),dp(8),dp(8));TextView avatar=new TextView(activity);avatar.setGravity(android.view.Gravity.CENTER);avatar.setTextColor(-1);avatar.setTextSize(20);avatar.setText(name.isEmpty()?"?":new String(Character.toChars(name.codePointAt(0))));avatar.setBackground(bg(0xff3858a8,28));row.addView(avatarFrame(id,avatar,48,false),new LinearLayout.LayoutParams(dp(48),dp(48)));TextView label=new TextView(activity);label.setText(name+(unread.getOrDefault(id,0)>0?"  • "+unread.get(id):""));label.setTextColor(body.getCurrentTextColor());label.setTextSize(17);label.setPadding(dp(12),0,0,0);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));row.setOnClickListener(v->openChat(id,name));rows.addView(row);}}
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
   status="Connected. Loading chats…";refresh();load();if(contactsVisible)showContacts();else if(callsVisible)showCalls();
  }else{status="Additional Telegram authorization required. This state is not supported in this experimental version.";refresh();}
 }
 private interface Submit{void accept(String v);}
 private void prompt(String title,String hint,int type,Submit submit){
  boolean phone=type==InputType.TYPE_CLASS_PHONE;
  dialog=new android.app.Dialog(activity,android.R.style.Theme_Material_NoActionBar);
  LinearLayout panel=new LinearLayout(activity);panel.setOrientation(LinearLayout.VERTICAL);panel.setGravity(android.view.Gravity.CENTER_HORIZONTAL);panel.setPadding(dp(24),dp(32),dp(24),dp(24));panel.setBackgroundColor(0xff111111);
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
 void showCalls(){
  callsVisible=true;final int generation=++callsGeneration;
  rows.removeAllViews();connect.setText("Refresh call history");
  if(!(state instanceof TdApi.AuthorizationStateReady)){body.setText("Connect Telegram to view call history");connect.setText("Connect Telegram");return;}
  body.setText("Loading call history…");
  client.send(new TdApi.SearchCallMessages("",50,false),o->activity.runOnUiThread(()->{
   if(!callsVisible||generation!=callsGeneration||activity.isFinishing()||!(state instanceof TdApi.AuthorizationStateReady))return;
   if(!(o instanceof TdApi.FoundMessages)){body.setText("Unable to load call history");return;}
   TdApi.Message[] messages=((TdApi.FoundMessages)o).messages;
   body.setText(messages.length==0?"No calls found":"Recent calls · New calls not supported yet");
   for(TdApi.Message m:messages){if(!(m.content instanceof TdApi.MessageCall))continue;
    TdApi.MessageCall call=(TdApi.MessageCall)m.content;TextView row=new TextView(activity);row.setTextColor(body.getCurrentTextColor());row.setTextSize(16);row.setPadding(dp(12),dp(12),dp(12),dp(12));
    String detail=(call.isVideo?"Video":"Voice")+" · "+(m.isOutgoing?"Outgoing":"Incoming")+" · "+call.duration+" s"+"\n"+java.text.DateFormat.getDateTimeInstance().format(new java.util.Date(m.date*1000L));
    row.setText(detail);rows.addView(row);
    client.send(new TdApi.GetChat(m.chatId),c->activity.runOnUiThread(()->{if(callsVisible&&generation==callsGeneration&&c instanceof TdApi.Chat)row.setText(((TdApi.Chat)c).title+"\n"+detail);}));
   }
  }));
 }
 void showContacts(){
  contactsVisible=true; final int generation=++contactsGeneration;
  rows.removeAllViews();connect.setText("Refresh contacts");
  if(!(state instanceof TdApi.AuthorizationStateReady)){body.setText("Connect Telegram to load contacts");connect.setText("Connect Telegram");return;}
  body.setText("Loading Telegram contacts…");
  client.send(new TdApi.GetContacts(),o->activity.runOnUiThread(()->{
   if(!contactsVisible||generation!=contactsGeneration||activity.isFinishing()||!(state instanceof TdApi.AuthorizationStateReady))return;
   if(!(o instanceof TdApi.Users)){body.setText("Unable to load contacts");return;}
   long[] ids=((TdApi.Users)o).userIds;body.setText(ids.length==0?"No Telegram contacts":"Telegram contacts");
   for(long uid:ids)client.send(new TdApi.GetUser(uid),u->activity.runOnUiThread(()->{
    if(!contactsVisible||generation!=contactsGeneration||activity.isFinishing()||!(state instanceof TdApi.AuthorizationStateReady)||!(u instanceof TdApi.User))return;
    TdApi.User user=(TdApi.User)u;String name=(user.firstName+" "+user.lastName).trim();final String label=name.isEmpty()?"Telegram contact":name;
    Button row=new Button(activity);row.setAllCaps(false);row.setText(label);rows.addView(row);
    row.setOnClickListener(v->{if(!(state instanceof TdApi.AuthorizationStateReady))return;client.send(new TdApi.CreatePrivateChat(uid,false),c->activity.runOnUiThread(()->{if(!contactsVisible||generation!=contactsGeneration||activity.isFinishing())return;if(c instanceof TdApi.Chat){TdApi.Chat chat=(TdApi.Chat)c;openChat(chat.id,chat.title);}else Toast.makeText(activity,"Unable to open contact",Toast.LENGTH_SHORT).show();}));});
   }));
  }));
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
  android.app.Dialog chatDialog=new android.app.Dialog(activity,android.R.style.Theme_Material_NoActionBar);
  LinearLayout panel=new LinearLayout(activity);panel.setOrientation(LinearLayout.VERTICAL);panel.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{0xff101827,0xff272344,0xff101827}));
  panel.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
  LinearLayout header=new LinearLayout(activity);header.setGravity(android.view.Gravity.CENTER_VERTICAL);header.setPadding(dp(12),dp(8),dp(12),dp(8));header.setBackground(bg(0xe6202c40,20));
  TextView back=new TextView(activity);back.setText("‹");back.setTextSize(32);back.setTextColor(-1);back.setGravity(17);back.setContentDescription("Back");header.addView(back,new LinearLayout.LayoutParams(dp(44),dp(48)));back.setOnClickListener(v->chatDialog.dismiss());
  TextView avatar=new TextView(activity);avatar.setText(name.isEmpty()?"?":new String(Character.toChars(name.codePointAt(0))));avatar.setTextColor(-1);avatar.setTextSize(20);avatar.setGravity(17);avatar.setBackground(bg(0xff6556bb,24));header.addView(avatarFrame(id,avatar,44,true),new LinearLayout.LayoutParams(dp(44),dp(44)));
  TextView title=new TextView(activity);title.setText(name);title.setTextColor(-1);title.setTextSize(18);title.setMaxLines(1);title.setEllipsize(android.text.TextUtils.TruncateAt.END);title.setPadding(dp(12),0,0,0);header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  TextView reload=new TextView(activity);reload.setText("↻");reload.setTextColor(-1);reload.setTextSize(26);reload.setGravity(17);reload.setContentDescription("Refresh messages");header.addView(reload,new LinearLayout.LayoutParams(dp(44),dp(48)));panel.addView(header);
  ScrollView scroll=new ScrollView(activity);scroll.setFillViewport(true);LinearLayout history=new LinearLayout(activity);history.setOrientation(LinearLayout.VERTICAL);history.setPadding(dp(12),dp(12),dp(12),dp(12));scroll.addView(history);
  panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout composer=new LinearLayout(activity);composer.setGravity(android.view.Gravity.CENTER_VERTICAL);composer.setPadding(dp(12),dp(8),dp(12),dp(8));composer.setBackground(bg(0xe6202c40,24));
  TextView attach=new TextView(activity);attach.setText("＋");attach.setTextColor(-1);attach.setTextSize(26);attach.setGravity(17);attach.setContentDescription("Attach file");composer.addView(attach,new LinearLayout.LayoutParams(dp(44),dp(48)));attach.setOnClickListener(v->{attachmentChat=id;android.content.Intent picker=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);picker.setType("*/*");picker.addCategory(android.content.Intent.CATEGORY_OPENABLE);try{activity.startActivityForResult(picker,43);}catch(android.content.ActivityNotFoundException e){attachmentChat=0;}});
  EditText draft=new EditText(activity);draft.setHint("Message…");draft.setHintTextColor(0xffaab6c9);draft.setTextColor(-1);draft.setTextSize(16);draft.setMaxLines(4);draft.setSaveEnabled(false);draft.setPadding(dp(16),dp(10),dp(16),dp(10));draft.setBackground(bg(0xff303d52,24));composer.addView(draft,new LinearLayout.LayoutParams(0,-2,1));
  TextView sendButton=new TextView(activity);sendButton.setText("➤");sendButton.setTextColor(-1);sendButton.setTextSize(24);sendButton.setGravity(17);sendButton.setContentDescription("Send message");sendButton.setBackground(bg(0xff6556bb,24));LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(dp(48),dp(48));sp.setMargins(dp(8),0,0,0);composer.addView(sendButton,sp);panel.addView(composer);
  chatDialog.setContentView(panel);chatDialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);chatDialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);chatDialog.show();chatDialog.getWindow().setLayout(-1,-1);if(android.os.Build.VERSION.SDK_INT>=31&&activity.getWindowManager().isCrossWindowBlurEnabled()){chatDialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_BLUR_BEHIND);android.view.WindowManager.LayoutParams attrs=chatDialog.getWindow().getAttributes();attrs.setBlurBehindRadius(dp(24));chatDialog.getWindow().setAttributes(attrs);panel.setBackgroundColor(0xc0101827);}
  Runnable fetch=()->{
   if(!(state instanceof TdApi.AuthorizationStateReady)||!chatDialog.isShowing())return;
   client.send(new TdApi.GetChatHistory(id,0,0,50,false),o->activity.runOnUiThread(()->{
    if(!chatDialog.isShowing()||!(state instanceof TdApi.AuthorizationStateReady))return;
    if(!(o instanceof TdApi.Messages)){history.removeAllViews();TextView error=new TextView(activity);error.setText("Unable to load messages");history.addView(error);return;}
    TdApi.Message[] messages=((TdApi.Messages)o).messages;
    history.removeAllViews();
    for(int i=messages.length-1;i>=0;i--){TdApi.Message m=messages[i];if(m==null)continue;TextView bubble=new TextView(activity);bubble.setText((m.content instanceof TdApi.MessageText?((TdApi.MessageText)m.content).text.text:"[Non-text message]")+"\n"+new java.text.SimpleDateFormat("HH:mm",java.util.Locale.getDefault()).format(new java.util.Date(m.date*1000L)));bubble.setTextColor(-1);bubble.setTextIsSelectable(true);bubble.setPadding(dp(12),dp(9),dp(12),dp(9));bubble.setMaxWidth(dp(240));bubble.setBackground(bg(m.isOutgoing?0xff6354bb:0xff263347,16));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,-2);bp.gravity=m.isOutgoing?android.view.Gravity.END:android.view.Gravity.START;bp.setMargins(0,dp(4),0,dp(4));history.addView(bubble,bp);}
    if(messages.length==0){TextView empty=new TextView(activity);empty.setText("No messages");history.addView(empty);}scroll.post(()->scroll.fullScroll(android.view.View.FOCUS_DOWN));
   }));
  };
  activeChat=id;activeRefresh=fetch;chatDialog.setOnDismissListener(d->{activeChat=0;activeRefresh=null;headerPhoto=null;});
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
   for(long id:ids)client.send(new TdApi.GetChat(id),c->{if(c instanceof TdApi.Chat){TdApi.Chat chat=(TdApi.Chat)c;activity.runOnUiThread(()->{titles.put(chat.id,chat.title);unread.put(chat.id,chat.unreadCount);if(chat.photo!=null)photoIds.put(chat.id,chat.photo.small.id);status=android.text.TextUtils.join("\n\n",titles.values())+"\n\nTap Connect Telegram to select a chat.";refresh();});}});
  }));
 }
}
