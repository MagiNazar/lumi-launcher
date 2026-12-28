package io.github.maginazar.lumi;

/** Single contact in density-independent coordinates. No Android event retention. */
public final class TouchPath {
    public enum Result { NONE, TAP, PET, CLOCKWISE, COUNTERCLOCKWISE }
    private final Motion.Trail trail;
    private boolean moved,done;
    public TouchPath(int setting,long start){trail=new Motion.Trail(setting,start);}
    public boolean stationary(){return !done&&!moved;}
    public Result point(float x,float y,long now,boolean up){
        if(done)return Result.NONE;
        if(!moved && !Motion.moved(x,y,6)){
            if(!up)return Result.NONE;
            done=true;
            return Result.TAP;
        }
        moved=true;
        int hit=up?trail.finish(x,y,now):trail.sample(x,y,now);
        done=up||hit!=0;
        if(hit==1)return Result.PET;
        if(hit==2)return trail.turn>0?Result.CLOCKWISE:Result.COUNTERCLOCKWISE;
        return Result.NONE;
    }
    public static int reaction(boolean hungry,int level,int roll){
        if(hungry)return Motion.LOOK_DOWN;
        if(level>=4&&roll<3)return Motion.NUZZLE;
        if(level>=2&&roll==3)return Motion.WAVE;
        if(roll==4)return Motion.EAR_R;
        return Motion.JUMP;
    }
}
