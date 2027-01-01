package com.voxoria.voxide.developer.tools.project.classes;

import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.openapi.fileTypes.FileTypeManager;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiFileFactory;

import java.util.Objects;

public final class ClassCreator {

    public static void createClass(Project project, PsiDirectory targetDirectory, String className, String code) {
        Objects.requireNonNull(project);
        Objects.requireNonNull(targetDirectory);
        Objects.requireNonNull(className);
        Objects.requireNonNull(code);

        String fileName = className + ".java";

        if (targetDirectory.findFile(fileName) != null) {
            throw new IllegalArgumentException("Class already exists: " + className);
        }

        WriteCommandAction.writeCommandAction(project).compute(() -> {
            FileType fileType = FileTypeManager.getInstance().getFileTypeByFileName(fileName);

            PsiFile file = PsiFileFactory.getInstance(project).createFileFromText(fileName, fileType, code);

            return (PsiFile) targetDirectory.add(file);
        });
    }
}