package com.codejudge.plagiarism;

import com.codejudge.common.dto.SubmissionTelemetryRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IntegrityRiskCalculatorTest {

    @Test
    void evaluate_organicTyping_producesLowRiskAndNoFlags() {
        String source = """
                import java.util.*;
                public class Main {
                    public static void main(String[] args) {
                        Scanner sc = new Scanner(System.in);
                        int n = sc.nextInt();
                        int sum = 0;
                        for (int i = 0; i < n; i++) sum += sc.nextInt();
                        System.out.println(sum);
                    }
                }
                """;
        SubmissionTelemetryRequest telemetry = new SubmissionTelemetryRequest(
                240_000L, 260, 0, 0, 0, 0
        );

        IntegrityRiskCalculator.Assessment assessment = IntegrityRiskCalculator.evaluate(source, telemetry);
        assertNotNull(assessment);
        assertEquals(0, assessment.integrityScore());
        assertEquals("LOW", assessment.integrityLevel());
        assertTrue(assessment.signals().isEmpty());
    }

    @Test
    void evaluate_bulkPasteMinimalTypingRapidSubmit_producesHighRisk() {
        String source = """
                import java.util.*;
                public class Main {
                    public static void main(String[] args) {
                        Scanner sc = new Scanner(System.in);
                        int n = sc.nextInt();
                        int[] arr = new int[n];
                        for (int i = 0; i < n; i++) arr[i] = sc.nextInt();
                        Arrays.sort(arr);
                        System.out.println(arr[n - 1]);
                    }
                }
                """;
        SubmissionTelemetryRequest telemetry = new SubmissionTelemetryRequest(
                9_000L, 4, 1, 260, 260, 3
        );

        IntegrityRiskCalculator.Assessment assessment = IntegrityRiskCalculator.evaluate(source, telemetry);
        assertNotNull(assessment);
        assertTrue(assessment.integrityScore() >= 65, "Expected HIGH score >= 65, got " + assessment.integrityScore());
        assertEquals("HIGH", assessment.integrityLevel());
        assertTrue(assessment.signals().contains("BULK_PASTE"));
        assertTrue(assessment.signals().contains("HIGH_PASTE_RATIO"));
        assertTrue(assessment.signals().contains("MINIMAL_TYPING"));
        assertTrue(assessment.signals().contains("RAPID_SUBMISSION"));
        assertTrue(assessment.signals().contains("TAB_SWITCHES"));
    }

    @Test
    void evaluate_clampsNegativeTelemetryValues() {
        IntegrityRiskCalculator.Assessment assessment = IntegrityRiskCalculator.evaluate(
                "print(1)",
                new SubmissionTelemetryRequest(-50L, -10, -2, -100, -100, -3)
        );
        assertNotNull(assessment);
        assertEquals(0L, assessment.codingDurationMs());
        assertEquals(0, assessment.keystrokeCount());
        assertEquals(0, assessment.pasteCount());
        assertEquals(0, assessment.pastedChars());
        assertEquals(0, assessment.largestPasteChars());
        assertEquals(0, assessment.tabBlurCount());
    }

    @Test
    void computeCombinedPairRisk_elevatesModerateSimilarityWhenBehaviorRiskIsHigh() {
        double withoutTelemetry = IntegrityRiskCalculator.computeCombinedPairRisk(62.0, null, null);
        double lowBehavior = IntegrityRiskCalculator.computeCombinedPairRisk(62.0, 5, 10);
        double highBehavior = IntegrityRiskCalculator.computeCombinedPairRisk(62.0, 90, 0);

        assertEquals(62.0, withoutTelemetry);
        assertTrue(highBehavior > lowBehavior);
        assertTrue(highBehavior >= 70.0, "Expected elevated combined risk, got " + highBehavior);
    }
}
