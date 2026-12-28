package io.github.maginazar.updates;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.Date;
import org.json.JSONObject;

public final class Updates extends Activity {
    private SharedPreferences p;
    private LinearLayout list;
    private boolean busy;
    private String status="";
    public static void attach(Activity host,LinearLayout parent){
        Button b=new Button(host);
        b.setText("Updates");
        b.setOnClickListener(v->host.startActivity(new Intent(host,Updates.class)));
        parent.addView(b);
        UpdateJob.schedule(host);
    }
    public void onCreate(Bundle saved){
        super.onCreate(saved);
        p=Feed.prefs(this);
        ScrollView scroll=new ScrollView(this);
        list=new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(18*getResources().getDisplayMetrics().density);
        scroll.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(pad+i.getSystemWindowInsetLeft(),pad+i.getSystemWindowInsetTop(),
                pad+i.getSystemWindowInsetRight(),pad+i.getSystemWindowInsetBottom());
            return i;
        });
        scroll.addView(list);
        setContentView(scroll);
    }
    public void onResume(){super.onResume();render();}
    private void label(String text,int size){
        TextView t=new TextView(this);
        t.setText(text);t.setTextSize(size);t.setPadding(0,16,0,16);list.addView(t);
    }
    private void button(String name,Runnable action){
        Button b=new Button(this);b.setText(name);b.setEnabled(!busy);
        b.setOnClickListener(v->action.run());list.addView(b);
    }
    private void permission(){
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
    }
    private void toggle(String key,String name,boolean def){
        CheckBox t=new CheckBox(this);t.setText(name);t.setEnabled(!busy);
        t.setChecked(p.getBoolean(key,def));
        t.setOnCheckedChangeListener((v,on)->{
            p.edit().putBoolean(key,on).apply();
            if(key.equals("auto"))UpdateJob.schedule(this);
            if(key.equals("preview")){
                p.edit().remove("release").remove("shown").apply();
                UpdateJob.clear(this);
            }
            if(key.equals("notify")&&!on)UpdateJob.clear(this);
            if((key.equals("auto")||key.equals("notify"))&&on&&p.getBoolean("notify",true))permission();
            status="";render();
        });
        list.addView(t);
    }
    private void render(){
        list.removeAllViews();
        label("Updates",26);
        label("Checks contact GitHub, which receives your IP address. No care history or analytics are sent. Android will ask before installation.",16);
        toggle("auto","Check daily on a network",false);
        if(p.getBoolean("auto",false)){
            toggle("notify","Notify me about new versions",true);
            if(p.getBoolean("notify",true)&&!getSystemService(NotificationManager.class).areNotificationsEnabled())
                button("Allow notifications in Android",()->startActivity(new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,getPackageName())));
            toggle("download","Automatically download verified updates",false);
        }
        toggle("wifi","Download APKs over Wi-Fi only",true);
        toggle("preview","Include prereleases",false);
        if(p.contains("checked"))label("Last check · "+new Date(p.getLong("checked",0)),14);
        button("Check now",()->run(null,false));
        button("View changelog on GitHub",()->{
            try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(Feed.WEB)));}
            catch(ActivityNotFoundException e){label(Feed.WEB,16);}
        });
        if(!status.isEmpty())label(status,16);
        try{
            JSONObject r=new JSONObject(p.getString("release","{}"));
            if(!r.has("code")||r.getInt("code")<=Feed.installed(this).versionCode ||
                (r.getBoolean("preview")&&!p.getBoolean("preview",false)))return;
            int code=r.getInt("code");
            label(r.getString("name")+(r.getBoolean("preview")?" · Prerelease":""),18);
            if(p.getInt("skip",0)==code){
                button("Undo skipped version",()->{p.edit().remove("skip").remove("shown").apply();render();});
                return;
            }
            label(r.optString("notes"),16);
            if(Feed.apk(this).exists()&&r.getString("digest").equals(p.getString("ready","")))
                button("Verify and open Android installer",()->run(r,true));
            else button("Download and verify",()->run(r,false));
            button("Remind me after 24 hours",()->{
                p.edit().putLong("later",System.currentTimeMillis()+UpdateJob.DAY).remove("shown").apply();
                UpdateJob.clear(this);status="Reminder set for the next daily check after 24 hours.";render();
            });
            button("Skip this version",()->{p.edit().putInt("skip",code).apply();UpdateJob.clear(this);render();});
        }catch(Exception e){label("Check again to refresh release details.",16);}
    }
    private void run(JSONObject r,boolean install){
        if(!install&&r!=null&&p.getBoolean("wifi",true)&&!Feed.wifi(this)){
            status="Waiting for Wi-Fi. Try again when connected.";render();return;
        }
        busy=true;status=r==null?"Checking GitHub…":"Verifying update…";render();
        UpdateJob.worker.execute(()->{
            String result;
            boolean open=false;
            try{
                if(r==null)result=UpdateJob.refresh(this,false)==null?"No compatible update found.":"Release details refreshed.";
                else if(install){
                    Feed.verify(this,Feed.apk(this),r);
                    open=true;result="Verified.";
                }else{Feed.download(this,r,false);result="Verified and ready to install.";}
            }catch(Exception e){
                if(install)p.edit().remove("ready").apply();
                result=r==null?"Check failed. Try again later.":"Download or verification failed. Nothing was installed.";
            }
            boolean launch=open;
            String message=result;
            runOnUiThread(()->{
                if(isDestroyed()||isFinishing())return;
                busy=false;status=message;
                if(launch&&hasWindowFocus()&&r.optString("digest").equals(p.getString("ready",""))){
                    try{
                        if(!getPackageManager().canRequestPackageInstalls()){
                            status="Android requires approval for this source. Return here and tap install again if you approve.";
                            startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:"+getPackageName())));
                        }else startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(ApkProvider.uri(this),
                            "application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
                    }catch(RuntimeException e){status="Android could not open the installer.";}
                }
                render();
            });
        });
    }
}
