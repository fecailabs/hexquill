package io.fecailabs.hexquill.charwarp.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BestFitTableTest {

    @Test
    void knownDangerousCharsHaveMappings() {
        for (char c : new char[]{'<', '>', '"', '\'', '/', '(', ')', ';'}) {
            assertTrue(BestFitTable.has(c));
            assertFalse(BestFitTable.forChar(c).isEmpty());
        }
    }

    @Test
    void unmappedCharReturnsEmpty() {
        assertFalse(BestFitTable.has('a'));
        assertTrue(BestFitTable.forChar('a').isEmpty());
    }
}
