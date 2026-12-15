package io.fecailabs.hexquill.graphreach.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SelectionSetTest {

    @Test
    void extractsTopLevelFields() {
        List<String> fields = SelectionSet.topLevelFields("query { me { id } users { name } }");
        assertTrue(fields.contains("me"));
        assertTrue(fields.contains("users"));
        assertFalse(fields.contains("id"));
        assertFalse(fields.contains("name"));
    }

    @Test
    void handlesFieldArgumentsAndAliases() {
        List<String> fields = SelectionSet.topLevelFields("{ user(id: 5) { email } }");
        assertTrue(fields.contains("user"));
        assertFalse(fields.contains("email"));
    }

    @Test
    void skipsIntrospectionFields() {
        List<String> fields = SelectionSet.topLevelFields("{ __typename account { balance } }");
        assertTrue(fields.contains("account"));
        assertFalse(fields.contains("__typename"));
    }
}
