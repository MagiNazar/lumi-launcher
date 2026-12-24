package io.github.maginazar.lumi;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.Toast;

public final class LumiService extends Service {
    static boolean visible;
    private WindowManager wm;
    private WindowManager.LayoutParams pos;
    private Wolf pet;
    private float startX,startY,lastX;
    private int originX,originY,slop,dragPose;
    private boolean moved,held;
    private final Runnable hide=()->{ held=true; stopSelf(); };
    private final BroadcastReceiver screen=new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if(pet!=null) pet.awake(Intent.ACTION_SCREEN_ON.equals(intent.getAction()));
        }
    };
    @Override public IBinder onBind(Intent intent) { return null; }
    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("companion","Floating companion",NotificationManager.IMPORTANCE_LOW));
        PendingIntent settings=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);
        PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,LumiService.class).setAction("hide"),PendingIntent.FLAG_IMMUTABLE);
        startForeground(7,new Notification.Builder(this,"companion")
            .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Lumi is visible")
            .setContentText("Tap for settings or hold Lumi to hide.").setContentIntent(settings)
            .addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"Hide",stop).build())
            .setOngoing(true).build());
        IntentFilter f=new IntentFilter(Intent.ACTION_SCREEN_ON);
        f.addAction(Intent.ACTION_SCREEN_OFF);
        if(Build.VERSION.SDK_INT>=33) registerReceiver(screen,f,RECEIVER_NOT_EXPORTED);
        else registerReceiver(screen,f);
    }
    @Override public int onStartCommand(Intent intent,int flags,int id) {
        if(intent==null || "hide".equals(intent.getAction()) || !Settings.canDrawOverlays(this)) {
            stopSelf(); return START_NOT_STICKY;
        }
        if(visible) return START_NOT_STICKY;
        wm=getSystemService(WindowManager.class);
        float density=getResources().getDisplayMetrics().density;
        pos=new WindowManager.LayoutParams(Math.round(84*density),Math.round(91*density),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT);
        pos.gravity=Gravity.TOP|Gravity.LEFT;
        SharedPreferences p=getSharedPreferences("position",MODE_PRIVATE);
        pos.x=p.getInt("x",getResources().getDisplayMetrics().widthPixels-pos.width-24);
        pos.y=p.getInt("y",getResources().getDisplayMetrics().heightPixels/3);
        clampPosition();
        slop=ViewConfiguration.get(this).getScaledTouchSlop();
        pet=new Wolf(this);
        pet.setContentDescription("Open ChatGPT. Hold to hide Lumi.");
        pet.setOnClickListener(v->{pet.play(Motion.WAVE); MainActivity.launch(this);});
        pet.setOnLongClickListener(v->{stopSelf();return true;});
        pet.setOnTouchListener(this::touch);
        try {
            wm.addView(pet,pos);
            visible=true;
            pet.play(Motion.WAVE);
        } catch(WindowManager.BadTokenException | SecurityException ex) {
            Toast.makeText(this,"Please allow Lumi to display over other apps.",Toast.LENGTH_LONG).show();
            stopSelf();
        }
        return START_NOT_STICKY;
    }
    private void clampPosition() {
        Point area=new Point();
        wm.getDefaultDisplay().getSize(area);
        if(Build.VERSION.SDK_INT>=30) {
            WindowMetrics metrics=wm.getCurrentWindowMetrics();
            Insets bars=metrics.getWindowInsets().getInsetsIgnoringVisibility(
                WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            area.set(metrics.getBounds().width()-bars.left-bars.right,
                metrics.getBounds().height()-bars.top-bars.bottom);
        }
        pos.x=Motion.clamp(pos.x,area.x-pos.width);
        pos.y=Motion.clamp(pos.y,area.y-pos.height);
    }
    private void updatePosition() {
        clampPosition();
        try { wm.updateViewLayout(pet,pos); }
        catch(SecurityException | IllegalArgumentException e){ stopSelf(); }
    }
    private boolean touch(View view, MotionEvent e) {
        float x=e.getRawX(), y=e.getRawY();
        switch(e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                startX=lastX=x; startY=y; originX=pos.x; originY=pos.y;
                moved=held=false; dragPose=-1;
                view.postDelayed(hide,650); break;
            case MotionEvent.ACTION_MOVE:
                if(held) break;
                if(!moved && !Motion.moved(x-startX,y-startY,slop)) break;
                moved=true; view.removeCallbacks(hide);
                int next=Motion.direction(x-lastX);
                if(next!=dragPose && (dragPose<0 || Math.abs(x-lastX)>1)) {
                    dragPose=next; pet.play(next);
                }
                lastX=x;
                pos.x=originX+Math.round(x-startX); pos.y=originY+Math.round(y-startY);
                updatePosition(); break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                view.removeCallbacks(hide);
                if(moved){
                    getSharedPreferences("position",MODE_PRIVATE).edit().putInt("x",pos.x).putInt("y",pos.y).apply();
                    pet.play(Motion.IDLE);
                } else if(!held && e.getActionMasked()==MotionEvent.ACTION_UP) view.performClick();
                break;
        }
        return true;
    }
    @Override public void onConfigurationChanged(Configuration cfg){
        super.onConfigurationChanged(cfg); if(visible) updatePosition();
    }
    @Override public void onDestroy(){
        unregisterReceiver(screen);
        if(visible){
            pet.removeCallbacks(hide);
            if(pet.isAttachedToWindow()) wm.removeViewImmediate(pet);
        }
        visible=false;
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }
}
