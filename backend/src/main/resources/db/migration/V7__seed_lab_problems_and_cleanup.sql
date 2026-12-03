-- Remove duplicate test cases on Valid Parentheses introduced when V2 and V3 both seeded it
DELETE FROM test_cases
WHERE EXISTS (
    SELECT 1
    FROM test_cases b
    WHERE b.id < test_cases.id
      AND b.problem_id = test_cases.problem_id
      AND b.input = test_cases.input
      AND b.expected_output = test_cases.expected_output
);

-- Seed interactive lab problems for prod parity with DataInitializer
INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json, problem_type, harness_code_json)
SELECT
    'Debug: Off-by-One Binary Search',
    E'The starter implementation of `binarySearch` contains an off-by-one boundary bug that fails on single-element arrays and edge targets.\n\n### Task\nFix the bug in `Solution` / `binary_search` **without writing a `main` method**—a hidden evaluation harness calls your function directly across edge cases.',
    'EASY',
    2000,
    256,
    'debugging,binary-search,arrays',
    E'- $1 \\le n \\le 10^5$\n- `nums` is sorted in ascending order',
    '{"JAVA":"public class Solution {\n    public int binarySearch(int[] nums, int target) {\n        int left = 0, right = nums.length - 1;\n        while (left < right) {\n            int mid = left + (right - left) / 2;\n            if (nums[mid] == target) return mid;\n            if (nums[mid] < target) left = mid + 1;\n            else right = mid - 1;\n        }\n        return -1;\n    }\n}\n","PYTHON":"def binary_search(nums, target):\n    left, right = 0, len(nums) - 1\n    while left < right:\n        mid = (left + right) // 2\n        if nums[mid] == target:\n            return mid\n        if nums[mid] < target:\n            left = mid + 1\n        else:\n            right = mid - 1\n    return -1\n","C":"int binary_search(int nums[], int n, int target) {\n    int left = 0, right = n - 1;\n    while (left < right) {\n        int mid = left + (right - left) / 2;\n        if (nums[mid] == target) return mid;\n        if (nums[mid] < target) left = mid + 1;\n        else right = mid - 1;\n    }\n    return -1;\n}\n"}',
    'DEBUGGING',
    '{"JAVA":"import java.util.*;\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        if (!sc.hasNextInt()) return;\n        int n = sc.nextInt();\n        int[] nums = new int[n];\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\n        int target = sc.nextInt();\n        System.out.println(new Solution().binarySearch(nums, target));\n    }\n}\n","PYTHON":"import sys\ndata = list(map(int, sys.stdin.read().split()))\nif data:\n    n = data[0]\n    nums = data[1:n + 1]\n    target = data[n + 1]\n    print(binary_search(nums, target))\n","C":"#include <stdio.h>\nint binary_search(int nums[], int n, int target);\nint main(void) {\n    int n, target;\n    if (scanf(\"%d\", &n) != 1) return 0;\n    int nums[100005];\n    for (int i = 0; i < n; i++) scanf(\"%d\", &nums[i]);\n    scanf(\"%d\", &target);\n    printf(\"%d\\n\", binary_search(nums, n, target));\n    return 0;\n}\n"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = 'Debug: Off-by-One Binary Search');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n1 3 5 7 9\n7\n', '3', TRUE
FROM problems p
WHERE p.title = 'Debug: Off-by-One Binary Search'
  AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n1 3 5 7 9\n7\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n42\n42\n', '0', TRUE
FROM problems p
WHERE p.title = 'Debug: Off-by-One Binary Search'
  AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n42\n42\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n2 4 6 8\n8\n', '3', FALSE
FROM problems p
WHERE p.title = 'Debug: Off-by-One Binary Search'
  AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n2 4 6 8\n8\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n1 2 3\n5\n', '-1', FALSE
FROM problems p
WHERE p.title = 'Debug: Off-by-One Binary Search'
  AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n1 2 3\n5\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json, problem_type, harness_code_json)
SELECT
    'Debug: Balanced Brackets Edge Cases',
    E'The starter bracket-validator crashes or returns `true` on unclosed brackets like `"((("` or stray closing brackets like `")"`. \n\n### Task\nRepair `isBalanced` without adding a `main` method.',
    'MEDIUM',
    2000,
    256,
    'debugging,stack,strings',
    E'- $1 \\le |s| \\le 10^4$\n- Characters are from `()[]{}`',
    '{"JAVA":"import java.util.*;\npublic class Solution {\n    public boolean isBalanced(String s) {\n        Deque<Character> st = new ArrayDeque<>();\n        for (char c : s.toCharArray()) {\n            if (c == ''('' || c == ''{'' || c == ''['') {\n                st.push(c);\n            } else {\n                char top = st.pop();\n                if ((c == '')'' && top != ''('') || (c == ''}'' && top != ''{'') || (c == '']'' && top != ''['')) {\n                    return false;\n                }\n            }\n        }\n        return true;\n    }\n}\n","PYTHON":"def is_balanced(s):\n    st = []\n    pairs = {'')'': ''('', ''}'': ''{'', '']'': ''[''}\n    for c in s:\n        if c in ''({['':\n            st.append(c)\n        else:\n            if st.pop() != pairs.get(c):\n                return False\n    return True\n","C":"#include <stdbool.h>\n#include <string.h>\nbool is_balanced(const char *s) {\n    char st[10005];\n    int top = 0;\n    for (int i = 0; s[i] != ''\\0''; i++) {\n        char c = s[i];\n        if (c == ''('' || c == ''{'' || c == ''['') {\n            st[top++] = c;\n        } else {\n            char open = st[--top];\n            if ((c == '')'' && open != ''('') || (c == ''}'' && open != ''{'') || (c == '']'' && open != ''['')) {\n                return false;\n            }\n        }\n    }\n    return true;\n}\n"}',
    'DEBUGGING',
    '{"JAVA":"import java.util.*;\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String s = sc.hasNextLine() ? sc.nextLine().trim() : \"\";\n        System.out.println(new Solution().isBalanced(s));\n    }\n}\n","PYTHON":"import sys\ns = sys.stdin.read().strip()\nprint(\"true\" if is_balanced(s) else \"false\")\n","C":"#include <stdio.h>\n#include <stdbool.h>\nbool is_balanced(const char *s);\nint main(void) {\n    char s[10005] = \"\";\n    scanf(\"%10004s\", s);\n    printf(\"%s\\n\", is_balanced(s) ? \"true\" : \"false\");\n    return 0;\n}\n"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = 'Debug: Balanced Brackets Edge Cases');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'([])\n', 'true', TRUE
FROM problems p
WHERE p.title = 'Debug: Balanced Brackets Edge Cases'
  AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'([])\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'(((\n', 'false', TRUE
FROM problems p
WHERE p.title = 'Debug: Balanced Brackets Edge Cases'
  AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'(((\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E')\n', 'false', FALSE
FROM problems p
WHERE p.title = 'Debug: Balanced Brackets Edge Cases'
  AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E')\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'{[()]}\n', 'true', FALSE
FROM problems p
WHERE p.title = 'Debug: Balanced Brackets Edge Cases'
  AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'{[()]}\n');

INSERT INTO labs (title, course_code, description, start_time, end_time, allowed_languages, hide_verdicts_until_end)
SELECT
    'CS201 Lab: Debugging & Data Structures',
    'CS201-LAB4',
    'Timed debugging and partial-implementation lab evaluated against hidden test harnesses with live behavioral integrity tracking.',
    CURRENT_TIMESTAMP - INTERVAL '1' HOUR,
    CURRENT_TIMESTAMP + INTERVAL '30' DAY,
    'JAVA,C,PYTHON',
    FALSE
WHERE NOT EXISTS (SELECT 1 FROM labs WHERE title = 'CS201 Lab: Debugging & Data Structures');

INSERT INTO lab_problems (lab_id, problem_id, order_index, points)
SELECT l.id, p.id, 0, 100
FROM labs l, problems p
WHERE l.title = 'CS201 Lab: Debugging & Data Structures'
  AND p.title = 'Debug: Off-by-One Binary Search'
  AND NOT EXISTS (SELECT 1 FROM lab_problems lp WHERE lp.lab_id = l.id AND lp.problem_id = p.id);

INSERT INTO lab_problems (lab_id, problem_id, order_index, points)
SELECT l.id, p.id, 1, 100
FROM labs l, problems p
WHERE l.title = 'CS201 Lab: Debugging & Data Structures'
  AND p.title = 'Debug: Balanced Brackets Edge Cases'
  AND NOT EXISTS (SELECT 1 FROM lab_problems lp WHERE lp.lab_id = l.id AND lp.problem_id = p.id);
