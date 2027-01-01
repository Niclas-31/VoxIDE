package com.voxoria.voxide.ui;

import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class VoxIDEDashboard extends JBPanel<VoxIDEDashboard> {

    private final Consumer<String> onNavigation;

    public VoxIDEDashboard(Consumer<String> onNavigation) {
        this.onNavigation = onNavigation;

        setLayout(new BorderLayout(0, 24));
        setBackground(new JBColor(new Color(245, 246, 248), new Color(43, 45, 48)));
        setBorder(JBUI.Borders.empty(24));

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JBLabel title = new JBLabel("Welcome to VoxIDE");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));

        JBLabel subtitle = new JBLabel("Your development workspace by Voxoria Studio.");

        subtitle.setForeground(new JBColor(new Color(110, 115, 125), new Color(160, 165, 175)));

        panel.add(title);
        panel.add(Box.createVerticalStrut(8));
        panel.add(subtitle);

        return panel;
    }

    private JPanel createContent() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 16, 16));
        panel.setOpaque(false);

        panel.add(createCard("Code Utilities", "Useful tools for working with code.", "code"));

        panel.add(createCard("Code Generator", "Generate common code structures.", "generator"));

        panel.add(createCard("JSON Tools", "Format, validate and inspect JSON.", "json"));

        panel.add(createCard("Project Tools", "Useful utilities for your projects.", "project"));

        return panel;
    }

    private JPanel createCard(String title, String description, String pageId) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new JBColor(Color.WHITE, new Color(50, 52, 55)));

        card.setBorder(JBUI.Borders.compound(
                JBUI.Borders.customLine(
                        new JBColor(
                                new Color(220, 222, 226),
                                new Color(70, 72, 76)
                        )
                ),
                JBUI.Borders.empty(16)));

        JBLabel cardTitle = new JBLabel(title);
        cardTitle.setFont(cardTitle.getFont().deriveFont(Font.BOLD, 15f));

        JBLabel cardDescription = new JBLabel("<html><body style='width:180px'>" + description + "</body></html>");

        cardDescription.setForeground(new JBColor(new Color(110, 115, 125), new Color(160, 165, 175)));

        JButton openButton = new JButton("Open");

        openButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        openButton.addActionListener(_ -> onNavigation.accept(pageId));

        cardTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardDescription.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(cardTitle);
        card.add(Box.createVerticalStrut(10));
        card.add(cardDescription);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(16));
        card.add(openButton);

        return card;
    }
}