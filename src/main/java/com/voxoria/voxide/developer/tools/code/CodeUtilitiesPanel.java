package com.voxoria.voxide.developer.tools.code;

import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import com.voxoria.voxide.developer.tools.code.base64.Base64Tool;
import com.voxoria.voxide.developer.tools.code.hash.HashGenerator;
import com.voxoria.voxide.developer.tools.code.string.StringConverter;
import com.voxoria.voxide.developer.tools.code.url.URLTool;
import com.voxoria.voxide.developer.tools.code.uuid.UUIDGenerator;
import org.jspecify.annotations.NonNull;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Function;

public class CodeUtilitiesPanel extends JBPanel<CodeUtilitiesPanel> {

    public CodeUtilitiesPanel() {
        setLayout(new BorderLayout());
        setBorder(JBUI.Borders.empty(20));

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("UUID Generator", createUuidPanel());
        tabs.addTab("Base64", createBase64Panel());
        tabs.addTab("URL", createUrlPanel());
        tabs.addTab("Hash", createHashPanel());
        tabs.addTab("String Converter", createStringPanel());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createUuidPanel() {
        JPanel panel = createBasePanel();

        JSpinner amount = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));

        JButton generate = new JButton("Generate UUIDs");
        JTextArea output = createTextArea();

        generate.addActionListener(_ -> {
            int count = (Integer) amount.getValue();

            List<String> uuids = UUIDGenerator.generate(count);

            output.setText(String.join("\n", uuids));
        });

        panel.add(new JLabel("Amount:"));
        panel.add(amount);
        panel.add(generate);
        panel.add(new JScrollPane(output));

        return panel;
    }

    private JPanel createBase64Panel() {
        JPanel panel = createBasePanel();

        addTextOperation(
                panel,
                Base64Tool::encode,
                Base64Tool::decode
        );

        return panel;
    }

    private JPanel createUrlPanel() {
        JPanel panel = createBasePanel();

        addTextOperation(
                panel,
                URLTool::encode,
                URLTool::decode
        );

        return panel;
    }

    private JPanel createHashPanel() {
        JPanel panel = createBasePanel();

        JTextArea input = createTextArea();
        JTextArea output = createTextArea();

        JComboBox<String> algorithm = new JComboBox<>(
                new String[]{
                        "SHA-256",
                        "SHA-384",
                        "SHA-512",
                        "MD5"
                }
        );

        JButton generate = new JButton("Generate Hash");

        generate.addActionListener(_ -> {
            try {
                output.setText(HashGenerator.generate(
                        input.getText(),
                        (String) algorithm.getSelectedItem()
                ));
            } catch (RuntimeException exception) {
                showError(panel, exception);
            }
        });

        panel.add(new JLabel("Input:"));
        panel.add(new JScrollPane(input));
        panel.add(algorithm);
        panel.add(generate);
        panel.add(new JLabel("Hash:"));
        panel.add(new JScrollPane(output));

        return panel;
    }

    private JPanel createStringPanel() {
        JPanel panel = createBasePanel();

        JTextArea input = createTextArea();
        JTextArea output = createTextArea();

        JComboBox<String> operation = new JComboBox<>(
                new String[]{
                        "UPPERCASE",
                        "lowercase",
                        "Trim",
                        "Reverse",
                        "snake_case",
                        "kebab-case"
                }
        );

        JButton convert = createConvert(input, operation, output);

        panel.add(new JLabel("Input:"));
        panel.add(new JScrollPane(input));
        panel.add(operation);
        panel.add(convert);
        panel.add(new JLabel("Output:"));
        panel.add(new JScrollPane(output));

        return panel;
    }

    private static @NonNull JButton createConvert(JTextArea input, JComboBox<String> operation, JTextArea output) {
        JButton convert = new JButton("Convert");

        convert.addActionListener(_ -> {
            String text = input.getText();

            Object selectedItem = operation.getSelectedItem();
            assert selectedItem != null;
            String result = switch ((String) selectedItem) {
                case "UPPERCASE" -> StringConverter.toUpperCase(text);
                case "lowercase" -> StringConverter.toLowerCase(text);
                case "Trim" -> StringConverter.trim(text);
                case "Reverse" -> StringConverter.reverse(text);
                case "snake_case" -> StringConverter.toSnakeCase(text);
                case "kebab-case" -> StringConverter.toKebabCase(text);
                default -> text;
            };

            output.setText(result);
        });
        return convert;
    }

    private void addTextOperation(
            JPanel panel,
            Function<String, String> firstOperation,
            Function<String, String> secondOperation
    ) {
        JTextArea input = createTextArea();
        JTextArea output = createTextArea();

        JButton firstButton = new JButton("Encode");
        JButton secondButton = new JButton("Decode");

        firstButton.addActionListener(_ -> executeOperation(panel, input, output, firstOperation));

        secondButton.addActionListener(_ -> executeOperation(panel, input, output, secondOperation));

        panel.add(new JLabel("Input:"));
        panel.add(new JScrollPane(input));
        panel.add(firstButton);
        panel.add(secondButton);
        panel.add(new JLabel("Output:"));
        panel.add(new JScrollPane(output));
    }

    private void executeOperation(JPanel panel, JTextArea input, JTextArea output, Function<String, String> operation) {
        try {
            output.setText(operation.apply(input.getText()));
        } catch (RuntimeException exception) {
            showError(panel, exception);
        }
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

        return area;
    }

    private void showError(JPanel parent, Exception exception) {
        JOptionPane.showMessageDialog(
                parent,
                exception.getMessage(),
                "VoxIDE - Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}