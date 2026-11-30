INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT
    'Two Sum',
    E'Given an integer `n`, followed by `n` space-separated integers `nums`, and a target integer `target`, print the **0-based indices** of the two numbers that add up to `target`.\n\nYou may assume that each input has **exactly one solution**, and you may not use the same element twice.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n- Third line: integer `target`\n\n### Output Format\nTwo space-separated indices `i j` with `i < j`.',
    'EASY',
    2000,
    256,
    'arrays,hash-table',
    E'- $2 \\le n \\le 10^4$\n- $-10^9 \\le nums[i] \\le 10^9$\n- $-10^9 \\le target \\le 10^9$',
    '{"JAVA":"import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        int[] nums = new int[n];\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\n        int target = sc.nextInt();\n        // Write your solution here\n    }\n}","C":"#include <stdio.h>\n\nint main() {\n    int n;\n    if (scanf(\"%d\", &n) != 1) return 0;\n    int nums[10005];\n    for (int i = 0; i < n; i++) scanf(\"%d\", &nums[i]);\n    int target;\n    scanf(\"%d\", &target);\n    // Write your solution here\n    return 0;\n}","PYTHON":"import sys\n\ndef solve():\n    data = sys.stdin.read().split()\n    if not data:\n        return\n    n = int(data[0])\n    nums = list(map(int, data[1:n+1]))\n    target = int(data[n+1])\n    # Write your solution here\n\nif __name__ == \"__main__\":\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = 'Two Sum');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n2 7 11 15\n9', '0 1', TRUE
FROM problems p WHERE p.title = 'Two Sum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.expected_output = '0 1');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n3 2 4\n6', '1 2', FALSE
FROM problems p WHERE p.title = 'Two Sum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.expected_output = '1 2');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT
    'Valid Parentheses',
    E'Given a string `s` containing only `(`, `)`, `{`, `}`, `[` and `]`, print `true` if the input string is valid, otherwise print `false`.\n\nAn input string is valid if open brackets are closed by the same type of brackets in the correct order.',
    'EASY',
    2000,
    256,
    'stack,strings',
    E'- $1 \\le |s| \\le 10^4$',
    '{"JAVA":"import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        String s = sc.hasNext() ? sc.next() : \"\";\n        // Write your solution here\n    }\n}","C":"#include <stdio.h>\n#include <string.h>\n\nint main() {\n    char s[10005];\n    if (scanf(\"%10004s\", s) != 1) return 0;\n    // Write your solution here\n    return 0;\n}","PYTHON":"import sys\n\ndef solve():\n    s = sys.stdin.read().strip()\n    # Write your solution here\n\nif __name__ == \"__main__\":\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = 'Valid Parentheses');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, '()[]{}', 'true', TRUE
FROM problems p WHERE p.title = 'Valid Parentheses'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = '()[]{}');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, '([)]', 'false', FALSE
FROM problems p WHERE p.title = 'Valid Parentheses'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = '([)]');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT
    'Maximum Subarray',
    E'Given an integer `n` and an array `nums` of `n` integers, find the contiguous subarray (containing at least one number) which has the **largest sum** and print its sum.',
    'MEDIUM',
    2000,
    256,
    'arrays,dynamic-programming',
    E'- $1 \\le n \\le 10^5$\n- $-10^4 \\le nums[i] \\le 10^4$',
    '{"JAVA":"import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextInt();\n        long best = Long.MIN_VALUE, cur = 0;\n        // Write your solution here\n    }\n}","C":"#include <stdio.h>\n\nint main() {\n    int n;\n    if (scanf(\"%d\", &n) != 1) return 0;\n    // Write your solution here\n    return 0;\n}","PYTHON":"import sys\n\ndef solve():\n    data = list(map(int, sys.stdin.read().split()))\n    if not data:\n        return\n    n = data[0]\n    nums = data[1:n+1]\n    # Write your solution here\n\nif __name__ == \"__main__\":\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = 'Maximum Subarray');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'9\n-2 1 -3 4 -1 2 1 -5 4', '6', TRUE
FROM problems p WHERE p.title = 'Maximum Subarray'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.expected_output = '6');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n-5', '-5', FALSE
FROM problems p WHERE p.title = 'Maximum Subarray'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.expected_output = '-5');
