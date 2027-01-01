package com.voxoria.voxide.developer.tools.analysis.analyzers;

import com.intellij.openapi.editor.Document;
import com.intellij.psi.PsiCodeBlock;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiMethod;
import com.intellij.psi.PsiFile;
import com.intellij.psi.util.PsiTreeUtil;
import com.voxoria.voxide.developer.tools.analysis.models.AnalysisResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class DuplicateCodeAnalyzer {

    private static final int MINIMUM_CODE_LENGTH = 40;

    public static List<AnalysisResult> analyze(PsiElement scope) {
        Objects.requireNonNull(scope, "Scope must not be null.");

        Map<String, List<MethodEntry>> methodsByCode = new HashMap<>();

        for (PsiMethod method : PsiTreeUtil.findChildrenOfType(scope, PsiMethod.class)) {

            PsiCodeBlock body = method.getBody();

            if (body == null) {
                continue;
            }

            String normalizedCode = normalize(body.getText());

            if (normalizedCode.length() < MINIMUM_CODE_LENGTH) {
                continue;
            }

            methodsByCode.computeIfAbsent(normalizedCode, ignored -> new ArrayList<>())
                    .add(new MethodEntry(method));
        }

        List<AnalysisResult> results = new ArrayList<>();

        for (List<MethodEntry> duplicates : methodsByCode.values()) {
            if (duplicates.size() < 2) {
                continue;
            }

            for (MethodEntry entry : duplicates) {
                PsiMethod method = entry.method();
                PsiFile file = method.getContainingFile();

                Document document = PsiDocumentManager.getInstance(method.getProject()).getDocument(file);

                int line = -1;

                if (document != null) {
                    line = document.getLineNumber(method.getTextOffset()) + 1;
                }

                String filePath = file.getVirtualFile() != null ? file.getVirtualFile().getPath() : file.getName();

                results.add(new AnalysisResult(
                        AnalysisResult.Type.DUPLICATE_CODE,
                        AnalysisResult.Severity.WARNING,
                        filePath,
                        method.getName(),
                        "Duplicate code detected in method: "
                                + method.getName(),
                        line
                ));
            }
        }

        return List.copyOf(results);
    }

    private static String normalize(String code) {
        return code.replaceAll("\\s+", "");
    }

    private record MethodEntry(PsiMethod method) {}
}