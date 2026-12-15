package io.fecailabs.hexquill.quicverge.core;

public final class DifferentialHeuristic {

    private DifferentialHeuristic() {
    }

    public static boolean desyncLikely(int baselineStatus, long baselineMillis, int probeStatus, long probeMillis) {
        if (probeStatus >= 500 && baselineStatus < 500) {
            return true;
        }
        if (probeStatus == 400 && baselineStatus != 400) {
            return true;
        }
        long threshold = Math.max(2000L, baselineMillis * 4);
        return probeMillis >= threshold && probeMillis - baselineMillis >= 2000L;
    }
}
