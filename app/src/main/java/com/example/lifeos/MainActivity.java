package com.example.lifeos;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.text.*;

public class MainActivity extends Activity {
    LinearLayout root, list, heroCard;
    TextView scoreText, countText;
    static final int EXPORT=88;
    int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    int ink=Color.rgb(31,45,66), muted=Color.rgb(105,122,145), blue=Color.rgb(65,119,190);
    @Override public void onCreate(Bundle b){super.onCreate(b); getWindow().setStatusBarColor(Color.rgb(239,244,250));getWindow().setNavigationBarColor(Color.rgb(239,244,250));getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR); build(); askNotifications();}
    void askNotifications(){ if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},7); }
    GradientDrawable bg(int color,int radius,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke>0)d.setStroke(dp(1),stroke);return d;}
    TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,1);return t;}
    LinearLayout card(){LinearLayout x=new LinearLayout(this);x.setOrientation(1);x.setPadding(dp(16),dp(15),dp(16),dp(15));x.setBackground(bg(Color.WHITE,22,Color.rgb(228,235,244)));return x;}
    void build(){
        ScrollView scroll=new ScrollView(this); root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(17),dp(17),dp(17),dp(28));root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(239,245,252),Color.rgb(226,235,247)}));scroll.addView(root);setContentView(scroll);
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setOrientation(0);
        LinearLayout left=new LinearLayout(this);left.setOrientation(1);TextView eyebrow=text("PERSONAL LIFE OS  /  DAILY SYSTEM",10,muted,true);left.addView(eyebrow);left.addView(text("Your day, intentionally.",24,ink,true));header.addView(left,new LinearLayout.LayoutParams(0,-2,1));
        TextView edit=text("EDIT ROUTINE",10,blue,true);edit.setPadding(dp(10),dp(10),dp(10),dp(10));edit.setBackground(bg(Color.WHITE,14,Color.rgb(220,230,243)));edit.setOnClickListener(v->editRoutine());header.addView(edit);root.addView(header);space(16);
        heroCard=card();LinearLayout hero=heroCard;hero.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(31,55,86),Color.rgb(70,105,151)}));
        hero.addView(text(new SimpleDateFormat("EEEE, d MMMM",Locale.getDefault()).format(new Date()).toUpperCase(),10,Color.rgb(204,220,239),true));
        scoreText=text("0%",36,Color.WHITE,true);hero.addView(scoreText);
        countText=text("0 of 12 habits completed",12,Color.rgb(218,230,245),false);hero.addView(countText);
        ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(100);pb.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.rgb(154,198,250)));LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,dp(7));pp.topMargin=dp(12);hero.addView(pb,pp);hero.setTag(pb);root.addView(hero);space(12);
        LinearLayout metrics=new LinearLayout(this);metrics.setOrientation(0);
        metrics.addView(metric("STREAK",streak()+" days"),new LinearLayout.LayoutParams(0,-2,1));View spacer=new View(this);metrics.addView(spacer,new LinearLayout.LayoutParams(dp(9),1));metrics.addView(metric("TODAY'S FOCUS",studyDone()+" sessions"),new LinearLayout.LayoutParams(0,-2,1));root.addView(metrics);space(14);
        root.addView(text("TODAY'S ROUTINE",16,ink,true));space(8);
        list=new LinearLayout(this);list.setOrientation(1);root.addView(list);
        root.addView(text("CONSISTENCY & INSIGHTS",16,ink,true));space(8);
        Charts week=new Charts(this,0);root.addView(week,new LinearLayout.LayoutParams(-1,dp(190)));space(10);
        Charts month=new Charts(this,1);root.addView(month,new LinearLayout.LayoutParams(-1,dp(170)));space(10);
        Charts focus=new Charts(this,2);root.addView(focus,new LinearLayout.LayoutParams(-1,dp(220)));space(10);
        LinearLayout tools=card();tools.addView(text("YOUR DATA",15,ink,true));spaceInside(tools,8);
        Button export=button("Export 365-day history (CSV)");export.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("text/csv");i.putExtra(Intent.EXTRA_TITLE,"lifeos-history-"+Store.today()+".csv");startActivityForResult(i,EXPORT);});tools.addView(export);
        Button reminders=button("Enable routine reminders");reminders.setOnClickListener(v->{scheduleReminders();new AlertDialog.Builder(this).setMessage("Daily reminder alarms have been scheduled for routine items that have reminders enabled.").setPositiveButton("OK",null).show();});tools.addView(reminders);
        root.addView(tools);
        renderTasks();
    }
    void space(int h){View v=new View(this);root.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    void spaceInside(LinearLayout l,int h){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    LinearLayout metric(String label,String value){LinearLayout c=card();c.addView(text(label,10,muted,true));c.addView(text(value,21,ink,true));return c;}
    Button button(String s){Button b=new Button(this);b.setText(s);b.setTextSize(12);b.setAllCaps(false);b.setTextColor(ink);return b;}
    void renderTasks(){
        list.removeAllViews();String date=Store.today();List<Task> tasks=Store.tasks(this);
        String last="";
        for(Task task:tasks){
            if(!task.category.equals(last)){TextView cat=text(task.category.toUpperCase(),10,muted,true);cat.setPadding(dp(4),dp(13),0,dp(5));list.addView(cat);last=task.category;}
            LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(12),dp(8),dp(10),dp(8));row.setBackground(bg(Color.WHITE,16,Color.rgb(230,236,244)));
            LinearLayout info=new LinearLayout(this);info.setOrientation(1);TextView title=text(task.title,14,ink,true);TextView time=text(task.time,11,muted,false);info.addView(title);info.addView(time);row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            CheckBox cb=new CheckBox(this);cb.setButtonTintList(android.content.res.ColorStateList.valueOf(blue));cb.setChecked(Store.checked(this,date,task.id));row.addView(cb);cb.setOnCheckedChangeListener((b,checked)->{Store.set(this,date,task.id,checked);refreshStats();LifeWidgetProvider.updateAll(this);});
            row.setOnLongClickListener(v->{editTask(task);return true;});
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.bottomMargin=dp(6);list.addView(row,rp);
        }
        refreshStats();
    }
    void refreshStats(){
        int done=Store.done(this,Store.today()),total=Store.total(this),score=Store.score(this,Store.today());
        scoreText.setText(score+"%");countText.setText(done+" of "+total+" habits completed");
        ProgressBar pb=(ProgressBar)heroCard.getTag();pb.setProgress(score);
        // Rebuild analytics with current data.
        for(int i=0;i<root.getChildCount();i++) if(root.getChildAt(i) instanceof Charts) root.getChildAt(i).invalidate();
        if(list!=null){View parent=(View)list.getParent();parent.invalidate();}
    }
    int studyDone(){int n=0;for(Task t:Store.tasks(this))if(t.category.equals("Study")&&Store.checked(this,Store.today(),t.id))n++;return n;}
    int streak(){int s=0;Calendar c=Calendar.getInstance();for(int i=0;i<365;i++){if(Store.scoreFor(this,c)>0){s++;c.add(Calendar.DAY_OF_YEAR,-1);}else break;}return s;}
    void editRoutine(){
        List<Task> ts=Store.tasks(this);String[] names=new String[ts.size()+1];for(int i=0;i<ts.size();i++)names[i]=ts.get(i).title;names[ts.size()]="+ Add a new habit";
        new AlertDialog.Builder(this).setTitle("Edit your routine").setItems(names,(d,which)->{if(which==ts.size())addTask();else editTask(ts.get(which));}).setNeutralButton("Done",null).show();
    }
    void addTask(){
        LinearLayout box=new LinearLayout(this);box.setPadding(dp(18),dp(8),dp(18),0);box.setOrientation(1);
        EditText title=new EditText(this);title.setHint("Habit name");box.addView(title);
        EditText time=new EditText(this);time.setHint("Time (e.g. 06:00 AM)");box.addView(time);
        EditText category=new EditText(this);category.setHint("Category (Study, Fitness, Health...)");box.addView(category);
        new AlertDialog.Builder(this).setTitle("Add habit").setView(box).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{
            if(title.getText().length()>0){List<Task> a=Store.tasks(this);a.add(new Task("custom_"+System.currentTimeMillis(),title.getText().toString(),time.getText().toString(),category.getText().length()==0?"Routine":category.getText().toString(),false));Store.saveTasks(this,a);renderTasks();}
        }).show();
    }
    void editTask(Task task){
        LinearLayout box=new LinearLayout(this);box.setPadding(dp(18),dp(8),dp(18),0);box.setOrientation(1);
        EditText title=new EditText(this);title.setText(task.title);box.addView(title);
        EditText time=new EditText(this);time.setText(task.time);box.addView(time);
        EditText category=new EditText(this);category.setText(task.category);box.addView(category);
        CheckBox reminder=new CheckBox(this);reminder.setText("Enable daily reminder");reminder.setChecked(task.reminder);box.addView(reminder);
        new AlertDialog.Builder(this).setTitle("Edit habit").setView(box).setNegativeButton("Cancel",null).setNeutralButton("Delete",(d,w)->{List<Task>a=Store.tasks(this);for(int i=a.size()-1;i>=0;i--)if(a.get(i).id.equals(task.id))a.remove(i);Store.saveTasks(this,a);renderTasks();}).setPositiveButton("Save",(d,w)->{task.title=title.getText().toString();task.time=time.getText().toString();task.category=category.getText().toString();task.reminder=reminder.isChecked();List<Task> updated=Store.tasks(this); for(Task item:updated) if(item.id.equals(task.id)){item.title=task.title;item.time=task.time;item.category=task.category;item.reminder=task.reminder;} Store.saveTasks(this,updated);renderTasks();}).show();
    }
    void scheduleReminders(){
        if(android.os.Build.VERSION.SDK_INT>=26){android.app.NotificationManager nm=getSystemService(android.app.NotificationManager.class);nm.createNotificationChannel(new android.app.NotificationChannel("lifeos_reminders","Routine reminders",android.app.NotificationManager.IMPORTANCE_DEFAULT));}
        for(Task t:Store.tasks(this)) if(t.reminder){
            // Schedule at the first HH:MM time found in task's display string.
            java.util.regex.Matcher m=java.util.regex.Pattern.compile("(\\d{1,2}):(\\d{2})\\s*(AM|PM)",java.util.regex.Pattern.CASE_INSENSITIVE).matcher(t.time);
            if(m.find()){int hour=Integer.parseInt(m.group(1))%12;int minute=Integer.parseInt(m.group(2));if(m.group(3).equalsIgnoreCase("PM"))hour+=12;
                Calendar c=Calendar.getInstance();c.set(Calendar.HOUR_OF_DAY,hour);c.set(Calendar.MINUTE,minute);c.set(Calendar.SECOND,0);if(c.before(Calendar.getInstance()))c.add(Calendar.DAY_OF_YEAR,1);
                Intent in=new Intent(this,ReminderReceiver.class);in.putExtra("title",t.title);PendingIntent pi=PendingIntent.getBroadcast(this,t.id.hashCode(),in,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
                AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);am.setInexactRepeating(AlarmManager.RTC_WAKEUP,c.getTimeInMillis(),AlarmManager.INTERVAL_DAY,pi);
            }
        }
    }
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==EXPORT&&result==RESULT_OK&&data!=null){try(java.io.OutputStream o=getContentResolver().openOutputStream(data.getData())){o.write(Store.exportCsv(this).getBytes("UTF-8"));Toast.makeText(this,"History exported",Toast.LENGTH_LONG).show();}catch(Exception e){Toast.makeText(this,"Export failed: "+e.getMessage(),Toast.LENGTH_LONG).show();}}}
    @Override protected void onResume(){super.onResume();if(root!=null){renderTasks();LifeWidgetProvider.updateAll(this);}}
}
