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
    private QuickMenu menu;
    private boolean sleeping,wakingTap;
    private long napUntil;
    private final Runnable hold=()->{held=true;openMenu();};
    private final Runnable endNap=()->finishNap(true);
    private void finishNap(boolean stretch){
        pet.removeCallbacks(endNap);
        if(!sleeping)return;
        sleeping=false;
        pet.sleep(false);
        if(stretch&&!quiet())pet.play(Motion.STRETCH);
        applyOptions();
    }
    private void closeMenu(){
        if(menu==null)return;
        QuickMenu old=menu;menu=null;
        try{wm.removeViewImmediate(old);}catch(IllegalArgumentException ignored){}
        pet.rest();
        if(!down)scheduleFade();
    }
    private void openMenu(){
        if(menu!=null)return;
        if(!prefs.getBoolean("holdMenu",true)){stopSelf();return;}
        wake();buzz();
        Point area=available();
        int width=Math.min(area.x,Math.round(216*density));
        QuickMenu panel=new QuickMenu(this,prefs.getBoolean("dark",false),
            prefs.getBoolean("locked",false),sleeping,this::choose);
        panel.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(area.y,View.MeasureSpec.AT_MOST));
        int height=Math.min(area.y,panel.getMeasuredHeight());
        WindowManager.LayoutParams box=new WindowManager.LayoutParams(width,height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL |
            WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,PixelFormat.TRANSLUCENT);
        box.gravity=Gravity.TOP|Gravity.LEFT;
        int[] location=Motion.menu(area.x,area.y,pos.x,pos.y,pos.width,pos.height,width,height);
        box.x=location[0];box.y=location[1];
        try{
            wm.addView(panel,box);menu=panel;
            if(!quiet()&&!sleeping)pet.look(location[2]);
        }catch(WindowManager.BadTokenException|SecurityException ex){
            Toast.makeText(this,"Unable to show menu. Use the Lumi notification for settings.",Toast.LENGTH_SHORT).show();
            scheduleFade();
        }
    }
    private void choose(String key){
        closeMenu();
        if(key.equals("close"))return;
        buzz();
        switch(key){
            case "hide":stopSelf();return;
            case "settings":
                try{startActivity(new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}
                catch(SecurityException ex){Toast.makeText(this,"Open Lumi Preview for settings.",Toast.LENGTH_SHORT).show();}
                return;
            case "chat":MainActivity.launch(this);return;
            case "lock":prefs.edit().putBoolean("locked",!prefs.getBoolean("locked",false)).apply();return;
            case "nap":
                if(sleeping){finishNap(true);return;}
                sleeping=true;pet.sleep(true);applyOptions();
                napUntil=SystemClock.elapsedRealtime()+900000L;
                pet.postDelayed(endNap,900000L);return;
            case "pet":pet.smile();return;
        }
        finishNap(false);
        if(key.equals("howl") && prefs.getBoolean("howlSound",true))playHowl();
        if(quiet()){pet.smile();return;}
        switch(key){
            case "wave":pet.play(Motion.WAVE);break;
            case "howl":pet.play(Motion.HOWL);break;
            case "jump":pet.play(Motion.JUMP);break;
            case "spin":pet.spin(1);break;
        }
    }
    private android.media.MediaPlayer howl;
    private void stopHowl(){
        if(pet!=null)pet.removeCallbacks(startHowl);
        if(howl!=null){howl.release();howl=null;}
    }
    private final Runnable startHowl=()->{
        if(howl!=null){
            try{howl.start();}catch(IllegalStateException ex){stopHowl();}
        }
    };
    private void playHowl(){
        stopHowl();
        try(android.content.res.AssetFileDescriptor fd=getAssets().openFd("Lumi-Awooo.mp3")){
            howl=new android.media.MediaPlayer();
            howl.setAudioAttributes(new android.media.AudioAttributes.Builder()
                .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
            howl.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());
            howl.setOnCompletionListener(player->{if(player==howl)stopHowl();});
            howl.setOnErrorListener((player,what,extra)->{if(player==howl)stopHowl();return true;});
            long cue=SystemClock.uptimeMillis()+(quiet()?0:Motion.TIMES[Motion.HOWL][0]+Motion.TIMES[Motion.HOWL][1]);
            howl.setOnPreparedListener(player->{if(player==howl)pet.postDelayed(startHowl,Math.max(0L,cue-SystemClock.uptimeMillis()));});
            howl.prepareAsync();
        }catch(java.io.IOException | RuntimeException ex){stopHowl();}
    }
    private final BroadcastReceiver screen=new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if(pet==null)return;
            boolean on=Intent.ACTION_SCREEN_ON.equals(intent.getAction());
            if(!on){
                stopHowl();
                closeMenu();down=waiting=false;
                pet.removeCallbacks(hold);pet.removeCallbacks(single);
                pet.removeCallbacks(follow);following=false;
            }
            pet.awake(on);
            if(on && sleeping){
                long remaining=napUntil-SystemClock.elapsedRealtime();
                pet.removeCallbacks(endNap);
                if(remaining<=0)finishNap(true);
                else pet.postDelayed(endNap,remaining);
            }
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
            .setContentText("Tap for Lumi settings.").setContentIntent(settings)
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

        pet.setOnClickListener(v->{tap(false);});
        pet.setOnLongClickListener(v->{openMenu();return true;});
        pet.setOnTouchListener(this::touch);
        pet.setOnHoverListener((v,e)->{
            if(!sleeping && !down && menu==null && e.getActionMasked()==MotionEvent.ACTION_HOVER_ENTER &&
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
    private Point available() {
        Point area=new Point();
        wm.getDefaultDisplay().getSize(area);
        if(Build.VERSION.SDK_INT>=30) {
            WindowMetrics metrics=wm.getCurrentWindowMetrics();
            Insets bars=metrics.getWindowInsets().getInsetsIgnoringVisibility(
                WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            area.set(metrics.getBounds().width()-bars.left-bars.right,
                metrics.getBounds().height()-bars.top-bars.bottom);
        }
        return area;
    }
    private void clampPosition(){
        Point area=available();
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
        if(visible){
            if(!p.getBoolean("howlSound",true))stopHowl();
            closeMenu();applyOptions();wake();if(!down)scheduleFade();
            if("reduce".equals(k)||"idles".equals(k))pet.rest();
        }
    };
    private void applyOptions(){
        float scale=prefs.getInt("size",100)*density/100f;
        pos.width=Math.round(84*scale);pos.height=Math.round(91*scale);
        pet.options(quiet(),prefs.getBoolean("idles",true));
        String action=sleeping?"Tap to wake Lumi.":prefs.getBoolean("reverse",false)?"Tap for ChatGPT.":"Double tap for ChatGPT.";
        pet.setContentDescription(action+(prefs.getBoolean("holdMenu",true)?" Hold for menu.":" Hold to hide."));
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
        if(menu==null && prefs.getBoolean("fade",true))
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
        if(sleeping){finishNap(true);return;}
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
        if(reaction==2 && (sleeping || e.getEventTime()<nextSpin))reaction=0;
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
            stopHowl();closeMenu();wake();down=true;
            wakingTap=sleeping;
            pet.rest();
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
            view.postDelayed(hold,650);break;
        case MotionEvent.ACTION_MOVE:
            if(held||reaction!=0||!down)break;
            if(!moved&&!Motion.moved(x-startX,y-startY,Math.min(slop,Math.round(6*density))))break;
            moved=true;view.removeCallbacks(hold);
            reaction=trail.sample((x-startX)/density,(y-startY)/density,e.getEventTime());
            if(react(view,e))break;
            if(sleeping||prefs.getBoolean("locked",false))break;
            // Accumulate small moves on high refresh rate screens.
            if(!quiet() && (dragPose<0 || Motion.moved(x-lastX,y-lastY,Math.round(4*density)))){
                int next=Motion.direction(x-lastX,y-lastY,dragPose);
                if(next!=dragPose){dragPose=next;pet.play(next);}
                lastX=x;lastY=y;
            }
            chase(originX+x-startX,originY+y-startY);break;
        case MotionEvent.ACTION_UP:
        case MotionEvent.ACTION_CANCEL:
            down=false;view.removeCallbacks(hold);
            if(moved){
                if(reaction==0 && e.getActionMasked()==MotionEvent.ACTION_UP){
                    reaction=trail.finish((x-startX)/density,(y-startY)/density,e.getEventTime());
                    react(view,e);
                }
                if(reaction==0)pet.rest();
                savePosition();
            } else if(!held&&e.getActionMasked()==MotionEvent.ACTION_UP){
                if(wakingTap)finishNap(true);
                else if(second)tap(true);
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
        super.onConfigurationChanged(cfg); if(visible){closeMenu();updatePosition();}
    }
    @Override public void onDestroy(){
        stopHowl();unregisterReceiver(screen);
        if(visible){
            closeMenu();pet.removeCallbacks(endNap);
            prefs.unregisterOnSharedPreferenceChangeListener(change);
            pet.removeCallbacks(single);pet.removeCallbacks(follow);pet.removeCallbacks(fader);
            pet.animate().cancel();pet.setRotation(0);
            pet.removeCallbacks(hold);
            if(pet.isAttachedToWindow()) wm.removeViewImmediate(pet);
        }
        visible=false;
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }
}

