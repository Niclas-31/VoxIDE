package com.voxoria.voxide.developer.tools.generator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class CodeGenerationService {

    private CodeGenerationService() {}

    public static String generate(
            GeneratorType type,
            String packageName,
            String name,
            ClassGenerator.Visibility visibility,
            boolean isFinal,
            boolean isAbstract,
            String superClass,
            String interfaces,
            String constants,
            String components
    ) {
        List<String> implementedInterfaces = parseList(interfaces);

        return switch (type) {
            case CLASS -> ClassGenerator.generate(
                    packageName,
                    name,
                    visibility,
                    isFinal,
                    isAbstract,
                    superClass,
                    implementedInterfaces
            );

            case INTERFACE -> InterfaceGenerator.generate(
                    packageName,
                    name,
                    visibility,
                    parseList(superClass)
            );

            case ENUM -> EnumGenerator.generate(
                    packageName,
                    name,
                    visibility,
                    parseList(constants),
                    implementedInterfaces
            );

            case RECORD -> RecordGenerator.generate(
                    packageName,
                    name,
                    visibility,
                    parseComponents(components),
                    implementedInterfaces
            );
        };
    }

    private static List<String> parseList(String input) {
        if (input == null || input.isBlank()) {
            return List.of();
        }

        return Arrays.stream(input.split(",")).map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }

    private static List<RecordGenerator.RecordComponent> parseComponents(String input) {
        List<RecordGenerator.RecordComponent> components = new ArrayList<>();

        if (input == null || input.isBlank()) {
            return components;
        }

        for (String line : input.split("\\R")) {
            if (line.isBlank()) {
                continue;
            }

            String[] parts = line.trim().split("\\s+", 2);

            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid record component: " + line);
            }

            components.add(new RecordGenerator.RecordComponent(parts[0], parts[1]));
        }

        return components;
    }
}