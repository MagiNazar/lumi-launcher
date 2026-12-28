package io.github.maginazar.companion;

import java.io.*;
import java.util.*;

/** Single-owner, event-driven model. Supply UTC epoch milliseconds. No timers or Android dependencies. */
public final class Bond {
    public enum Action { PET, PLAY, FEED, HOME }
    public enum Heart { RED, BLUE, GREY }
    public enum Event { MET, HEART, REUNION }
    public static final class Entry {
        public final long time;
        public final Event event;
        public final int level;
        private Entry(long time, Event event, int level) {
            this.time=time; this.event=event; this.level=level;
        }
    }
    private static final long HOUR=3600000L, DAY=24*HOUR, WEEK=7*DAY;
    private static final int ALL=(1<<Action.values().length)-1;
    private final List<Entry> journal=new ArrayList<>();
    private long clock, absent, sinceCredit, sinceMeal;
    private int steps, quarters, best;
    private boolean vacation, welcomed;
    public Bond(long now) {
        if(now<0) throw new IllegalArgumentException("Negative time");
        clock=now;
        record(Event.MET);
    }
    private void record(Event event) { journal.add(new Entry(clock,event,best)); }
    public List<Entry> journal() { return Collections.unmodifiableList(journal); }
    public boolean completed(Action action) { return (steps & (1<<action.ordinal()))!=0; }
    public boolean introduced() { return steps==ALL; }
    public boolean onVacation() { return vacation; }
    public int quarters() { return quarters; }
    public int unlocked() { return best; }
    public Heart heart(int slot) {
        if(slot<1 || slot>5) throw new IllegalArgumentException("Use slots 1 through 5");
        return slot<=quarters/4 ? Heart.RED : slot<=best ? Heart.BLUE : Heart.GREY;
    }
    public int fullness() { return 5-(int)(sinceMeal/(DAY/5)); }

    /** Passive refresh never counts as attention or consumes a welcome. */
    public void advance(long now) {
        if(now<=clock) return;
        long elapsed=now-clock;
        clock=now;
        if(vacation || !introduced()) return;
        long before=absent/WEEK;
        absent+=elapsed;
        long weeks=absent/WEEK-before;
        quarters=(int)Math.max(4,quarters-weeks);
        sinceCredit=Math.min(DAY,sinceCredit+Math.min(elapsed,DAY));
        sinceMeal=Math.min(DAY,sinceMeal+Math.min(elapsed,DAY));
    }
    public void vacation(boolean enabled,long now) {
        advance(now);
        vacation=enabled;
    }
    /** Call only when a greeting can actually be shown. Unlocking earns no care credit. */
    public boolean welcomeOnUnlock(long now) {
        advance(now);
        return takeWelcome();
    }
    private boolean takeWelcome() {
        if(vacation || !introduced() || welcomed || absent<WEEK) return false;
        welcomed=true;
        record(Event.REUNION);
        return true;
    }
    /** True requests one welcome. The UI chooses zoomies or a stationary greeting. */
    public boolean interact(Action action,long now) {
        Objects.requireNonNull(action);
        advance(now);
        if(vacation) return false;
        if(!introduced()) {
            steps|=1<<action.ordinal();
            if(introduced()) {
                quarters=4; best=1;
                record(Event.HEART);
            }
            return false;
        }
        boolean welcome=takeWelcome();
        absent=0;
        welcomed=false;
        if(action==Action.FEED) sinceMeal=0;
        // Prototype pacing. Only intentional care earns credit, never repeated menu opens.
        if(action!=Action.HOME && sinceCredit>=6*HOUR) {
            int ceiling=quarters<best*4 ? best*4 : 20;
            quarters=Math.min(ceiling,quarters+(quarters<best*4 ? 2 : 1));
            sinceCredit=0;
            if(quarters/4>best) {
                best=quarters/4;
                record(Event.HEART);
            }
        }
        return welcome;
    }

    /** Versioned snapshot. Host owns atomic replacement and storage in app-private space. */
    public byte[] snapshot() throws IOException {
        ByteArrayOutputStream buffer=new ByteArrayOutputStream();
        DataOutputStream out=new DataOutputStream(buffer);
        out.writeUTF("LumiBond/2");
        out.writeLong(clock); out.writeLong(absent); out.writeLong(sinceCredit); out.writeLong(sinceMeal);
        out.writeInt(steps); out.writeInt(quarters); out.writeInt(best); out.writeBoolean(vacation);
        out.writeInt(journal.size());
        for(Entry e:journal) {
            out.writeLong(e.time); out.writeUTF(e.event.name()); out.writeInt(e.level);
        }
        out.writeBoolean(welcomed);
        return buffer.toByteArray();
    }
    public static Bond restore(byte[] bytes) throws IOException {
        DataInputStream in=new DataInputStream(new ByteArrayInputStream(bytes));
        String version=in.readUTF();
        boolean legacy="LumiBond/1".equals(version);
        if(!legacy && !"LumiBond/2".equals(version)) throw new IOException("Unknown save version");
        Bond b=new Bond(0);
        b.journal.clear();
        b.clock=in.readLong(); b.absent=in.readLong(); b.sinceCredit=in.readLong(); b.sinceMeal=in.readLong();
        b.steps=in.readInt(); b.quarters=in.readInt(); b.best=in.readInt(); b.vacation=in.readBoolean();
        int count=in.readInt();
        if(b.clock<0 || b.absent<0 || b.absent>b.clock || b.sinceCredit<0 || b.sinceCredit>DAY ||
           b.sinceMeal<0 || b.sinceMeal>DAY || b.steps<0 || b.steps>ALL || b.best<0 || b.best>5 ||
           b.quarters<0 || b.quarters>20 || b.quarters/4>b.best ||
           (b.introduced()?b.quarters<4:b.quarters!=0 || b.best!=0) || count<1 || count>bytes.length/14)
            throw new IOException("Invalid bond state");
        long last=0;
        int level=0;
        for(int i=0;i<count;i++) {
            long time=in.readLong();
            Event event;
            try { event=Event.valueOf(in.readUTF()); }
            catch(IllegalArgumentException ex) { throw new IOException("Unknown event",ex); }
            if(event==Event.HEART) level++;
            if(time<last || time>b.clock || (i==0)!=(event==Event.MET) ||
               (event==Event.REUNION && level==0) || in.readInt()!=level)
                throw new IOException("Invalid journal entry");
            b.journal.add(new Entry(time,event,level));
            last=time;
        }
        if(!legacy) {
            int flag=in.readUnsignedByte();
            if(flag>1) throw new IOException("Invalid welcome flag");
            b.welcomed=flag==1;
            Entry latest=b.journal.get(count-1);
            if(b.welcomed && (b.absent<WEEK || latest.event!=Event.REUNION))
                throw new IOException("Inconsistent welcome state");
        }
        if(level!=b.best || in.available()!=0) throw new IOException("Inconsistent save");
        return b;
    }
}
