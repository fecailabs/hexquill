package io.fecailabs.hexquill.massforge.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SensitiveFieldsTest {

    @Test
    void includesCommonPrivilegeFields() {
        assertTrue(SensitiveFields.DEFAULT.contains("isAdmin"));
        assertTrue(SensitiveFields.DEFAULT.contains("role"));
        assertTrue(SensitiveFields.DEFAULT.contains("permissions"));
    }

    @Test
    void hasNoDuplicates() {
        assertFalse(SensitiveFields.DEFAULT.size() != SensitiveFields.DEFAULT.stream().distinct().count());
    }
}
