package io.fecailabs.hexquill.graphreach.core;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AuthzDifferential {

    private AuthzDifferential() {
    }

    public static boolean fieldReturnedData(String responseJson, String field) {
        if (responseJson == null) {
            return false;
        }
        Matcher m = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*(.)").matcher(responseJson);
        if (!m.find()) {
            return false;
        }
        String next = m.group(1);
        if (next.equals("n")) {
            return false;
        }
        if (next.equals("[")) {
            Matcher empty = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*\\[\\s*\\]").matcher(responseJson);
            return !empty.find();
        }
        return true;
    }

    public static List<String> leakedFields(String lowPrivResponse, List<String> requestedFields) {
        List<String> leaked = new ArrayList<>();
        for (String field : requestedFields) {
            if (fieldReturnedData(lowPrivResponse, field)) {
                leaked.add(field);
            }
        }
        return leaked;
    }
}
