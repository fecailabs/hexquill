package io.fecailabs.hexquill.charwarp.core;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class NormalizationSources {

    private static final int BMP_START = 0x80;
    private static final int BMP_END = 0xFFFF;

    private static final Map<Character, List<Integer>> CACHE = new ConcurrentHashMap<>();

    private NormalizationSources() {
    }

    public static List<Integer> forChar(char target, Normalizer.Form form) {
        return collect(target, form);
    }

    public static List<Integer> forChar(char target) {
        return CACHE.computeIfAbsent(target, c -> collect(c, Normalizer.Form.NFKC));
    }

    private static List<Integer> collect(char target, Normalizer.Form form) {
        String wanted = String.valueOf(target);
        List<Integer> sources = new ArrayList<>();
        for (int cp = BMP_START; cp <= BMP_END; cp++) {
            if (!Character.isDefined(cp) || Character.isSurrogate((char) cp)) {
                continue;
            }
            String single = new String(Character.toChars(cp));
            if (single.equals(wanted)) {
                continue;
            }
            String normalized = Normalizer.normalize(single, form);
            if (normalized.equals(wanted)) {
                sources.add(cp);
            }
        }
        return sources;
    }
}
