package com.voxoria.voxide.developer.tools.project;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.roots.ProjectRootManager;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiManager;
import com.intellij.ui.components.JBTabbedPane;
import com.voxoria.voxide.developer.tools.generator.CodeGeneratorSettingsPanel;
import com.voxoria.voxide.developer.tools.project.classes.ClassCreator;
import com.voxoria.voxide.developer.tools.project.directories.DirectoryCreator;
import com.voxoria.voxide.developer.tools.project.information.ProjectInformation;
import com.voxoria.voxide.developer.tools.project.packages.PackageCreator;

import javax.swing.*;
import java.awt.*;

public class ProjectToolsPanel extends JPanel {

    private final Project project;
    CodeGeneratorSettingsPanel settingsPanel = new CodeGeneratorSettingsPanel();

    public ProjectToolsPanel(Project project) {
        this.project = project;

        setLayout(new BorderLayout());

        JBTabbedPane tabbedPane = new JBTabbedPane();

        tabbedPane.addTab("Information", createInformationPanel());
        tabbedPane.addTab("Packages", createPackagesPanel());
        tabbedPane.addTab("Classes", createClassesPanel());
        tabbedPane.addTab("Directories", createDirectoriesPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createInformationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());

        ProjectInformation.ProjectInfo info = ProjectInformation.getInformation(project);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        addInformationRow(panel, gbc, row++, "Project Name:", info.name());
        addInformationRow(panel, gbc, row++, "Project Path:", info.path() != null ? info.path() : "Unknown");
        addInformationRow(panel, gbc, row++, "SDK:", info.sdkName());
        addInformationRow(panel, gbc, row++, "SDK Version:", info.sdkVersion());

        addInformationRow(panel, gbc, row++, "Modules:", String.valueOf(info.modules().size()));

        for (String module : info.modules()) {
            addInformationRow(panel, gbc, row++, "Module:", module);
        }

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weighty = 1;
        panel.add(Box.createVerticalGlue(), gbc);

        return panel;
    }

    private void addInformationRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;

        gbc.gridx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;

        JTextField field = new JTextField(value);
        field.setEditable(false);

        panel.add(field, gbc);
    }

    private JPanel createPackagesPanel() {
        JPanel panel = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel directoryLabel = new JLabel("Source Directory:");
        JComboBox<String> directoryBox = new JComboBox<>();

        for (VirtualFile sourceRoot : ProjectRootManager.getInstance(project).getContentSourceRoots()) {
            directoryBox.addItem(sourceRoot.getPath());
        }

        JLabel packageLabel = new JLabel("Package Name:");
        JTextField packageField = new JTextField(25);

        JButton createButton = new JButton("Create Package");

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(directoryLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(directoryBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(packageLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(packageField, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 0;
        panel.add(createButton, gbc);

        createButton.addActionListener(_ -> {
            String packageName = packageField.getText().trim();

            String selectedPath = (String) directoryBox.getSelectedItem();

            if (selectedPath == null) {
                Messages.showErrorDialog(project, "No source directory selected.", "Package Creation");
                return;
            }

            try {
                VirtualFile virtualDirectory = LocalFileSystem.getInstance().findFileByPath(selectedPath);

                if (virtualDirectory == null) {
                    throw new IllegalArgumentException("Source directory could not be found.");
                }

                PsiDirectory baseDirectory = PsiManager.getInstance(project).findDirectory(virtualDirectory);

                if (baseDirectory == null) {
                    throw new IllegalArgumentException("Invalid source directory.");
                }

                PackageCreator.createPackage(project, baseDirectory, packageName);

                Messages.showInfoMessage(project, "Package created successfully.", "Package Creation");

            } catch (Exception exception) {
                Messages.showErrorDialog(project, exception.getMessage(), "Package Creation");
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.weighty = 1;
        panel.add(Box.createVerticalGlue(), gbc);

        return panel;
    }

    private JPanel createClassesPanel() {
        JPanel panel = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JComboBox<String> directoryBox = new JComboBox<>();

        for (VirtualFile sourceRoot : ProjectRootManager.getInstance(project).getContentSourceRoots()) {
            directoryBox.addItem(sourceRoot.getPath());
        }

        JButton createButton = new JButton("Create Class");

        int row = 0;

        addField(panel, gbc, row++, "Source Directory:", directoryBox);

        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.weightx = 1;

        panel.add(settingsPanel, gbc);

        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.gridwidth = 1;
        gbc.weightx = 0;

        panel.add(createButton, gbc);

        createButton.addActionListener(_ -> {
            try {
                String sourcePath = (String) directoryBox.getSelectedItem();

                if (sourcePath == null) {
                    throw new IllegalArgumentException("No source directory selected.");
                }

                String packageName = settingsPanel.getPackageName();
                String className = settingsPanel.getClassName();

                VirtualFile sourceRoot = LocalFileSystem.getInstance().findFileByPath(sourcePath);

                if (sourceRoot == null) {
                    throw new IllegalArgumentException("Source directory could not be found.");
                }

                PsiDirectory baseDirectory = PsiManager.getInstance(project).findDirectory(sourceRoot);

                if (baseDirectory == null) {
                    throw new IllegalArgumentException("Invalid source directory.");
                }

                PsiDirectory targetDirectory = PackageCreator.getOrCreatePackage(project, baseDirectory, packageName);

                String code = settingsPanel.generateCode();

                ClassCreator.createClass(project, targetDirectory, className, code);

                Messages.showInfoMessage(project, "Class created successfully.", "Class Creation");

            } catch (Exception exception) {
                Messages.showErrorDialog(project, exception.getMessage(), "Class Creation");
            }
        });

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weighty = 1;

        panel.add(Box.createVerticalGlue(), gbc);

        return panel;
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

    private JPanel createDirectoriesPanel() {
        JPanel panel = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JComboBox<String> directoryBox = new JComboBox<>();

        for (VirtualFile sourceRoot : ProjectRootManager.getInstance(project).getContentSourceRoots()) {
            directoryBox.addItem(sourceRoot.getPath());
        }

        JTextField directoryNameField = new JTextField();

        JButton createButton = new JButton("Create Directory");

        int row = 0;

        addField(panel, gbc, row++, "Parent Directory:", directoryBox);
        addField(panel, gbc, row++, "Directory Name:", directoryNameField);

        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.weightx = 0;

        panel.add(createButton, gbc);

        createButton.addActionListener(_ -> {
            try {
                String parentPath = (String) directoryBox.getSelectedItem();
                String directoryName = directoryNameField.getText().trim();

                if (parentPath == null) {
                    throw new IllegalArgumentException("No parent directory selected.");
                }

                VirtualFile parentFile = LocalFileSystem.getInstance().findFileByPath(parentPath);

                if (parentFile == null) {
                    throw new IllegalArgumentException("Parent directory could not be found.");
                }

                PsiDirectory parentDirectory = PsiManager.getInstance(project).findDirectory(parentFile);

                if (parentDirectory == null) {
                    throw new IllegalArgumentException("Invalid parent directory.");
                }

                DirectoryCreator.createDirectory(project, parentDirectory, directoryName);

                Messages.showInfoMessage(project, "Directory created successfully.", "Directory Creation");

                directoryNameField.setText("");

            } catch (Exception exception) {
                Messages.showErrorDialog(project, exception.getMessage(), "Directory Creation");
            }
        });

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weighty = 1;

        panel.add(Box.createVerticalGlue(), gbc);

        return panel;
    }
}