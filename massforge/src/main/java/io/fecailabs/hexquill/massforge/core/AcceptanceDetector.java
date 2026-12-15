package io.fecailabs.hexquill.massforge.core;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AcceptanceDetector {

    private AcceptanceDetector() {
    }

    public static boolean echoed(String responseBody, String key, String value) {
        if (responseBody == null) {
            return false;
        }
        String pattern = "\"" + Pattern.quote(key) + "\"\\s*:\\s*\"?" + Pattern.quote(value) + "\"?";
        Matcher m = Pattern.compile(pattern).matcher(responseBody);
        return m.find();
    }
}
