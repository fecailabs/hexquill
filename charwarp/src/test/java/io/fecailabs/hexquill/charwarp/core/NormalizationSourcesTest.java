package io.fecailabs.hexquill.charwarp.core;

import org.junit.jupiter.api.Test;

import java.text.Normalizer;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NormalizationSourcesTest {

    @Test
    void fullwidthLessThanNormalizesToAscii() {
        assertTrue("<".equals(Normalizer.normalize("＜", Normalizer.Form.NFKC)));
    }

    @Test
    void sourcesForLessThanIncludeFullwidth() {
        List<Integer> sources = NormalizationSources.forChar('<');
        assertTrue(sources.contains(0xFF1C));
        assertFalse(sources.isEmpty());
    }

    @Test
    void sourcesForSlashIncludeFractionAndDivisionForms() {
        List<Integer> sources = NormalizationSources.forChar('/');
        assertTrue(sources.contains(0x2044) || sources.contains(0x2215) || sources.contains(0xFF0F));
    }

    @Test
    void everySourceReallyNormalizesToTarget() {
        char target = '"';
        for (int cp : NormalizationSources.forChar(target)) {
            String single = new String(Character.toChars(cp));
            assertTrue(String.valueOf(target).equals(Normalizer.normalize(single, Normalizer.Form.NFKC)));
        }
    }
}
