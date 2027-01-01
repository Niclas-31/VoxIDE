package com.voxoria.voxide.developer.tools.generator;

import com.voxoria.voxide.developer.tools.generator.validation.JavaIdentifierValidator;

import java.util.List;
import java.util.Objects;

public final class InterfaceGenerator {

    public static String generate(String packageName, String interfaceName,
                                  ClassGenerator.Visibility visibility, List<String> extendedInterfaces) {
        Objects.requireNonNull(interfaceName, "Interface name must not be null.");
        Objects.requireNonNull(visibility, "Visibility must not be null.");

        if (JavaIdentifierValidator.isInvalidIdentifier(interfaceName)) {
            throw new IllegalArgumentException("Invalid interface name: " + interfaceName);
        }

        if (visibility == ClassGenerator.Visibility.PRIVATE || visibility == ClassGenerator.Visibility.PROTECTED) {
            throw new IllegalArgumentException("A top-level interface can only be public or package-private.");
        }

        StringBuilder builder = new StringBuilder();

        appendPackage(builder, packageName);

        builder.append(visibility.getKeyword()).append("interface ").append(interfaceName.trim());

        if (extendedInterfaces != null && !extendedInterfaces.isEmpty()) {
            for (String name : extendedInterfaces) {
                if (JavaIdentifierValidator.isInvalidQualifiedName(name.trim())) {
                    throw new IllegalArgumentException("Invalid interface name: " + name);
                }
            }

            builder.append(" extends ").append(String.join(", ", extendedInterfaces));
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
}