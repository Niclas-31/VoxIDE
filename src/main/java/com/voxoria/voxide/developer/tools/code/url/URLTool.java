package com.voxoria.voxide.developer.tools.code.url;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public final class URLTool {

    public static String encode(String input) {
        return URLEncoder.encode(input, StandardCharsets.UTF_8);
    }

    public static String decode(String input) {
        return URLDecoder.decode(input, StandardCharsets.UTF_8);
    }
}