package com.voxoria.voxide.ui.main;

import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class VoxIDENavigation extends JBPanel<VoxIDENavigation> {

    public VoxIDENavigation(Consumer<String> onNavigation) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(JBUI.Borders.empty(12));
        setPreferredSize(new Dimension(180, 0));

        add(createSection("GENERAL"));

        addNavigationButton("Dashboard", "dashboard", onNavigation);

        add(Box.createVerticalStrut(20));
        add(createSection("DEVELOPER TOOLS"));

        addNavigationButton("Code Utilities", "code", onNavigation);
        addNavigationButton("Code Generator", "generator", onNavigation);
        addNavigationButton("JSON Tools", "json", onNavigation);

        add(Box.createVerticalStrut(20));
        add(createSection("PROJECT"));

        addNavigationButton("Project Tools", "project", onNavigation);

        add(Box.createVerticalGlue());

        addNavigationButton("Settings", "settings", onNavigation);
    }

    private JBLabel createSection(String title) {
        JBLabel label = new JBLabel(title);
        label.setForeground(JBColor.GRAY);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 10f));

        label.setBorder(JBUI.Borders.empty(4, 8, 8, 8));

        return label;
    }

    private JButton createNavigationButton(String title, String id, Consumer<String> onNavigation) {
        JButton button = new JButton(title);

        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addActionListener(_ -> onNavigation.accept(id));

        return button;
    }

    private void addNavigationButton(String title, String id, Consumer<String> onNavigation) {
        JButton button = createNavigationButton(title, id, onNavigation);

        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        add(button);
    }
}