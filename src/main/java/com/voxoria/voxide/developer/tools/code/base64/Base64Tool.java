package com.voxoria.voxide.developer.tools.code.base64;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class Base64Tool {

    public static String encode(String input) {
        return Base64.getEncoder().encodeToString(input.getBytes(StandardCharsets.UTF_8));
    }

    public static String decode(String input) {
        byte[] decoded = Base64.getDecoder().decode(input);

        return new String(decoded, StandardCharsets.UTF_8);
    }
}