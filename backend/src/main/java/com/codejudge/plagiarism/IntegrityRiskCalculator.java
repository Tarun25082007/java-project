package com.codejudge.plagiarism;

import com.codejudge.common.dto.SubmissionTelemetryRequest;
import com.codejudge.common.dto.SubmissionTelemetrySummary;
import com.codejudge.data.model.Submission;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Computes deterministic, server-side behavioral integrity scores (0-100) from editor
 * telemetry signals and combines them with Winnowing code similarity scores.
 */
public final class IntegrityRiskCalculator {

    private static final long MAX_DURATION_MS = 24L * 60 * 60 * 1000;
    private static final int MAX_COUNT = 1_000_000;

    public record Assessment(
            long codingDurationMs,
            int keystrokeCount,
            int pasteCount,
            int pastedChars,
            int largestPasteChars,
            int tabBlurCount,
            int integrityScore,
            String integrityLevel,
            List<String> signals
    ) {
        public String signalsAsCsv() {
            return String.join(",", signals);
        }
    }

    private IntegrityRiskCalculator() {
    }

    public static Assessment evaluate(String sourceCode, SubmissionTelemetryRequest raw) {
        if (raw == null) {
            return null;
        }
        long durationMs = clampLong(raw.codingDurationMs(), MAX_DURATION_MS);
        int keystrokes = clampInt(raw.keystrokeCount(), MAX_COUNT);
        int largestPaste = clampInt(raw.largestPasteChars(), MAX_COUNT);
        int pastedChars = Math.max(clampInt(raw.pastedChars(), MAX_COUNT), largestPaste);
        int pasteCount = pastedChars > 0
                ? Math.max(1, clampInt(raw.pasteCount(), MAX_COUNT))
                : clampInt(raw.pasteCount(), MAX_COUNT);
        int tabBlurs = clampInt(raw.tabBlurCount(), MAX_COUNT);

        int codeLength = countMeaningfulChars(sourceCode);
        int score = 0;
        List<String> signals = new ArrayList<>();

        if (codeLength > 0) {
            double largestRatio = Math.min(1.0, (double) largestPaste / codeLength);
            double pasteRatio = Math.min(1.0, (double) pastedChars / codeLength);
            double keystrokeRatio = (double) keystrokes / codeLength;

            if (largestPaste >= 250 && largestRatio >= 0.65) {
                score += 45;
                signals.add("BULK_PASTE");
            } else if (largestPaste >= 120 || (largestPaste >= 60 && largestRatio >= 0.45)) {
                score += 35;
                signals.add("LARGE_PASTE");
            }

            if (pastedChars >= 80 && pasteRatio >= 0.70) {
                score += 25;
                signals.add("HIGH_PASTE_RATIO");
            } else if (pastedChars >= 60 && pasteRatio >= 0.40) {
                score += 12;
                signals.add("MODERATE_PASTE_RATIO");
            }

            if (codeLength >= 100 && keystrokes <= 15) {
                score += 25;
                signals.add("MINIMAL_TYPING");
            } else if (codeLength >= 100 && keystrokeRatio < 0.25) {
                score += 12;
                signals.add("LOW_KEYSTROKE_RATIO");
            }

            if (codeLength >= 120 && durationMs > 0 && durationMs < 20_000) {
                score += 15;
                signals.add("RAPID_SUBMISSION");
            }
        }

        if (tabBlurs >= 5) {
            score += 15;
            signals.add("FREQUENT_TAB_SWITCHES");
        } else if (tabBlurs >= 2) {
            score += 7;
            signals.add("TAB_SWITCHES");
        }

        int boundedScore = Math.min(100, score);
        String level = classifyLevel(boundedScore);
        return new Assessment(
                durationMs,
                keystrokes,
                pasteCount,
                pastedChars,
                largestPaste,
                tabBlurs,
                boundedScore,
                level,
                List.copyOf(signals)
        );
    }

    public static String classifyLevel(Integer score) {
        if (score == null) {
            return "UNKNOWN";
        }
        if (score >= 65) {
            return "HIGH";
        }
        if (score >= 30) {
            return "MODERATE";
        }
        return "LOW";
    }

    public static double computeCombinedPairRisk(
            double similarityPercent,
            Integer scoreA,
            Integer scoreB) {
        if (scoreA == null && scoreB == null) {
            return roundOneDecimal(similarityPercent);
        }
        int maxBehavior = Math.max(scoreA != null ? scoreA : 0, scoreB != null ? scoreB : 0);
        double weighted = similarityPercent * 0.65 + maxBehavior * 0.35;
        double floored = Math.max(similarityPercent * 0.85, weighted);
        return roundOneDecimal(Math.min(100.0, floored));
    }

    public static SubmissionTelemetrySummary toSummary(Submission submission) {
        if (submission == null || submission.getIntegrityScore() == null) {
            return null;
        }
        List<String> signalList = parseSignals(submission.getIntegritySignals());
        String level = submission.getIntegrityLevel() != null
                ? submission.getIntegrityLevel()
                : classifyLevel(submission.getIntegrityScore());
        return new SubmissionTelemetrySummary(
                submission.getCodingDurationMs(),
                submission.getKeystrokeCount(),
                submission.getPasteCount(),
                submission.getPastedChars(),
                submission.getLargestPasteChars(),
                submission.getTabBlurCount(),
                submission.getIntegrityScore(),
                level,
                signalList
        );
    }

    public static List<String> parseSignals(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private static int countMeaningfulChars(String sourceCode) {
        if (sourceCode == null || sourceCode.isBlank()) {
            return 0;
        }
        int count = 0;
        for (int i = 0; i < sourceCode.length(); i++) {
            if (!Character.isWhitespace(sourceCode.charAt(i))) {
                count++;
            }
        }
        return count;
    }

    private static long clampLong(Long value, long max) {
        if (value == null || value < 0) {
            return 0L;
        }
        return Math.min(value, max);
    }

    private static int clampInt(Integer value, int max) {
        if (value == null || value < 0) {
            return 0;
        }
        return Math.min(value, max);
    }

    private static double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
