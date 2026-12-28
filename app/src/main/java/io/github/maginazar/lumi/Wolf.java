package io.github.maginazar.lumi;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.io.*;

final class Wolf extends View {
    private static Bitmap sheet,vertical,chill,eyeStrip;
    private final Motion.Eyes eyes=new Motion.Eyes();
    private final Rect lids=new Rect(613,63,719,123);
    private final RectF lidTarget=new RectF(37,66,143,126);
    private static final int NX=28,NY=12;
    private final float[] vertices=new float[2*(NX+1)*(NY+1)];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Rect src = new Rect(), dst = new Rect();
    private int row, frame;
    private boolean awake = true;
    Wolf(Context c) {
        super(c);
        if (sheet == null) {
            try (InputStream stream = c.getAssets().open("lumi.png")) {
                sheet = BitmapFactory.decodeStream(stream);
                eyeStrip=Bitmap.createBitmap(sheet,34,78,112,42);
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
    private long breathStart;
    private int breathPeriod;
    private int scratchAfter=6+random.nextInt(5);
    private int nextIdle(){
        if(++cycles>=scratchAfter){
            cycles=0;scratchAfter=9+random.nextInt(8);
            return Motion.SCRATCH;
        }
        int n=random.nextInt(10);
        int choice=n<4?Motion.BLINK:n<6?Motion.GLANCE_L:n<8?Motion.GLANCE_R:
            n==8?Motion.EAR_L:Motion.EAR_R;
        if(choice==previous)choice=choice==Motion.BLINK?Motion.GLANCE_L:Motion.BLINK;
        previous=choice;
        return choice;
    }
    private final Runnable tick=()->{
        if(row==Motion.IDLE){
            if(android.os.SystemClock.uptimeMillis()-breathStart>=breathPeriod)play(nextIdle());
            else schedule();
            return;
        }
        int length=row<Motion.STRETCH?Motion.TIMES[row].length:Motion.CLIPS[row-Motion.STRETCH].length;
        if(++frame>=length){
            frame=0;
            if(!Motion.running(row) && row!=Motion.SLEEP){rest();return;}
        }
        schedule();
    };
    void options(boolean reduce,boolean idle){reduced=reduce;idles=idle;}
    void rest(){play(sleeping?Motion.SLEEP:Motion.IDLE);}
    void sleep(boolean value){sleeping=value;play(value?Motion.DOZE:Motion.IDLE);}
    void look(int pose){play(pose);}
    void smile(){play(sleeping?Motion.NUZZLE:Motion.SMILE);}
    void spin(int direction){
        play(Motion.JUMP);
        animate().rotationBy(360*direction).setDuration(540).start();
    }
    void play(int pose) {
        if(pose==Motion.IDLE){
            breathStart=android.os.SystemClock.uptimeMillis();
            breathPeriod=5400+random.nextInt(3600);
            eyes.plan(random,breathPeriod);
        }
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
        if(row==Motion.IDLE)delay=66;
        if(delay>0)postDelayed(tick,delay);
    }
    @Override protected void onAttachedToWindow(){ super.onAttachedToWindow(); schedule(); }
    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        schedule();
    }
    @Override protected void onDetachedFromWindow(){ removeCallbacks(tick); super.onDetachedFromWindow(); }
    private void drawEyes(Canvas canvas,long elapsed){
        float shift=eyes.offset(elapsed);
        boolean closed=eyes.closed(elapsed);
        if(!closed && shift==0)return;
        canvas.save();
        canvas.scale(getWidth()/192f,getHeight()/208f);
        if(closed){
            // Keep the closed eyes aligned without moving the ears or paws.
            canvas.drawBitmap(sheet,lids,lidTarget,paint);
        }else{
            // Taper eye travel to zero at each outline and at the bridge of the nose.
            int k=0;
            for(int j=0;j<=NY;j++){
                float y=78+j*3.5f;
                float vertical=Math.max(0f,1f-Math.abs(y-99)/14f);
                for(int i=0;i<=NX;i++){
                    float x=34+i*4;
                    float distance=Math.min(Math.abs(x-67),Math.abs(x-113));
                    float horizontal=Math.max(0f,1f-distance/15f);
                    vertices[k++]=x+shift*vertical*horizontal;
                    vertices[k++]=y;
                }
            }
            canvas.drawBitmapMesh(eyeStrip,NX,NY,vertices,0,null,0,paint);
        }
        canvas.restore();
    }
    @Override protected void onDraw(Canvas canvas) {
        long elapsed=-1;
        boolean upright=row==Motion.UP || row==Motion.DOWN;
        int strip=upright?row-Motion.UP:row,col=frame;
        Bitmap texture=upright?vertical:sheet;
        if(row>=Motion.STRETCH){
            int code=Motion.CLIPS[row-Motion.STRETCH][frame];
            if(code>=100){texture=chill;strip=(code-100)/4;col=(code-100)%4;}
            else {strip=code/8;col=code%8;}
        }else if(row==Motion.IDLE && idles && !reduced && ValueAnimator.areAnimatorsEnabled()){
            // A continuous shallow breath, anchored at the paws. No pose jumps.
            elapsed=android.os.SystemClock.uptimeMillis()-breathStart;
            double phase=elapsed*4*Math.PI/Math.max(1,breathPeriod);
            float rise=(float)(1-Math.cos(phase))*.5f;
            canvas.scale(1f+.004f*rise,1f+.016f*rise,getWidth()*.5f,getHeight()*.94f);
        }
        src.set(192*col,208*strip,192*(col+1),208*(strip+1));
        dst.set(0,0,getWidth(),getHeight());
        canvas.drawBitmap(texture,src,dst,paint);
        if(elapsed>=0)drawEyes(canvas,elapsed);
    }
}

