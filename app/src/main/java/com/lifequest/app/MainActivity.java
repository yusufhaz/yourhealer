package com.lifequest.app;

import android.app.*;
import android.content.ContentValues;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.text.InputType;
import java.text.SimpleDateFormat;
import java.util.*;
import android.database.Cursor;
import android.database.sqlite.*;

public class MainActivity extends Activity {
    static final int BG=Color.rgb(8,13,20), PANEL=Color.rgb(17,25,36), PANEL2=Color.rgb(25,36,49),
            GREEN=Color.rgb(65,222,160), WHITE=Color.WHITE, MUTED=Color.rgb(150,170,190);
    DB db; LinearLayout root, list; TextView xpLabel, levelLabel, wakeLabel; int totalXp; String wakeTime="";
    @Override public void onCreate(Bundle b){super.onCreate(b); db=new DB(this); wakeTime=getPreferences(0).getString("wake",""); refresh();}
    String today(){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());}
    int level(){return (int)Math.floor(Math.sqrt(totalXp/100.0))+1;}
    int levelStart(){return (level()-1)*(level()-1)*100;}
    int nextLevel(){return level()*level()*100;}
    void refresh(){
        totalXp=db.totalXp(); root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(BG);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(false);
        LinearLayout page=new LinearLayout(this); page.setPadding(dp(20),dp(20),dp(20),dp(30)); page.setOrientation(1);
        TextView logo=text("LIFE QUEST  //  REAL LIFE LEVELING",12,GREEN,true); page.addView(logo);
        TextView title=text("PLAYER STATUS",26,WHITE,true); title.setPadding(0,dp(8),0,dp(4)); page.addView(title);
        TextView sub=text("Your life. Your quests. Your progress.",14,MUTED,false); page.addView(sub);
        LinearLayout card=panel(); card.setPadding(dp(16),dp(16),dp(16),dp(16)); card.setOrientation(1);
        TextView rank=text(rank(level())+" RANK  •  LEVEL "+level(),22,GREEN,true); card.addView(rank);
        TextView exp=text(totalXp+" TOTAL EXP",14,WHITE,true); exp.setPadding(0,dp(8),0,dp(10)); card.addView(exp);
        int xpIn=totalXp-levelStart(), xpNeed=nextLevel()-levelStart();
        TextView progress=text(xpIn+" / "+xpNeed+" EXP TO NEXT LEVEL",12,MUTED,false); card.addView(progress);
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); bar.setMax(Math.max(1,xpNeed)); bar.setProgress(Math.min(xpNeed,xpIn)); bar.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN)); bar.setMinimumHeight(dp(10)); card.addView(bar);
        TextView streak=text("Completed quests today: "+db.completedToday()+"   •   "+db.streak()+" day streak",13,MUTED,false); streak.setPadding(0,dp(12),0,0); card.addView(streak);
        page.addView(card,marginParams(0,16,0,12));
        LinearLayout wake=panel(); wake.setOrientation(1); wake.setPadding(dp(14),dp(12),dp(14),dp(12));
        wakeLabel=text("WAKE-UP TIME  "+(wakeTime.isEmpty()?"Not set":wakeTime),16,WHITE,true); wake.addView(wakeLabel);
        Button setWake=button("Set / update wake-up time"); setWake.setOnClickListener(v->wakeDialog()); wake.addView(setWake);
        page.addView(wake,marginParams(0,0,0,12));
        LinearLayout head=new LinearLayout(this); head.setGravity(Gravity.CENTER_VERTICAL);
        TextView daily=text("DAILY QUESTS",20,WHITE,true); head.addView(daily,new LinearLayout.LayoutParams(0,-2,1));
        Button add=button("+ ADD QUEST"); add.setOnClickListener(v->addDialog()); head.addView(add); page.addView(head);
        TextView info=text("Check a quest when you finish. EXP is awarded once per task each day.",12,MUTED,false); info.setPadding(0,dp(5),0,dp(10)); page.addView(info);
        list=new LinearLayout(this); list.setOrientation(1); page.addView(list);
        for(Task t:db.tasks()) addTaskRow(t);
        Button review=button("DAILY RESET / REVIEW"); review.setOnClickListener(v->reviewDialog()); page.addView(review,marginParams(0,12,0,0));
        TextView footer=text("Consistency over perfection.",13,GREEN,false); footer.setGravity(Gravity.CENTER); footer.setPadding(0,dp(18),0,0); page.addView(footer);
        scroll.addView(page); root.addView(scroll); setContentView(root);
        if(wakeTime.isEmpty()) wakeDialog();
    }
    void addTaskRow(Task t){
        LinearLayout row=panel(); row.setOrientation(1); row.setPadding(dp(14),dp(12),dp(14),dp(10));
        LinearLayout top=new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
        TextView name=text(t.name,17,WHITE,true); top.addView(name,new LinearLayout.LayoutParams(0,-2,1));
        TextView xp=text("+"+t.xp+" EXP",14,GREEN,true); top.addView(xp);
        row.addView(top);
        if(!t.detail.isEmpty()){TextView detail=text(t.detail,13,MUTED,false); detail.setPadding(0,dp(4),0,dp(8)); row.addView(detail);}
        CheckBox check=new CheckBox(this); check.setText(t.done?"QUEST COMPLETED":"Mark as completed"); check.setTextColor(t.done?GREEN:MUTED); check.setChecked(t.done);
        check.setButtonTintList(android.content.res.ColorStateList.valueOf(t.done?GREEN:MUTED));
        check.setOnCheckedChangeListener((button,checked)->{ if(checked){db.complete(t.id,t.xp,today()); Toast.makeText(this,"Quest completed! +"+t.xp+" EXP",Toast.LENGTH_SHORT).show();}else{db.uncomplete(t.id,today());} refresh();});
        row.addView(check);
        Button delete=button("REMOVE QUEST"); delete.setTextSize(11); delete.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Remove quest?").setMessage(t.name).setNegativeButton("Cancel",null).setPositiveButton("Remove",(d,w)->{db.deleteTask(t.id);refresh();}).show()); row.addView(delete);
        list.addView(row,marginParams(0,0,0,8));
    }
    void wakeDialog(){EditText input=new EditText(this); input.setHint("e.g. 05:30"); input.setText(wakeTime); input.setSingleLine(); new AlertDialog.Builder(this).setTitle("When did you wake up?").setMessage("Record your wake-up time. You can update it anytime.").setView(input).setPositiveButton("Save",(d,w)->{wakeTime=input.getText().toString().trim();getPreferences(0).edit().putString("wake",wakeTime).apply();refresh();}).setNegativeButton("Later",null).show();}
    void addDialog(){
        LinearLayout box=new LinearLayout(this); box.setOrientation(1); box.setPadding(dp(12),0,dp(12),0);
        EditText name=new EditText(this); name.setHint("Quest name (e.g. Push-up)"); box.addView(name);
        EditText detail=new EditText(this); detail.setHint("Details (e.g. 10 reps, 4 sets)"); box.addView(detail);
        EditText xp=new EditText(this); xp.setHint("EXP reward (suggested: 10–100)"); xp.setInputType(InputType.TYPE_CLASS_NUMBER); box.addView(xp);
        new AlertDialog.Builder(this).setTitle("Create daily quest").setView(box).setNegativeButton("Cancel",null).setPositiveButton("Add",(d,w)->{
            String n=name.getText().toString().trim(); int val=30; try{val=Integer.parseInt(xp.getText().toString());}catch(Exception ignored){}
            if(n.isEmpty()){Toast.makeText(this,"Enter a quest name",Toast.LENGTH_SHORT).show();return;}
            db.addTask(n,detail.getText().toString().trim(),Math.max(1,val)); refresh();
        }).show();
    }
    void reviewDialog(){new AlertDialog.Builder(this).setTitle("Daily Review").setMessage("Today completed: "+db.completedToday()+" quests\nTotal EXP: "+db.totalXp()+"\nLevel: "+level()+"\n\nQuests reset automatically each new day. Your EXP and level are permanent.").setPositiveButton("OK",null).show();}
    String rank(int l){if(l>=76)return "S";if(l>=51)return "A";if(l>=36)return "B";if(l>=21)return "C";if(l>=11)return "D";return "E";}
    LinearLayout panel(){LinearLayout l=new LinearLayout(this); l.setBackground(shape(PANEL,18)); return l;}
    Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(GREEN);b.setBackground(shape(PANEL2,12));return b;}
    TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    GradientDrawable shape(int c,int r){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(r));return g;}
    LinearLayout.LayoutParams marginParams(int l,int top,int r,int bottom){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(l,dp(top),r,dp(bottom));return p;}
    int dp(int n){return (int)(n*getResources().getDisplayMetrics().density);}
    static class Task{long id;String name,detail;int xp;boolean done;Task(long i,String n,String d,int x,boolean c){id=i;name=n;detail=d;xp=x;done=c;}}
    class DB extends SQLiteOpenHelper{
        DB(Activity a){super(a,"lifequest.db",null,1);}
        public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE tasks(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,detail TEXT,xp INTEGER,active INTEGER DEFAULT 1)");
            d.execSQL("CREATE TABLE completions(task_id INTEGER,day TEXT,xp INTEGER,PRIMARY KEY(task_id,day))");}
        public void onUpgrade(SQLiteDatabase d,int o,int n){}
        void addTask(String n,String detail,int xp){ContentValues c=new ContentValues();c.put("name",n);c.put("detail",detail);c.put("xp",xp);getWritableDatabase().insert("tasks",null,c);}
        ArrayList<Task> tasks(){ArrayList<Task>a=new ArrayList<>();Cursor c=getReadableDatabase().rawQuery("SELECT t.id,t.name,t.detail,t.xp,CASE WHEN x.task_id IS NULL THEN 0 ELSE 1 END FROM tasks t LEFT JOIN completions x ON t.id=x.task_id AND x.day=? WHERE t.active=1 ORDER BY t.id DESC",new String[]{today()});while(c.moveToNext())a.add(new Task(c.getLong(0),c.getString(1),c.getString(2),c.getInt(3),c.getInt(4)==1));c.close();return a;}
        void complete(long id,int xp,String day){ContentValues c=new ContentValues();c.put("task_id",id);c.put("day",day);c.put("xp",xp);getWritableDatabase().insertWithOnConflict("completions",null,c,SQLiteDatabase.CONFLICT_IGNORE);}
        void uncomplete(long id,String day){getWritableDatabase().delete("completions","task_id=? AND day=?",new String[]{""+id,day});}
        void deleteTask(long id){getWritableDatabase().delete("tasks","id=?",new String[]{""+id});getWritableDatabase().delete("completions","task_id=?",new String[]{""+id});}
        int totalXp(){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(xp),0) FROM completions",null);c.moveToFirst();int n=c.getInt(0);c.close();return n;}
        int completedToday(){Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM completions WHERE day=?",new String[]{today()});c.moveToFirst();int n=c.getInt(0);c.close();return n;}
        int streak(){Cursor c=getReadableDatabase().rawQuery("SELECT DISTINCT day FROM completions ORDER BY day DESC",null);ArrayList<String> days=new ArrayList<>();while(c.moveToNext())days.add(c.getString(0));c.close();if(days.size()==0)return 0;Calendar cal=Calendar.getInstance();String today=today();int count=0; if(!days.get(0).equals(today)){cal.add(Calendar.DATE,-1);if(!days.get(0).equals(new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(cal.getTime())))return 0;}for(String d:days){String expected=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(cal.getTime());if(!d.equals(expected))break;count++;cal.add(Calendar.DATE,-1);}return count;}
    }
}
