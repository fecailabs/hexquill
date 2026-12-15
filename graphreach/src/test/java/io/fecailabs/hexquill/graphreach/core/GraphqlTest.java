package io.fecailabs.hexquill.graphreach.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphqlTest {

    @Test
    void detectsGraphqlByUrlOrBody() {
        assertTrue(Graphql.isRequest("https://x/graphql", null));
        assertTrue(Graphql.isRequest("https://x/api", "{\"query\":\"{me{id}}\"}"));
        assertFalse(Graphql.isRequest("https://x/api", "{\"name\":\"bob\"}"));
    }

    @Test
    void detectsIntrospection() {
        assertTrue(Graphql.isIntrospectionQuery("{\"query\":\"{__schema{types{name}}}\"}"));
        assertFalse(Graphql.isIntrospectionQuery("{\"query\":\"{me{id}}\"}"));
    }

    @Test
    void detectsIntrospectionExposedInResponse() {
        assertTrue(Graphql.introspectionExposed("{\"data\":{\"__schema\":{\"queryType\":{}}}}"));
        assertFalse(Graphql.introspectionExposed("{\"data\":{\"me\":null}}"));
    }
}
