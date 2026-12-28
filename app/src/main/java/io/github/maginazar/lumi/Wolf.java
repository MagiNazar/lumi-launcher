package io.github.maginazar.lumi;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.io.*;

final class Wolf extends View {
    private static Bitmap sheet,vertical,diagonals,chill,eyeStrip,resting,content;
    private final float[] poseMesh=new float[2*25*27];
    private long poseStart;
    private boolean drowsy;
    void drowsy(boolean value){drowsy=value;}
    boolean atRest(){return row==Motion.IDLE;}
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
                resting=Bitmap.createBitmap(sheet,0,0,192,208);
                content=Bitmap.createBitmap(sheet,576,0,192,208);
                eyeStrip=Bitmap.createBitmap(sheet,34,78,112,42);
                try(InputStream runs=c.getAssets().open("vertical.png")){
                    vertical=BitmapFactory.decodeStream(runs);
                }
                try(InputStream runs=c.getAssets().open("diagonal.png")){
                    diagonals=BitmapFactory.decodeStream(runs);
                }
                try(InputStream poses=c.getAssets().open("chill.png")){
                    chill=BitmapFactory.decodeStream(poses);
                }
            } catch (IOException ex) { throw new IllegalStateException(ex); }
        }
    }
    private boolean reduced,sleeping,idles=true;
    private final java.util.Random random=new java.util.Random();
    private int cycles;
    private long breathStart;
    private int breathPeriod;
    private int scratchAfter=6+random.nextInt(5);
    private int nextIdle(){
        if(++cycles>=scratchAfter){
            cycles=0;scratchAfter=9+random.nextInt(8);
            return Motion.SCRATCH;
        }
        if(drowsy && random.nextBoolean())return Motion.DROWSY;
        int pose=Motion.idleChoice(random.nextInt(10));
        // Four small ear twitches for each full floppy-ear pose, on average.
        if((pose==Motion.EAR_L || pose==Motion.EAR_R) && random.nextInt(5)==0)
            return pose==Motion.EAR_L?Motion.FLOP_L:Motion.FLOP_R;
        return pose;
    }
    private boolean accented(){
        return row==Motion.SMILE || row==Motion.EAR_L || row==Motion.EAR_R;
    }
    private long elapsed(){return android.os.SystemClock.uptimeMillis()-poseStart;}
    private final Runnable tick=()->{
        if(row==Motion.IDLE){
            if(android.os.SystemClock.uptimeMillis()-breathStart>=breathPeriod)play(nextIdle());
            else schedule(true);
            return;
        }
        if(accented() && elapsed()<Motion.DELAYS[row-Motion.STRETCH][0]){
            schedule(true);return;
        }
        int length=row<Motion.STRETCH?Motion.TIMES[row].length:Motion.CLIPS[row-Motion.STRETCH].length;
        if(++frame>=length){
            frame=0;
            if(!Motion.running(row) && row!=Motion.SLEEP){rest();return;}
        }
        schedule(true);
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
        poseStart=android.os.SystemClock.uptimeMillis();
        if(pose==Motion.IDLE){
            breathStart=android.os.SystemClock.uptimeMillis();
            breathPeriod=5400+random.nextInt(3600);
            eyes.plan(random,breathPeriod);
        }
        // Preserve gait phase while turning between four-frame runs.
        boolean keepPhase=Motion.running(row) && Motion.running(pose)
            && Motion.TIMES[row].length==4 && Motion.TIMES[pose].length==4;
        row=pose;
        if(keepPhase && !reduced && awake && ValueAnimator.areAnimatorsEnabled()){
            invalidate();return;
        }
        frame=0;schedule();
    }
    void awake(boolean state) {
        awake=state;rest();
    }
    private void schedule(){schedule(false);}
    private void schedule(boolean fromTick) {
        if(!fromTick)removeCallbacks(tick);
        if(!awake || !isShown() || getWindowVisibility()!=VISIBLE || !isAttachedToWindow())return;
        if(reduced || !ValueAnimator.areAnimatorsEnabled()){
            row=sleeping?Motion.SLEEP:Motion.IDLE;frame=0;invalidate();return;
        }
        invalidate();
        if(!idles && (row==Motion.IDLE || row==Motion.SLEEP))return;
        int delay=row<Motion.STRETCH?Motion.TIMES[row][frame]:Motion.DELAYS[row-Motion.STRETCH][frame];
        if(row==Motion.IDLE)delay=eyes.nextDelay((int)Math.min(breathPeriod,
            android.os.SystemClock.uptimeMillis()-breathStart),breathPeriod,getAlpha()<.5f);
        if(accented())delay=33;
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
            if(eyes.wink(elapsed)){
                if(eyes.sign<0)canvas.clipRect(36,65,89,127);
                else canvas.clipRect(90,65,144,127);
            }
            paint.setAlpha(eyes.lidAlpha(elapsed));
            canvas.drawBitmap(sheet,lids,lidTarget,paint);
            paint.setAlpha(255);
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
    // Move only the flexible tip of the selected ear or the free end of the tail.
    // Both sprite anchors stay fixed. The first and last samples are at rest.
    private void accent(Canvas c){
        float t=Math.min(1f,elapsed()/(float)Motion.DELAYS[row-Motion.STRETCH][0]);
        boolean tail=row==Motion.SMILE,left=row==Motion.EAR_L;
        float pulse=tail?(float)(Math.sin(Math.PI*t)*Math.sin(4*Math.PI*t)):
            (float)(Math.pow(Math.sin(Math.PI*t),2)*(.75+.25*Math.cos(6*Math.PI*t)));
        int k=0;
        for(int j=0;j<=26;j++)for(int i=0;i<=24;i++){
            float x=i*8,y=j*8;
            if(tail){
                float f=Math.max(0,(x-110)/70f)*Math.max(0,Math.min(1,(y-120)/24f));
                y+=pulse*9*f;
            }else{
                float f=Math.max(0,1-Math.abs(x-(left?40:140))/40f)*Math.max(0,1-y/63f);
                x+=(left?-10:10)*pulse*f;y+=10*pulse*f;
            }
            poseMesh[k++]=x;poseMesh[k++]=y;
        }
        c.save();c.scale(getWidth()/192f,getHeight()/208f);
        c.drawBitmapMesh(tail?content:resting,24,26,poseMesh,0,null,0,paint);
        c.restore();
    }
    @Override protected void onDraw(Canvas canvas) {
        if(accented() && !reduced && ValueAnimator.areAnimatorsEnabled()){accent(canvas);return;}
        long elapsed=-1;
        boolean upright=row==Motion.UP || row==Motion.DOWN;
        int strip=upright?row-Motion.UP:row,col=frame;
        Bitmap texture=upright?vertical:sheet;
        if(Motion.diagonal(row)){
            texture=diagonals;
            strip=row==Motion.UP_RIGHT || row==Motion.UP_LEFT ? 0:1;
            if(row==Motion.UP_LEFT || row==Motion.DOWN_LEFT)
                canvas.scale(-1f,1f,getWidth()*.5f,getHeight()*.5f);
        }else if(row>=Motion.STRETCH){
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

