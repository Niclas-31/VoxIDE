package com.voxoria.voxide.developer.tools.generator;

import com.voxoria.voxide.developer.tools.generator.validation.JavaIdentifierValidator;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class EnumGenerator {

    public static String generate(String packageName, String enumName, ClassGenerator.Visibility visibility,
                                  List<String> constants, List<String> interfaces) {
        Objects.requireNonNull(enumName, "Enum name must not be null.");
        Objects.requireNonNull(visibility, "Visibility must not be null.");

        if (JavaIdentifierValidator.isInvalidIdentifier(enumName)) {
            throw new IllegalArgumentException("Invalid enum name: " + enumName);
        }

        if (visibility == ClassGenerator.Visibility.PRIVATE || visibility == ClassGenerator.Visibility.PROTECTED) {
            throw new IllegalArgumentException("A top-level enum can only be public or package-private.");
        }

        if (constants == null || constants.isEmpty()) {
            throw new IllegalArgumentException("At least one enum constant is required.");
        }

        Set<String> uniqueConstants = new HashSet<>();

        for (String constant : constants) {
            if (JavaIdentifierValidator.isInvalidIdentifier(constant)) {
                throw new IllegalArgumentException("Invalid enum constant: " + constant);
            }

            if (!uniqueConstants.add(constant)) {
                throw new IllegalArgumentException("Duplicate enum constant: " + constant);
            }
        }

        StringBuilder builder = new StringBuilder();

        appendPackage(builder, packageName);

        builder.append(visibility.getKeyword()).append("enum ").append(enumName.trim());

        if (interfaces != null && !interfaces.isEmpty()) {
            for (String interfaceName : interfaces) {
                if (JavaIdentifierValidator.isInvalidQualifiedName(interfaceName.trim())) {
                    throw new IllegalArgumentException("Invalid interface name: " + interfaceName);
                }
            }

            builder.append(" implements ").append(String.join(", ", interfaces));
        }

        builder.append(" {\n    ").append(String.join(",\n    ", constants)).append(";\n\n}");

        return builder.toString();
    }

    private static void appendPackage(StringBuilder builder, String packageName) {
        if (packageName != null && !packageName.isBlank()) {
            if (JavaIdentifierValidator.isInvalidPackageName(packageName.trim())) {
                throw new IllegalArgumentException("Invalid package name: " + packageName);
            }

            builder.append("package ").append(packageName.trim()).append(";\n\n");
        }
    }
}