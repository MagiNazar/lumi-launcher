package io.github.maginazar.companion;

/** Timed cells from the original 8-column sheet and the 4-column chill sheet. */
public enum PortraitClip {
    REST(0,0), SMILE(3,1150), PAW(24,140,25,140,26,140,27,280),
    JUMP(32,140,33,140,34,140,35,140,36,280),
    BOW(112,360,113,320,114,520,113,220,112,160,115,340),
    NUZZLE(108,90,109,200,110,520,109,190,111,330),
    DEN(106,480,107,330,108,900,111,840),
    MEAL(80,360,3,980);

    private final int[] sequence;
    PortraitClip(int... frames) { sequence=frames; }
    public int length() { return sequence.length/2; }
    public int cell(int i) { return sequence[2*i]; }
    public int delay(int i) { return sequence[2*i+1]; }
    public static PortraitClip choose(Bond.Action action, Reactions.Cue cue, boolean reduced) {
        if(cue==Reactions.Cue.NONE) return REST;
        if(reduced || cue==Reactions.Cue.QUIET_WELCOME) return SMILE;
        switch(cue) {
            case PAW: case STATIONARY_WELCOME: case REUNION_RUN: return PAW;
            case MEAL: return MEAL;
            case DEN: return DEN;
            case PLAY_BOW: return BOW;
            case NUZZLE: return NUZZLE;
            default: return action==Bond.Action.PLAY ? JUMP : SMILE;
        }
    }
}
