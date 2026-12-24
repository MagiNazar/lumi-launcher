package io.github.maginazar.lumi;

final class Motion {
    static final int IDLE=0, RIGHT=1, LEFT=2, WAVE=3, JUMP=4, SAD=5, HOWL=6, THINK=7, REVIEW=8;
    static final int[][] TIMES = {
        {280,110,110,140,140,320}, {120,120,120,120,120,120,120,220},
        {120,120,120,120,120,120,120,220}, {140,140,140,280},
        {140,140,140,140,280}, {140,140,140,140,140,140,140,240},
        {150,150,150,150,150,260}, {120,120,120,120,120,220},
        {150,150,150,150,150,260}
    };
    static int clamp(int n, int max) { return Math.max(0, Math.min(n, max)); }
    static int direction(float dx) { return dx < 0 ? LEFT : RIGHT; }
    static boolean moved(float dx, float dy, int slop) {
        return dx*dx + dy*dy > slop*slop;
    }
}
