package io.github.maginazar.companion;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.io.*;

final class LumiPortrait extends View {
    private final Bitmap mainSheet, chill;
    private final Rect from=new Rect(), to=new Rect();
    private final Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
    private PortraitClip clip=PortraitClip.REST;
    private int index;
    private final Runnable step=this::advance;

    LumiPortrait(Context context) throws IOException {
        super(context);
        mainSheet=load("lumi.png",1536,2288);
        chill=load("chill.png",768,832);
        setContentDescription("Lumi, a silver wolf pup");
    }

    private Bitmap load(String name,int w,int h) throws IOException {
        try(InputStream stream=getContext().getAssets().open(name)){
            Bitmap image=BitmapFactory.decodeStream(stream);
            if(image==null || image.getWidth()!=w || image.getHeight()!=h)
                throw new IOException("Invalid portrait sheet "+name);
            return image;
        }
    }

    void show(PortraitClip next) {
        removeCallbacks(step);
        clip=next;
        index=0;
        display();
    }
    private void advance() {
        if(++index==clip.length()) { show(PortraitClip.REST); return; }
        display();
    }
    private void display() {
        invalidate();
        int ms=clip.delay(index);
        if(ms>0) postDelayed(step,ms);
    }
    @Override protected void onDetachedFromWindow() {
        show(PortraitClip.REST);
        super.onDetachedFromWindow();
    }
    @Override protected void onDraw(Canvas canvas) {
        int cell=clip.cell(index);
        boolean extra=cell>=100;
        int columns=extra?4:8;
        if(extra) cell-=100;
        int x=cell%columns*192, y=cell/columns*208;
        from.set(x,y,x+192,y+208);
        float scale=Math.min(getWidth()/192f,getHeight()/208f);
        int w=Math.round(192*scale), h=Math.round(208*scale);
        int left=(getWidth()-w)/2, top=(getHeight()-h)/2;
        to.set(left,top,left+w,top+h);
        canvas.drawBitmap(extra?chill:mainSheet,from,to,paint);
    }
}
