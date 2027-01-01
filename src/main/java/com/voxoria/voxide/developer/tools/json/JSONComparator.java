package com.voxoria.voxide.developer.tools.json;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

public final class JSONComparator {

    public static boolean areEqual(String first, String second) {
        JsonElement firstElement = JsonParser.parseString(first);

        JsonElement secondElement = JsonParser.parseString(second);

        return firstElement.equals(secondElement);
    }
}