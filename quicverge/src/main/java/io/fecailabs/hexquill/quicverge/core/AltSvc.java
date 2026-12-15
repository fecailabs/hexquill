package io.fecailabs.hexquill.quicverge.core;

import java.util.ArrayList;
import java.util.List;

public final class AltSvc {

    private AltSvc() {
    }

    public static List<String> protocols(String altSvcHeader) {
        List<String> out = new ArrayList<>();
        if (altSvcHeader == null || altSvcHeader.isBlank() || altSvcHeader.equalsIgnoreCase("clear")) {
            return out;
        }
        for (String entry : altSvcHeader.split(",")) {
            String trimmed = entry.trim();
            int eq = trimmed.indexOf('=');
            if (eq > 0) {
                String proto = trimmed.substring(0, eq).trim();
                if (!proto.isEmpty() && !out.contains(proto)) {
                    out.add(proto);
                }
            }
        }
        return out;
    }

    public static boolean advertisesHttp3(String altSvcHeader) {
        for (String proto : protocols(altSvcHeader)) {
            if (proto.equals("h3") || proto.startsWith("h3-")) {
                return true;
            }
        }
        return false;
    }
}
