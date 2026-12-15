package io.fecailabs.hexquill.charwarp.core;

import java.util.List;

public final class DangerousChars {

    public static final List<Character> DEFAULT = List.of(
            '<', '>', '"', '\'', '/', '\\', '(', ')', ';', '`', '=', '{', '}', '&'
    );

    private DangerousChars() {
    }

    public static boolean isDangerous(char c) {
        return DEFAULT.contains(c);
    }
}
