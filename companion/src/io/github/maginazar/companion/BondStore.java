package io.github.maginazar.companion;

import java.io.*;
import java.nio.file.*;
import java.util.Arrays;
import static java.nio.file.StandardCopyOption.*;

/** Single writer in the host's private directory. Keep unrecognized saves intact. */
public final class BondStore {
    private final Path file;
    private byte[] previous;
    private boolean loaded;

    public BondStore(Path directory) { file=directory.resolve("first-bonds.dat"); }

    public Bond load(long now) throws IOException {
        loaded=false;
        try { previous=Files.readAllBytes(file); }
        catch(NoSuchFileException missing) { previous=null; }
        Bond result=previous==null ? new Bond(now) : Bond.restore(previous);
        loaded=true;
        if(previous==null) save(result);
        return result;
    }

    public void save(Bond bond) throws IOException {
        if(!loaded) throw new IOException("Open a valid save first");
        byte[] data=bond.snapshot();
        if(Arrays.equals(data,previous)) return;
        if(previous!=null && !Arrays.equals(previous,Files.readAllBytes(file)))
            throw new IOException("Save changed outside this session");
        Path temp=Files.createTempFile(file.getParent(),"bond-",".tmp");
        try {
            try(FileOutputStream out=new FileOutputStream(temp.toFile())) {
                out.write(data);
                out.getFD().sync();
            }
            Files.move(temp,file,ATOMIC_MOVE,REPLACE_EXISTING);
            previous=data;
        } finally { Files.deleteIfExists(temp); }
    }
}
