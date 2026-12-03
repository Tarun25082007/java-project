package com.codejudge.judge;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HarnessExecutionTest {

    private final SandboxJudgeService judgeService = new SandboxJudgeService(new JudgeProperties());

    @Test
    void evaluateJavaWithHarness_buggyFailsAndFixedPasses() {
        String harness = """
                import java.util.*;
                public class Main {
                    public static void main(String[] args) {
                        Scanner sc = new Scanner(System.in);
                        int n = sc.nextInt();
                        int[] nums = new int[n];
                        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();
                        int target = sc.nextInt();
                        System.out.println(new Solution().binarySearch(nums, target));
                    }
                }
                """;
        List<TestCaseInput> cases = List.of(
                new TestCaseInput("1\n42\n42\n", "0"),
                new TestCaseInput("4\n2 4 6 8\n8\n", "3")
        );

        String buggy = """
                public class Solution {
                    public int binarySearch(int[] nums, int target) {
                        int left = 0, right = nums.length - 1;
                        while (left < right) {
                            int mid = left + (right - left) / 2;
                            if (nums[mid] == target) return mid;
                            if (nums[mid] < target) left = mid + 1;
                            else right = mid - 1;
                        }
                        return -1;
                    }
                }
                """;
        JudgeResult buggyRes = judgeService.evaluate("JAVA", buggy, cases, 4000, 256, harness);
        assertEquals("WRONG_ANSWER", buggyRes.verdict());

        String fixed = buggy.replace("while (left < right)", "while (left <= right)");
        JudgeResult fixedRes = judgeService.evaluate("JAVA", fixed, cases, 4000, 256, harness);
        assertEquals("ACCEPTED", fixedRes.verdict());
    }

    @Test
    void evaluateJavaWithHarness_blocksRestrictedStudentCode() {
        String harness = """
                public class Main {
                    public static void main(String[] args) {
                        System.out.println(new Solution().solve());
                    }
                }
                """;
        String malicious = """
                public class Solution {
                    public int solve() {
                        System.exit(1);
                        return 0;
                    }
                }
                """;
        JudgeResult res = judgeService.evaluate(
                "JAVA", malicious, List.of(new TestCaseInput("", "0")), 2000, 256, harness);
        assertEquals("RUNTIME_ERROR", res.verdict());
        assertEquals(CodeSecurityScanner.SECURITY_VIOLATION_MESSAGE, res.compileOutput());
    }
}
