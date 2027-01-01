package com.voxoria.voxide.developer.tools.code.hash;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class HashGenerator {

    public static String generate(String input, String algorithm) {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);

            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalArgumentException("Unsupported hash algorithm: " + algorithm, exception);
        }
    }
}