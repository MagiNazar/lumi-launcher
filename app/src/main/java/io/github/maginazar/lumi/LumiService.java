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
    private float startX,startY,lastX,lastY;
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
        prefs=getSharedPreferences("play",MODE_PRIVATE);
        density=getResources().getDisplayMetrics().density;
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
        pet.setOnClickListener(v->{tap(false);});
        pet.setOnLongClickListener(v->{stopSelf();return true;});
        pet.setOnTouchListener(this::touch);
        pet.setOnHoverListener((v,e)->{
            if(e.getActionMasked()==MotionEvent.ACTION_HOVER_ENTER &&
               e.getToolType(0)==MotionEvent.TOOL_TYPE_STYLUS && prefs.getBoolean("hover",true)){
                wake();scheduleFade();if(!quiet()) pet.play(Motion.THINK);
            }
            return false;
        });
        try {
            wm.addView(pet,pos);
            visible=true;
            prefs.registerOnSharedPreferenceChangeListener(change);
            applyOptions();wake();scheduleFade();
            if(!quiet())pet.play(Motion.WAVE);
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
    private SharedPreferences prefs;
    private float density,goalX,goalY;
    private int mode,reaction;
    private long lastFrame,steps,nextSpin;
    private boolean down,second,waiting,following;
    private float tapX,tapY;
    private Motion.Trail trail;
    private final Motion.Axis ax=new Motion.Axis(),ay=new Motion.Axis();
    private boolean quiet(){return prefs.getBoolean("reduce",false)||!android.animation.ValueAnimator.areAnimatorsEnabled();}
    private final SharedPreferences.OnSharedPreferenceChangeListener change=(p,k)->{
        if(visible){applyOptions();wake();if(!down) scheduleFade();}
    };
    private void applyOptions(){
        float scale=prefs.getInt("size",100)*density/100f;
        pos.width=Math.round(84*scale);pos.height=Math.round(91*scale);
        pet.setContentDescription(prefs.getBoolean("reverse",false)?"Tap for ChatGPT. Hold to hide.":"Double tap for ChatGPT. Hold to hide.");
        updatePosition();
    }
    private void wake(){
        pet.removeCallbacks(fader);
        pet.animate().cancel();pet.setRotation(0);
        pet.setAlpha(prefs.getInt("active",100)/100f);
        steps=0;
    }
    private void scheduleFade(){
        pet.removeCallbacks(fader);
        if(prefs.getBoolean("fade",true))
            pet.postDelayed(fader,1000L*prefs.getInt("interval",36));
    }
    private final Runnable fader=new Runnable(){
        public void run(){
            int floor=prefs.getInt("floor",28);
            int alpha=Motion.opacity(prefs.getInt("active",100),floor,prefs.getInt("step",18),++steps);
            pet.animate().alpha(alpha/100f).setDuration(quiet()?0:650).start();
            if(alpha>floor) scheduleFade();
        }
    };
    private void buzz(){
        if(prefs.getBoolean("haptic",true))pet.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
    }
    private final Runnable single=()->{waiting=false;pet.performClick();};
    private void tap(boolean twice){
        if(twice!=prefs.getBoolean("reverse",false)) MainActivity.launch(this);
        else {pet.play(quiet()?Motion.IDLE:Motion.JUMP);buzz();}
    }
    private final Runnable follow=new Runnable(){
        public void run(){
            if(!visible)return;
            long now=SystemClock.uptimeMillis();
            float dt=Math.max(1,now-lastFrame)/1000f;lastFrame=now;
            pos.x=Math.round(ax.advance(goalX,mode,dt,density));
            pos.y=Math.round(ay.advance(goalY,mode,dt,density));
            updatePosition();
            following=ax.x!=goalX||ay.x!=goalY;
            if(following)pet.postOnAnimation(this);
            else if(!down)savePosition();
        }
    };
    private void savePosition(){
        getSharedPreferences("position",MODE_PRIVATE).edit().putInt("x",pos.x).putInt("y",pos.y).apply();
    }
    private void chase(float x,float y){
        goalX=x;goalY=y;
        if(following)return; following=true;
        if(mode==0)follow.run();else pet.postOnAnimation(follow);
    }
    private boolean react(View view,MotionEvent e){
        if(reaction==2 && e.getEventTime()<nextSpin)reaction=0;
        if(reaction!=0){
            if(reaction==2)nextSpin=e.getEventTime()+900;
            // Stop the spring at the displayed location for either reaction.
            view.removeCallbacks(follow);
            following=false;
            goalX=pos.x;goalY=pos.y;
            ax.reset(goalX);ay.reset(goalY);
            buzz();
            if(reaction==1)pet.smile();
            else if(quiet())pet.smile();
            else pet.spin(trail.turn>0?1:-1);
            return true;
        }
        return false;
    }
    private boolean touch(View view, MotionEvent e) {
        float x=e.getRawX(),y=e.getRawY();
        switch(e.getActionMasked()){
        case MotionEvent.ACTION_DOWN:
            wake();down=true;
            view.removeCallbacks(follow);following=false;
            view.removeCallbacks(single);
            second=waiting&&!Motion.moved(x-tapX,y-tapY,ViewConfiguration.get(this).getScaledDoubleTapSlop());
            waiting=false;
            originX=pos.x;originY=pos.y;
            ax.reset(originX);ay.reset(originY);
            lastFrame=SystemClock.uptimeMillis();
            mode=quiet()?0:prefs.getInt("mode",1);
            trail=new Motion.Trail(prefs.getInt("spinSensitivity",Motion.DEFAULT_SPIN),e.getEventTime());
            startX=lastX=x; startY=lastY=y;
            moved=held=false;dragPose=-1;reaction=0;
            view.postDelayed(hide,650);break;
        case MotionEvent.ACTION_MOVE:
            if(held||reaction!=0||!down)break;
            if(!moved&&!Motion.moved(x-startX,y-startY,Math.min(slop,Math.round(6*density))))break;
            moved=true;view.removeCallbacks(hide);
            reaction=trail.sample((x-startX)/density,(y-startY)/density,e.getEventTime());
            if(react(view,e))break;
            // Accumulate small moves on high refresh rate screens.
            if(!quiet() && (dragPose<0 || Motion.moved(x-lastX,y-lastY,Math.round(4*density)))){
                int next=Motion.direction(x-lastX,y-lastY,dragPose);
                if(next!=dragPose){dragPose=next;pet.play(next);}
                lastX=x;lastY=y;
            }
            chase(originX+x-startX,originY+y-startY);break;
        case MotionEvent.ACTION_UP:
        case MotionEvent.ACTION_CANCEL:
            down=false;view.removeCallbacks(hide);
            if(moved){
                if(reaction==0 && e.getActionMasked()==MotionEvent.ACTION_UP){
                    reaction=trail.finish((x-startX)/density,(y-startY)/density,e.getEventTime());
                    react(view,e);
                }
                if(reaction==0)pet.play(Motion.IDLE);
                savePosition();
            } else if(!held&&e.getActionMasked()==MotionEvent.ACTION_UP){
                if(second)tap(true);
                else {
                    waiting=true;tapX=x;tapY=y;
                    view.postDelayed(single,ViewConfiguration.getDoubleTapTimeout());
                }
            }
            scheduleFade();break;
        }
        return true;
    }
    @Override public void onConfigurationChanged(Configuration cfg){
        super.onConfigurationChanged(cfg); if(visible) updatePosition();
    }
    @Override public void onDestroy(){
        unregisterReceiver(screen);
        if(visible){
            prefs.unregisterOnSharedPreferenceChangeListener(change);
            pet.removeCallbacks(single);pet.removeCallbacks(follow);pet.removeCallbacks(fader);
            pet.animate().cancel();pet.setRotation(0);
            pet.removeCallbacks(hide);
            if(pet.isAttachedToWindow()) wm.removeViewImmediate(pet);
        }
        visible=false;
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }
}

