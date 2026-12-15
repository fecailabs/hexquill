package io.fecailabs.hexquill.quicverge.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AltSvcTest {

    @Test
    void detectsHttp3() {
        assertTrue(AltSvc.advertisesHttp3("h3=\":443\"; ma=86400, h3-29=\":443\""));
        assertTrue(AltSvc.advertisesHttp3("h3-29=\":443\""));
    }

    @Test
    void ignoresNonHttp3() {
        assertFalse(AltSvc.advertisesHttp3("h2=\":443\""));
        assertFalse(AltSvc.advertisesHttp3("clear"));
        assertFalse(AltSvc.advertisesHttp3(null));
    }

    @Test
    void parsesProtocols() {
        var protocols = AltSvc.protocols("h3=\":443\", h2=\":443\"");
        assertTrue(protocols.contains("h3"));
        assertTrue(protocols.contains("h2"));
    }
}
