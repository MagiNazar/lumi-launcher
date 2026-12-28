package io.github.maginazar.lumi;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.io.*;

final class Wolf extends View {
    private static Bitmap sheet,vertical,chill;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Rect src = new Rect(), dst = new Rect();
    private int row, frame;
    private boolean awake = true;
    Wolf(Context c) {
        super(c);
        if (sheet == null) {
            try (InputStream stream = c.getAssets().open("lumi.png")) {
                sheet = BitmapFactory.decodeStream(stream);
                try(InputStream runs=c.getAssets().open("vertical.png")){
                    vertical=BitmapFactory.decodeStream(runs);
                }
                try(InputStream poses=c.getAssets().open("chill.png")){
                    chill=BitmapFactory.decodeStream(poses);
                }
            } catch (IOException ex) { throw new IllegalStateException(ex); }
        }
    }
    private boolean reduced,sleeping,idles=true;
    private final java.util.Random random=new java.util.Random();
    private int cycles,previous;
    private int scratchAfter=6+random.nextInt(5);
    private int nextIdle(){
        if(++cycles>=scratchAfter){
            cycles=0;scratchAfter=9+random.nextInt(8);
            return Motion.SCRATCH;
        }
        int n=random.nextInt(10);
        int choice=n<4?Motion.BLINK:n<6?Motion.GLANCE_L:n<8?Motion.GLANCE_R:
            n==8?Motion.EAR_L:Motion.EAR_R;
        if(choice==previous)choice=Motion.BLINK;
        previous=choice;
        return choice;
    }
    private final Runnable tick=()->{
        int length=row<Motion.STRETCH?Motion.TIMES[row].length:Motion.CLIPS[row-Motion.STRETCH].length;
        if(++frame>=length){
            frame=0;
            if(row==Motion.IDLE)row=nextIdle();
            else if(!Motion.running(row))row=sleeping?Motion.SLEEP:Motion.IDLE;
        }
        schedule();
    };
    void options(boolean reduce,boolean idle){reduced=reduce;idles=idle;}
    void rest(){play(sleeping?Motion.SLEEP:Motion.IDLE);}
    void sleep(boolean value){sleeping=value;play(value?Motion.DOZE:Motion.IDLE);}
    void look(boolean right){play(right?Motion.LOOK_R:Motion.LOOK_L);}
    void smile(){play(sleeping?Motion.NUZZLE:Motion.SMILE);}
    void spin(int direction){
        play(Motion.JUMP);
        animate().rotationBy(360*direction).setDuration(540).start();
    }
    void play(int pose) {
        row=pose;frame=0;schedule();
    }
    void awake(boolean state) {
        awake=state;rest();
    }
    private void schedule() {
        removeCallbacks(tick);
        if(!awake || !isShown() || getWindowVisibility()!=VISIBLE || !isAttachedToWindow())return;
        if(reduced || !ValueAnimator.areAnimatorsEnabled()){
            row=sleeping?Motion.SLEEP:Motion.IDLE;frame=0;invalidate();return;
        }
        invalidate();
        if(!idles && (row==Motion.IDLE || row==Motion.SLEEP))return;
        int delay=row<Motion.STRETCH?Motion.TIMES[row][frame]:Motion.DELAYS[row-Motion.STRETCH][frame];
        if(row==Motion.IDLE)delay=frame==0?700+random.nextInt(1200):frame==3?95:420;
        if(delay>0)postDelayed(tick,delay);
    }
    @Override protected void onAttachedToWindow(){ super.onAttachedToWindow(); schedule(); }
    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        schedule();
    }
    @Override protected void onDetachedFromWindow(){ removeCallbacks(tick); super.onDetachedFromWindow(); }
    @Override protected void onDraw(Canvas canvas) {
        boolean upright=row==Motion.UP || row==Motion.DOWN;
        int strip=upright?row-Motion.UP:row,col=frame;
        Bitmap texture=upright?vertical:sheet;
        if(row>=Motion.STRETCH){
            int code=Motion.CLIPS[row-Motion.STRETCH][frame];
            if(code>=100){texture=chill;strip=(code-100)/4;col=(code-100)%4;}
            else {strip=code/8;col=code%8;}
        }else if(row==Motion.IDLE){
            // Keep the breathing loop separate from the closed-eye smile.
            col=frame==3?2:frame;
        }
        src.set(192*col,208*strip,192*(col+1),208*(strip+1));
        dst.set(0,0,getWidth(),getHeight());
        canvas.drawBitmap(texture,src,dst,paint);
    }
}

