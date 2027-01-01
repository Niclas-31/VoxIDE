package com.voxoria.voxide.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import com.voxoria.voxide.ui.main.VoxIDEContentPanel;
import org.jetbrains.annotations.NotNull;

public class VoxIDEToolWindowFactory implements ToolWindowFactory {

    @Override
    public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
        VoxIDEContentPanel panel = new VoxIDEContentPanel(project);

        Content content = ContentFactory.getInstance().createContent(panel, "", false);

        toolWindow.getContentManager().addContent(content);
    }
}