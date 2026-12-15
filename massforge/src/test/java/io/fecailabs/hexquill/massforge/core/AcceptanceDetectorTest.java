package io.fecailabs.hexquill.massforge.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AcceptanceDetectorTest {

    @Test
    void detectsEchoedBooleanField() {
        assertTrue(AcceptanceDetector.echoed("{\"id\":1,\"isAdmin\":true}", "isAdmin", "true"));
    }

    @Test
    void detectsEchoedStringField() {
        assertTrue(AcceptanceDetector.echoed("{\"role\": \"admin\"}", "role", "admin"));
    }

    @Test
    void doesNotFlagAbsentOrDifferentValue() {
        assertFalse(AcceptanceDetector.echoed("{\"isAdmin\":false}", "isAdmin", "true"));
        assertFalse(AcceptanceDetector.echoed("{\"name\":\"bob\"}", "isAdmin", "true"));
    }
}
