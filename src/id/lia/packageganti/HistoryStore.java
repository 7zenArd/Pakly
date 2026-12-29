package id.lia.packageganti;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;

final class HistoryStore {
    private static final String PREF="pakly_history", KEY="builds";
    static JSONArray read(Context context){
        try{return new JSONArray(context.getSharedPreferences(PREF,Context.MODE_PRIVATE).getString(KEY,"[]"));}
        catch(Exception e){return new JSONArray();}
    }
    static void add(Context context,String label,String original,String target,long bytes,long time){
        try{
            JSONArray old=read(context), items=new JSONArray();JSONObject entry=new JSONObject();
            entry.put("label",label);entry.put("original",original);entry.put("target",target);entry.put("bytes",bytes);entry.put("time",time);items.put(entry);
            for(int i=0;i<old.length()&&i<49;i++)items.put(old.getJSONObject(i));
            context.getSharedPreferences(PREF,Context.MODE_PRIVATE).edit().putString(KEY,items.toString()).apply();
        }catch(Exception ignored){}
    }
    static void clear(Context context){context.getSharedPreferences(PREF,Context.MODE_PRIVATE).edit().remove(KEY).apply();}
}
