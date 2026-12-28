package io.github.maginazar.lumi;

import android.animation.ValueAnimator;
import android.content.*;
import android.os.SystemClock;
import android.view.*;
import android.widget.FrameLayout;
import io.github.maginazar.companion.PortraitClip;
import java.util.Random;

/** A bounded play area. The renderer and stroke recognizer are shared with Launcher. */
public final class LumiPortrait extends FrameLayout {
    public interface Host {
        void tap();
        void menu();
        void chat();
        void stroke(boolean sleepy);
        void spin(int sign);
        void feedback(String text);
    }
    private final Host host;
    private final Wolf pet;
    private final SharedPreferences prefs;
    private final Random random=new Random();
    private final float density;
    private boolean active,waiting,second,sleeping;
    private TouchPath path;
    private float startX,startY,lastX,lastY,tapX,tapY;
    private long wakeTime;
    private int heading=-1;
    public long napDeadline(){return sleeping?wakeTime:0;}
    public void restoreNap(long deadline){
        if(deadline>SystemClock.elapsedRealtime()){
            wakeTime=deadline;sleeping=true;pet.sleep(true);
        }
    }
    private final Runnable hold=this::held,single=this::singleTap,endNap=this::wake;
    private final Runnable settle=this::rest,meal=this::finishMeal;

    public LumiPortrait(Context c,Host h){
        super(c);
        host=h;
        density=getResources().getDisplayMetrics().density;
        prefs=c.getSharedPreferences("portrait",0);
        pet=new Wolf(c);
        addView(pet,new LayoutParams(Math.round(128*density),Math.round(139*density),Gravity.CENTER));
        setContentDescription("Lumi. Tap for a reaction or hold for activities.");
        setOnClickListener(v->{if(active){if(sleeping)wake();else host.tap();}});
        setOnLongClickListener(v->{if(active)host.menu();return true;});
        setFocusable(true);
    }
    public boolean quiet(){return prefs.getBoolean("reduce",false)||!ValueAnimator.areAnimatorsEnabled();}
    private boolean stationary(){return quiet()||prefs.getBoolean("locked",false);}
    private void singleTap(){waiting=false;if(active)performClick();}
    private void held(){
        if(active&&path!=null&&path.stationary()){
            cancelInput();
            performLongClick();
        }
    }
    private void interrupt(){
        removeCallbacks(settle);removeCallbacks(meal);
        pet.animate().cancel();pet.setTranslationX(0);pet.setTranslationY(0);pet.setRotation(0);
        stopHowl();
    }
    private void rest(){interrupt();pet.rest();}
    private void finishMeal(){pet.smile();}
    private void cancelInput(){
        path=null;waiting=false;
        removeCallbacks(single);removeCallbacks(hold);
        if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);
    }
    public void enable(boolean on){
        cancelInput();interrupt();removeCallbacks(endNap);
        active=on;
        setEnabled(on);
        pet.options(quiet(),prefs.getBoolean("idle",true));
        pet.awake(on);
        if(on&&sleeping){
            long left=wakeTime-SystemClock.elapsedRealtime();
            if(left<=0)wake();else postDelayed(endNap,left);
        }
    }
    @Override protected void onDetachedFromWindow(){enable(false);super.onDetachedFromWindow();}
    private void leaveNap(){
        removeCallbacks(endNap);
        if(sleeping){sleeping=false;pet.sleep(false);}
    }
    private void wake(){
        leaveNap();interrupt();pet.play(Motion.STRETCH);host.feedback("Lumi stretches and yawns.");
    }
    public boolean isSleeping(){return sleeping;}
    public void nap(){
        cancelInput();interrupt();
        if(sleeping){wake();return;}
        sleeping=true;wakeTime=SystemClock.elapsedRealtime()+900000;
        pet.sleep(true);postDelayed(endNap,900000);
        host.feedback("A 15-minute nap. Stroke Lumi gently or tap to wake her.");
    }
    public void react(boolean hungry,int level){
        interrupt();
        int roll=random.nextInt(12);
        if(!hungry&&level>=2&&roll==11&&!stationary()&&getWidth()>pet.getWidth()+20*density){
            zoom(0);host.feedback("Zoomies!");return;
        }
        int pose=TouchPath.reaction(hungry,level,roll);
        pet.play(pose);
        if(pose==Motion.LOOK_DOWN)postDelayed(settle,950);
        host.feedback(hungry?"Lumi checks her bowl.":pose==Motion.NUZZLE?"A little nose boop.":
            pose==Motion.WAVE?"Lumi waves!":pose==Motion.EAR_R?"One ear perks up.":"Lumi hops!");
    }
    private void zoom(int leg){
        if(!active||stationary()||leg==3){rest();return;}
        float edge=Math.max(0,(getWidth()-pet.getWidth())/2f);
        pet.play(leg==1?Motion.LEFT:Motion.RIGHT);
        pet.animate().translationX(leg==0?edge:leg==1?-edge:0).setDuration(leg==1?700:350)
            .withEndAction(()->zoom(leg+1)).start();
    }
    public void show(PortraitClip clip,int spin){
        cancelInput();interrupt();
        if(spin!=0&&!sleeping&&!quiet()){pet.spin(spin);return;}
        if(sleeping&&clip!=PortraitClip.DEN){pet.smile();return;}
        switch(clip){
            case MEAL:pet.play(Motion.LOOK_DOWN);postDelayed(meal,360);break;
            case BOW:pet.play(Motion.STRETCH);break;
            case PAW:pet.play(Motion.WAVE);break;
            case NUZZLE:pet.play(Motion.NUZZLE);break;
            case JUMP:pet.play(Motion.JUMP);break;
            case DEN:pet.play(Motion.DOZE);break;
            case SMILE:pet.smile();break;
            default:pet.rest();
        }
    }
    public void startCare(){leaveNap();}
    public void trick(boolean howl){
        cancelInput();interrupt();leaveNap();
        pet.play(howl?Motion.HOWL:Motion.WAVE);
        if(howl&&prefs.getBoolean("sound",true))playHowl();
        host.feedback(howl?"Awooo!":"Lumi waves hello.");
    }
    private void sample(float x,float y,long time,boolean up){
        if(path==null)return;
        TouchPath.Result hit=path.point((x-startX)/density,(y-startY)/density,time,up);
        if(!path.stationary())removeCallbacks(hold);
        if(hit==TouchPath.Result.TAP){
            path=null;
            if(sleeping)wake();
            else if(second)host.chat();
            else{
                waiting=true;tapX=x;tapY=y;
                postDelayed(single,ViewConfiguration.getDoubleTapTimeout());
            }
        }else if(hit!=TouchPath.Result.NONE){
            path=null;
            if(hit==TouchPath.Result.PET)host.stroke(sleeping);
            else if(!sleeping)host.spin(hit==TouchPath.Result.CLOCKWISE?1:-1);
        }else if(up){path=null;rest();}
        else if(!path.stationary()&&!sleeping&&!stationary()){
            float dx=Math.max(0,(getWidth()-pet.getWidth())/2f);
            float dy=Math.max(0,(getHeight()-pet.getHeight())/2f);
            pet.setTranslationX(Math.max(-dx,Math.min(dx,x-startX)));
            pet.setTranslationY(Math.max(-dy,Math.min(dy,y-startY)));
            if(Motion.moved(x-lastX,y-lastY,Math.round(4*density))){
                int next=Motion.direction(x-lastX,y-lastY,heading);
                if(heading!=next){heading=next;pet.play(next);}
                lastX=x;lastY=y;
            }
        }
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        if(!active)return false;
        float x=e.getX(),y=e.getY();
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                if(x<pet.getX()||x>pet.getX()+pet.getWidth()||y<pet.getY()||y>pet.getY()+pet.getHeight())return false;
                getParent().requestDisallowInterceptTouchEvent(true);
                second=waiting&&!Motion.moved(x-tapX,y-tapY,ViewConfiguration.get(getContext()).getScaledDoubleTapSlop());
                removeCallbacks(single);waiting=false;
                rest();heading=-1;startX=lastX=x;startY=lastY=y;
                path=new TouchPath(prefs.getInt("sensitivity",Motion.DEFAULT_SPIN),e.getEventTime());
                postDelayed(hold,650);break;
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_UP:
                for(int i=0;path!=null&&i<e.getHistorySize();i++)
                    sample(e.getHistoricalX(i),e.getHistoricalY(i),e.getHistoricalEventTime(i),false);
                boolean up=e.getActionMasked()==MotionEvent.ACTION_UP;
                sample(x,y,e.getEventTime(),up);
                if(up)getParent().requestDisallowInterceptTouchEvent(false);
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
            case MotionEvent.ACTION_CANCEL:cancelInput();rest();break;
        }
        return true;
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
        try(android.content.res.AssetFileDescriptor fd=getContext().getAssets().openFd("Lumi-Awooo.mp3")){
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
}
