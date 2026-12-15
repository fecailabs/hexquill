package io.fecailabs.hexquill.streampry.core;

import java.util.ArrayList;
import java.util.List;

public final class SseParser {

    private SseParser() {
    }

    public static List<SseEvent> parse(String stream) {
        List<SseEvent> events = new ArrayList<>();
        if (stream == null || stream.isEmpty()) {
            return events;
        }
        String[] lines = stream.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        String eventType = null;
        StringBuilder data = new StringBuilder();
        String id = null;
        Integer retry = null;
        boolean dirty = false;

        for (String line : lines) {
            if (line.isEmpty()) {
                if (dirty) {
                    String payload = data.length() > 0 && data.charAt(data.length() - 1) == '\n'
                            ? data.substring(0, data.length() - 1)
                            : data.toString();
                    events.add(new SseEvent(eventType == null ? "message" : eventType, payload, id, retry));
                    eventType = null;
                    data.setLength(0);
                    id = null;
                    retry = null;
                    dirty = false;
                }
                continue;
            }
            if (line.charAt(0) == ':') {
                continue;
            }
            dirty = true;
            int colon = line.indexOf(':');
            String field = colon < 0 ? line : line.substring(0, colon);
            String value = colon < 0 ? "" : line.substring(colon + 1);
            if (value.startsWith(" ")) {
                value = value.substring(1);
            }
            switch (field) {
                case "event" -> eventType = value;
                case "data" -> data.append(value).append('\n');
                case "id" -> id = value;
                case "retry" -> {
                    try {
                        retry = Integer.parseInt(value.trim());
                    } catch (NumberFormatException ignored) {
                    }
                }
                default -> {
                }
            }
        }
        return events;
    }
}
