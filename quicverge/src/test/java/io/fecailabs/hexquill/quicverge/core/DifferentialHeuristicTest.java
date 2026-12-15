package io.fecailabs.hexquill.quicverge.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DifferentialHeuristicTest {

    @Test
    void flagsServerErrorIntroducedByProbe() {
        assertTrue(DifferentialHeuristic.desyncLikely(200, 100, 500, 120));
    }

    @Test
    void flagsLargeTimingGap() {
        assertTrue(DifferentialHeuristic.desyncLikely(200, 100, 200, 5000));
    }

    @Test
    void ignoresStableResponses() {
        assertFalse(DifferentialHeuristic.desyncLikely(200, 100, 200, 150));
    }
}
