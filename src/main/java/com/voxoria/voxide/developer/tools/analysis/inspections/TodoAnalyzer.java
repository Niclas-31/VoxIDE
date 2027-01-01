package com.voxoria.voxide.developer.tools.analysis.inspections;

import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.search.PsiTodoSearchHelper;
import com.intellij.psi.search.TodoItem;
import com.intellij.psi.search.TodoPattern;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class TodoAnalyzer {

    public static List<TodoEntry> analyze(Project project) {
        Objects.requireNonNull(project, "Project must not be null.");

        return ReadAction.computeBlocking(() -> {
            List<TodoEntry> results = new ArrayList<>();

            PsiTodoSearchHelper helper = PsiTodoSearchHelper.getInstance(project);

            PsiDocumentManager documentManager = PsiDocumentManager.getInstance(project);

            helper.processFilesWithTodoItems(file -> {
                Document document = documentManager.getDocument(file);

                if (document == null || file.getVirtualFile() == null) {
                    return true;
                }

                for (TodoItem item : helper.findTodoItems(file)) {
                    TodoPattern pattern = item.getPattern();
                    assert pattern != null;
                    String patternName = pattern.getPatternString();

                    String normalizedPattern = patternName.toLowerCase(Locale.ROOT);

                    if (!normalizedPattern.contains("todo") && !normalizedPattern.contains("fixme")) {
                        continue;
                    }

                    int offset = item.getTextRange().getStartOffset();

                    int line = document.getLineNumber(offset) + 1;

                    String description = document.getText(item.getTextRange()).trim();

                    results.add(new TodoEntry(file.getVirtualFile().getPath(), line, patternName, description));
                }

                return true;
            });

            return List.copyOf(results);
        });
    }

    public record TodoEntry(
            String filePath,
            int line,
            String pattern,
            String description
    ) {}
}