package com.voxoria.voxide.developer.tools.generator;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

public final class CodeGeneratorPanel extends JPanel {

    private final CodeGeneratorSettingsPanel settingsPanel = new CodeGeneratorSettingsPanel();

    private final JTextArea outputArea = new JTextArea();

    public CodeGeneratorPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createInputPanel(), BorderLayout.WEST);
        add(createOutputPanel(), BorderLayout.CENTER);
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Generator Settings"));

        JButton generateButton = new JButton("Generate");
        generateButton.addActionListener(_ -> generateCode());

        panel.add(settingsPanel, BorderLayout.CENTER);
        panel.add(generateButton, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createOutputPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Generated Code"));

        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        outputArea.setEditable(false);
        outputArea.setTabSize(4);

        panel.add(new JScrollPane(outputArea), BorderLayout.CENTER);

        JButton copyButton = new JButton("Copy");
        copyButton.addActionListener(_ ->
                Toolkit.getDefaultToolkit()
                        .getSystemClipboard()
                        .setContents(new StringSelection(outputArea.getText()), null)
        );

        panel.add(copyButton, BorderLayout.SOUTH);

        return panel;
    }

    private void generateCode() {
        try {
            String generatedCode = settingsPanel.generateCode();

            outputArea.setText(generatedCode);
            outputArea.setCaretPosition(0);

        } catch (IllegalArgumentException | NullPointerException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Generation Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}