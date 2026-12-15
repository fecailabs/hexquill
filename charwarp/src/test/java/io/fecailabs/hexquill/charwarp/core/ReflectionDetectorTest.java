package io.fecailabs.hexquill.charwarp.core;

import org.junit.jupiter.api.Test;

import java.text.Normalizer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReflectionDetectorTest {

    @Test
    void detectsWhenServerNormalizedPayload() {
        String sent = PayloadMangler.mangleAll("<x>", Normalizer.Form.NFKC);
        String response = "<html><x></html>";
        assertTrue(ReflectionDetector.transformedReflected(sent, response));
    }

    @Test
    void noDetectionWhenRawPayloadReflectedVerbatim() {
        String sent = PayloadMangler.mangleAll("<x>", Normalizer.Form.NFKC);
        String response = "echo: " + sent;
        assertFalse(ReflectionDetector.transformedReflected(sent, response));
    }

    @Test
    void noDetectionOnEmptyResponse() {
        String sent = PayloadMangler.mangleAll("<x>", Normalizer.Form.NFKC);
        assertFalse(ReflectionDetector.transformedReflected(sent, ""));
    }
}
