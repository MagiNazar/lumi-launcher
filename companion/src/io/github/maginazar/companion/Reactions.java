package io.github.maginazar.companion;

import java.util.Objects;

/** One cue per visible event. Rendering and gesture interruption belong to the host. */
public final class Reactions {
    public enum Cue {
        NONE, SMILE, PAW, PLAY_BOW, NUZZLE, MEAL, DEN,
        QUIET_WELCOME, STATIONARY_WELCOME, REUNION_RUN
    }
    private final Bond bond;

    public Reactions(Bond bond) {
        this.bond=Objects.requireNonNull(bond);
    }

    private Cue welcome(boolean locked, boolean reduced) {
        if(reduced) return Cue.QUIET_WELCOME;
        return locked ? Cue.STATIONARY_WELCOME : Cue.REUNION_RUN;
    }

    /** Skip this call for hidden, sleeping or busy companions. */
    public Cue eligibleUnlock(long now, boolean locked, boolean reduced) {
        return bond.welcomeOnUnlock(now) ? welcome(locked,reduced) : Cue.NONE;
    }

    public Cue care(Bond.Action action, long now, boolean locked, boolean reduced) {
        boolean reunion=bond.interact(action,now);
        if(bond.onVacation()) return Cue.NONE;
        // Always honor the user's explicit request to go home immediately.
        if(action==Bond.Action.HOME) return Cue.DEN;
        if(reunion) return welcome(locked,reduced);
        if(action==Bond.Action.FEED) return Cue.MEAL;
        if(reduced) return Cue.SMILE;
        if(action==Bond.Action.PLAY && bond.unlocked()>=3) return Cue.PLAY_BOW;
        if(action==Bond.Action.PET && bond.unlocked()>=4) return Cue.NUZZLE;
        if(action==Bond.Action.PET && bond.unlocked()>=2) return Cue.PAW;
        return Cue.SMILE;
    }
}
