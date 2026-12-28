package io.github.maginazar.lumi;
import java.io.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.zip.*;
public class Check {
    // Regular 25 ms samples unless a test supplies real event offsets.
    static final class Trace extends Motion.Trail {
        long now;
        Trace(){this(1);}
        Trace(int level){super(level,0);}
        int sample(float x,float y){return sample(x,y,now+=25);}
        int finish(float x,float y){return finish(x,y,now+=25);}
    }
    public static void main(String[] args) throws IOException {
        if(!Check.class.desiredAssertionStatus()) throw new AssertionError("Pass -ea");
        assert Motion.clamp(-5,10)==0 && Motion.clamp(11,10)==10;
        assert Motion.clamp(5,10)==5 && Motion.clamp(8,-10)==0;
        assert !Motion.moved(3,4,5) && Motion.moved(-4,4,5);
        Motion.Eyes eyes=new Motion.Eyes();
        java.util.Random rng=new java.util.Random(725);
        long previousTicks=0,normalTicks=0,fadedTicks=0;
        for(int duration=5400;duration<9000;duration++){
            eyes.plan(rng,duration);
            previousTicks+=(duration+65)/66;
            for(int mode=0;mode<2;mode++){
                int now=0,frames=0,closures=0;
                boolean shut=false,sawGlance=false;
                while(now<duration){
                    int step=eyes.nextDelay(now,duration,mode==1);
                    assert step>=1 && step<=(mode==1?180:120);
                    if(!shut && eyes.closed(now))closures++;
                    shut=eyes.closed(now);
                    if(Math.abs(eyes.offset(now))>3.4f)sawGlance=true;
                    frames++;now+=step;
                }
                assert now==duration && sawGlance;
                assert closures==1+(eyes.kind==Motion.Eyes.DOUBLE?1:0)+(eyes.second>=0?1:0);
                if(mode==0)normalTicks+=frames;else fadedTicks+=frames;
            }
            int blinkFrames=0,glanceFrames=0;
            for(int ms=0;ms<duration;ms+=66){
                float x=eyes.offset(ms);
                assert Math.abs(x)<=3.501f;
                if(eyes.closed(ms)){blinkFrames++;assert x==0;}
                if(x!=0)glanceFrames++;
            }
            int first=eyes.kind==Motion.Eyes.WINK?5:eyes.kind==Motion.Eyes.DOUBLE?4:
                eyes.kind==Motion.Eyes.SLOW?8:2;
            assert blinkFrames==first+(duration>=7200?2:0);
            assert eyes.wink(eyes.blink)==(eyes.kind==Motion.Eyes.WINK);
            assert !eyes.wink(eyes.blink+330);
            if(eyes.kind==Motion.Eyes.DOUBLE)assert !eyes.closed(eyes.blink+200);
            if(eyes.kind==Motion.Eyes.SLOW)assert eyes.lidAlpha(eyes.blink+264)==255;
            assert glanceFrames>=10 && eyes.offset(duration)==0;
        }
        int[] distribution=new int[4],weights=new int[27];
        for(int i=0;i<1000;i++)distribution[Motion.Eyes.gesture(i)]++;
        assert java.util.Arrays.equals(distribution,new int[]{800,110,80,10});
        for(int i=0;i<10;i++)weights[Motion.idleChoice(i)]++;
        assert weights[Motion.BLINK]==4 && weights[Motion.EAR_L]==2 && weights[Motion.EAR_R]==2;
        assert weights[Motion.GLANCE_L]==1 && weights[Motion.GLANCE_R]==1;
        int waves=0;
        for(int i=0;i<100;i++)if(Motion.greet(30000,1800000,i))waves++;
        assert waves==50 && Motion.greet(30000,1800000,49) && !Motion.greet(30000,1800000,50);
        assert Motion.waveDuration()==700;
        assert fadedTicks<normalTicks && normalTicks<previousTicks;
        System.out.println("3600 breathing cycles, baseline / active / faded ticks: "+previousTicks+" / "+normalTicks+" / "+fadedTicks);
        assert !Motion.greet(29999,1800000,0) && !Motion.greet(31000,1799999,0);
        assert Motion.DEFAULT_SPIN==0;
        assert Motion.direction(-12,1,-1)==Motion.LEFT;
        assert Motion.direction(12,1,-1)==Motion.RIGHT;
        assert Motion.direction(2,-12,-1)==Motion.UP;
        assert Motion.direction(-2,12,Motion.UP)==Motion.DOWN;
        for(int x:new int[]{-1,1}) for(int y:new int[]{-1,1}){
            int corner=y<0?(x<0?Motion.UP_LEFT:Motion.UP_RIGHT):(x<0?Motion.DOWN_LEFT:Motion.DOWN_RIGHT);
            int horizontal=x<0?Motion.LEFT:Motion.RIGHT, vertical=y<0?Motion.UP:Motion.DOWN;
            assert Motion.diagonal(corner) && Motion.running(corner);
            assert Motion.direction(0,0,corner)==corner;
            for(int prior=-1;prior<Motion.STRETCH;prior++){
                assert Motion.direction(10*x,11*y,prior)==corner;
                assert Motion.direction(11*x,10*y,prior)==corner;
                assert Motion.direction(10*x,3*y,prior)==horizontal;
                assert Motion.direction(3*x,10*y,prior)==vertical;
            }
            assert Motion.direction(10*x,4*y,corner)==corner;
            assert Motion.direction(10*x,4*y,horizontal)==horizontal;
            assert Motion.direction(4*x,10*y,vertical)==vertical;
            assert Motion.direction(4*x,10*y,corner)==corner;
            assert Motion.TIMES[corner].length==4;
        }
        assert Motion.TIMES.length==Motion.STRETCH;
        assert Motion.running(Motion.UP) && Motion.running(Motion.DOWN);
        assert !Motion.running(Motion.JUMP);
        int[] expected={100,82,64,46,28,28};
        for(int i=0;i<expected.length;i++)assert Motion.opacity(100,28,18,i)==expected[i];
        assert Motion.opacity(40,75,18,1)==40;
        Trace pet=new Trace();
        for(float x:new float[]{16,-10})assert pet.sample(x,0)==0;
        assert pet.sample(16,0)==1;
        for(int level=0;level<3;level++){
            for(int dir:new int[]{1,-1}){
                Trace gentleX=new Trace(level),gentleY=new Trace(level);
                assert gentleX.sample(dir*7,2)==0 && gentleX.finish(dir*3,1)==1;
                assert gentleY.sample(2,dir*7)==0 && gentleY.finish(1,dir*3)==1;
                Trace light=new Trace(level);
                assert light.sample(20,0)==0 && light.finish(12,1)==1;
                // Same geometry at different speeds, including a hold before a flick.
                for(int delay:new int[]{0,1000}){
                    Trace flick=new Trace(level), steady=new Trace(level), snap=new Trace(level);
                    int spun=0;
                    for(int i=1;i<=24;i++){
                        double theta=i*Math.PI/12;
                        float x=(float)(40*Math.sin(theta)),y=(float)(dir*40*(1-Math.cos(theta)));
                        assert flick.sample(x,y,delay+i*4)==0;
                        if(i<9 || i>15)assert snap.sample(x,y,delay+i*16)==0;
                        if(spun==0)spun=steady.sample(x,y,delay+i*16);
                    }
                    assert spun==2;
                }
                Trace arc=new Trace(level), line=new Trace(level);
                for(int i=1;i<=300;i++){
                    assert line.sample(i*16,dir*(i%3)*10)==0;
                    if(i<=24){
                        double t=i*Math.PI/18;
                        assert arc.sample((float)(40*Math.cos(t)-40),(float)(dir*40*Math.sin(t)))!=2;
                    }
                }
                Trace small=new Trace(level);
                int result=0;
                for(int i=1;i<=16 && result==0;i++){
                    double t=i*Math.PI/8;
                    result=small.sample((float)(12*Math.cos(t)-12),(float)(dir*12*Math.sin(t)));
                }
                assert (result==2)==(level==2);
                Trace oval=new Trace(level);
                oval.sample(40,0);
                int r=0;
                for(int i=1;i<=10 && r==0;i++){
                    double t=i*Math.PI/5;
                    r=oval.sample((float)(40+30*Math.sin(t)),(float)(dir*17*(1-Math.cos(t))));
                }
                assert (r==2)==(level!=0);
                Trace strokes=new Trace(level);
                assert strokes.sample(dir*12,2)==0;
                assert strokes.sample(dir*4,5)==0;
                assert strokes.sample(dir*10,6)==0;
                assert strokes.sample(dir*16,7)==1;
                for(int distance:new int[]{10,18,38,68,95}){
                    Trace upDown=new Trace(level);
                    assert upDown.sample(distance*.45f,dir*distance)==0;
                    assert upDown.finish(3,dir*distance*.3f)==1;
                    Trace dragY=new Trace(level);
                    assert dragY.sample(0,dir*distance)==0;
                    assert dragY.finish(1,dir*distance*.85f)==0;
                    Trace once=new Trace(level);
                    assert once.sample(dir*distance,distance*.45f)==0;
                    assert once.finish(dir*distance*.3f,3)==1;
                    Trace correction=new Trace(level);
                    assert correction.sample(dir*distance,0)==0;
                    assert correction.finish(dir*distance*.85f,1)==0;
                }
                Trace across=new Trace(level);
                assert across.sample(dir*12,3)==0;
                assert across.finish(-dir*17,-4)==1;
                Trace bend=new Trace(level);
                assert bend.sample(dir*40,0)==0;
                assert bend.finish(0,25)==0;
                Trace wide=new Trace(level);
                assert wide.sample(dir*46,12)==0;
                assert wide.sample(-dir*44,-15)==0;
                assert wide.sample(dir*30,9)==1;
                Trace drag=new Trace(level);
                for(int x:new int[]{30,110,70,90})assert drag.sample(x*dir,0)==0;
                Trace repeatedY=new Trace(level);
                assert repeatedY.sample(2,dir*14)==0;
                assert repeatedY.sample(3,-dir*12)==0;
                assert repeatedY.sample(1,dir*13)==1;
                Trace shortArc=new Trace(level);
                int degrees=new int[]{335,325,315}[level];
                for(int angle=5;angle<=degrees;angle+=5){
                    double t=Math.toRadians(angle);
                    float px=(float)(60*Math.sin(t)),py=(float)(dir*60*(1-Math.cos(t)));
                    assert shortArc.sample(px,py)==0;
                    if(angle==degrees)assert shortArc.finish(px,py)==0;
                }
                Trace vertical=new Trace(level);
                for(int y:new int[]{12,-12,12})assert vertical.sample(y*dir,y*2)==0;
                Trace jitter=new Trace(level);
                for(int x:new int[]{12,6,12,7,13})assert jitter.sample(x*dir,0)==0;
                for(int phase=0;phase<24;phase++){
                    Trace spin=new Trace(level);
                    int first=0;
                    double start=phase*Math.PI/12;
                    for(int i=1;i<=36 && first==0;i++){
                        double t=start+dir*i*Math.PI/18;
                        first=spin.sample((float)(30*(Math.cos(t)-Math.cos(start))),
                            (float)(30*(Math.sin(t)-Math.sin(start))));
                    }
                    assert first==2;
                }
            }
        }
        for(int sign:new int[]{-1,1}){
            Trace swipe=new Trace(),hook=new Trace(0),tiny=new Trace();
            for(int i=1;i<=36;i++){
                double t=i*Math.PI/18;
                assert swipe.sample(i*sign*16,i*7)!=2;
                assert tiny.sample((float)(14*Math.cos(t)-14),(float)(sign*14*Math.sin(t)))!=2;
                if(i<=30)assert hook.sample((float)(50*Math.cos(t)-50),(float)(sign*50*Math.sin(t)))!=2;
            }
        }
        Trace zig=new Trace();
        for(int i=0;i<12;i++)assert zig.sample(i%2==0?100:-100,i*10)!=2;
        for(int sign:new int[]{-1,1}){
            Trace loop=new Trace();
            int r=0;
            for(int i=1;i<=24&&r==0;i++){
                double t=i*Math.PI/12;
                r=loop.sample((float)(25*Math.cos(t)-25),(float)(sign*25*Math.sin(t)));
            }
            assert r==2;
            assert Math.signum(loop.turn)==sign;
        }
        for(int mode=0;mode<=2;mode++){
            Motion.Axis a=new Motion.Axis();
            a.reset(0);
            float first=a.advance(200,mode,.016f,1);
            assert mode==0?first==200:first<200&&first>=125;
            for(int i=0;i<120;i++)a.advance(200,mode,.016f,1);
            assert a.x==200;
        }
        try(ZipFile apk=new ZipFile(args[0])) {
            assert apk.getEntry("classes.dex")!=null;
            byte[] license=java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("LICENSE"));
            try (InputStream in=apk.getInputStream(apk.getEntry("assets/LICENSE.txt"))) {
                String bundled=new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                assert bundled.replace("\r\n","\n").equals(
                    new String(license,java.nio.charset.StandardCharsets.UTF_8).replace("\r\n","\n"));
            }
            BufferedImage sheet=ImageIO.read(apk.getInputStream(apk.getEntry("assets/lumi.png")));
            assert sheet.getWidth()==1536 && sheet.getHeight()==2288;
            int frames=0;
            for(int row=0;row<9;row++) {
                for(int col=0;col<Motion.TIMES[row].length;col++) {
                    assert Motion.TIMES[row][col]>0;
                    int used=0;
                    for(int y=0;y<208;y++) for(int x=0;x<192;x++)
                        if((sheet.getRGB(col*192+x,row*208+y)>>>24)>32) used++;
                    assert used>500 && used<192*208;
                    frames++;
                }
            }
            assert frames==57;
            BufferedImage runs=ImageIO.read(apk.getInputStream(apk.getEntry("assets/vertical.png")));
            assert runs.getWidth()==768 && runs.getHeight()==416;
            for(int row=0;row<2;row++){
                java.util.Set<Integer> hashes=new java.util.HashSet<>();
                for(int col=0;col<4;col++){
                    assert Motion.TIMES[Motion.UP+row][col]>0;
                    int[] pixels=runs.getRGB(col*192,row*208,192,208,null,0,192);
                    int used=0;
                    for(int color:pixels)if((color>>>24)>32)used++;
                    assert used>7000 && used<34500;
                    assert hashes.add(java.util.Arrays.hashCode(pixels));
                    frames++;
                }
            }
            assert frames==65;
            BufferedImage diag=ImageIO.read(apk.getInputStream(apk.getEntry("assets/diagonal.png")));
            assert diag.getWidth()==768 && diag.getHeight()==416;
            java.util.Set<Integer> distinct=new java.util.HashSet<>();
            for(int r=0;r<2;r++)for(int c=0;c<4;c++){
                int[] pixels=diag.getRGB(c*192,r*208,192,208,null,0,192);
                int visible=0;
                for(int i=0;i<pixels.length;i++)if((pixels[i]>>>24)>64){
                    assert i%192>0 && i%192<191 && i/192>0 && i/192<207;
                    visible++;
                }
                assert visible>7000 && visible<34500;
                assert distinct.add(java.util.Arrays.hashCode(pixels));
            }
            BufferedImage poses=ImageIO.read(apk.getInputStream(apk.getEntry("assets/chill.png")));
            assert poses.getWidth()==768 && poses.getHeight()==832;
            assert Motion.CLIPS.length==Motion.DELAYS.length;
            java.util.Set<Integer> usedPoses=new java.util.HashSet<>();
            for(int clip=0;clip<Motion.CLIPS.length;clip++){
                assert Motion.CLIPS[clip].length==Motion.DELAYS[clip].length;
                for(int code:Motion.CLIPS[clip]){
                    assert (code>=0 && code<88)||(code>=100 && code<116);
                    BufferedImage atlas=code>=100?poses:sheet;
                    int index=code>=100?code-100:code;
                    int cols=code>=100?4:8;
                    int[] pixels=atlas.getRGB(index%cols*192,index/cols*208,192,208,null,0,192);
                    int used=0;
                    for(int color:pixels)if((color>>>24)>32)used++;
                    assert used>5000 && used<36000;
                    if(code>=100)usedPoses.add(code);
                }
            }
            assert usedPoses.size()==16;
            ZipEntry howl=apk.getEntry("assets/Lumi-Awooo.mp3");
            assert howl!=null && howl.getMethod()==ZipEntry.STORED && howl.getSize()==26372;
            int[] above=Motion.menu(400,800,0,700,84,91,216,304);
            int[] below=Motion.menu(400,800,312,0,84,91,216,304);
            assert above[1]+304<=700 && above[2]==Motion.LOOK_UP;
            assert below[1]>=91 && below[2]==Motion.LOOK_DOWN;
            assert Motion.menu(400,800,0,360,84,91,216,304)[2]==Motion.LOOK_R;
            assert Motion.menu(400,800,316,360,84,91,216,304)[2]==Motion.LOOK_L;
            assert Motion.CLIPS[Motion.LOOK_UP-Motion.STRETCH][0]==72;
            assert Motion.CLIPS[Motion.LOOK_DOWN-Motion.STRETCH][0]==80;
            for(int w:new int[]{320,720,1024})for(int h:new int[]{320,720,1024}){
                for(int x:new int[]{0,w/2-42,w-84})for(int y:new int[]{0,h/2-45,h-91}){
                    int[] at=Motion.menu(w,h,x,y,84,91,216,304);
                    assert at[0]>=0 && at[1]>=0 && at[0]+216<=w && at[1]+304<=h;
                }
            }
            System.out.println("Gesture, menu bounds, sprite coverage and animation timing checks passed.");
        }
    }
}

