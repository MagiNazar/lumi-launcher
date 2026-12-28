import io.github.maginazar.companion.Bond;
import static io.github.maginazar.companion.Bond.Action.*;
import static io.github.maginazar.companion.Bond.Heart.*;
import java.io.IOException;
import java.util.Arrays;

public class BondTest {
    static final long DAY=86400000L, WEEK=7*DAY, STEP=DAY/4;
    static void check(boolean ok) { if(!ok) throw new AssertionError(); }
    static Bond reload(Bond b) throws IOException {
        Bond copy=Bond.restore(b.snapshot());
        check(Arrays.equals(b.snapshot(),copy.snapshot()));
        return copy;
    }
    public static void main(String[] args) throws IOException {
        Bond b=new Bond(0);
        b.interact(PET,0); b.interact(PET,0); b.interact(PLAY,0);
        b=reload(b);
        check(!b.introduced() && b.completed(PET) && b.heart(1)==GREY);
        b.interact(HOME,0); b.interact(FEED,0);
        check(b.introduced() && b.quarters()==4 && b.journal().size()==2);
        for(int i=0;i<100;i++) b.interact(PET,STEP-1);
        check(b.quarters()==4);
        for(int i=1;i<=8;i++) b.interact(PLAY,i*STEP);
        long t=8*STEP;
        check(b.unlocked()==3 && b.quarters()==12 && b.fullness()==0);
        b.advance(t+WEEK-1); check(b.quarters()==12);
        b.advance(t+WEEK); b.advance(t+WEEK); b.advance(t);
        check(b.quarters()==11 && b.unlocked()==3);
        check(b.heart(1)==RED && b.heart(2)==RED && b.heart(3)==BLUE &&
              b.heart(4)==GREY && b.heart(5)==GREY);
        b=reload(b);
        t+=4*WEEK;
        b.advance(t); check(b.quarters()==8);
        check(b.interact(FEED,t) && b.fullness()==5 && b.quarters()==10);
        b=reload(b);
        check(!b.interact(PET,t) && b.journal().size()==5);
        b.interact(PET,t+=STEP);
        check(b.quarters()==12 && b.journal().size()==5);
        b.vacation(true,t+DAY/2);
        int food=b.fullness();
        b=reload(b); t+=80*WEEK;
        check(b.onVacation() && !b.interact(FEED,t) && b.fullness()==food);
        b.vacation(false,t);
        check(b.quarters()==12 && !b.interact(HOME,t));
        b.advance(t+DAY/2); check(b.fullness()==0);
        for(int i=1;i<=12;i++) b.interact(PLAY,t+i*DAY);
        t+=12*DAY;
        check(b.quarters()==20 && b.unlocked()==5);
        b.advance(t+100*WEEK);
        check(b.quarters()==4 && b.heart(5)==BLUE && b.unlocked()==5);
        byte[] save=reload(b).snapshot();
        for(int i=0;i<save.length;i++) {
            try { Bond.restore(Arrays.copyOf(save,i)); throw new AssertionError(); }
            catch(IOException expected) { }
        }
        System.out.println("Passed tutorial, pacing, heart colors, recovery, reunion, vacation, hunger, limits and save checks.");
    }
}
