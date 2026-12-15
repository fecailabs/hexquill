package io.fecailabs.hexquill.massforge.core;

public final class JsonInjector {

    private JsonInjector() {
    }

    public static boolean isJsonObject(String body) {
        if (body == null) {
            return false;
        }
        String trimmed = body.trim();
        return trimmed.startsWith("{") && trimmed.endsWith("}");
    }

    public static boolean containsKey(String body, String key) {
        return body != null && body.matches("(?s).*\"" + java.util.regex.Pattern.quote(key) + "\"\\s*:.*");
    }

    public static String inject(String body, String key, String jsonValue) {
        if (!isJsonObject(body)) {
            return body;
        }
        String trimmed = body.trim();
        int open = trimmed.indexOf('{');
        String rest = trimmed.substring(open + 1).trim();
        String insertion = "\"" + key + "\":" + jsonValue;
        if (rest.startsWith("}")) {
            return trimmed.substring(0, open + 1) + insertion + trimmed.substring(open + 1);
        }
        return trimmed.substring(0, open + 1) + insertion + "," + trimmed.substring(open + 1);
    }
}
