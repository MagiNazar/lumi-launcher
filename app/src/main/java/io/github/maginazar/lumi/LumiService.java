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
    private boolean screenOn=true,autoSleeping;
    private long offAt=-1,lastWave=-1800000L;
    private final java.util.Random greetings=new java.util.Random();
    private boolean allowExtras(){
        return visible&&!leaving&&screenOn&&!sleeping&&!quiet()&&prefs.getBoolean("idles",true);
    }
    private boolean canNap(){return allowExtras() && !down && !waiting && menu==null && prefs.getBoolean("autoNap",true);}
    private final Runnable yawn=()->{
        if(canNap()){
            pet.drowsy(true);
            if(pet.atRest())pet.play(Motion.DROWSY);
        }
    };
    private final Runnable napWhenIdle=()->{
        if(canNap())startNap(true);
    };
    private void pauseIdle(){
        pet.removeCallbacks(yawn);pet.removeCallbacks(napWhenIdle);pet.drowsy(false);
    }
    private void planIdle(){
        pauseIdle();
        if(!allowExtras() || down || menu!=null || !prefs.getBoolean("autoNap",true))return;
        pet.postDelayed(yawn,180000L);
        pet.postDelayed(napWhenIdle,360000L);
    }
    private void startNap(boolean automatic){
        pauseIdle();autoSleeping=automatic;sleeping=true;pet.sleep(true);applyOptions();
        napUntil=SystemClock.elapsedRealtime()+900000L;
        pet.postDelayed(endNap,900000L);
    }
    private final Runnable endNap=()->finishNap(true);
    private void finishNap(boolean stretch){
        pet.removeCallbacks(endNap);
        if(!sleeping)return;
        sleeping=false;autoSleeping=false;
        pet.sleep(false);
        if(stretch&&!quiet())pet.play(Motion.STRETCH);
        planIdle();
        applyOptions();
    }
    private void closeMenu(){
        if(menu==null)return;
        QuickMenu old=menu;menu=null;
        try{wm.removeViewImmediate(old);}catch(IllegalArgumentException ignored){}
        pet.rest();
        if(!down){scheduleFade();planIdle();}
    }
    private final Handler main=new Handler(Looper.getMainLooper());
    private boolean leaving;
    private final Runnable finishHide=()->stopSelf();
    private void goodbye(){
        if(leaving || !visible || pet==null || !screenOn || quiet() ||
                !pet.isShown() || pet.getWindowVisibility()!=View.VISIBLE){
            stopSelf();return;
        }
        leaving=true;
        closeMenu();stopHowl();pauseIdle();
        down=waiting=following=false;
        pet.removeCallbacks(hold);pet.removeCallbacks(single);
        pet.removeCallbacks(follow);pet.removeCallbacks(endNap);
        wake();pet.play(Motion.WAVE);
        // A service-owned deadline still runs if the overlay is detached.
        main.postDelayed(finishHide,Motion.waveDuration());
    }
    private void openMenu(){
        if(leaving)return;
        if(menu!=null)return;
        if(!prefs.getBoolean("holdMenu",true)){goodbye();return;}
        pauseIdle();wake();buzz();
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
            case "hide":goodbye();return;
            case "settings":
                try{startActivity(new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}
                catch(SecurityException ex){Toast.makeText(this,"Open Lumi for settings.",Toast.LENGTH_SHORT).show();}
                return;
            case "chat":MainActivity.launch(this);return;
            case "lock":prefs.edit().putBoolean("locked",!prefs.getBoolean("locked",false)).apply();return;
            case "nap":
                if(sleeping){finishNap(true);return;}
                startNap(false);return;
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
            if(leaving){if(Intent.ACTION_SCREEN_OFF.equals(intent.getAction()))stopSelf();return;}
            if(Intent.ACTION_USER_PRESENT.equals(intent.getAction())){
                long now=SystemClock.elapsedRealtime();
                if(offAt>=0 && allowExtras() && !down && !waiting && menu==null && pet.atRest()
                    && prefs.getBoolean("greeting",true)
                    && Motion.greet(now-offAt,now-lastWave,greetings.nextInt(100))){
                    lastWave=now;wake();pet.play(Motion.WAVE);scheduleFade();
                }
                offAt=-1;
                return;
            }
            boolean on=Intent.ACTION_SCREEN_ON.equals(intent.getAction());
            screenOn=on;
            if(!on){offAt=SystemClock.elapsedRealtime();pauseIdle();}
            if(!on){
                stopHowl();
                closeMenu();down=waiting=false;
                pet.removeCallbacks(fader);pet.removeCallbacks(endNap);
                pet.animate().cancel();pet.setRotation(0);
                pet.removeCallbacks(hold);pet.removeCallbacks(single);
                pet.removeCallbacks(follow);following=false;dragBounds=null;
            }
            pet.awake(on);
            if(on){planIdle();scheduleFade();}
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
        f.addAction(Intent.ACTION_USER_PRESENT);
        if(Build.VERSION.SDK_INT>=33) registerReceiver(screen,f,RECEIVER_NOT_EXPORTED);
        else registerReceiver(screen,f);
    }
    @Override public int onStartCommand(Intent intent,int flags,int id) {
        if(intent==null || !Settings.canDrawOverlays(this)) {
            stopSelf(); return START_NOT_STICKY;
        }
        if("hide".equals(intent.getAction())){goodbye();return START_NOT_STICKY;}
        if(visible) return START_NOT_STICKY;
        screenOn=getSystemService(PowerManager.class).isInteractive();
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
        pet=new Wolf(this);pet.awake(screenOn);

        pet.setOnClickListener(v->{tap(false);});
        pet.setOnLongClickListener(v->{openMenu();return true;});
        pet.setOnTouchListener(this::touch);
        pet.setOnHoverListener((v,e)->{
            if(!leaving && screenOn && !sleeping && !down && menu==null && e.getActionMasked()==MotionEvent.ACTION_HOVER_ENTER &&
               e.getToolType(0)==MotionEvent.TOOL_TYPE_STYLUS && prefs.getBoolean("hover",true)){
                wake();scheduleFade();if(!quiet()) pet.play(Motion.THINK);
            }
            return false;
        });
        try {
            wm.addView(pet,pos);
            visible=true;
            prefs.registerOnSharedPreferenceChangeListener(change);
            applyOptions();wake();scheduleFade();planIdle();
            if(!quiet())pet.play(Motion.WAVE);
        } catch(WindowManager.BadTokenException | SecurityException ex) {
            Toast.makeText(this,"Please allow Lumi to display over other apps.",Toast.LENGTH_LONG).show();
            stopSelf();
        }
        return START_NOT_STICKY;
    }
    private Point dragBounds;
    private Point available() {
        Point area=new Point();
        if(Build.VERSION.SDK_INT<30)wm.getDefaultDisplay().getSize(area);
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
        Point area=dragBounds!=null?dragBounds:available();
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
        if(visible && !leaving){
            if(!p.getBoolean("howlSound",true))stopHowl();
            closeMenu();applyOptions();wake();if(!down)scheduleFade();
            if("reduce".equals(k)||"idles".equals(k)||"autoNap".equals(k)){
                if(autoSleeping && (quiet()||!p.getBoolean("idles",true)||!p.getBoolean("autoNap",true)))finishNap(false);
                pet.rest();planIdle();
            }
        }
    };
    private void applyOptions(){
        float scale=prefs.getInt("size",100)*density/100f;
        int width=Math.round(84*scale),height=Math.round(91*scale);
        boolean resized=pos.width!=width || pos.height!=height;
        pos.width=width;pos.height=height;
        pet.options(quiet(),prefs.getBoolean("idles",true));
        String action=sleeping?"Tap to wake Lumi.":prefs.getBoolean("reverse",false)?"Tap for ChatGPT.":"Double tap for ChatGPT.";
        pet.setContentDescription(action+(prefs.getBoolean("holdMenu",true)?" Hold for menu.":" Hold to hide."));
        if(resized)updatePosition();
    }
    private void wake(){
        pet.removeCallbacks(fader);
        pet.animate().cancel();pet.setRotation(0);
        pet.setAlpha(prefs.getInt("active",100)/100f);
        steps=0;
    }
    private void scheduleFade(){
        pet.removeCallbacks(fader);
        int floor=prefs.getInt("floor",28);
        if(screenOn && !leaving && menu==null && prefs.getBoolean("fade",true) &&
            Motion.opacity(prefs.getInt("active",100),floor,prefs.getInt("step",18),steps)>floor)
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
            if(!visible||!screenOn||leaving)return;
            long now=SystemClock.uptimeMillis();
            float dt=Math.max(1,now-lastFrame)/1000f;lastFrame=now;
            int oldX=pos.x,oldY=pos.y;
            pos.x=Math.round(ax.advance(goalX,mode,dt,density));
            pos.y=Math.round(ay.advance(goalY,mode,dt,density));
            clampPosition();
            if(oldX!=pos.x || oldY!=pos.y)updatePosition();
            following=ax.x!=goalX||ay.x!=goalY;
            if(following)pet.postOnAnimation(this);
            else if(!down){dragBounds=null;savePosition();}
        }
    };
    private void savePosition(){
        SharedPreferences saved=getSharedPreferences("position",MODE_PRIVATE);
        if(saved.getInt("x",-1)!=pos.x || saved.getInt("y",-1)!=pos.y)
            saved.edit().putInt("x",pos.x).putInt("y",pos.y).apply();
    }
    private void chase(float x,float y){
        if(dragBounds==null)dragBounds=available();
        goalX=Math.max(0,Math.min(x,dragBounds.x-pos.width));
        goalY=Math.max(0,Math.min(y,dragBounds.y-pos.height));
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
        if(leaving || !screenOn)return true;
        float x=e.getRawX(),y=e.getRawY();
        switch(e.getActionMasked()){
        case MotionEvent.ACTION_DOWN:
            stopHowl();closeMenu();pauseIdle();wake();down=true;
            wakingTap=sleeping;
            pet.rest();
            view.removeCallbacks(follow);following=false;
            view.removeCallbacks(single);
            second=waiting&&!Motion.moved(x-tapX,y-tapY,ViewConfiguration.get(this).getScaledDoubleTapSlop());
            waiting=false;
            dragBounds=null;originX=pos.x;originY=pos.y;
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
                if(!following){dragBounds=null;savePosition();}
            } else if(!held&&e.getActionMasked()==MotionEvent.ACTION_UP){
                if(wakingTap)finishNap(true);
                else if(second)tap(true);
                else {
                    waiting=true;tapX=x;tapY=y;
                    view.postDelayed(single,ViewConfiguration.getDoubleTapTimeout());
                }
            }
            scheduleFade();planIdle();break;
        }
        return true;
    }
    @Override public void onConfigurationChanged(Configuration cfg){
        super.onConfigurationChanged(cfg);dragBounds=null; if(visible){closeMenu();updatePosition();}
    }
    @Override public void onDestroy(){
        leaving=true;stopHowl();unregisterReceiver(screen);
        if(visible){
            closeMenu();pauseIdle();pet.removeCallbacks(endNap);
            main.removeCallbacks(finishHide);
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

