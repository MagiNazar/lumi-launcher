package io.github.maginazar.lumi;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.io.*;

final class Wolf extends View {
    private static Bitmap sheet,vertical;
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
            } catch (IOException ex) { throw new IllegalStateException(ex); }
        }
    }
    private final Runnable tick = new Runnable() {
        public void run() {
            if (++frame >= Motion.TIMES[row].length) {
                frame = 0;
                if (!Motion.running(row)) row = Motion.IDLE;
            }
            schedule();
        }
    };
    void smile(){
        play(Motion.IDLE);
        removeCallbacks(tick);
        frame=3;invalidate();
        postDelayed(tick,850);
    }
    void spin(int direction){
        play(Motion.JUMP);
        animate().rotationBy(360*direction).setDuration(540).start();
    }
    void play(int pose) {
        row = pose;
        frame = 0;
        schedule();
    }
    void awake(boolean state) {
        awake = state;
        play(Motion.IDLE);
    }
    private void schedule() {
        removeCallbacks(tick);
        if (!awake || !isShown() || getWindowVisibility()!=VISIBLE || !isAttachedToWindow()) return;
        if (ValueAnimator.areAnimatorsEnabled()) {
            int delay = Motion.TIMES[row][frame];
            if (row == Motion.IDLE && frame == 0) delay += 2400;
            postDelayed(tick, delay);
        } else { row = 0; frame = 0; }
        invalidate();
    }
    @Override protected void onAttachedToWindow(){ super.onAttachedToWindow(); schedule(); }
    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        schedule();
    }
    @Override protected void onDetachedFromWindow(){ removeCallbacks(tick); super.onDetachedFromWindow(); }
    @Override protected void onDraw(Canvas canvas) {
        boolean upright=row==Motion.UP || row==Motion.DOWN;
        int strip=upright?row-Motion.UP:row;
        src.set(192*frame,208*strip,192*(frame+1),208*(strip+1));
        dst.set(0,0,getWidth(),getHeight());
        canvas.drawBitmap(upright?vertical:sheet,src,dst,paint);
    }
}

