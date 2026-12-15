package io.fecailabs.hexquill.massforge.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonInjectorTest {

    @Test
    void detectsJsonObjects() {
        assertTrue(JsonInjector.isJsonObject("{\"a\":1}"));
        assertFalse(JsonInjector.isJsonObject("[1,2]"));
        assertFalse(JsonInjector.isJsonObject(null));
    }

    @Test
    void injectsIntoNonEmptyObject() {
        String out = JsonInjector.inject("{\"name\":\"bob\"}", "isAdmin", "true");
        assertEquals("{\"isAdmin\":true,\"name\":\"bob\"}", out);
        assertTrue(JsonInjector.containsKey(out, "isAdmin"));
    }

    @Test
    void injectsIntoEmptyObject() {
        assertEquals("{\"role\":\"admin\"}", JsonInjector.inject("{}", "role", "\"admin\""));
    }

    @Test
    void leavesNonObjectsUntouched() {
        assertEquals("not json", JsonInjector.inject("not json", "x", "1"));
    }
}
