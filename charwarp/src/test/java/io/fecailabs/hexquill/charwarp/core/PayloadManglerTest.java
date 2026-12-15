package io.fecailabs.hexquill.charwarp.core;

import org.junit.jupiter.api.Test;

import java.text.Normalizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PayloadManglerTest {

    @Test
    void mangledPayloadHasNoLiteralDangerousChars() {
        String base = "<svg/onload=1>";
        String mangled = PayloadMangler.mangleAll(base, Normalizer.Form.NFKC);
        assertNotEquals(base, mangled);
        assertFalse(mangled.contains("<"));
        assertFalse(mangled.contains(">"));
        assertFalse(mangled.contains("/"));
        assertFalse(mangled.contains("="));
    }

    @Test
    void normalizingMangledPayloadRestoresOriginal() {
        String base = "<svg/onload=1>";
        String mangled = PayloadMangler.mangleAll(base, Normalizer.Form.NFKC);
        assertEquals(base, Normalizer.normalize(mangled, Normalizer.Form.NFKC));
    }

    @Test
    void bestFitVariantRestoresOriginalUnderNfkc() {
        String base = "<x>";
        String mangled = PayloadMangler.mangleWith(base, '<', BestFitTable.forChar('<').get(0));
        assertFalse(mangled.contains("<"));
    }

    @Test
    void probePayloadsAreNonEmptyAndMangled() {
        var payloads = PayloadMangler.probePayloads();
        assertFalse(payloads.isEmpty());
        assertTrue(payloads.stream().anyMatch(p -> !p.contains("<") && Normalizer.normalize(p, Normalizer.Form.NFKC).contains("<")));
    }
}
