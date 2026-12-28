import io.github.maginazar.companion.*;
import static io.github.maginazar.companion.Bond.Action.*;
import static io.github.maginazar.companion.Reactions.Cue.*;
import java.io.IOException;
import java.util.Arrays;

public class WelcomeTest {
    static final long STEP=21600000L, WEEK=28*STEP;
    static void check(boolean ok) { if(!ok) throw new AssertionError(); }
    static Bond start() {
        Bond b=new Bond(0);
        for(Bond.Action a:Bond.Action.values()) b.interact(a,0);
        return b;
    }
    public static void main(String[] args) throws IOException {
        Bond b=start();
        for(int i=1;i<=4;i++) b.interact(PET,i*STEP);
        long t=4*STEP+WEEK;
        b.advance(t-1);
        check(!b.welcomeOnUnlock(t-1));
        b.advance(t);
        // v1 had the same fields through the last journal entry.
        byte[] old=Arrays.copyOf(b.snapshot(),b.snapshot().length-1);
        old[11]='1';
        b=Bond.restore(old);
        Reactions r=new Reactions(b);
        check(r.eligibleUnlock(t,false,false)==REUNION_RUN);
        check(b.journal().size()==4 && b.quarters()==7 && b.fullness()==0);
        b.vacation(true,t);
        b=Bond.restore(b.snapshot());
        b.vacation(false,t+WEEK);
        t+=WEEK;
        r=new Reactions(b);
        check(r.eligibleUnlock(t,false,false)==NONE);
        check(r.eligibleUnlock(t+WEEK,false,false)==NONE && b.quarters()==6);
        check(r.care(FEED,t+WEEK,false,false)==MEAL && b.fullness()==5);
        check(b.journal().size()==4 && b.quarters()==8);
        check(r.eligibleUnlock(t+2*WEEK,true,false)==STATIONARY_WELCOME);
        check(r.care(PET,t+2*WEEK,false,false)==PAW);
        check(r.eligibleUnlock(t+3*WEEK,true,true)==QUIET_WELCOME);
        b=start();
        r=new Reactions(b);
        b.vacation(true,WEEK);
        check(r.eligibleUnlock(2*WEEK,false,false)==NONE);
        check(r.care(PLAY,2*WEEK,false,false)==NONE);
        b.vacation(false,2*WEEK);
        check(r.care(PLAY,2*WEEK,false,false)==REUNION_RUN);
        check(r.eligibleUnlock(2*WEEK,false,false)==NONE);
        check(r.care(HOME,3*WEEK,false,false)==DEN);
        b=start();
        r=new Reactions(b);
        for(int i=1;i<=12;i++) r.care(PET,i*STEP,false,false);
        check(r.care(PET,12*STEP,false,false)==NUZZLE);
        check(r.care(PLAY,12*STEP,false,false)==PLAY_BOW);
        check(r.care(PLAY,12*STEP,false,true)==SMILE);
        check(r.eligibleUnlock(9*WEEK,false,false)==REUNION_RUN);
        check(b.heart(4)==Bond.Heart.BLUE);
        check(r.care(PET,9*WEEK,false,false)==NUZZLE);
        byte[] bad=b.snapshot();
        for(int i=1;i<=2;i++){
            bad[bad.length-1]=(byte)i;
            try { Bond.restore(bad); throw new AssertionError(); }
            catch(IOException expected) { }
        }
        System.out.println("Passed welcome timing, save migration, accessibility and unlocked reaction checks.");
    }
}
