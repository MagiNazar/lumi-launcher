package io.github.maginazar.lumi;
import java.io.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.zip.*;
public class Check {
    public static void main(String[] args) throws IOException {
        if(!Check.class.desiredAssertionStatus()) throw new AssertionError("Pass -ea");
        assert Motion.clamp(-5,10)==0 && Motion.clamp(11,10)==10;
        assert Motion.clamp(5,10)==5 && Motion.clamp(8,-10)==0;
        assert !Motion.moved(3,4,5) && Motion.moved(-4,4,5);
        assert Motion.direction(-1)==Motion.LEFT && Motion.direction(1)==Motion.RIGHT;
        int[] expected={100,82,64,46,28,28};
        for(int i=0;i<expected.length;i++)assert Motion.opacity(100,28,18,i)==expected[i];
        assert Motion.opacity(40,75,18,1)==40;
        Motion.Trail pet=new Motion.Trail();
        for(float x:new float[]{16,-10,16})assert pet.sample(x,0)==0;
        assert pet.sample(-10,0)==1;
        for(int level=0;level<3;level++){
            for(int dir:new int[]{1,-1}){
                Motion.Trail arc=new Motion.Trail(level), line=new Motion.Trail(level);
                for(int i=1;i<=300;i++){
                    assert line.sample(i*16,dir*(i%3)*10)==0;
                    if(i<=24){
                        double t=i*Math.PI/18;
                        assert arc.sample((float)(40*Math.cos(t)-40),(float)(dir*40*Math.sin(t)))!=2;
                    }
                }
                Motion.Trail small=new Motion.Trail(level);
                int result=0;
                for(int i=1;i<=16 && result==0;i++){
                    double t=i*Math.PI/8;
                    result=small.sample((float)(12*Math.cos(t)-12),(float)(dir*12*Math.sin(t)));
                }
                assert (result==2)==(level==2);
                Motion.Trail oval=new Motion.Trail(level);
                oval.sample(40,0);
                int r=0;
                for(int i=1;i<=10 && r==0;i++){
                    double t=i*Math.PI/5;
                    r=oval.sample((float)(40+30*Math.sin(t)),(float)(dir*17*(1-Math.cos(t))));
                }
                assert (r==2)==(level!=0);
                Motion.Trail strokes=new Motion.Trail(level);
                for(float x:new float[]{16,-10,16})assert strokes.sample(x,0)==0;
                assert strokes.sample(-10,0)==1;
            }
        }
        for(int sign:new int[]{-1,1}){
            Motion.Trail swipe=new Motion.Trail(),hook=new Motion.Trail(0),tiny=new Motion.Trail();
            for(int i=1;i<=36;i++){
                double t=i*Math.PI/18;
                assert swipe.sample(i*sign*16,i*7)!=2;
                assert tiny.sample((float)(14*Math.cos(t)-14),(float)(sign*14*Math.sin(t)))!=2;
                if(i<=30)assert hook.sample((float)(50*Math.cos(t)-50),(float)(sign*50*Math.sin(t)))!=2;
            }
        }
        Motion.Trail zig=new Motion.Trail();
        for(int i=0;i<12;i++)assert zig.sample(i%2==0?100:-100,i*10)!=2;
        for(int sign:new int[]{-1,1}){
            Motion.Trail loop=new Motion.Trail();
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
            System.out.println("Gesture thresholds, bounds, directions and 57 packaged motion frames passed.");
        }
    }
}

