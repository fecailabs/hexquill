package io.fecailabs.hexquill.charwarp.core;

import java.text.Normalizer;

public final class ReflectionDetector {

    private ReflectionDetector() {
    }

    public static boolean transformedReflected(String sentPayload, String responseBody) {
        if (responseBody == null || responseBody.isEmpty()) {
            return false;
        }
        for (Normalizer.Form form : new Normalizer.Form[]{Normalizer.Form.NFKC, Normalizer.Form.NFKD}) {
            String normalized = Normalizer.normalize(sentPayload, form);
            if (normalized.equals(sentPayload)) {
                continue;
            }
            if (responseBody.contains(normalized) && !responseBody.contains(sentPayload)) {
                return true;
            }
        }
        return false;
    }
}
