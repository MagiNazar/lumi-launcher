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
