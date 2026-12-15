package io.fecailabs.hexquill.quicverge.core;

import java.util.List;
import java.util.Map;

public final class DowngradeProbes {

    private DowngradeProbes() {
    }

    public static List<Map<String, String>> transferEncodingVariants() {
        return List.of(
                Map.of("Transfer-Encoding", "chunked"),
                Map.of("Transfer-Encoding", " chunked"),
                Map.of("Transfer-Encoding", "chunked\t"),
                Map.of("Transfer-Encoding", "x, chunked"),
                Map.of("Transfer_Encoding", "chunked"),
                Map.of("Transfer-Encoding", "chunked\r\nX: x")
        );
    }

    public static boolean isForbiddenOverHttp3(String headerName) {
        String lower = headerName.toLowerCase();
        return lower.equals("connection")
                || lower.equals("keep-alive")
                || lower.equals("transfer-encoding")
                || lower.equals("upgrade")
                || lower.equals("proxy-connection");
    }
}
