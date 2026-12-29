package org.nightx.nightgram;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
final class Attheme {
 static final Set<String> KEYS=new HashSet<>(Arrays.asList("windowBackgroundWhite","windowBackgroundWhiteBlackText","windowBackgroundWhiteGrayText","actionBarDefault","actionBarDefaultTitle","chats_menuBackground","chats_menuItemText","chats_actionBackground","chats_actionIcon"));
 static Map<String,Integer> read(InputStream in) throws IOException {
  ByteArrayOutputStream bytes=new ByteArrayOutputStream();
  byte[] buf=new byte[4096]; int n;
  while((n=in.read(buf))!=-1){if(bytes.size()+n>1048576)throw new IOException("Theme exceeds 1 MiB");bytes.write(buf,0,n);}
  Map<String,Integer> out=new HashMap<>();
  for(String line:new String(bytes.toByteArray(),StandardCharsets.UTF_8).split("\\r?\\n")){
   if(line.startsWith("WPS"))break;
   int i=line.indexOf('=');if(i<1)continue;
   String key=line.substring(0,i).trim(),v=line.substring(i+1).trim();
   if(!KEYS.contains(key))continue;
   try{int c;if(v.matches("#[0-9a-fA-F]{6}"))c=(int)(0xff000000L|Long.parseLong(v.substring(1),16));else if(v.matches("#[0-9a-fA-F]{8}"))c=(int)Long.parseLong(v.substring(1),16);else c=Integer.parseInt(v);out.put(key,c);}catch(NumberFormatException ignored){}
  }
  if(out.isEmpty())throw new IOException("No supported theme colors");
  return out;
 }
}
