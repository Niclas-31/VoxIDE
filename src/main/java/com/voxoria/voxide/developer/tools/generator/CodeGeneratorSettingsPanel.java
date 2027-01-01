package com.voxoria.voxide.developer.tools.generator;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public final class CodeGeneratorSettingsPanel extends JPanel {

    private final JComboBox<GeneratorType> generatorBox =
            new JComboBox<>(GeneratorType.values());

    private final JTextField packageField = new JTextField();
    private final JTextField nameField = new JTextField();

    private final JComboBox<ClassGenerator.Visibility> visibilityBox =
            new JComboBox<>(ClassGenerator.Visibility.values());

    private final JCheckBox finalCheckBox = new JCheckBox("final");
    private final JCheckBox abstractCheckBox = new JCheckBox("abstract");

    private final JTextField extendsField = new JTextField();
    private final JTextField implementsField = new JTextField();
    private final JTextField constantsField = new JTextField();

    private final JTextArea componentsArea = new JTextArea(5, 20);

    private final JPanel specificFieldsPanel =
            new JPanel(new GridBagLayout());

    public CodeGeneratorSettingsPanel() {
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = createConstraints();

        int row = 0;

        addField(this, gbc, row++, "Generator:", generatorBox);
        addField(this, gbc, row++, "Package:", packageField);
        addField(this, gbc, row++, "Name:", nameField);
        addField(this, gbc, row++, "Visibility:", visibilityBox);

        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;

        JPanel modifierPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));

        modifierPanel.add(finalCheckBox);
        modifierPanel.add(abstractCheckBox);

        add(modifierPanel, gbc);

        gbc.gridy = row;
        add(specificFieldsPanel, gbc);

        generatorBox.addActionListener(_ -> updateFields());

        updateFields();
    }

    private void updateFields() {
        GeneratorType type = (GeneratorType) generatorBox.getSelectedItem();

        specificFieldsPanel.removeAll();

        GridBagConstraints gbc = createConstraints();

        int row = 0;

        finalCheckBox.setVisible(type == GeneratorType.CLASS);
        abstractCheckBox.setVisible(type == GeneratorType.CLASS);

        switch (type) {
            case CLASS -> {
                addField(specificFieldsPanel, gbc, row++, "Extends:", extendsField);
                addField(specificFieldsPanel, gbc, row, "Implements:", implementsField);
            }

            case INTERFACE -> addField(specificFieldsPanel, gbc, row, "Extends:", extendsField);

            case ENUM -> {
                addField(specificFieldsPanel, gbc, row++, "Constants:", constantsField);
                addField(specificFieldsPanel, gbc, row, "Implements:", implementsField);
            }

            case RECORD -> {
                componentsArea.setToolTipText("One component per line: String name");

                addField(specificFieldsPanel, gbc, row++, "Components:", new JScrollPane(componentsArea));
                addField(specificFieldsPanel, gbc, row, "Implements:", implementsField);
            }
            case null -> {}
        }

        revalidate();
        repaint();
    }

    public String generateCode() {
        GeneratorType type = Objects.requireNonNull((GeneratorType) generatorBox.getSelectedItem());

        return CodeGenerationService.generate(
                type,
                packageField.getText().trim(),
                nameField.getText().trim(),
                (ClassGenerator.Visibility) visibilityBox.getSelectedItem(),
                finalCheckBox.isSelected(),
                abstractCheckBox.isSelected(),
                extendsField.getText().trim(),
                implementsField.getText(),
                constantsField.getText(),
                componentsArea.getText()
        );
    }

    public String getPackageName() {
        return packageField.getText().trim();
    }

    public String getClassName() {
        return nameField.getText().trim();
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent component) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;

        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        panel.add(component, gbc);
    }

    private GridBagConstraints createConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        return gbc;
    }
}