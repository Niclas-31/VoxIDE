package com.voxoria.voxide.developer.tools.json;

import com.google.gson.*;

public final class JSONFormatter {

    public static String format(String input, int indentation) {
        if (indentation < 1 || indentation > 8) {
            throw new IllegalArgumentException("Indentation must be between 1 and 8.");
        }

        JsonElement element = JsonParser.parseString(input);

        FormattingStyle style = FormattingStyle.PRETTY.withIndent(" ".repeat(indentation));

        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .setFormattingStyle(style)
                .create();

        return gson.toJson(element);
    }
}