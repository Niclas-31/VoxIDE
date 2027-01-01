
package com.voxoria.voxide.developer.tools.analysis;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiManager;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.table.JBTable;
import com.intellij.util.ui.JBUI;
import com.voxoria.voxide.developer.tools.analysis.models.AnalysisResult;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.List;

public final class CodeAnalysisPanel extends JPanel {

    private final Project project;
    private final CodeAnalysisService analysisService;

    private final JCheckBox complexityCheckBox = new JCheckBox("Complexity Analysis", true);

    private final JCheckBox duplicateCodeCheckBox = new JCheckBox("Duplicate Code Analysis", true);

    private final JCheckBox unusedCodeCheckBox = new JCheckBox("Unused Code Analysis", true);

    private final JCheckBox todoCheckBox = new JCheckBox("TODO / FIXME Analysis", true);

    private final JButton analyzeButton = new JButton("Start Analysis");

    private final AnalysisTableModel tableModel = new AnalysisTableModel();

    private final JBTable resultTable = new JBTable(tableModel);

    private final JLabel statusLabel = new JLabel("Ready");

    public CodeAnalysisPanel(Project project) {
        this.project = project;
        this.analysisService = new CodeAnalysisService();

        setLayout(new BorderLayout(0, 10));
        setBorder(JBUI.Borders.empty(10));

        add(createSettingsPanel(), BorderLayout.NORTH);
        add(createResultsPanel(), BorderLayout.CENTER);
        add(createStatusPanel(), BorderLayout.SOUTH);

        configureTable();
        analyzeButton.addActionListener(_ -> startAnalysis());
    }

    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));

        JLabel title = new JLabel("Code Analysis");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        JPanel options = new JPanel(new GridLayout(2, 2, 8, 4));

        options.add(complexityCheckBox);
        options.add(duplicateCodeCheckBox);
        options.add(unusedCodeCheckBox);
        options.add(todoCheckBox);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonPanel.add(analyzeButton);

        panel.add(title, BorderLayout.NORTH);
        panel.add(options, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("Analysis Results");
        title.setBorder(JBUI.Borders.emptyBottom(5));

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JBScrollPane(resultTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        statusLabel.setBorder(JBUI.Borders.emptyTop(5));

        panel.add(statusLabel, BorderLayout.WEST);

        return panel;
    }

    private void configureTable() {
        resultTable.setRowHeight(26);
        resultTable.setAutoCreateRowSorter(true);
        resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        resultTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        resultTable.getColumnModel().getColumn(1).setPreferredWidth(250);
        resultTable.getColumnModel().getColumn(2).setPreferredWidth(60);
        resultTable.getColumnModel().getColumn(3).setPreferredWidth(180);
        resultTable.getColumnModel().getColumn(4).setPreferredWidth(400);
    }

    private void startAnalysis() {
        boolean complexity = complexityCheckBox.isSelected();
        boolean duplicateCode = duplicateCodeCheckBox.isSelected();
        boolean unusedCode = unusedCodeCheckBox.isSelected();
        boolean todos = todoCheckBox.isSelected();

        if (!complexity && !duplicateCode && !unusedCode && !todos) {
            Messages.showWarningDialog(project, "Please select at least one analyzer.", "Code Analysis");
            return;
        }

        String basePath = project.getBasePath();

        if (basePath == null) {
            Messages.showErrorDialog(
                    project, "Could not determine the project directory.", "Code Analysis");
            return;
        }

        VirtualFile baseDirectory = LocalFileSystem.getInstance().findFileByPath(basePath);

        if (baseDirectory == null || !baseDirectory.isDirectory()) {
            Messages.showErrorDialog(project, "Could not access the project directory.", "Code Analysis");
            return;
        }

        PsiDirectory directory = PsiManager.getInstance(project).findDirectory(baseDirectory);

        if (directory == null) {
            Messages.showErrorDialog(
                    project,
                    "Could not resolve the project directory as PSI.",
                    "Code Analysis"
            );
            return;
        }

        analyzeButton.setEnabled(false);
        statusLabel.setText("Analysis running...");

        SwingWorker<List<AnalysisResult>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<AnalysisResult> doInBackground() {
                        return analysisService.analyze(
                                directory,
                                new CodeAnalysisService.AnalysisOptions(
                                        complexity,
                                        duplicateCode,
                                        unusedCode,
                                        todos
                                )
                        );
                    }

                    @Override
                    protected void done() {
                        try {
                            List<AnalysisResult> results = get();

                            tableModel.setResults(results);

                            statusLabel.setText("Analysis completed. " + results.size() + " result(s) found.");

                        } catch (Exception exception) {
                            statusLabel.setText("Analysis failed.");

                            Messages.showErrorDialog(project, exception.getMessage(), "Code Analysis Error");

                        } finally {
                            analyzeButton.setEnabled(true);
                        }
                    }
                };

        worker.execute();
    }

    private static final class AnalysisTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {"Severity", "File", "Line", "Element", "Description"};

        private List<AnalysisResult> results = List.of();

        public void setResults(List<AnalysisResult> results) {
            this.results = List.copyOf(results);
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return results.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            AnalysisResult result = results.get(rowIndex);

            return switch (columnIndex) {
                case 0 -> result.severity();
                case 1 -> result.filePath();
                case 2 -> result.line() < 0 ? "-" : result.line();
                case 3 -> result.elementName();
                case 4 -> result.message();
                default -> "";
            };
        }
    }
}