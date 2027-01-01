package com.voxoria.voxide.developer.tools.generator.validation;

import javax.lang.model.SourceVersion;

public final class JavaIdentifierValidator {

    public static boolean isValidIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return false;
        }

        return SourceVersion.isIdentifier(identifier) && !SourceVersion.isKeyword(identifier);
    }

    public static boolean isInvalidIdentifier(String identifier) {
        return !isValidIdentifier(identifier);
    }

    public static boolean isValidPackageName(String packageName) {
        if (packageName == null || packageName.isBlank()) {
            return false;
        }

        String[] parts = packageName.split("\\.", -1);

        for (String part : parts) {
            if (isInvalidIdentifier(part)) {
                return false;
            }
        }

        return true;
    }

    public static boolean isInvalidPackageName(String packageName) {
        return !isValidPackageName(packageName);
    }

    public static boolean isValidQualifiedName(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }

        String[] parts = name.split("\\.", -1);

        for (String part : parts) {
            if (isInvalidIdentifier(part)) {
                return false;
            }
        }

        return true;
    }

    public static boolean isInvalidQualifiedName(String name) {
        return !isValidQualifiedName(name);
    }
}