package com.voxoria.voxide.developer.tools.generator;

import com.voxoria.voxide.developer.tools.generator.validation.JavaIdentifierValidator;

import java.util.List;
import java.util.Objects;

public final class ClassGenerator {

    public static String generate(String packageName, String className, Visibility visibility,
                                  boolean isFinal, boolean isAbstract, String superClass, List<String> interfaces) {
        if (visibility == Visibility.PRIVATE || visibility == Visibility.PROTECTED) {
            throw new IllegalArgumentException("Top-level classes cannot be private or protected.");
        }

        if (JavaIdentifierValidator.isInvalidIdentifier(className)) {
            throw new IllegalArgumentException("Invalid class name: " + className);
        }

        if (packageName != null && !packageName.isBlank()
                && JavaIdentifierValidator.isInvalidPackageName(packageName)) {
            throw new IllegalArgumentException("Invalid package name: " + packageName);
        }

        if (superClass != null && !superClass.isBlank()
                && JavaIdentifierValidator.isInvalidQualifiedName(superClass.trim())) {
            throw new IllegalArgumentException("Invalid superclass name: " + superClass);
        }

        if (interfaces != null) {
            for (String interfaceName : interfaces) {
                if (JavaIdentifierValidator.isInvalidQualifiedName(interfaceName.trim())) {
                    throw new IllegalArgumentException("Invalid interface name: " + interfaceName);
                }
            }
        }

        Objects.requireNonNull(className, "Class name must not be null.");
        Objects.requireNonNull(visibility, "Visibility must not be null.");

        if (className.isBlank()) {
            throw new IllegalArgumentException("Class name must not be empty.");
        }

        if (isFinal && isAbstract) {
            throw new IllegalArgumentException("A class cannot be final and abstract at the same time.");
        }

        StringBuilder builder = new StringBuilder();

        if (packageName != null && !packageName.isBlank()) {
            builder.append("package ").append(packageName.trim()).append(";").append("\n\n");
        }

        builder.append(visibility.getKeyword());

        if (isAbstract) {
            builder.append("abstract ");
        }

        if (isFinal) {
            builder.append("final ");
        }

        builder.append("class ").append(className.trim());

        if (superClass != null && !superClass.isBlank()) {
            builder.append(" extends ").append(superClass.trim());
        }

        if (interfaces != null && !interfaces.isEmpty()) {
            builder.append(" implements ").append(String.join(", ", interfaces));
        }

        builder.append(" {\n").append("\n").append("}");

        return builder.toString();
    }

    public enum Visibility {
        PUBLIC("public "),
        PROTECTED("protected "),
        PACKAGE_PRIVATE(""),
        PRIVATE("private ");

        private final String keyword;

        Visibility(String keyword) {
            this.keyword = keyword;
        }

        public String getKeyword() {
            return keyword;
        }
    }
}