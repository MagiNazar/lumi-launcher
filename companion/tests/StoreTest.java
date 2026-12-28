import io.github.maginazar.companion.*;
import java.nio.file.*;
import java.io.IOException;
import java.util.Arrays;
import static io.github.maginazar.companion.Bond.Action.*;

public class StoreTest {
    static void check(boolean ok) { if(!ok) throw new AssertionError(); }
    public static void main(String[] args) throws IOException {
        Path dir=Files.createTempDirectory("first-bonds-test");
        Path file=dir.resolve("first-bonds.dat");
        try {
            BondStore store=new BondStore(dir);
            Bond b=store.load(10);
            b.interact(PET,20);
            store.save(b);
            BondStore other=new BondStore(dir);
            Bond c=other.load(30);
            check(c.completed(PET) && !c.introduced());
            for(Bond.Action action:Bond.Action.values()) c.interact(action,40);
            c.vacation(true,50);
            other.save(c);
            b.interact(HOME,60);
            try { store.save(b); throw new AssertionError(); } catch(IOException expected) {}
            b=store.load(70);
            check(b.onVacation() && b.quarters()==4 && b.journal().size()==2);
            byte[] invalid={0,2,55,55};
            Files.write(file,invalid);
            try { store.load(80); throw new AssertionError(); } catch(IOException expected) {}
            try { store.save(b); throw new AssertionError(); } catch(IOException expected) {}
            check(Arrays.equals(invalid,Files.readAllBytes(file)));
        } finally { Files.deleteIfExists(file); Files.delete(dir); }
        System.out.println("Passed first save, restart, stale writer and unknown save checks.");
    }
}
