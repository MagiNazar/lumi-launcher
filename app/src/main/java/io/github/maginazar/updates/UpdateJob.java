package io.github.maginazar.updates;

import android.app.*;
import android.app.job.*;
import android.content.*;
import java.util.concurrent.*;
import org.json.JSONObject;

public final class UpdateJob extends JobService {
    static final ExecutorService worker=Executors.newSingleThreadExecutor();
    static final int ID=3902;
    static final long DAY=86400000L;
    static void schedule(Context c){
        JobScheduler jobs=c.getSystemService(JobScheduler.class);
        SharedPreferences p=Feed.prefs(c);
        if(!p.getBoolean("auto",false)){jobs.cancel(ID); clear(c);return;}
        if(jobs.getPendingJob(ID)==null){
            JobInfo job=new JobInfo.Builder(ID,new ComponentName(c,UpdateJob.class))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPersisted(true).setPeriodic(DAY).build();
            if(jobs.schedule(job)!=JobScheduler.RESULT_SUCCESS)
                p.edit().putBoolean("auto",false).apply();
        }
    }
    static void clear(Context c){c.getSystemService(NotificationManager.class).cancel(ID);}
    static void alert(Context c,JSONObject r)throws Exception{
        SharedPreferences p=Feed.prefs(c);
        if(!p.getBoolean("auto",false)||!p.getBoolean("notify",true)||
            p.getLong("later",0)>System.currentTimeMillis()||p.getInt("shown",0)==r.getInt("code")
            ||p.getInt("skip",0)==r.getInt("code"))return;
        NotificationManager nm=c.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("updates","Updates",NotificationManager.IMPORTANCE_DEFAULT));
        if(!nm.areNotificationsEnabled() || nm.getNotificationChannel("updates").getImportance()==0)return;
        PendingIntent tap=PendingIntent.getActivity(c,ID,new Intent(c,Updates.class),
            PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        nm.notify(ID,new Notification.Builder(c,"updates").setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("Lumi learned some new tricks!").setContentText(r.getString("name")+" · See what’s new")
            .setContentIntent(tap).setAutoCancel(true).build());
        p.edit().putInt("shown",r.getInt("code")).apply();
    }
    static JSONObject refresh(Context c,boolean bg)throws Exception{
        SharedPreferences p=Feed.prefs(c);
        JSONObject r=Feed.latest(c,bg);
        Feed.check(c,bg,false);
        if(r!=null && r.getBoolean("preview")&&!p.getBoolean("preview",false))return null;
        p.edit().putString("release",r==null?null:r.toString()).putLong("checked",System.currentTimeMillis()).apply();
        if(r==null){clear(c);return null;}
        if(bg && r.getInt("code")!=p.getInt("skip",0)){
            alert(c,r);
            if(p.getBoolean("download",false) && (!p.getBoolean("wifi",true)||Feed.wifi(c))
                && (!Feed.apk(c).exists() || !r.getString("digest").equals(p.getString("ready",""))))
                Feed.download(c,r,true);
        }
        return r;
    }
    private Future<?> task;
    public boolean onStartJob(JobParameters params){
        task=worker.submit(()->{
            try{refresh(this,true);}catch(Exception ignored){/* Retry at the next scheduled check. */}
            finally{if(!Thread.currentThread().isInterrupted())jobFinished(params,false);}
        });
        return true;
    }
    public boolean onStopJob(JobParameters params){
        if(task!=null)task.cancel(true);
        return false;
    }
}
