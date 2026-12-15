package io.fecailabs.hexquill.graphreach.core;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class SelectionSet {

    private SelectionSet() {
    }

    public static List<String> topLevelFields(String query) {
        Set<String> fields = new LinkedHashSet<>();
        if (query == null) {
            return new ArrayList<>(fields);
        }
        int brace = query.indexOf('{');
        if (brace < 0) {
            return new ArrayList<>(fields);
        }
        int depth = 0;
        StringBuilder token = new StringBuilder();
        for (int i = brace; i < query.length(); i++) {
            char c = query.charAt(i);
            if (c == '{') {
                if (depth == 1) {
                    flush(token, fields, depth);
                }
                depth++;
                token.setLength(0);
            } else if (c == '}') {
                if (depth == 1) {
                    flush(token, fields, depth);
                }
                depth--;
                token.setLength(0);
            } else if (depth == 1) {
                if (c == '(' ) {
                    flush(token, fields, depth);
                    int close = query.indexOf(')', i);
                    i = close < 0 ? query.length() : close;
                } else if (c == ':') {
                    token.setLength(0);
                } else if (Character.isWhitespace(c) || c == ',') {
                    flush(token, fields, depth);
                } else {
                    token.append(c);
                }
            }
        }
        return new ArrayList<>(fields);
    }

    private static void flush(StringBuilder token, Set<String> fields, int depth) {
        String name = token.toString().trim();
        token.setLength(0);
        if (!name.isEmpty() && !name.startsWith("...") && !name.startsWith("__")) {
            fields.add(name);
        }
    }
}
