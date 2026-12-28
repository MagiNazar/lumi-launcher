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
    static class Trail {
        float x,y,minX,maxX,minY,maxY,turn;
        private static final class Stroke {
            float pivot;
            int direction,reversals;
            boolean repeated(float at,float span,float drift){
                if(direction==0 && Math.abs(at)>=6)direction=at>0?1:-1;
                if(direction==0)return false;
                if((at-pivot)*direction>0)pivot=at;
                if((pivot-at)*direction>=(span>=16?5:7)){
                    reversals++;
                    direction=-direction;
                    pivot=at;
                }
                // A loop should have time to finish before a stroke fires.
                return reversals>=2 && span<=100 && drift<=Math.max(9f,Math.min(36f,span*.39f));
            }
        }
        private final Stroke horizontal=new Stroke(),vertical=new Stroke();
        final float[] xs=new float[256],ys=new float[256];
        final long[] time=new long[256];
        int count=1;
        final int sensitivity;
        Trail(int setting,long downTime){sensitivity=setting;time[0]=downTime;}
        boolean circle(){
            int minimum=sensitivity==0?11:sensitivity==1?8:7;
            if(count<minimum)return false;
            float left=x,right=x,top=y,bottom=y;
            // Look for a loop after a short lead-in, even during a longer drag.
            for(int i=count-2;i>=0;i--){
                left=Math.min(left,xs[i]);right=Math.max(right,xs[i]);
                top=Math.min(top,ys[i]);bottom=Math.max(bottom,ys[i]);
                if(count-i<minimum)continue;
                // Time only the candidate loop, excluding a hold before movement.
                if(time[count-1]-time[i+1]<(sensitivity==0?200:160))continue;
                float w=right-left,h=bottom-top,d=Math.max(w,h);
                if(Math.min(w,h)<(sensitivity==0?36:sensitivity==1?30:22)
                    ||Math.min(w,h)<d*(sensitivity==0?.68f:sensitivity==1?.52f:.45f))continue;
                if(Math.hypot(x-xs[i],y-ys[i])>Math.min(w,h)*(sensitivity==0?.20:sensitivity==1?.28:.36))continue;
                if(sweep(i,(left+right)/2,(top+bottom)/2,w,h))return true;
            }
            return false;
        }
        boolean sweep(int first,float cx,float cy,float w,float h){
            double sweep=0,total=0,previous=0;
            for(int i=first;i<count;i++){
                double a=(xs[i]-cx)*2/w,b=(ys[i]-cy)*2/h;
                double radiusSquared=a*a+b*b;
                if(radiusSquared<(sensitivity==0?.45:.32) || radiusSquared>1.75)return false;
                double theta=Math.atan2(b,a);
                if(i>first){
                    double delta=Math.atan2(Math.sin(theta-previous),Math.cos(theta-previous));
                    // A sudden jump cannot supply a missing portion of the loop.
                    long elapsed=time[i]-time[i-1];
                    if(elapsed<0 || (i>first+1 && elapsed>240)
                        || Math.abs(delta)>Math.toRadians(sensitivity==0?44:55)
                        || Math.abs(delta)>Math.toRadians(18+elapsed*2.7))return false;
                    sweep+=delta;
                    total+=Math.abs(delta);
                }
                previous=theta;
            }
            turn=(float)sweep;
            return Math.abs(sweep)>=Math.toRadians(sensitivity==0?340:sensitivity==1?330:320)
                && Math.abs(sweep)>=(sensitivity==0?.94:.89)*total;
        }
        // Wait for lift before accepting one return stroke. A loop or drag
        // can still continue past the first change of direction.
        int finish(float a,float b,long now){
            int result=sample(a,b,now);
            if(result!=0)return result;
            float width=maxX-minX,height=maxY-minY;
            return width>=height ? returned(xs,ys,a,width,height)
                                 : returned(ys,xs,b,height,width);
        }
        private int returned(float[] along,float[] across,float end,float span,float drift){
            int peak=1;
            while(peak<count && Math.abs(along[peak])<6)peak++;
            if(peak==count)return 0;
            float sign=Math.signum(along[peak]);
            for(int i=peak+1;i<count;i++)if(sign*along[i]>sign*along[peak])peak=i;
            float reach=Math.abs(along[peak]);
            if(reach<6 || span>120 || drift>Math.min(60,Math.max(11,reach*.8f)))return 0;
            float back=reach-sign*end;
            if(back<Math.max(4,reach*.38f))return 0;
            // Reject curved returns that take a different path around a loop.
            float slope=across[peak]/along[peak];
            float tolerance=Math.max(9,Math.min(18,reach*.32f));
            for(int i=0;i<count;i++)if(Math.abs(across[i]-slope*along[i])>tolerance)return 0;
            return 1;
        }
        int sample(float a,float b,long now) {
            float dx=a-x,dy=b-y;
            if(dx*dx+dy*dy<16) return 0;
            x=a;y=b;
            if(count==xs.length){
                count/=2;
                System.arraycopy(xs,count,xs,0,count);
                System.arraycopy(ys,count,ys,0,count);
                System.arraycopy(time,count,time,0,count);
            }
            xs[count]=x;ys[count]=y;time[count]=now;
            count++;
            minX=Math.min(minX,x); maxX=Math.max(maxX,x);
            minY=Math.min(minY,y); maxY=Math.max(maxY,y);
            if(circle()) return 2;
            float width=maxX-minX,height=maxY-minY;
            boolean side=horizontal.repeated(x,width,height);
            boolean upDown=vertical.repeated(y,height,width);
            return side || upDown ? 1 : 0;
        }
    }
    // These small gestures share the breathing clock and never restart the pose.
    static final class Eyes {
        static final int NORMAL=0, DOUBLE=1, SLOW=2, WINK=3;
        int glance,hold,blink,second,sign,kind;
        static int gesture(int draw){
            return draw<10?WINK:draw<90?SLOW:draw<200?DOUBLE:NORMAL;
        }
        void plan(java.util.Random random,int duration){
            kind=gesture(random.nextInt(1000));
            boolean first=random.nextBoolean();
            int early=800+random.nextInt(850);
            int late=duration/2+random.nextInt(640);
            glance=first?early:late;
            blink=first?late:early;
            sign=random.nextBoolean()?1:-1;
            hold=440+random.nextInt(520);
            second=duration>=7200?duration-1050:-1;
        }
        boolean closed(long ms){
            long t=ms-blink;
            int length=kind==SLOW?528:kind==WINK?330:132;
            return (t>=0 && t<length) || (kind==DOUBLE && t>=264 && t<396)
                || (second>=0 && ms>=second && ms<second+132);
        }
        boolean wink(long ms){return kind==WINK && ms>=blink && ms<blink+330;}
        int lidAlpha(long ms){
            if(kind!=SLOW || ms<blink || ms>=blink+528)return 255;
            return Math.min(255,(int)(Math.min(ms-blink,blink+528-ms)*255/132));
        }
        // Keep the start and end of each gesture exact. Spend fewer frames
        // on the slow part of a breath and keep the quick eye movements smooth.
        int nextDelay(int ms,int period,boolean faded){
            int next=Math.min(period,ms+(faded?180:120));
            if(ms<glance)next=Math.min(next,glance);
            else if(ms<glance+150)next=Math.min(next,Math.min(ms+50,glance+150));
            else if(ms<glance+150+hold)next=Math.min(next,glance+150+hold);
            else if(ms<glance+360+hold)next=Math.min(next,Math.min(ms+52,glance+360+hold));
            int t=ms-blink;
            if(t<0)next=Math.min(next,blink);
            else if(kind==SLOW && t<528){
                if(t<132 || t>=396)next=Math.min(next,ms+44);
                else next=Math.min(next,blink+396);
            }else if(kind==WINK && t<330)next=Math.min(next,blink+330);
            else if(t<132)next=Math.min(next,blink+132);
            else if(kind==DOUBLE && t<396)next=Math.min(next,blink+(t<264?264:396));
            if(second>=0 && ms<second+132)next=Math.min(next,ms<second?second:second+132);
            return Math.max(1,next-ms);
        }
        float offset(long ms){
            long t=ms-glance;
            if(t<=0 || t>=hold+360)return 0;
            float amount=Math.min(1f,Math.min(t/150f,(hold+360-t)/210f));
            return sign*3.5f*amount*amount*(3-2*amount);
        }
    }
    static final int IDLE=0, RIGHT=1, LEFT=2, WAVE=3, JUMP=4, SAD=5, HOWL=6, THINK=7, REVIEW=8, UP=9, DOWN=10,
        UP_RIGHT=11, UP_LEFT=12, DOWN_RIGHT=13, DOWN_LEFT=14;
    static int idleChoice(int roll){
        if(roll<4)return BLINK;
        if(roll<6)return EAR_L;
        if(roll<8)return EAR_R;
        return roll==8?GLANCE_L:GLANCE_R;
    }
    static boolean greet(long away,long sinceWave,int roll){
        return away>=30000 && sinceWave>=1800000 && roll<50;
    }
    static final int DEFAULT_SPIN=0;
    static final int[][] TIMES = {
        {280,110,110,140,140,320}, {120,120,120,120,120,120,120,220},
        {120,120,120,120,120,120,120,220}, {140,140,140,280},
        {140,140,140,140,280}, {140,140,140,140,140,140,140,240},
        {130,150,420,650,240,250}, {120,120,120,120,120,220},
        {150,150,150,150,150,260}, {125,105,125,105}, {125,105,125,105},
        {125,105,125,105}, {125,105,125,105},
        {125,105,125,105}, {125,105,125,105}
    };
    // Sprite IDs 0–87 refer to the original 8-column sheet, 100–115 to chill.png.
    static final int STRETCH=15, SCRATCH=16, GLANCE_L=17, GLANCE_R=18, BLINK=19,
        EAR_L=20, EAR_R=21, SLEEP=22, NUZZLE=23, LOOK_L=24, LOOK_R=25, SMILE=26, DOZE=27, LOOK_UP=28, LOOK_DOWN=29, DROWSY=30, FLOP_L=31, FLOP_R=32;
    static final int[][] CLIPS={
        {112,113,114,113,112,115}, {100,101,102,103,102,101,100},
        {86,85,84,85,86}, {73,74,75,74,73},
        {3,0}, {0}, {0},
        {108,111}, {108,109,110,109,111}, {84}, {75}, {3}, {106,107}, {72}, {80}, {106,3,106}, {104}, {105}
    };
    static final int[][] DELAYS={
        {360,320,520,220,160,340}, {190,125,115,125,115,130,170},
        {190,210,880,220,190}, {190,210,880,220,190},
        {160,350}, {640}, {640},
        {1950,1850}, {90,200,520,190,330}, {0}, {0}, {1750}, {480,330}, {0}, {0}, {940,520,780}, {1250}, {1250}
    };
    static int[] menu(int w,int h,int x,int y,int pw,int ph,int mw,int mh){
        int right=w-x-pw,below=h-y-ph;
        // Prefer vertical placement near the top and bottom edges.
        // Use the chosen edge for gaze even if the panel must shift sideways.
        boolean fitsSide=Math.max(x,right)>=mw, fitsVertical=Math.max(y,below)>=mh;
        boolean vertical=fitsVertical && (!fitsSide || Math.min(y,below)<h/4);
        if(!fitsSide && !fitsVertical)vertical=Math.max(y,below)-mh>=Math.max(x,right)-mw;
        int left,top,gaze;
        if(vertical){
            left=x+(pw-mw)/2;
            top=below>=y?y+ph:y-mh;
            gaze=below>=y?LOOK_DOWN:LOOK_UP;
        }else{
            left=right>=x?x+pw:x-mw;
            top=y+(ph-mh)/2;
            gaze=right>=x?LOOK_R:LOOK_L;
        }
        return new int[]{clamp(left,w-mw),clamp(top,h-mh),gaze};
    }
    static int clamp(int n, int max) { return Math.max(0, Math.min(n, max)); }
    static int waveDuration(){
        int total=0;
        for(int delay:TIMES[WAVE])total+=delay;
        return total;
    }
    static boolean diagonal(int pose){
        return pose>=UP_RIGHT && pose<=DOWN_LEFT;
    }
    static boolean running(int pose){
        return pose==UP || pose==DOWN || pose==LEFT || pose==RIGHT || diagonal(pose);
    }
    static int direction(float dx,float dy,int previous) {
        float ax=Math.abs(dx),ay=Math.abs(dy);
        if(ax==0 && ay==0)return previous;
        int horizontal=dx<0?LEFT:RIGHT, vertical=dy<0?UP:DOWN;
        int corner=dy<0?(dx<0?UP_LEFT:UP_RIGHT):(dx<0?DOWN_LEFT:DOWN_RIGHT);
        // tan(22.5 degrees) separates eight sectors. Keep a small hysteresis
        // band only when the previous heading still agrees with this motion.
        int axis=ay>ax?vertical:horizontal;
        float threshold=previous==corner?.33f:previous==axis?.50f:.41421356f;
        return Math.min(ax,ay)>threshold*Math.max(ax,ay)?corner:axis;
    }
    static boolean moved(float dx, float dy, int slop) {
        return dx*dx + dy*dy > slop*slop;
    }
}

