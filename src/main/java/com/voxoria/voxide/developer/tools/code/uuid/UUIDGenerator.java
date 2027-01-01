package com.voxoria.voxide.developer.tools.code.uuid;

import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

public final class UUIDGenerator {

    public static String generate() {
        return UUID.randomUUID().toString();
    }

    public static List<String> generate(int amount) {
        if (amount < 1 || amount > 1000) {
            throw new IllegalArgumentException("Amount must be between 1 and 1000.");
        }

        return IntStream.range(0, amount)
                .mapToObj(_ -> generate())
                .toList();
    }
}