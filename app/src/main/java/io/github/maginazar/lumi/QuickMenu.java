package io.github.maginazar.lumi;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

final class QuickMenu extends ScrollView {
    interface Handler { void choose(String action); }
    private final LinearLayout list;
    private final Handler handler;
    private final int ink,blue;
    private final boolean locked,sleeping;
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    QuickMenu(Context c,boolean dark,boolean locked,boolean sleeping,Handler handler){
        super(c);
        this.handler=handler;
        this.locked=locked;this.sleeping=sleeping;
        ink=dark?0xffeef5ff:0xff172f50;
        blue=dark?0xffa0caff:0xff285aaa;
        GradientDrawable panel=new GradientDrawable();
        panel.setCornerRadius(dp(20));
        panel.setColor(dark?0xf5122036:0xf8f6faff);
        panel.setStroke(dp(1),dark?0xff405577:0xffb5cce9);
        setBackground(panel);
        setClipToOutline(true);
        setScrollbarFadingEnabled(false);
        list=new LinearLayout(c);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(7),dp(8),dp(7),dp(8));
        addView(list);
        page(false);
    }
    private void page(boolean play){
        list.removeAllViews();
        if(play){
            item("back","Back",6);
            item("pet","Pet",11);
            item("wave","Wave",7);
            item("howl","Howl",8);
            item("jump","Jump",9);
            item("spin","Spin",10);
        }else{
            item("chat","Open ChatGPT",0);
            item("play","Interact",1);
            item("nap",sleeping?"Wake Lumi":"Sleep · 15 min",2);
            item("lock",locked?"Unlock position":"Lock position",3);
            item("settings","Settings",4);
            item("hide","Hide Lumi",5);
        }
        scrollTo(0,0);
    }
    private void item(String key,String label,int symbol){
        TextView v=new TextView(getContext());
        v.setText(label);
        v.setTextSize(15);
        v.setTextColor(ink);
        v.setMinHeight(dp(48));
        v.setGravity(Gravity.CENTER_VERTICAL);
        v.setPadding(dp(12),dp(5),dp(8),dp(5));
        v.setCompoundDrawablePadding(dp(12));
        v.setCompoundDrawablesRelativeWithIntrinsicBounds(new Mark(symbol,blue,dp(21)),null,null,null);
        GradientDrawable mask=new GradientDrawable();
        mask.setCornerRadius(dp(12));mask.setColor(Color.WHITE);
        v.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x332d80dc),null,mask));
        v.setOnClickListener(w->{
            if(key.equals("play") || key.equals("back"))page(key.equals("play"));
            else handler.choose(key);
        });
        list.addView(v,-1,-2);
    }
    @Override public boolean dispatchTouchEvent(MotionEvent e){
        if(e.getActionMasked()==MotionEvent.ACTION_OUTSIDE){handler.choose("close");return true;}
        return super.dispatchTouchEvent(e);
    }
    private static final class Mark extends Drawable {
        private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int id,size;
        Mark(int id,int color,int size){
            this.id=id;this.size=size;
            pen.setColor(color);pen.setStyle(Paint.Style.STROKE);
            pen.setStrokeWidth(1.8f);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);
        }
        public int getIntrinsicWidth(){return size;}
        public int getIntrinsicHeight(){return size;}
        public void setAlpha(int a){pen.setAlpha(a);}
        public void setColorFilter(ColorFilter f){pen.setColorFilter(f);}
        public int getOpacity(){return PixelFormat.TRANSLUCENT;}
        private void line(Canvas c,float... xy){
            for(int i=2;i<xy.length;i+=2)c.drawLine(xy[i-2],xy[i-1],xy[i],xy[i+1],pen);
        }
        public void draw(Canvas c){
            Rect b=getBounds();c.save();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);
            switch(id){
            case 0:c.drawRoundRect(3,4,21,17,5,5,pen);line(c,6,17,5,21,12,17);line(c,8,10,16,10);break;
            case 1:c.drawOval(7,11,17,20,pen);for(int x:new int[]{4,9,15,20})c.drawCircle(x,x==4||x==20?10:5,1.6f,pen);break;
            case 2:Path moon=new Path();moon.moveTo(10,3);moon.cubicTo(8,11,13,16,21,14);moon.cubicTo(17,27,-4,18,10,3);c.drawPath(moon,pen);break;
            case 3:c.drawRoundRect(5,10,19,21,3,3,pen);c.drawArc(8,3,16,17,180,180,false,pen);line(c,12,14,12,17);break;
            case 4:for(int y=5;y<=19;y+=7){int x=y==12?15:8;line(c,3,y,x-2,y);line(c,x+2,y,21,y);c.drawCircle(x,y,2,pen);}break;
            case 5:c.drawOval(2,6,22,18,pen);c.drawCircle(12,12,3,pen);line(c,3,3,21,21);break;
            case 6:line(c,10,5,3,12,10,19);line(c,3,12,21,12);break;
            case 7:
                // Waving palm with a thumb and four separate fingers.
                pen.setStrokeWidth(1.45f);
                c.save();c.rotate(-24,12,12);
                Path hand=new Path();
                hand.moveTo(7,14);hand.lineTo(7,6);
                hand.cubicTo(7,4,9.7f,4,9.7f,6);hand.lineTo(9.7f,11);
                hand.lineTo(9.7f,3.8f);hand.cubicTo(9.7f,1.6f,12.5f,1.6f,12.5f,3.8f);
                hand.lineTo(12.5f,10);hand.lineTo(12.5f,5);
                hand.cubicTo(12.5f,3,15.3f,3,15.3f,5);hand.lineTo(15.3f,11);
                hand.lineTo(15.3f,8);hand.cubicTo(15.3f,6,18,6,18,8);
                hand.lineTo(18,15);hand.cubicTo(18,23,10,24,6,18);
                hand.lineTo(3,13);hand.cubicTo(2,10,4,10,7,14);
                c.drawPath(hand,pen);c.restore();
                c.drawArc(11,2,22,14,-80,65,false,pen);
                c.drawArc(2,10,14,22,103,60,false,pen);break;
            case 8:
                // Muzzle raised toward the sound marks.
                line(c,3,21,5,14,3,6,9,10,13,9,17,5,19,8,15,15,11,17,12,21);
                line(c,9,13,11,12);line(c,13,5,12,3);line(c,20,4,22,2);line(c,20,11,22,12);break;
            case 11:
                Path heart=new Path();heart.moveTo(12,20);
                heart.cubicTo(9,17,2,13,2,8);heart.cubicTo(2,3,9,1,12,7);
                heart.cubicTo(15,1,22,3,22,8);heart.cubicTo(22,13,15,17,12,20);
                c.drawPath(heart,pen);break;
            case 9:line(c,5,10,12,3,19,10);line(c,12,3,12,16);line(c,6,21,18,21);break;
            case 10:c.drawArc(4,4,20,20,-45,300,false,pen);line(c,6,4,11,4,10,9);break;
            }
            c.restore();
        }
    }
}
