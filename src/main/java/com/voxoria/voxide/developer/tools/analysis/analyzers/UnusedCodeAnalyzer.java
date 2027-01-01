package com.voxoria.voxide.developer.tools.analysis.analyzers;

import com.intellij.openapi.editor.Document;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiField;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiMethod;
import com.intellij.psi.PsiModifier;
import com.intellij.psi.search.searches.ReferencesSearch;
import com.intellij.psi.util.PsiTreeUtil;
import com.voxoria.voxide.developer.tools.analysis.models.AnalysisResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class UnusedCodeAnalyzer {

    public static List<AnalysisResult> analyze(PsiElement scope) {
        Objects.requireNonNull(scope, "Scope must not be null.");

        List<AnalysisResult> results = new ArrayList<>();

        for (PsiMethod method : PsiTreeUtil.findChildrenOfType(scope, PsiMethod.class)) {

            if (method.hasModifierProperty(PsiModifier.PRIVATE)
                    && !method.isConstructor()
                    && ReferencesSearch.search(method).findFirst() == null) {

                results.add(createResult(
                        method,
                        method.getName(),
                        "Private method appears to be unused: "
                                + method.getName()
                ));
            }
        }

        for (PsiField field : PsiTreeUtil.findChildrenOfType(scope, PsiField.class)) {

            if (field.hasModifierProperty(PsiModifier.PRIVATE)
                    && ReferencesSearch.search(field).findFirst() == null) {

                results.add(createResult(
                        field,
                        field.getName(),
                        "Private field appears to be unused: "
                                + field.getName()
                ));
            }
        }

        for (PsiClass psiClass : PsiTreeUtil.findChildrenOfType(scope, PsiClass.class)) {

            if (psiClass.hasModifierProperty(PsiModifier.PRIVATE)
                    && ReferencesSearch.search(psiClass).findFirst() == null) {

                results.add(createResult(
                        psiClass,
                        psiClass.getName(),
                        "Private class appears to be unused: " + psiClass.getName()
                ));
            }
        }

        return List.copyOf(results);
    }

    private static AnalysisResult createResult(PsiElement element, String elementName, String message) {
        PsiFile file = element.getContainingFile();

        Document document = PsiDocumentManager.getInstance(element.getProject()).getDocument(file);

        int line = -1;

        if (document != null) {
            line = document.getLineNumber(element.getTextOffset()) + 1;
        }

        String filePath = file.getVirtualFile() != null ? file.getVirtualFile().getPath() : file.getName();

        return new AnalysisResult(
                AnalysisResult.Type.UNUSED_CODE,
                AnalysisResult.Severity.WARNING,
                filePath,
                elementName,
                message,
                line
        );
    }
}