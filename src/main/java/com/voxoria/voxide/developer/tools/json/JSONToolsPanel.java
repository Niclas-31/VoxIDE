package com.voxoria.voxide.developer.tools.json;

import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;

public class JSONToolsPanel extends JBPanel<JSONToolsPanel> {

    public JSONToolsPanel() {
        setLayout(new BorderLayout());
        setBorder(JBUI.Borders.empty(16));

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Formatter", createFormatterPanel());
        tabs.addTab("Validator", createValidatorPanel());
        tabs.addTab("Minifier", createMinifierPanel());
        tabs.addTab("Comparator", createComparatorPanel());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createFormatterPanel() {
        JPanel panel = createBasePanel();

        JTextArea input = createTextArea();
        JTextArea output = createTextArea();

        JButton format = new JButton("Format JSON");
        JButton clear = new JButton("Clear");

        format.addActionListener(_ -> execute(
                panel,
                () -> output.setText(JSONFormatter.format(input.getText(), 2))
        ));

        clear.addActionListener(_ -> {
            input.setText("");
            output.setText("");
        });

        panel.add(new JLabel("Input:"));
        panel.add(new JScrollPane(input));
        panel.add(createButtonPanel(format, clear));
        panel.add(new JLabel("Formatted JSON:"));
        panel.add(new JScrollPane(output));

        return panel;
    }

    private JPanel createValidatorPanel() {
        JPanel panel = createBasePanel();

        JTextArea input = createTextArea();
        JLabel result = new JLabel("Enter JSON to validate.");

        JButton validate = new JButton("Validate");
        JButton clear = new JButton("Clear");

        validate.addActionListener(_ -> {
            String message = JSONValidator.validate(input.getText());

            result.setText(message);
        });

        clear.addActionListener(_ -> {
            input.setText("");
            result.setText("Enter JSON to validate.");
        });

        panel.add(new JLabel("JSON Input:"));
        panel.add(new JScrollPane(input));
        panel.add(createButtonPanel(validate, clear));
        panel.add(result);

        return panel;
    }

    private JPanel createMinifierPanel() {
        JPanel panel = createBasePanel();

        JTextArea input = createTextArea();
        JTextArea output = createTextArea();

        JButton minify = new JButton("Minify JSON");
        JButton clear = new JButton("Clear");

        minify.addActionListener(_ -> execute(
                panel,
                () -> output.setText(JSONMinifier.minify(input.getText()))
        ));

        clear.addActionListener(_ -> {
            input.setText("");
            output.setText("");
        });

        panel.add(new JLabel("Input:"));
        panel.add(new JScrollPane(input));
        panel.add(createButtonPanel(minify, clear));
        panel.add(new JLabel("Minified JSON:"));
        panel.add(new JScrollPane(output));

        return panel;
    }

    private JPanel createComparatorPanel() {
        JPanel panel = createBasePanel();

        JTextArea first = createTextArea();
        JTextArea second = createTextArea();

        JLabel result = new JLabel("Enter two JSON documents.");

        JButton compare = new JButton("Compare");
        JButton clear = new JButton("Clear");

        compare.addActionListener(_ -> execute(
                panel,
                () -> {
                    boolean equal = JSONComparator.areEqual(first.getText(), second.getText());
                    result.setText(equal ? "The JSON documents are equal." : "The JSON documents are different.");
                }
        ));

        clear.addActionListener(_ -> {
            first.setText("");
            second.setText("");
            result.setText("Enter two JSON documents.");
        });

        panel.add(new JLabel("First JSON:"));
        panel.add(new JScrollPane(first));
        panel.add(new JLabel("Second JSON:"));
        panel.add(new JScrollPane(second));
        panel.add(createButtonPanel(compare, clear));
        panel.add(result);

        return panel;
    }

    private JPanel createBasePanel() {
        JPanel panel = new JPanel();

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setBorder(JBUI.Borders.empty(12));

        return panel;
    }

    private JTextArea createTextArea() {
        JTextArea area = new JTextArea(8, 40);

        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        return area;
    }

    private JPanel createButtonPanel(JButton... buttons) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        for (JButton button : buttons) {
            panel.add(button);
        }

        return panel;
    }

    private void execute(JPanel parent, Runnable operation) {
        try {
            operation.run();
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(
                    parent,
                    exception.getMessage(),
                    "VoxIDE - JSON Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}