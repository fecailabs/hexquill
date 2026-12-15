package io.fecailabs.hexquill.streampry.core;

import java.util.ArrayList;
import java.util.List;

public final class SseAnalyzer {

    private SseAnalyzer() {
    }

    public static boolean isEventStream(String contentType) {
        return contentType != null && contentType.toLowerCase().contains("text/event-stream");
    }

    public static boolean readableCrossOrigin(String accessControlAllowOrigin) {
        return accessControlAllowOrigin != null && accessControlAllowOrigin.trim().equals("*");
    }

    public static List<String> tokens(String source, int minLength) {
        List<String> out = new ArrayList<>();
        if (source == null) {
            return out;
        }
        for (String raw : source.split("[&=?/\\s;,]+")) {
            String t = raw.trim();
            if (t.length() >= minLength && !out.contains(t)) {
                out.add(t);
            }
        }
        return out;
    }

    public static List<String> reflectedTokens(List<SseEvent> events, List<String> candidates) {
        List<String> reflected = new ArrayList<>();
        for (SseEvent event : events) {
            String data = event.data();
            if (data == null) {
                continue;
            }
            for (String candidate : candidates) {
                if (data.contains(candidate) && !reflected.contains(candidate)) {
                    reflected.add(candidate);
                }
            }
        }
        return reflected;
    }
}
