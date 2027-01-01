package com.voxoria.voxide.developer.tools.code.string;

import java.util.Locale;

public final class StringConverter {

    public static String toUpperCase(String input) {
        return input.toUpperCase(Locale.ROOT);
    }

    public static String toLowerCase(String input) {
        return input.toLowerCase(Locale.ROOT);
    }

    public static String trim(String input) {
        return input.strip();
    }

    public static String reverse(String input) {
        return new StringBuilder(input).reverse().toString();
    }

    public static String toSnakeCase(String input) {
        return input
                .replaceAll("([a-z0-9])([A-Z])", "$1_$2")
                .replaceAll("[\\s-]+", "_")
                .toLowerCase(Locale.ROOT);
    }

    public static String toKebabCase(String input) {
        return input
                .replaceAll("([a-z0-9])([A-Z])", "$1-$2")
                .replaceAll("[\\s_]+", "-")
                .toLowerCase(Locale.ROOT);
    }
}