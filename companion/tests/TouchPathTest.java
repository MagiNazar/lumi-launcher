package io.github.maginazar.lumi;

import static io.github.maginazar.lumi.TouchPath.Result.*;

public class TouchPathTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        TouchPath tap=new TouchPath(0,0);
        check(tap.point(2,1,90,true)==TAP);
        check(tap.point(0,0,100,true)==NONE);
        for(int setting=0;setting<3;setting++){
            for(int sign:new int[]{-1,1}){
                TouchPath path=new TouchPath(setting,0);
                int hits=0;
                for(int i=1;i<=48;i++){
                    double a=sign*i*Math.PI/12;
                    TouchPath.Result hit=path.point((float)(32*Math.cos(a)-32),(float)(32*Math.sin(a)),25*i,i==48);
                    if(hit!=NONE){
                        hits++;
                        check(hit==(sign>0?CLOCKWISE:COUNTERCLOCKWISE));
                    }
                }
                check(hits==1);
                for(boolean vertical:new boolean[]{false,true}){
                    TouchPath stroke=new TouchPath(setting,0);
                    check(stroke.point(vertical?0:sign*32,vertical?sign*32:0,60,false)==NONE);
                    check(!stroke.stationary());
                    check(stroke.point(0,0,190,true)==PET);
                    check(stroke.point(0,0,200,true)==NONE);
                }
                TouchPath drag=new TouchPath(setting,0);
                for(int i=1;i<=24;i++)check(drag.point(sign*i*5,i*4,i*30,i==24)==NONE);
            }
        }
        TouchPath repeated=new TouchPath(1,0);
        int hits=0;
        for(int i=1;i<=21;i++){
            TouchPath.Result r=repeated.point(i%2*36,0,80*i,i==21);
            if(r!=NONE){check(r==PET);hits++;}
        }
        check(hits==1);
        check(TouchPath.reaction(true,5,0)==Motion.LOOK_DOWN);
        check(TouchPath.reaction(false,4,0)==Motion.NUZZLE);
        check(TouchPath.reaction(false,2,3)==Motion.WAVE);
        check(TouchPath.reaction(false,0,0)==Motion.JUMP);
        System.out.println("Tap, strokes, drags, single credit per path, both spin directions, three sensitivities and mood choices passed.");
    }
}
