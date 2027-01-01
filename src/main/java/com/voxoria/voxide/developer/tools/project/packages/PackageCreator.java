package com.voxoria.voxide.developer.tools.project.packages;

import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDirectory;
import com.voxoria.voxide.developer.tools.generator.validation.JavaIdentifierValidator;

import java.util.Objects;

public class PackageCreator {

    public static void createPackage(Project project, PsiDirectory baseDirectory, String packageName) {
        Objects.requireNonNull(project, "Project must not be null.");
        Objects.requireNonNull(baseDirectory, "Base directory must not be null.");
        Objects.requireNonNull(packageName, "Package name must not be null.");

        String name = packageName.trim();

        if (JavaIdentifierValidator.isInvalidPackageName(name)) {
            throw new IllegalArgumentException("Invalid Java package name: " + name);
        }

        WriteCommandAction.writeCommandAction(project).compute(() -> {
            PsiDirectory currentDirectory = baseDirectory;

            String[] segments = name.split("\\.");

            for (int i = 0; i < segments.length; i++) {
                String segment = segments[i];

                PsiDirectory nextDirectory = currentDirectory.findSubdirectory(segment);

                if (nextDirectory != null) {
                    if (i == segments.length - 1) {
                        throw new IllegalArgumentException("Package already exists: " + name);
                    }
                } else {
                    nextDirectory = currentDirectory.createSubdirectory(segment);
                }

                currentDirectory = nextDirectory;
            }

            return currentDirectory;
        });
    }

    public static PsiDirectory getOrCreatePackage(Project project, PsiDirectory baseDirectory, String packageName) {
        Objects.requireNonNull(project, "Project must not be null.");
        Objects.requireNonNull(baseDirectory, "Base directory must not be null.");
        Objects.requireNonNull(packageName, "Package name must not be null.");

        String name = packageName.trim();

        if (name.isEmpty()) {
            return baseDirectory;
        }

        if (JavaIdentifierValidator.isInvalidPackageName(name)) {
            throw new IllegalArgumentException("Invalid Java package name: " + name);
        }

        return WriteCommandAction.writeCommandAction(project).compute(() -> {
            PsiDirectory currentDirectory = baseDirectory;

            for (String segment : name.split("\\.")) {
                PsiDirectory nextDirectory = currentDirectory.findSubdirectory(segment);

                if (nextDirectory == null) {
                    nextDirectory = currentDirectory.createSubdirectory(segment);
                }

                currentDirectory = nextDirectory;
            }

            return currentDirectory;
        });
    }
}