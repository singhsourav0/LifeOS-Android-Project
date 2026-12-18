package com.example.lifeos;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.*;

public final class Store {
    private static final String PREF="lifeos_store", TASKS="tasks";
    private Store(){}
    static SharedPreferences p(Context c){ return c.getSharedPreferences(PREF, Context.MODE_PRIVATE); }
    static String today(){ return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()); }
    static List<Task> tasks(Context c){
        ArrayList<Task> out=new ArrayList<>();
        try {
            JSONArray a=new JSONArray(p(c).getString(TASKS,null));
            for(int i=0;i<a.length();i++){ JSONObject o=a.getJSONObject(i);
                out.add(new Task(o.getString("id"),o.getString("title"),o.getString("time"),o.getString("category"),o.optBoolean("reminder",false)));
            }
        } catch(Exception e) { out=defaults(); saveTasks(c,out); }
        if(out.isEmpty()){ out=defaults(); saveTasks(c,out); }
        return out;
    }
    static ArrayList<Task> defaults(){
        ArrayList<Task> a=new ArrayList<>();
        a.add(new Task("wake","Wake up","06:00 AM","Routine",true));
        a.add(new Task("exercise","Exercise / gym","06:30–07:30 AM","Fitness",true));
        a.add(new Task("breakfast","Breakfast","07:30 AM","Health",false));
        a.add(new Task("study_morning","Deep study","08:00–10:00 AM","Study",true));
        a.add(new Task("shorts","No Shorts / Reels before 10:30 AM","Before 10:30 AM","Discipline",false));
        a.add(new Task("lunch","Lunch","01:00 PM","Health",false));
        a.add(new Task("study_afternoon","Afternoon study","02:00–04:00 PM","Study",true));
        a.add(new Task("reading","Reading","06:00 PM","Growth",false));
        a.add(new Task("study_night","Night study","07:00–09:00 PM","Study",true));
        a.add(new Task("dinner","Dinner","09:00 PM","Health",false));
        a.add(new Task("review","Plan tomorrow / review","09:30 PM","Reflection",false));
        a.add(new Task("sleep","Sleep on time","10:30 PM","Recovery",true));
        return a;
    }
    static void saveTasks(Context c,List<Task> tasks){
        JSONArray a=new JSONArray();
        try { for(Task t:tasks){ JSONObject o=new JSONObject(); o.put("id",t.id);o.put("title",t.title);o.put("time",t.time);o.put("category",t.category);o.put("reminder",t.reminder);a.put(o);} } catch(Exception ignored){}
        p(c).edit().putString(TASKS,a.toString()).apply();
    }
    static boolean checked(Context c,String date,String id){ return p(c).getBoolean("d_"+date+"_"+id,false); }
    static void set(Context c,String date,String id,boolean value){ p(c).edit().putBoolean("d_"+date+"_"+id,value).apply(); }
    static int done(Context c,String date){ int n=0; for(Task t:tasks(c)) if(checked(c,date,t.id)) n++; return n; }
    static int total(Context c){ return tasks(c).size(); }
    static int score(Context c,String date){ int n=total(c); return n==0?0:Math.round(done(c,date)*100f/n); }
    static int scoreFor(Context c,Calendar cal){ return score(c,new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(cal.getTime())); }
    static String exportCsv(Context c){
        StringBuilder b=new StringBuilder("date,task,time,category,completed\n");
        List<Task> ts=tasks(c);
        Calendar cal=Calendar.getInstance(); cal.add(Calendar.DAY_OF_YEAR,-364);
        SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
        for(int i=0;i<365;i++){ String d=f.format(cal.getTime()); for(Task t:ts){ b.append(d).append(",\"").append(t.title.replace("\"","\"\"")).append("\",\"").append(t.time).append("\",").append(t.category).append(",").append(checked(c,d,t.id)).append("\n"); } cal.add(Calendar.DAY_OF_YEAR,1);}
        return b.toString();
    }
}
