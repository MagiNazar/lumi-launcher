import io.github.maginazar.companion.*;
import java.io.File;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import static io.github.maginazar.companion.PortraitClip.*;

public class PortraitTest {
    static void check(boolean ok) { if(!ok) throw new AssertionError(); }
    public static void main(String[] args) throws Exception {
        File folder=new File(args.length==0?"app/src/main/assets":args[0]);
        BufferedImage main=ImageIO.read(new File(folder,"lumi.png"));
        BufferedImage chill=ImageIO.read(new File(folder,"chill.png"));
        check(main.getWidth()==1536 && main.getHeight()==2288);
        check(chill.getWidth()==768 && chill.getHeight()==832);
        for(PortraitClip clip:values()) {
            int elapsed=0;
            for(int i=0;i<clip.length();i++) {
                int id=clip.cell(i);
                BufferedImage sheet=id>=100?chill:main;
                if(id>=100) id-=100;
                int columns=sheet.getWidth()/192, pixels=0;
                for(int y=0;y<208;y++) for(int x=0;x<192;x++)
                    if((sheet.getRGB(id%columns*192+x,id/columns*208+y)>>>24)>32) pixels++;
                check(pixels>500 && (clip==REST?clip.delay(i)==0:clip.delay(i)>0));
                elapsed+=clip.delay(i);
            }
            check(elapsed<=3000);
        }
        for(Reactions.Cue c:Reactions.Cue.values())
            check(choose(Bond.Action.PLAY,c,true).length()==1);
        check(choose(Bond.Action.PLAY,Reactions.Cue.SMILE,false)==JUMP);
        check(choose(Bond.Action.PET,Reactions.Cue.NUZZLE,false)==NUZZLE);
        System.out.println("All portrait frames, durations and reduced motion checks passed.");
    }
}
