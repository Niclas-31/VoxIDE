package com.voxoria.voxide.developer.tools.json;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

public final class JSONMinifier {

    private static final Gson GSON = new Gson();

    public static String minify(String input) {
        JsonElement element = JsonParser.parseString(input);

        return GSON.toJson(element);
    }
}