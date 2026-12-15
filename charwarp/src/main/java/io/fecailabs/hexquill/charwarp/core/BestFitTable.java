package io.fecailabs.hexquill.charwarp.core;

import java.util.List;
import java.util.Map;

public final class BestFitTable {

    private static final Map<Character, List<Integer>> TABLE = Map.ofEntries(
            Map.entry('<', List.of(0xFF1C, 0xFE64, 0x2039, 0x3008, 0x227A)),
            Map.entry('>', List.of(0xFF1E, 0xFE65, 0x203A, 0x3009, 0x227B)),
            Map.entry('"', List.of(0xFF02, 0x201C, 0x201D, 0x02BA, 0x3003)),
            Map.entry('\'', List.of(0xFF07, 0x2018, 0x2019, 0x02B9, 0x02BC)),
            Map.entry('/', List.of(0xFF0F, 0x2044, 0x2215, 0x29F8, 0x3033)),
            Map.entry('\\', List.of(0xFF3C, 0x2216, 0xFE68)),
            Map.entry('(', List.of(0xFF08, 0xFE59, 0x2474)),
            Map.entry(')', List.of(0xFF09, 0xFE5A)),
            Map.entry(';', List.of(0xFF1B, 0xFE54, 0x204F)),
            Map.entry('`', List.of(0xFF40, 0x02CB, 0x2035)),
            Map.entry('=', List.of(0xFF1D, 0xFE66, 0x2248)),
            Map.entry('{', List.of(0xFF5B, 0xFE5B)),
            Map.entry('}', List.of(0xFF5D, 0xFE5C)),
            Map.entry('&', List.of(0xFF06, 0xFE60))
    );

    private BestFitTable() {
    }

    public static List<Integer> forChar(char target) {
        return TABLE.getOrDefault(target, List.of());
    }

    public static boolean has(char target) {
        return TABLE.containsKey(target);
    }
}
