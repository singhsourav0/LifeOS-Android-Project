package com.example.lifeos;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class LifeWidgetProvider extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for(int id:ids) updateOne(c,m,id);
    }
    public static void updateAll(Context c) {
        AppWidgetManager m=AppWidgetManager.getInstance(c);
        int[] ids=m.getAppWidgetIds(new ComponentName(c,LifeWidgetProvider.class));
        for(int id:ids) updateOne(c,m,id);
    }
    private static void updateOne(Context c,AppWidgetManager m,int id) {
        int done=Store.done(c,Store.today()), total=Store.total(c), score=Store.score(c,Store.today());
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.life_widget);
        v.setTextViewText(R.id.life_widget_date,new SimpleDateFormat("EEEE, d MMM",Locale.getDefault()).format(Calendar.getInstance().getTime()));
        v.setTextViewText(R.id.life_widget_score,score+"%");
        v.setTextViewText(R.id.life_widget_count,done+" / "+total+" habits");
        v.setProgressBar(R.id.life_widget_progress,100,score,false);
        int streak=0; Calendar day=Calendar.getInstance();
        while(streak<365 && Store.scoreFor(c,day)>0){streak++;day.add(Calendar.DAY_OF_YEAR,-1);}
        v.setTextViewText(R.id.life_widget_streak,streak+" day streak  •  Tap to open LifeOS");
        Intent launch=new Intent(c,MainActivity.class);
        PendingIntent pi=PendingIntent.getActivity(c,0,launch,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.life_widget_root,pi);
        m.updateAppWidget(id,v);
    }
}
