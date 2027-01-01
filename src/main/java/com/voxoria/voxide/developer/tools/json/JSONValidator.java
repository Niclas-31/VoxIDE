package com.voxoria.voxide.developer.tools.json;

import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

public final class JSONValidator {

    public static boolean isValid(String input) {
        try {
            return JsonParser.parseString(input) != null;
        } catch (JsonSyntaxException | IllegalStateException exception) {
            return false;
        }
    }

    public static String validate(String input) {
        try {
            return JsonParser.parseString(input) != null ? "Valid JSON." : "Invalid JSON.";
        } catch (JsonSyntaxException | IllegalStateException exception) {
            return "Invalid JSON: " + exception.getMessage();
        }
    }
}