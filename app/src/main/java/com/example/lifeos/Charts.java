package com.example.lifeos;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.*;

public class Charts extends View {
    Paint p=new Paint(3); int mode=0;
    public Charts(Context c,int m){super(c);mode=m;}
    @Override protected void onDraw(Canvas c){
        super.onDraw(c); float w=getWidth(),h=getHeight();
        p.setColor(Color.rgb(242,246,252)); c.drawRoundRect(0,0,w,h,28,28,p);
        if(mode==0) drawWeek(c,w,h); else if(mode==1) drawMonth(c,w,h); else drawFocus(c,w,h);
    }
    void drawWeek(Canvas c,float w,float h){
        p.setColor(Color.rgb(77,93,119));p.setTextSize(28);p.setTypeface(Typeface.DEFAULT_BOLD);
        c.drawText("Weekly consistency",22,38,p);
        p.setTextSize(12);p.setTypeface(Typeface.DEFAULT);
        c.drawText("Daily routine completion",22,58,p);
        float base=h-30, top=86, gap=(w-44)/7f, bw=gap*.52f;
        Calendar cal=Calendar.getInstance(); cal.add(Calendar.DAY_OF_YEAR,-6);
        for(int i=0;i<7;i++){
            int score=Store.scoreFor(getContext(),cal);
            float bh=(base-top)*score/100f;
            p.setColor(Color.rgb(87,132,197)); c.drawRoundRect(22+i*gap,base-bh,22+i*gap+bw,base,9,9,p);
            p.setColor(Color.rgb(77,93,119));p.setTextSize(10);
            c.drawText(score+"%",22+i*gap,base-bh-7,p);
            c.drawText(new java.text.SimpleDateFormat("EE",Locale.US).format(cal.getTime()).substring(0,1),22+i*gap+3,base+17,p);
            cal.add(Calendar.DAY_OF_YEAR,1);
        }
    }
    void drawFocus(Canvas c,float w,float h){
        p.setColor(Color.rgb(77,93,119));p.setTextSize(25);p.setTypeface(Typeface.DEFAULT_BOLD);
        c.drawText("Where to focus",22,34,p);p.setTextSize(11);p.setTypeface(Typeface.DEFAULT);
        c.drawText("Today's completion by life area",22,52,p);
        java.util.LinkedHashMap<String,int[]> map=new java.util.LinkedHashMap<>();
        for(Task t:Store.tasks(getContext())){
            if(!map.containsKey(t.category)) map.put(t.category,new int[]{0,0});
            int[] v=map.get(t.category);v[1]++;if(Store.checked(getContext(),Store.today(),t.id))v[0]++;
        }
        int idx=0;float top=72, rowH=22;
        for(java.util.Map.Entry<String,int[]> e:map.entrySet()){
            if(idx>=6)break;
            int[] v=e.getValue();float pct=v[1]==0?0:v[0]*100f/v[1];
            float y=top+idx*rowH;
            p.setColor(Color.rgb(77,93,119));p.setTextSize(10);c.drawText(e.getKey(),22,y+10,p);
            float x=115, width=Math.max(30,w-175);
            p.setColor(Color.rgb(220,229,240));c.drawRoundRect(x,y,x+width,y+9,5,5,p);
            p.setColor(Color.rgb(65,119,190));c.drawRoundRect(x,y,x+width*pct/100f,y+9,5,5,p);
            p.setColor(Color.rgb(77,93,119));c.drawText(v[0]+"/"+v[1],x+width+8,y+9,p);
            idx++;
        }
        if(idx==0){p.setColor(Color.rgb(105,122,145));p.setTextSize(11);c.drawText("Add routine habits to see category insights.",22,85,p);}
    }

    void drawMonth(Canvas c,float w,float h){
        p.setColor(Color.rgb(77,93,119));p.setTextSize(25);p.setTypeface(Typeface.DEFAULT_BOLD);
        c.drawText("Yearly consistency",22,34,p); p.setTextSize(11);p.setTypeface(Typeface.DEFAULT);
        c.drawText("Each square is one day • darker means more habits completed",22,52,p);
        float gap=2.5f, left=22, top=70;
        float cell=Math.min(10f,(w-44-52*gap)/53f);
        Calendar cal=Calendar.getInstance();cal.add(Calendar.DAY_OF_YEAR,-364);
        // Align the first square to its weekday, as in a contribution graph.
        int offset=cal.get(Calendar.DAY_OF_WEEK)-1;
        for(int i=0;i<365;i++){
            int score=Store.scoreFor(getContext(),cal);
            int color=score==0?Color.rgb(224,231,239):score<35?Color.rgb(196,216,239):score<70?Color.rgb(119,164,216):Color.rgb(42,105,180);
            int slot=i+offset, col=slot/7, row=slot%7;
            p.setColor(color);
            float x=left+col*(cell+gap), y=top+row*(cell+gap);
            c.drawRoundRect(x,y,x+cell,y+cell,2,2,p);
            cal.add(Calendar.DAY_OF_YEAR,1);
        }
        p.setColor(Color.rgb(105,122,145));p.setTextSize(9);
        c.drawText("365-day habit history",left,top+7*(cell+gap)+12,p);
    }
}
