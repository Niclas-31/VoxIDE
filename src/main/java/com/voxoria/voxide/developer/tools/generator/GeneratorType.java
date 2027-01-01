package com.voxoria.voxide.developer.tools.generator;

public enum GeneratorType {
    CLASS("Class"),
    INTERFACE("Interface"),
    ENUM("Enum"),
    RECORD("Record");

    private final String displayName;

    GeneratorType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}