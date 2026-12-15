package io.fecailabs.hexquill.charwarp.core;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class PayloadMangler {

    private PayloadMangler() {
    }

    public static String mangleWith(String base, char dangerous, int sourceCodePoint) {
        StringBuilder out = new StringBuilder(base.length());
        for (int i = 0; i < base.length(); i++) {
            char c = base.charAt(i);
            if (c == dangerous) {
                out.appendCodePoint(sourceCodePoint);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    public static String mangleAll(String base, Normalizer.Form form) {
        StringBuilder out = new StringBuilder(base.length());
        for (int i = 0; i < base.length(); i++) {
            char c = base.charAt(i);
            List<Integer> sources = NormalizationSources.forChar(c, form);
            if (DangerousChars.isDangerous(c) && !sources.isEmpty()) {
                out.appendCodePoint(sources.get(0));
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    public static List<String> variants(String base) {
        Set<String> out = new LinkedHashSet<>();
        out.add(mangleAll(base, Normalizer.Form.NFKC));
        out.add(mangleAll(base, Normalizer.Form.NFKD));
        for (int i = 0; i < base.length(); i++) {
            char c = base.charAt(i);
            if (!BestFitTable.has(c)) {
                continue;
            }
            List<Integer> sources = BestFitTable.forChar(c);
            if (!sources.isEmpty()) {
                out.add(mangleWith(base, c, sources.get(0)));
            }
        }
        return new ArrayList<>(out);
    }

    public static List<String> probePayloads() {
        List<String> bases = List.of(
                "<x>",
                "<script>",
                "\"'><svg onload=1>",
                "');--",
                "../../etc/passwd"
        );
        Set<String> out = new LinkedHashSet<>();
        for (String base : bases) {
            out.addAll(variants(base));
        }
        return new ArrayList<>(out);
    }
}
