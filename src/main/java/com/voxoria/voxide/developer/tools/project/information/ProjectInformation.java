package com.voxoria.voxide.developer.tools.project.information;

import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.projectRoots.Sdk;
import com.intellij.openapi.roots.ProjectRootManager;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public final class ProjectInformation {

    public static ProjectInfo getInformation(Project project) {
        Objects.requireNonNull(project, "Project must not be null.");

        Sdk sdk = ProjectRootManager.getInstance(project).getProjectSdk();

        List<String> modules = Arrays.stream(ModuleManager.getInstance(project).getModules()
        ).map(Module::getName).toList();

        return new ProjectInfo(
                project.getName(),
                project.getBasePath(),
                sdk != null ? sdk.getName() : "Not configured",
                sdk != null ? sdk.getVersionString() : "Unknown",
                modules
        );
    }

    public record ProjectInfo(
            String name,
            String path,
            String sdkName,
            String sdkVersion,
            List<String> modules
    ) {}
}