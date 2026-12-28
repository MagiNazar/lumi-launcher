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
        boolean circle(){
            float w=maxX-minX,h=maxY-minY,diameter=Math.max(w,h);
            if(count<11 || Math.min(w,h)<36 || Math.min(w,h)<diameter*.62f ||
               Math.hypot(x,y)>diameter*.42f) return false;
            // Measure sweep around the loop centre, not the changing direction of the swipe.
            float cx=(maxX+minX)/2,cy=(maxY+minY)/2;
            double sweep=0,total=0,previous=0;
            for(int i=0;i<count;i++){
                double a=(xs[i]-cx)*2/w,b=(ys[i]-cy)*2/h;
                if(a*a+b*b<.25)return false;
                double theta=Math.atan2(b,a);
                if(i>0){
                    double delta=Math.atan2(Math.sin(theta-previous),Math.cos(theta-previous));
                    if(Math.abs(delta)>Math.PI/3)return false;
                    sweep+=delta;
                    total+=Math.abs(delta);
                }
                previous=theta;
            }
            turn=(float)sweep;
            return Math.abs(sweep)>=Math.toRadians(315) && Math.abs(sweep)>=.88*total;
        }
        int sample(float a,float b) {
            float dx=a-x,dy=b-y;
            if(dx*dx+dy*dy<16) return 0;
            x=a;y=b;
            if(count<xs.length){xs[count]=x;ys[count]=y;}
            count++;
            minX=Math.min(minX,x); maxX=Math.max(maxX,x);
            minY=Math.min(minY,y); maxY=Math.max(maxY,y);
            if(count<=xs.length && circle()) return 2;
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

