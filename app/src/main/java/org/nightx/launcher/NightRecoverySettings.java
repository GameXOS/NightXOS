package org.nightx.launcher;

import org.json.JSONObject;
import org.json.JSONException;

final class NightRecoverySettings {
    static final String[] KEYS = {"columns","wall","widget_height","icon_style"};
    static final int[] DEFAULTS = {4,0xff8678c9,110,0};
    static int[] decode(String input) throws JSONException {
        JSONObject obj = new JSONObject(input);
        if(obj.length()!=5 || !Integer.valueOf(1).equals(obj.get("schema")))
            throw new JSONException("Unsupported backup schema");
        int[] values = new int[KEYS.length];
        for(int i=0;i<KEYS.length;i++){
            Object v=obj.get(KEYS[i]);
            if(!(v instanceof Integer))throw new JSONException("Invalid integer");
            values[i]=(Integer)v;
        }
        if(values[0]!=4 && values[0]!=5)throw new JSONException("Invalid columns");
        if(values[2]<90 || values[2]>220)throw new JSONException("Invalid widget height");
        if(values[3]<0 || values[3]>3)throw new JSONException("Invalid icon style");
        return values;
    }
    static String encode(int[] values) throws JSONException {
        JSONObject obj=new JSONObject();
        obj.put("schema",1);
        for(int i=0;i<KEYS.length;i++)obj.put(KEYS[i],values[i]);
        String result=obj.toString();
        decode(result);
        return result;
    }
}
