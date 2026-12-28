package io.github.maginazar.lumi;

final class Motion {
    static int opacity(int active,int floor,int step,long count){
        return (int)Math.min(active,Math.max(floor,active-step*count));
    }
    // Damped spring. Bound lag and overshoot even after a slow frame.
    static final class Axis {
        float x,v;
        void reset(float at){ x=at; v=0; }
        float advance(float target,int mode,float dt,float density) {
            if(mode==0){reset(target);return x;}
            float w=mode==1?32:23, damping=mode==1?1.55f:1.15f;
            float limit=(mode==1?40:75)*density;
            dt=Math.min(.04f,dt);
            while(dt>0){
                float h=Math.min(.008f,dt);
                v+=((target-x)*w*w-damping*w*v)*h;
                x+=v*h;
                x=Math.max(target-limit,Math.min(target+limit,x));
                dt-=h;
            }
            if(Math.abs(x-target)<.4f && Math.abs(v)<5) reset(target);
            return x;
        }
    }
    static final class Trail {
        float x,y,minX,maxX,minY,maxY,turn,pivot;
        int direction,reversals;
        final float[] xs=new float[256],ys=new float[256];
        int count=1;
        final int sensitivity;
        Trail(){this(1);}
        Trail(int setting){sensitivity=setting;}
        boolean circle(){
            int minimum=sensitivity==0?11:sensitivity==1?8:7;
            if(count<minimum)return false;
            float left=x,right=x,top=y,bottom=y;
            // Look for a loop after a short lead-in, even during a longer drag.
            for(int i=count-2;i>=0;i--){
                left=Math.min(left,xs[i]);right=Math.max(right,xs[i]);
                top=Math.min(top,ys[i]);bottom=Math.max(bottom,ys[i]);
                if(count-i<minimum)continue;
                float w=right-left,h=bottom-top,d=Math.max(w,h);
                if(Math.min(w,h)<(sensitivity==0?36:sensitivity==1?30:22)
                    ||Math.min(w,h)<d*(sensitivity==0?.62f:sensitivity==1?.48f:.4f))continue;
                if(Math.hypot(x-xs[i],y-ys[i])>d*(sensitivity==0?.42:sensitivity==1?.62:.73))continue;
                if(sweep(i,(left+right)/2,(top+bottom)/2,w,h))return true;
            }
            return false;
        }
        boolean sweep(int first,float cx,float cy,float w,float h){
            double sweep=0,total=0,previous=0;
            for(int i=first;i<count;i++){
                double a=(xs[i]-cx)*2/w,b=(ys[i]-cy)*2/h;
                if(a*a+b*b<(sensitivity==0?.25:.13))return false;
                double theta=Math.atan2(b,a);
                if(i>first){
                    double delta=Math.atan2(Math.sin(theta-previous),Math.cos(theta-previous));
                    if(Math.abs(delta)>Math.toRadians(sensitivity==0?60:85))return false;
                    sweep+=delta;
                    total+=Math.abs(delta);
                }
                previous=theta;
            }
            turn=(float)sweep;
            return Math.abs(sweep)>=Math.toRadians(sensitivity==0?315:sensitivity==1?285:265)
                && Math.abs(sweep)>=(sensitivity==0?.88:.80)*total;
        }
        int sample(float a,float b) {
            float dx=a-x,dy=b-y;
            if(dx*dx+dy*dy<16) return 0;
            x=a;y=b;
            if(count==xs.length){
                count/=2;
                System.arraycopy(xs,count,xs,0,count);
                System.arraycopy(ys,count,ys,0,count);
            }
            xs[count]=x;ys[count]=y;
            count++;
            minX=Math.min(minX,x); maxX=Math.max(maxX,x);
            minY=Math.min(minY,y); maxY=Math.max(maxY,y);
            if(circle()) return 2;
            if(direction==0 && Math.abs(x)>6) direction=x>0?1:-1;
            if(direction!=0){
                if((x-pivot)*direction>0) pivot=x;
                if((pivot-x)*direction>=10){reversals++;direction=-direction;pivot=x;}
            }
            return reversals>=3 && maxY-minY<26 && maxX-minX<=76?1:0;
        }
    }
    static final int IDLE=0, RIGHT=1, LEFT=2, WAVE=3, JUMP=4, SAD=5, HOWL=6, THINK=7, REVIEW=8;
    static final int[][] TIMES = {
        {280,110,110,140,140,320}, {120,120,120,120,120,120,120,220},
        {120,120,120,120,120,120,120,220}, {140,140,140,280},
        {140,140,140,140,280}, {140,140,140,140,140,140,140,240},
        {150,150,150,150,150,260}, {120,120,120,120,120,220},
        {150,150,150,150,150,260}
    };
    static int clamp(int n, int max) { return Math.max(0, Math.min(n, max)); }
    static int direction(float dx) { return dx < 0 ? LEFT : RIGHT; }
    static boolean moved(float dx, float dy, int slop) {
        return dx*dx + dy*dy > slop*slop;
    }
}

