package io.fecailabs.hexquill.quicverge.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DowngradeProbesTest {

    @Test
    void transferEncodingVariantsAreProvided() {
        assertFalse(DowngradeProbes.transferEncodingVariants().isEmpty());
    }

    @Test
    void connectionHeadersAreForbiddenOverHttp3() {
        assertTrue(DowngradeProbes.isForbiddenOverHttp3("Connection"));
        assertTrue(DowngradeProbes.isForbiddenOverHttp3("Transfer-Encoding"));
        assertFalse(DowngradeProbes.isForbiddenOverHttp3("X-Custom"));
    }
}
