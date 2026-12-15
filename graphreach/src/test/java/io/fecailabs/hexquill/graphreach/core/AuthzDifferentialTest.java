package io.fecailabs.hexquill.graphreach.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthzDifferentialTest {

    @Test
    void detectsFieldWithData() {
        assertTrue(AuthzDifferential.fieldReturnedData("{\"data\":{\"ssn\":\"123\"}}", "ssn"));
    }

    @Test
    void treatsNullAndEmptyArrayAsNoData() {
        assertFalse(AuthzDifferential.fieldReturnedData("{\"data\":{\"ssn\":null}}", "ssn"));
        assertFalse(AuthzDifferential.fieldReturnedData("{\"orders\":[]}", "orders"));
    }

    @Test
    void reportsLeakedFieldsForLowPrivIdentity() {
        String lowPriv = "{\"data\":{\"email\":\"a@b.c\",\"salary\":null}}";
        List<String> leaked = AuthzDifferential.leakedFields(lowPriv, List.of("email", "salary"));
        assertTrue(leaked.contains("email"));
        assertFalse(leaked.contains("salary"));
    }
}
