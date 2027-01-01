package com.voxoria.voxide.ui.main;

import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.voxoria.voxide.developer.tools.code.CodeUtilitiesPanel;
import com.voxoria.voxide.developer.tools.generator.CodeGeneratorPanel;
import com.voxoria.voxide.developer.tools.json.JSONToolsPanel;
import com.voxoria.voxide.developer.tools.project.ProjectToolsPanel;
import com.voxoria.voxide.ui.dashboard.VoxIDEDashboard;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class VoxIDEContentPanel extends JBPanel<VoxIDEContentPanel> {

    private final CardLayout cardLayout;
    private final JPanel content;
    private final Map<String, JPanel> pages = new HashMap<>();

    public VoxIDEContentPanel(Project project) {
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        content = new JPanel(cardLayout);

        registerPage("dashboard", new VoxIDEDashboard(this::showPage));

        registerPage("code", new CodeUtilitiesPanel());
        registerPage("generator", new CodeGeneratorPanel());
        registerPage("json", new JSONToolsPanel());
        registerPage("project", new ProjectToolsPanel(project));
        registerPlaceholder("settings", "Settings");

        VoxIDENavigation navigation = new VoxIDENavigation(this::showPage);

        add(navigation, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        showPage("dashboard");
    }

    private void registerPage(String id, JPanel panel) {
        pages.put(id, panel);
        content.add(panel, id);
    }

    private void registerPlaceholder(String id, String title) {
        JPanel panel = new JPanel(new BorderLayout());

        panel.add(new JBLabel(title, SwingConstants.CENTER), BorderLayout.CENTER);

        registerPage(id, panel);
    }

    public void showPage(String id) {
        if (pages.containsKey(id)) {
            cardLayout.show(content, id);
        }
    }
}