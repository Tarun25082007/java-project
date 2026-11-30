package com.codejudge.plagiarism;

import com.codejudge.plagiarism.CodeNormalizer.PositionedToken;
import com.codejudge.plagiarism.WinnowingDetector.ComparisonMatch;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PlagiarismCompareLineMatchTest {

    @Test
    void compare_returnsExactMatchedLinesAndIgnoresBoilerplate() {
        String starter = """
                public class Main {
                    public static void main(String[] args) {
                        // starter
                    }
                }
                """;
        String codeA = """
                public class Main {
                    public static void main(String[] args) {
                        int sum = 0;
                        for (int i = 0; i < 10; i++) {
                            sum += i;
                        }
                        System.out.println(sum);
                    }
                }
                """;
        String codeB = """
                public class Main {
                    public static void main(String[] args) {
                        int total = 0;
                        for (int k = 0; k < 10; k++) {
                            total += k;
                        }
                        System.out.println(total);
                    }
                }
                """;

        Set<Long> boilerplate = WinnowingDetector.fingerprintPositioned(
                CodeNormalizer.tokenizeWithLines("JAVA", starter));
        List<PositionedToken> tokensA = CodeNormalizer.tokenizeWithLines("JAVA", codeA);
        List<PositionedToken> tokensB = CodeNormalizer.tokenizeWithLines("JAVA", codeB);

        ComparisonMatch match = WinnowingDetector.compare(tokensA, tokensB, boilerplate);

        assertTrue(match.similarityPercent() >= 80.0);
        assertFalse(match.matchedLinesA().isEmpty());
        assertFalse(match.matchedLinesB().isEmpty());
        assertTrue(match.matchedLinesA().contains(4));
        assertTrue(match.matchedLinesB().contains(4));
    }
}
