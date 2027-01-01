package com.voxoria.voxide.developer.tools.project.directories;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.psi.PsiDirectory;

import java.util.Objects;

public final class DirectoryCreator {

    public static void createDirectory(Project project, PsiDirectory parentDirectory, String directoryName) {
        Objects.requireNonNull(project, "Project must not be null.");
        Objects.requireNonNull(parentDirectory, "Parent directory must not be null.");
        Objects.requireNonNull(directoryName, "Directory name must not be null.");

        String name = directoryName.trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException("Directory name must not be empty.");
        }

        if (name.equals(".") || name.equals("..") || name.contains("/") || name.contains("\\")) {
            throw new IllegalArgumentException("Invalid directory name.");
        }

        if (parentDirectory.findSubdirectory(name) != null) {
            throw new IllegalArgumentException("Directory already exists: " + name);
        }

        WriteCommandAction.writeCommandAction(project).compute(() -> parentDirectory.createSubdirectory(name));
    }
}