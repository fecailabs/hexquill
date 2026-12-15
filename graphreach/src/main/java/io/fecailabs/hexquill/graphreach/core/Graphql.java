package io.fecailabs.hexquill.graphreach.core;

public final class Graphql {

    private Graphql() {
    }

    public static boolean isRequest(String url, String body) {
        if (url != null && url.toLowerCase().contains("graphql")) {
            return true;
        }
        if (body == null) {
            return false;
        }
        String trimmed = body.trim();
        return body.contains("\"query\"")
                || trimmed.startsWith("query")
                || trimmed.startsWith("mutation")
                || trimmed.startsWith("{")
                && (body.contains("__schema") || body.contains("__typename"));
    }

    public static boolean isIntrospectionQuery(String body) {
        return body != null && (body.contains("__schema") || body.contains("IntrospectionQuery") || body.contains("__type"));
    }

    public static boolean introspectionExposed(String responseBody) {
        return responseBody != null
                && (responseBody.contains("\"__schema\"") || responseBody.contains("\"queryType\""));
    }
}
