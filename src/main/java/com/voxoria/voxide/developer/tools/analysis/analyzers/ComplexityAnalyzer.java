package com.voxoria.voxide.developer.tools.analysis.analyzers;

import com.intellij.psi.PsiCodeBlock;
import com.intellij.psi.PsiConditionalExpression;
import com.intellij.psi.PsiCatchSection;
import com.intellij.psi.PsiDoWhileStatement;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiForStatement;
import com.intellij.psi.PsiIfStatement;
import com.intellij.psi.PsiMethod;
import com.intellij.psi.PsiSwitchLabelStatement;
import com.intellij.psi.PsiWhileStatement;
import com.intellij.psi.util.PsiTreeUtil;
import com.voxoria.voxide.developer.tools.analysis.models.AnalysisResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ComplexityAnalyzer {

    public static List<MethodComplexity> analyze(PsiElement scope) {
        Objects.requireNonNull(scope, "Scope must not be null.");

        List<MethodComplexity> results = new ArrayList<>();

        for (PsiMethod method : PsiTreeUtil.findChildrenOfType(scope, PsiMethod.class)) {
            PsiCodeBlock body = method.getBody();

            if (body == null) {
                continue;
            }

            int complexity = calculateComplexity(body);

            String filePath = method.getContainingFile()
                    .getVirtualFile() != null
                    ? method.getContainingFile().getVirtualFile().getPath()
                    : method.getContainingFile().getName();

            results.add(new MethodComplexity(method.getName(), filePath, complexity));
        }

        return List.copyOf(results);
    }

    private static int calculateComplexity(PsiCodeBlock body) {
        int complexity = 1;

        complexity += PsiTreeUtil.findChildrenOfType(body, PsiIfStatement.class).size();

        complexity += PsiTreeUtil.findChildrenOfType(body, PsiForStatement.class).size();

        complexity += PsiTreeUtil.findChildrenOfType(body, PsiWhileStatement.class).size();

        complexity += PsiTreeUtil.findChildrenOfType(body, PsiDoWhileStatement.class).size();

        complexity += PsiTreeUtil.findChildrenOfType(body, PsiConditionalExpression.class).size();

        complexity += PsiTreeUtil.findChildrenOfType(body, PsiCatchSection.class).size();

        complexity += countSwitchCases(body);

        return complexity;
    }

    private static int countSwitchCases(PsiElement scope) {
        int count = 0;

        for (PsiSwitchLabelStatement label :
                PsiTreeUtil.findChildrenOfType(scope, PsiSwitchLabelStatement.class)) {

            if (!label.isDefaultCase()) {
                count++;
            }
        }

        return count;
    }

    public static List<AnalysisResult> analyzeResults(PsiElement scope) {
        return analyze(scope).stream()
                .map(result -> new AnalysisResult(
                        AnalysisResult.Type.COMPLEXITY,
                        getSeverity(result.complexity()),
                        result.filePath(),
                        result.methodName(),
                        "Cyclomatic complexity: " + result.complexity(),
                        -1
                ))
                .toList();
    }

    private static AnalysisResult.Severity getSeverity(int complexity) {
        if (complexity >= 20) {
            return AnalysisResult.Severity.ERROR;
        }

        if (complexity >= 10) {
            return AnalysisResult.Severity.WARNING;
        }

        return AnalysisResult.Severity.INFO;
    }

    public record MethodComplexity(String methodName, String filePath, int complexity) {}
}