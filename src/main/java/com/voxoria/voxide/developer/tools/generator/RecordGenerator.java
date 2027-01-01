package com.voxoria.voxide.developer.tools.generator;

import com.voxoria.voxide.developer.tools.generator.validation.JavaIdentifierValidator;

import java.util.List;
import java.util.Objects;

public final class RecordGenerator {

    public static String generate(String packageName, String recordName, ClassGenerator.Visibility visibility,
                                  List<RecordComponent> components, List<String> interfaces) {
        Objects.requireNonNull(recordName, "Record name must not be null.");
        Objects.requireNonNull(visibility, "Visibility must not be null.");

        if (JavaIdentifierValidator.isInvalidIdentifier(recordName)) {
            throw new IllegalArgumentException("Invalid record name: " + recordName);
        }

        if (visibility == ClassGenerator.Visibility.PRIVATE || visibility == ClassGenerator.Visibility.PROTECTED) {
            throw new IllegalArgumentException("A top-level record can only be public or package-private.");
        }

        if (components == null) {
            throw new IllegalArgumentException("Components must not be null.");
        }

        for (RecordComponent component : components) {
            Objects.requireNonNull(component, "Record component must not be null.");

            if (component.type() == null || component.type().isBlank()) {
                throw new IllegalArgumentException("Component type must not be empty.");
            }

            if (JavaIdentifierValidator.isInvalidIdentifier(component.name())) {
                throw new IllegalArgumentException("Invalid component name: " + component.name());
            }
        }

        StringBuilder builder = new StringBuilder();

        appendPackage(builder, packageName);

        builder.append(visibility.getKeyword())
                .append("record ")
                .append(recordName.trim())
                .append("(");

        if (!components.isEmpty()) {
            builder.append("\n");

            for (int i = 0; i < components.size(); i++) {
                RecordComponent component = components.get(i);

                builder.append("    ")
                        .append(component.type().trim())
                        .append(" ")
                        .append(component.name().trim());

                if (i < components.size() - 1) {
                    builder.append(",");
                }

                builder.append("\n");
            }
        }

        builder.append(")");

        if (interfaces != null && !interfaces.isEmpty()) {
            for (String interfaceName : interfaces) {
                if (JavaIdentifierValidator.isInvalidQualifiedName(interfaceName.trim())) {
                    throw new IllegalArgumentException("Invalid interface name: " + interfaceName);
                }
            }

            builder.append(" implements ").append(String.join(", ", interfaces));
        }

        builder.append(" {\n\n}");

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

    public record RecordComponent(String type, String name) {
    }
}