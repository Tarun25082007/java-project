-- Auto-generated curated DSA problem set (30 problems with verified test cases)
INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Contains Duplicate', E'Given an integer `n` and an integer array `nums` of length `n`, print `true` if any value appears **at least twice** in the array, and print `false` if every element is distinct.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers `nums[0..n-1]`\n\n### Output Format\nPrint `true` or `false`.', E'EASY', 2000, 256, E'arrays,hash-table', E'- $1 \\le n \\le 10^5$\n- $-10^9 \\le nums[i] \\le 10^9$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Print true or false\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Read n integers and print true or false\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Print true or false\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Contains Duplicate');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n1 2 3 1\n', E'true', TRUE
FROM problems p WHERE p.title = E'Contains Duplicate'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n1 2 3 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n1 2 3 4\n', E'false', TRUE
FROM problems p WHERE p.title = E'Contains Duplicate'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n1 2 3 4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n42\n', E'false', FALSE
FROM problems p WHERE p.title = E'Contains Duplicate'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n42\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'6\n-5 -2 0 3 -5 9\n', E'true', FALSE
FROM problems p WHERE p.title = E'Contains Duplicate'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'6\n-5 -2 0 3 -5 9\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Valid Anagram', E'Given two strings `s` and `t`, print `true` if `t` is an anagram of `s`, and `false` otherwise.\n\n### Input Format\n- First line: string `s`\n- Second line: string `t`\n\n### Output Format\nPrint `true` or `false`.', E'EASY', 2000, 256, E'strings,hash-table,sorting', E'- $1 \\le |s|, |t| \\le 5 \\times 10^4$\n- `s` and `t` consist of lowercase English letters.', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        String s = sc.next();\\n        String t = sc.next();\\n        // Print true or false\\n    }\\n}", "C": "#include <stdio.h>\\n#include <string.h>\\n\\nint main() {\\n    char s[50005], t[50005];\\n    if (scanf(\\"%50004s %50004s\\", s, t) != 2) return 0;\\n    // Print true or false\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    lines = sys.stdin.read().splitlines()\\n    if len(lines) < 2:\\n        return\\n    s, t = lines[0].strip(), lines[1].strip()\\n    # Print true or false\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Valid Anagram');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'anagram\nnagaram\n', E'true', TRUE
FROM problems p WHERE p.title = E'Valid Anagram'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'anagram\nnagaram\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'rat\ncar\n', E'false', TRUE
FROM problems p WHERE p.title = E'Valid Anagram'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'rat\ncar\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'a\na\n', E'true', FALSE
FROM problems p WHERE p.title = E'Valid Anagram'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'a\na\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'ab\na\n', E'false', FALSE
FROM problems p WHERE p.title = E'Valid Anagram'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'ab\na\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Best Time to Buy and Sell Stock', E'You are given an array `prices` where `prices[i]` is the price of a given stock on the `i`-th day.\n\nMaximize your profit by choosing a **single day** to buy one stock and choosing a **different day in the future** to sell that stock. Print the maximum profit you can achieve. If no profit is possible, print `0`.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers `prices[0..n-1]`\n\n### Output Format\nSingle integer representing maximum profit.', E'EASY', 2000, 256, E'arrays,greedy,dynamic-programming', E'- $1 \\le n \\le 10^5$\n- $0 \\le prices[i] \\le 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] prices = new int[n];\\n        for (int i = 0; i < n; i++) prices[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Read prices and print max profit\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    prices = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Best Time to Buy and Sell Stock');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'6\n7 1 5 3 6 4\n', E'5', TRUE
FROM problems p WHERE p.title = E'Best Time to Buy and Sell Stock'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'6\n7 1 5 3 6 4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n7 6 4 3 1\n', E'0', TRUE
FROM problems p WHERE p.title = E'Best Time to Buy and Sell Stock'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n7 6 4 3 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n10\n', E'0', FALSE
FROM problems p WHERE p.title = E'Best Time to Buy and Sell Stock'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n10\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n2 4 1 7\n', E'6', FALSE
FROM problems p WHERE p.title = E'Best Time to Buy and Sell Stock'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n2 4 1 7\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Valid Palindrome', E'A phrase is a **palindrome** if, after converting all uppercase letters into lowercase letters and removing all non-alphanumeric characters, it reads the same forward and backward.\n\nGiven a string `s` (a single line), print `true` if it is a palindrome, or `false` otherwise.\n\n### Input Format\n- A single line containing string `s`\n\n### Output Format\nPrint `true` or `false`.', E'EASY', 2000, 256, E'two-pointers,strings', E'- $1 \\le |s| \\le 2 \\times 10^5$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        String s = sc.hasNextLine() ? sc.nextLine() : \\"\\";\\n        // Print true or false\\n    }\\n}", "C": "#include <stdio.h>\\n#include <ctype.h>\\n#include <string.h>\\n\\nint main() {\\n    char s[200005];\\n    if (!fgets(s, sizeof(s), stdin)) return 0;\\n    // Print true or false\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    s = sys.stdin.readline().rstrip(''\\\\n'')\\n    # Print true or false\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Valid Palindrome');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'A man, a plan, a canal: Panama\n', E'true', TRUE
FROM problems p WHERE p.title = E'Valid Palindrome'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'A man, a plan, a canal: Panama\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'race a car\n', E'false', TRUE
FROM problems p WHERE p.title = E'Valid Palindrome'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'race a car\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E' \n', E'true', FALSE
FROM problems p WHERE p.title = E'Valid Palindrome'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E' \n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'0P\n', E'false', FALSE
FROM problems p WHERE p.title = E'Valid Palindrome'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'0P\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Valid Parentheses', E'Given a string `s` containing only `(`, `)`, `{`, `}`, `[` and `]`, print `true` if the input string is valid, otherwise print `false`.\n\n### Input Format\n- A single line string `s`\n\n### Output Format\nPrint `true` or `false`.', E'EASY', 2000, 256, E'stack,strings', E'- $1 \\le |s| \\le 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        String s = sc.hasNext() ? sc.next() : \\"\\";\\n        // Print true or false\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    char s[10005];\\n    if (scanf(\\"%10004s\\", s) != 1) return 0;\\n    // Print true or false\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    s = sys.stdin.read().strip()\\n    # Print true or false\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Valid Parentheses');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'()[]{}\n', E'true', TRUE
FROM problems p WHERE p.title = E'Valid Parentheses'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'()[]{}\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'(]\n', E'false', TRUE
FROM problems p WHERE p.title = E'Valid Parentheses'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'(]\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'([)]\n', E'false', FALSE
FROM problems p WHERE p.title = E'Valid Parentheses'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'([)]\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'{[()]}\n', E'true', FALSE
FROM problems p WHERE p.title = E'Valid Parentheses'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'{[()]}\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Binary Search', E'Given an array of integers `nums` sorted in ascending order and an integer `target`, write a function to search `target` in `nums`. If `target` exists, print its 0-based index; otherwise, print `-1`.\n\nYou must write an algorithm with $O(\\log n)$ runtime complexity.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` sorted space-separated integers\n- Third line: integer `target`\n\n### Output Format\nIndex of `target`, or `-1`.', E'EASY', 2000, 256, E'binary-search,arrays', E'- $1 \\le n \\le 10^4$\n- $-10^4 < nums[i], target < 10^4$\n- All integers in `nums` are unique and sorted in ascending order.', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        int target = sc.nextInt();\\n        // Write your O(log n) binary search\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    int nums[10005];\\n    for (int i = 0; i < n; i++) scanf(\\"%d\\", &nums[i]);\\n    int target;\\n    scanf(\\"%d\\", &target);\\n    // Write your O(log n) binary search\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    target = data[n+1]\\n    # Write your O(log n) binary search\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Binary Search');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'6\n-1 0 3 5 9 12\n9\n', E'4', TRUE
FROM problems p WHERE p.title = E'Binary Search'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'6\n-1 0 3 5 9 12\n9\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'6\n-1 0 3 5 9 12\n2\n', E'-1', TRUE
FROM problems p WHERE p.title = E'Binary Search'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'6\n-1 0 3 5 9 12\n2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n5\n5\n', E'0', FALSE
FROM problems p WHERE p.title = E'Binary Search'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n5\n5\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n5\n-5\n', E'-1', FALSE
FROM problems p WHERE p.title = E'Binary Search'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n5\n-5\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Climbing Stairs', E'You are climbing a staircase. It takes `n` steps to reach the top.\n\nEach time you can either climb `1` or `2` steps. In how many distinct ways can you climb to the top?\n\n### Input Format\n- Single integer `n`\n\n### Output Format\nSingle integer: number of distinct ways.', E'EASY', 2000, 256, E'dynamic-programming,math', E'- $1 \\le n \\le 45$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    n = int(sys.stdin.read().strip())\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Climbing Stairs');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2\n', E'2', TRUE
FROM problems p WHERE p.title = E'Climbing Stairs'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n', E'3', TRUE
FROM problems p WHERE p.title = E'Climbing Stairs'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n', E'1', FALSE
FROM problems p WHERE p.title = E'Climbing Stairs'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'10\n', E'89', FALSE
FROM problems p WHERE p.title = E'Climbing Stairs'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'10\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'45\n', E'1836311903', FALSE
FROM problems p WHERE p.title = E'Climbing Stairs'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'45\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Missing Number', E'Given an array `nums` containing `n` distinct numbers in the range `[0, n]`, print the only number in the range that is missing from the array.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n\n### Output Format\nThe missing integer.', E'EASY', 2000, 256, E'arrays,bit-manipulation,math', E'- $1 \\le n \\le 10^4$\n- $0 \\le nums[i] \\le n$\n- All numbers in `nums` are unique.', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Missing Number');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n3 0 1\n', E'2', TRUE
FROM problems p WHERE p.title = E'Missing Number'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n3 0 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2\n0 1\n', E'2', TRUE
FROM problems p WHERE p.title = E'Missing Number'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2\n0 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'9\n9 6 4 2 3 5 7 0 1\n', E'8', FALSE
FROM problems p WHERE p.title = E'Missing Number'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'9\n9 6 4 2 3 5 7 0 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n1\n', E'0', FALSE
FROM problems p WHERE p.title = E'Missing Number'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n1\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Single Number', E'Given a non-empty array of integers `nums`, every element appears **twice** except for one. Find and print that single one in $O(n)$ time and $O(1)$ extra space.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n\n### Output Format\nThe unique integer.', E'EASY', 2000, 256, E'bit-manipulation,arrays', E'- $1 \\le n \\le 3 \\times 10^4$\n- $-3 \\times 10^4 \\le nums[i] \\le 3 \\times 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        // Write your O(1) space solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your O(1) space solution\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your O(1) space solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Single Number');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n2 2 1\n', E'1', TRUE
FROM problems p WHERE p.title = E'Single Number'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n2 2 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n4 1 2 1 2\n', E'4', TRUE
FROM problems p WHERE p.title = E'Single Number'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n4 1 2 1 2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n1\n', E'1', FALSE
FROM problems p WHERE p.title = E'Single Number'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n-3 -3 7 7 -9\n', E'-9', FALSE
FROM problems p WHERE p.title = E'Single Number'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n-3 -3 7 7 -9\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Counting Bits', E'Given an integer `n`, print an array `ans` of length `n + 1` where `ans[i]` is the number of `1`''s in the binary representation of `i`, separated by spaces.\n\n### Input Format\n- Single integer `n`\n\n### Output Format\n`n + 1` space-separated integers.', E'EASY', 2000, 256, E'bit-manipulation,dynamic-programming', E'- $0 \\le n \\le 10^5$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        // Print space-separated bit counts from 0 to n\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Print space-separated bit counts from 0 to n\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    n = int(sys.stdin.read().strip())\\n    # Print space-separated bit counts from 0 to n\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Counting Bits');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2\n', E'0 1 1', TRUE
FROM problems p WHERE p.title = E'Counting Bits'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n', E'0 1 1 2 1 2', TRUE
FROM problems p WHERE p.title = E'Counting Bits'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'0\n', E'0', FALSE
FROM problems p WHERE p.title = E'Counting Bits'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'8\n', E'0 1 1 2 1 2 2 3 1', FALSE
FROM problems p WHERE p.title = E'Counting Bits'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'8\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Move Zeroes', E'Given an integer array `nums`, move all `0`''s to the end of it while maintaining the relative order of the non-zero elements.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n\n### Output Format\n`n` space-separated integers after moving all zeroes to the end.', E'EASY', 2000, 256, E'arrays,two-pointers', E'- $1 \\le n \\le 10^4$\n- $-2^{31} \\le nums[i] \\le 2^{31} - 1$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your in-place two-pointer solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your two-pointer solution\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your two-pointer solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Move Zeroes');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n0 1 0 3 12\n', E'1 3 12 0 0', TRUE
FROM problems p WHERE p.title = E'Move Zeroes'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n0 1 0 3 12\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n0\n', E'0', TRUE
FROM problems p WHERE p.title = E'Move Zeroes'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n0 0 0 1\n', E'1 0 0 0', FALSE
FROM problems p WHERE p.title = E'Move Zeroes'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n0 0 0 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n4 2 1\n', E'4 2 1', FALSE
FROM problems p WHERE p.title = E'Move Zeroes'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n4 2 1\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Two Sum II - Input Array Is Sorted', E'Given a **1-indexed** array of integers `numbers` that is already **sorted in non-decreasing order**, find two numbers such that they add up to a specific `target` number.\n\nPrint the **1-based** indices `index1 index2` ($1 \\le index1 < index2 \\le n$).\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` sorted integers\n- Third line: integer `target`\n\n### Output Format\nTwo space-separated 1-based indices.', E'MEDIUM', 2000, 256, E'arrays,two-pointers,binary-search', E'- $2 \\le n \\le 3 \\times 10^4$\n- $-1000 \\le numbers[i], target \\le 1000$\n- Exactly one solution exists.', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] numbers = new int[n];\\n        for (int i = 0; i < n; i++) numbers[i] = sc.nextInt();\\n        int target = sc.nextInt();\\n        // Write your O(1) space two-pointer solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    int numbers[30005];\\n    for (int i = 0; i < n; i++) scanf(\\"%d\\", &numbers[i]);\\n    int target;\\n    scanf(\\"%d\\", &target);\\n    // Write your O(1) space two-pointer solution\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    numbers = data[1:n+1]\\n    target = data[n+1]\\n    # Write your O(1) space two-pointer solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Two Sum II - Input Array Is Sorted');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n2 7 11 15\n9\n', E'1 2', TRUE
FROM problems p WHERE p.title = E'Two Sum II - Input Array Is Sorted'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n2 7 11 15\n9\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n2 3 4\n6\n', E'1 3', TRUE
FROM problems p WHERE p.title = E'Two Sum II - Input Array Is Sorted'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n2 3 4\n6\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2\n-1 0\n-1\n', E'1 2', FALSE
FROM problems p WHERE p.title = E'Two Sum II - Input Array Is Sorted'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2\n-1 0\n-1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n-5 -2 0 3 9\n1\n', E'2 4', FALSE
FROM problems p WHERE p.title = E'Two Sum II - Input Array Is Sorted'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n-5 -2 0 3 9\n1\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'3Sum', E'Given an integer array `nums`, print all **unique triplets** `nums[i] nums[j] nums[k]` (in sorted order within each triplet, and triplets sorted lexicographically) such that $i \\ne j$, $i \\ne k$, $j \\ne k$, and `nums[i] + nums[j] + nums[k] == 0`.\n\nIf no such triplets exist, print `NONE`.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n\n### Output Format\nEach unique triplet on its own line (`a b c`), or `NONE`.', E'MEDIUM', 2000, 256, E'arrays,two-pointers,sorting', E'- $3 \\le n \\le 3000$\n- $-10^5 \\le nums[i] \\le 10^5$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Print sorted triplets or NONE\\n    }\\n}", "C": "#include <stdio.h>\\n#include <stdlib.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Print sorted triplets or NONE\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Print sorted triplets or NONE\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'3Sum');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'6\n-1 0 1 2 -1 -4\n', E'-1 -1 2\n-1 0 1', TRUE
FROM problems p WHERE p.title = E'3Sum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'6\n-1 0 1 2 -1 -4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n0 1 1\n', E'NONE', TRUE
FROM problems p WHERE p.title = E'3Sum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n0 1 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n0 0 0\n', E'0 0 0', FALSE
FROM problems p WHERE p.title = E'3Sum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n0 0 0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'6\n-2 0 1 1 2 -2\n', E'-2 0 2\n-2 1 1', FALSE
FROM problems p WHERE p.title = E'3Sum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'6\n-2 0 1 1 2 -2\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Container With Most Water', E'You are given an integer array `height` of length `n`. Find two lines that together with the x-axis form a container such that the container contains the most water. Print the maximum amount of water a container can store.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated heights\n\n### Output Format\nSingle integer: maximum water area.', E'MEDIUM', 2000, 256, E'arrays,two-pointers,greedy', E'- $2 \\le n \\le 10^5$\n- $0 \\le height[i] \\le 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] height = new int[n];\\n        for (int i = 0; i < n; i++) height[i] = sc.nextInt();\\n        // Write your O(n) two-pointer solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your O(n) two-pointer solution\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    height = data[1:n+1]\\n    # Write your O(n) two-pointer solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Container With Most Water');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'9\n1 8 6 2 5 4 8 3 7\n', E'49', TRUE
FROM problems p WHERE p.title = E'Container With Most Water'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'9\n1 8 6 2 5 4 8 3 7\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2\n1 1\n', E'1', TRUE
FROM problems p WHERE p.title = E'Container With Most Water'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2\n1 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n4 3 2 1\n', E'4', FALSE
FROM problems p WHERE p.title = E'Container With Most Water'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n4 3 2 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n0 2 0 4 0\n', E'4', FALSE
FROM problems p WHERE p.title = E'Container With Most Water'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n0 2 0 4 0\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Product of Array Except Self', E'Given an integer array `nums`, print an array `answer` such that `answer[i]` is equal to the product of all the elements of `nums` except `nums[i]`, **without using the division operation** and in $O(n)$ time.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n\n### Output Format\n`n` space-separated integers.', E'MEDIUM', 2000, 256, E'arrays,prefix-sum', E'- $2 \\le n \\le 10^5$\n- $-30 \\le nums[i] \\le 30$\n- Product fits in a 32-bit signed integer.', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your O(n) prefix/suffix solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your O(n) prefix/suffix solution\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your O(n) prefix/suffix solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Product of Array Except Self');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n1 2 3 4\n', E'24 12 8 6', TRUE
FROM problems p WHERE p.title = E'Product of Array Except Self'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n1 2 3 4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n-1 1 0 -3 3\n', E'0 0 9 0 0', TRUE
FROM problems p WHERE p.title = E'Product of Array Except Self'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n-1 1 0 -3 3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2\n0 0\n', E'0 0', FALSE
FROM problems p WHERE p.title = E'Product of Array Except Self'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2\n0 0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n2 5 10\n', E'50 20 10', FALSE
FROM problems p WHERE p.title = E'Product of Array Except Self'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n2 5 10\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Maximum Subarray', E'Given an integer array `nums`, find the contiguous subarray (containing at least one number) which has the **largest sum** and print its sum.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n\n### Output Format\nSingle integer: the maximum subarray sum.', E'MEDIUM', 2000, 256, E'arrays,dynamic-programming,divide-and-conquer', E'- $1 \\le n \\le 10^5$\n- $-10^4 \\le nums[i] \\le 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write Kadane''s algorithm\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write Kadane''s algorithm\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write Kadane''s algorithm\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Maximum Subarray');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'9\n-2 1 -3 4 -1 2 1 -5 4\n', E'6', TRUE
FROM problems p WHERE p.title = E'Maximum Subarray'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'9\n-2 1 -3 4 -1 2 1 -5 4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n-5\n', E'-5', TRUE
FROM problems p WHERE p.title = E'Maximum Subarray'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n-5\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n5 4 -1 7 8\n', E'23', FALSE
FROM problems p WHERE p.title = E'Maximum Subarray'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n5 4 -1 7 8\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n-8 -3 -6 -2\n', E'-2', FALSE
FROM problems p WHERE p.title = E'Maximum Subarray'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n-8 -3 -6 -2\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Longest Substring Without Repeating Characters', E'Given a string `s`, find the length of the **longest substring** without repeating characters.\n\n### Input Format\n- A single line string `s`\n\n### Output Format\nSingle integer: length of the longest substring with all unique characters.', E'MEDIUM', 2000, 256, E'strings,sliding-window,hash-table', E'- $0 \\le |s| \\le 5 \\times 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        String s = sc.hasNextLine() ? sc.nextLine() : \\"\\";\\n        // Write sliding window solution\\n    }\\n}", "C": "#include <stdio.h>\\n#include <string.h>\\n\\nint main() {\\n    char s[50005];\\n    if (!fgets(s, sizeof(s), stdin)) return 0;\\n    // Write sliding window solution\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    s = sys.stdin.readline().rstrip(''\\\\n'')\\n    # Write sliding window solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Longest Substring Without Repeating Characters');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'abcabcbb\n', E'3', TRUE
FROM problems p WHERE p.title = E'Longest Substring Without Repeating Characters'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'abcabcbb\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'bbbbb\n', E'1', TRUE
FROM problems p WHERE p.title = E'Longest Substring Without Repeating Characters'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'bbbbb\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'pwwkew\n', E'3', FALSE
FROM problems p WHERE p.title = E'Longest Substring Without Repeating Characters'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'pwwkew\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'dvdf\n', E'3', FALSE
FROM problems p WHERE p.title = E'Longest Substring Without Repeating Characters'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'dvdf\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Search in Rotated Sorted Array', E'An integer array `nums` sorted in ascending order with distinct values was rotated at an unknown pivot index. Given `nums` and an integer `target`, print the index of `target` if it is in `nums`, or `-1` otherwise, in $O(\\log n)$ time.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n- Third line: integer `target`\n\n### Output Format\n0-based index or `-1`.', E'MEDIUM', 2000, 256, E'binary-search,arrays', E'- $1 \\le n \\le 5000$\n- $-10^4 \\le nums[i], target \\le 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        int target = sc.nextInt();\\n        // Write O(log n) modified binary search\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write O(log n) modified binary search\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    target = data[n+1]\\n    # Write O(log n) modified binary search\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Search in Rotated Sorted Array');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'7\n4 5 6 7 0 1 2\n0\n', E'4', TRUE
FROM problems p WHERE p.title = E'Search in Rotated Sorted Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'7\n4 5 6 7 0 1 2\n0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'7\n4 5 6 7 0 1 2\n3\n', E'-1', TRUE
FROM problems p WHERE p.title = E'Search in Rotated Sorted Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'7\n4 5 6 7 0 1 2\n3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n1\n0\n', E'-1', FALSE
FROM problems p WHERE p.title = E'Search in Rotated Sorted Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n1\n0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n5 1 2 3 4\n1\n', E'1', FALSE
FROM problems p WHERE p.title = E'Search in Rotated Sorted Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n5 1 2 3 4\n1\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Find Minimum in Rotated Sorted Array', E'Given a rotated sorted array `nums` of **unique** elements, find and print the **minimum element** in $O(\\log n)$ time.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n\n### Output Format\nSingle integer: the minimum element.', E'MEDIUM', 2000, 256, E'binary-search,arrays', E'- $1 \\le n \\le 5000$\n- $-5000 \\le nums[i] \\le 5000$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write O(log n) binary search\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write O(log n) binary search\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write O(log n) binary search\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Find Minimum in Rotated Sorted Array');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n3 4 5 1 2\n', E'1', TRUE
FROM problems p WHERE p.title = E'Find Minimum in Rotated Sorted Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n3 4 5 1 2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'7\n4 5 6 7 0 1 2\n', E'0', TRUE
FROM problems p WHERE p.title = E'Find Minimum in Rotated Sorted Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'7\n4 5 6 7 0 1 2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n11 13 15 17\n', E'11', FALSE
FROM problems p WHERE p.title = E'Find Minimum in Rotated Sorted Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n11 13 15 17\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n-7\n', E'-7', FALSE
FROM problems p WHERE p.title = E'Find Minimum in Rotated Sorted Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n-7\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'House Robber', E'You are a professional robber planning to rob houses along a street. Each house has a certain amount of money `nums[i]`, but adjacent houses have security systems connected that will alert the police if two adjacent houses are robbed on the same night.\n\nPrint the **maximum amount of money** you can rob without alerting the police.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated non-negative integers\n\n### Output Format\nSingle integer: maximum money.', E'MEDIUM', 2000, 256, E'dynamic-programming', E'- $1 \\le n \\le 100$\n- $0 \\le nums[i] \\le 400$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write DP solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write DP solution\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write DP solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'House Robber');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n1 2 3 1\n', E'4', TRUE
FROM problems p WHERE p.title = E'House Robber'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n1 2 3 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n2 7 9 3 1\n', E'12', TRUE
FROM problems p WHERE p.title = E'House Robber'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n2 7 9 3 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n2 1 1 2\n', E'4', FALSE
FROM problems p WHERE p.title = E'House Robber'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n2 1 1 2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n5\n', E'5', FALSE
FROM problems p WHERE p.title = E'House Robber'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n5\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Coin Change', E'You are given an integer array `coins` representing coins of different denominations and an integer `amount` representing a total amount of money.\n\nPrint the **fewest number of coins** that you need to make up that amount. If that amount cannot be made up by any combination of the coins, print `-1`.\n\n### Input Format\n- First line: integer `n` (number of coin denominations)\n- Second line: `n` space-separated coin values\n- Third line: integer `amount`\n\n### Output Format\nMinimum number of coins, or `-1`.', E'MEDIUM', 2000, 256, E'dynamic-programming,bfs', E'- $1 \\le n \\le 12$\n- $1 \\le coins[i] \\le 2^{31} - 1$\n- $0 \\le amount \\le 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] coins = new int[n];\\n        for (int i = 0; i < n; i++) coins[i] = sc.nextInt();\\n        int amount = sc.nextInt();\\n        // Write bottom-up DP solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write bottom-up DP solution\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    coins = data[1:n+1]\\n    amount = data[n+1]\\n    # Write bottom-up DP solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Coin Change');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n1 2 5\n11\n', E'3', TRUE
FROM problems p WHERE p.title = E'Coin Change'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n1 2 5\n11\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n2\n3\n', E'-1', TRUE
FROM problems p WHERE p.title = E'Coin Change'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n2\n3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n1\n0\n', E'0', FALSE
FROM problems p WHERE p.title = E'Coin Change'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n1\n0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n186 419 83 408\n6249\n', E'20', FALSE
FROM problems p WHERE p.title = E'Coin Change'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n186 419 83 408\n6249\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Longest Increasing Subsequence', E'Given an integer array `nums`, print the length of the **longest strictly increasing subsequence**.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n\n### Output Format\nSingle integer: length of the LIS.', E'MEDIUM', 2000, 256, E'dynamic-programming,binary-search', E'- $1 \\le n \\le 2500$\n- $-10^4 \\le nums[i] \\le 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write LIS solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write LIS solution\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write LIS solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Longest Increasing Subsequence');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'8\n10 9 2 5 3 7 101 18\n', E'4', TRUE
FROM problems p WHERE p.title = E'Longest Increasing Subsequence'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'8\n10 9 2 5 3 7 101 18\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'6\n0 1 0 3 2 3\n', E'4', TRUE
FROM problems p WHERE p.title = E'Longest Increasing Subsequence'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'6\n0 1 0 3 2 3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'7\n7 7 7 7 7 7 7\n', E'1', FALSE
FROM problems p WHERE p.title = E'Longest Increasing Subsequence'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'7\n7 7 7 7 7 7 7\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n5 4 3 2 1\n', E'1', FALSE
FROM problems p WHERE p.title = E'Longest Increasing Subsequence'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n5 4 3 2 1\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Jump Game', E'You are given an integer array `nums`. You are initially positioned at the array''s **first index**, and each element in the array represents your maximum jump length at that position.\n\nPrint `true` if you can reach the last index, or `false` otherwise.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated non-negative integers\n\n### Output Format\nPrint `true` or `false`.', E'MEDIUM', 2000, 256, E'greedy,arrays,dynamic-programming', E'- $1 \\le n \\le 10^4$\n- $0 \\le nums[i] \\le 10^5$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write greedy solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write greedy solution\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write greedy solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Jump Game');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n2 3 1 1 4\n', E'true', TRUE
FROM problems p WHERE p.title = E'Jump Game'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n2 3 1 1 4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n3 2 1 0 4\n', E'false', TRUE
FROM problems p WHERE p.title = E'Jump Game'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n3 2 1 0 4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n0\n', E'true', FALSE
FROM problems p WHERE p.title = E'Jump Game'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n0 2 3\n', E'false', FALSE
FROM problems p WHERE p.title = E'Jump Game'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n0 2 3\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Merge Intervals', E'Given an array of `n` intervals `[start_i, end_i]`, merge all overlapping intervals, and print the resulting non-overlapping intervals sorted by start time.\n\n### Input Format\n- First line: integer `n`\n- Next `n` lines: two space-separated integers `start_i end_i`\n\n### Output Format\nEach merged interval `start end` on its own line.', E'MEDIUM', 2000, 256, E'arrays,sorting,intervals', E'- $1 \\le n \\le 10^4$\n- $0 \\le start_i \\le end_i \\le 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[][] intervals = new int[n][2];\\n        for (int i = 0; i < n; i++) {\\n            intervals[i][0] = sc.nextInt();\\n            intervals[i][1] = sc.nextInt();\\n        }\\n        // Sort and merge intervals\\n    }\\n}", "C": "#include <stdio.h>\\n#include <stdlib.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Sort and merge intervals\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    intervals = [[data[1 + 2*i], data[2 + 2*i]] for i in range(n)]\\n    # Sort and merge intervals\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Merge Intervals');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n1 3\n2 6\n8 10\n15 18\n', E'1 6\n8 10\n15 18', TRUE
FROM problems p WHERE p.title = E'Merge Intervals'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n1 3\n2 6\n8 10\n15 18\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2\n1 4\n4 5\n', E'1 5', TRUE
FROM problems p WHERE p.title = E'Merge Intervals'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2\n1 4\n4 5\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2\n1 4\n0 4\n', E'0 4', FALSE
FROM problems p WHERE p.title = E'Merge Intervals'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2\n1 4\n0 4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n1 10\n2 3\n4 8\n', E'1 10', FALSE
FROM problems p WHERE p.title = E'Merge Intervals'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n1 10\n2 3\n4 8\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Daily Temperatures', E'Given an array of integers `temperatures` representing daily temperatures, print an array `answer` such that `answer[i]` is the number of days you have to wait after the `i`-th day to get a warmer temperature. If there is no future day for which this is possible, keep `answer[i] == 0`.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated temperatures\n\n### Output Format\n`n` space-separated integers.', E'MEDIUM', 2000, 256, E'stack,monotonic-stack,arrays', E'- $1 \\le n \\le 10^5$\n- $30 \\le temperatures[i] \\le 100$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] temps = new int[n];\\n        for (int i = 0; i < n; i++) temps[i] = sc.nextInt();\\n        // Write monotonic stack solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write monotonic stack solution\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    temps = data[1:n+1]\\n    # Write monotonic stack solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Daily Temperatures');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'8\n73 74 75 71 69 72 76 73\n', E'1 1 4 2 1 1 0 0', TRUE
FROM problems p WHERE p.title = E'Daily Temperatures'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'8\n73 74 75 71 69 72 76 73\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n30 40 50 60\n', E'1 1 1 0', TRUE
FROM problems p WHERE p.title = E'Daily Temperatures'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n30 40 50 60\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n30 60 90\n', E'1 1 0', FALSE
FROM problems p WHERE p.title = E'Daily Temperatures'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n30 60 90\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n90 80 70 60\n', E'0 0 0 0', FALSE
FROM problems p WHERE p.title = E'Daily Temperatures'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n90 80 70 60\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Number of Islands', E'Given an `m x n` 2D binary grid representing a map of `''1''`s (land) and `''0''`s (water), print the **number of islands**. An island is surrounded by water and is formed by connecting adjacent lands horizontally or vertically.\n\n### Input Format\n- First line: two space-separated integers `m n`\n- Next `m` lines: a string of length `n` consisting of `''0''` and `''1''`\n\n### Output Format\nSingle integer: number of islands.', E'MEDIUM', 2000, 256, E'graphs,dfs,bfs,matrix', E'- $1 \\le m, n \\le 300$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int m = sc.nextInt();\\n        int n = sc.nextInt();\\n        char[][] grid = new char[m][n];\\n        for (int i = 0; i < m; i++) grid[i] = sc.next().toCharArray();\\n        // Write DFS/BFS flood fill\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int m, n;\\n    if (scanf(\\"%d %d\\", &m, &n) != 2) return 0;\\n    // Write DFS/BFS flood fill\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    lines = sys.stdin.read().split()\\n    if not lines:\\n        return\\n    m, n = int(lines[0]), int(lines[1])\\n    grid = [list(lines[2 + i]) for i in range(m)]\\n    # Write DFS/BFS flood fill\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Number of Islands');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4 5\n11110\n11010\n11000\n00000\n', E'1', TRUE
FROM problems p WHERE p.title = E'Number of Islands'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4 5\n11110\n11010\n11000\n00000\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4 5\n11000\n11000\n00100\n00011\n', E'3', TRUE
FROM problems p WHERE p.title = E'Number of Islands'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4 5\n11000\n11000\n00100\n00011\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1 1\n0\n', E'0', FALSE
FROM problems p WHERE p.title = E'Number of Islands'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1 1\n0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2 2\n10\n01\n', E'2', FALSE
FROM problems p WHERE p.title = E'Number of Islands'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2 2\n10\n01\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Course Schedule', E'There are a total of `numCourses` courses labeled from `0` to `numCourses - 1`. You are given `m` prerequisite pairs `a b` indicating that you must take course `b` first if you want to take course `a`.\n\nPrint `true` if you can finish all courses, otherwise `false`.\n\n### Input Format\n- First line: `numCourses m`\n- Next `m` lines: two integers `a b`\n\n### Output Format\nPrint `true` or `false`.', E'MEDIUM', 2000, 256, E'graphs,topological-sort,bfs', E'- $1 \\le numCourses \\le 2000$\n- $0 \\le m \\le 5000$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int numCourses = sc.nextInt();\\n        int m = sc.nextInt();\\n        // Read m pairs and check for cycle via Kahn''s BFS / DFS\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int numCourses, m;\\n    if (scanf(\\"%d %d\\", &numCourses, &m) != 2) return 0;\\n    // Read m pairs and check for cycle\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    num_courses, m = data[0], data[1]\\n    # Read m pairs and check for cycle\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Course Schedule');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2 1\n1 0\n', E'true', TRUE
FROM problems p WHERE p.title = E'Course Schedule'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2 1\n1 0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2 2\n1 0\n0 1\n', E'false', TRUE
FROM problems p WHERE p.title = E'Course Schedule'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2 2\n1 0\n0 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4 3\n1 0\n2 1\n3 2\n', E'true', FALSE
FROM problems p WHERE p.title = E'Course Schedule'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4 3\n1 0\n2 1\n3 2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3 0\n', E'true', FALSE
FROM problems p WHERE p.title = E'Course Schedule'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3 0\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Kth Largest Element in an Array', E'Given an integer array `nums` and an integer `k`, print the `k`-th largest element in the array (in sorted order, not the `k`-th distinct element).\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n- Third line: integer `k`\n\n### Output Format\nSingle integer: the `k`-th largest element.', E'MEDIUM', 2000, 256, E'heap,sorting,arrays', E'- $1 \\le k \\le n \\le 10^5$\n- $-10^4 \\le nums[i] \\le 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        int k = sc.nextInt();\\n        // Write heap or quickselect solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write heap or sorting solution\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    k = data[n+1]\\n    # Write heap or quickselect solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Kth Largest Element in an Array');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'6\n3 2 1 5 6 4\n2\n', E'5', TRUE
FROM problems p WHERE p.title = E'Kth Largest Element in an Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'6\n3 2 1 5 6 4\n2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'9\n3 2 3 1 2 4 5 5 6\n4\n', E'4', TRUE
FROM problems p WHERE p.title = E'Kth Largest Element in an Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'9\n3 2 3 1 2 4 5 5 6\n4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n-10\n1\n', E'-10', FALSE
FROM problems p WHERE p.title = E'Kth Largest Element in an Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n-10\n1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n7 7 7 7 7\n3\n', E'7', FALSE
FROM problems p WHERE p.title = E'Kth Largest Element in an Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n7 7 7 7 7\n3\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Trapping Rain Water', E'Given `n` non-negative integers representing an elevation map where the width of each bar is `1`, compute how much water it can trap after raining.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated non-negative integers\n\n### Output Format\nSingle integer: total units of trapped rain water.', E'HARD', 2000, 256, E'two-pointers,stack,arrays,dynamic-programming', E'- $1 \\le n \\le 2 \\times 10^4$\n- $0 \\le height[i] \\le 10^5$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] height = new int[n];\\n        for (int i = 0; i < n; i++) height[i] = sc.nextInt();\\n        // Write O(n) two-pointer solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write O(n) two-pointer solution\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    height = data[1:n+1]\\n    # Write O(n) two-pointer solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Trapping Rain Water');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'12\n0 1 0 2 1 0 1 3 2 1 2 1\n', E'6', TRUE
FROM problems p WHERE p.title = E'Trapping Rain Water'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'12\n0 1 0 2 1 0 1 3 2 1 2 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'6\n4 2 0 3 2 5\n', E'9', TRUE
FROM problems p WHERE p.title = E'Trapping Rain Water'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'6\n4 2 0 3 2 5\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n1 2 3\n', E'0', FALSE
FROM problems p WHERE p.title = E'Trapping Rain Water'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n1 2 3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n5 0 0 0 5\n', E'15', FALSE
FROM problems p WHERE p.title = E'Trapping Rain Water'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n5 0 0 0 5\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Edit Distance', E'Given two strings `word1` and `word2`, print the **minimum number of operations** required to convert `word1` to `word2`.\n\nYou have the following three operations permitted on a word:\n- Insert a character\n- Delete a character\n- Replace a character\n\n### Input Format\n- First line: `word1`\n- Second line: `word2`\n\n### Output Format\nSingle integer: minimum edit distance.', E'HARD', 2000, 256, E'dynamic-programming,strings', E'- $0 \\le |word1|, |word2| \\le 500$\n- Strings consist of lowercase English letters.', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        String word1 = sc.hasNextLine() ? sc.nextLine() : \\"\\";\\n        String word2 = sc.hasNextLine() ? sc.nextLine() : \\"\\";\\n        // Write 2D/1D DP solution\\n    }\\n}", "C": "#include <stdio.h>\\n#include <string.h>\\n\\nint main() {\\n    char w1[505] = \\"\\", w2[505] = \\"\\";\\n    if (!fgets(w1, sizeof(w1), stdin)) return 0;\\n    fgets(w2, sizeof(w2), stdin);\\n    // Write DP solution\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    lines = sys.stdin.read().splitlines()\\n    word1 = lines[0] if len(lines) > 0 else \\"\\"\\n    word2 = lines[1] if len(lines) > 1 else \\"\\"\\n    # Write DP solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Edit Distance');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'horse\nros\n', E'3', TRUE
FROM problems p WHERE p.title = E'Edit Distance'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'horse\nros\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'intention\nexecution\n', E'5', TRUE
FROM problems p WHERE p.title = E'Edit Distance'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'intention\nexecution\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'abc\nabc\n', E'0', FALSE
FROM problems p WHERE p.title = E'Edit Distance'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'abc\nabc\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'\nabc\n', E'3', FALSE
FROM problems p WHERE p.title = E'Edit Distance'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'\nabc\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Majority Element', E'Given an array `nums` of size `n`, print the **majority element** (the element that appears more than $\\lfloor n / 2 \\rfloor$ times).\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n\n### Output Format\nSingle integer: the majority element.', E'EASY', 2000, 256, E'arrays,hash-table,divide-and-conquer', E'- $1 \\le n \\le 5 \\times 10^4$\n- $-10^9 \\le nums[i] \\le 10^9$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Majority Element');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n3 2 3\n', E'3', TRUE
FROM problems p WHERE p.title = E'Majority Element'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n3 2 3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'7\n2 2 1 1 1 2 2\n', E'2', TRUE
FROM problems p WHERE p.title = E'Majority Element'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'7\n2 2 1 1 1 2 2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n-5\n', E'-5', FALSE
FROM problems p WHERE p.title = E'Majority Element'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n-5\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n1 9 1 1 2\n', E'1', FALSE
FROM problems p WHERE p.title = E'Majority Element'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n1 9 1 1 2\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Subarray Sum Equals K', E'Given an array of integers `nums` and an integer `k`, print the total number of continuous subarrays whose sum equals `k`.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n- Third line: integer `k`\n\n### Output Format\nSingle integer: count of subarrays.', E'MEDIUM', 2000, 256, E'arrays,hash-table,prefix-sum', E'- $1 \\le n \\le 2 \\times 10^4$\n- $-1000 \\le nums[i] \\le 1000$\n- $-10^7 \\le k \\le 10^7$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Subarray Sum Equals K');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n1 1 1\n2\n', E'2', TRUE
FROM problems p WHERE p.title = E'Subarray Sum Equals K'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n1 1 1\n2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n1 2 3\n3\n', E'2', TRUE
FROM problems p WHERE p.title = E'Subarray Sum Equals K'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n1 2 3\n3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n1 -1 1 -1\n0\n', E'4', FALSE
FROM problems p WHERE p.title = E'Subarray Sum Equals K'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n1 -1 1 -1\n0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n5\n0\n', E'0', FALSE
FROM problems p WHERE p.title = E'Subarray Sum Equals K'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n5\n0\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Top K Frequent Elements', E'Given an integer array `nums` and an integer `k`, print the `k` most frequent elements **sorted in ascending order**.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n- Third line: integer `k`\n\n### Output Format\n`k` space-separated integers in ascending order.', E'MEDIUM', 2000, 256, E'arrays,hash-table,heap,sorting', E'- $1 \\le n \\le 10^5$\n- $1 \\le k \\le$ number of unique elements', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Top K Frequent Elements');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'6\n1 1 1 2 2 3\n2\n', E'1 2', TRUE
FROM problems p WHERE p.title = E'Top K Frequent Elements'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'6\n1 1 1 2 2 3\n2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n1\n1\n', E'1', TRUE
FROM problems p WHERE p.title = E'Top K Frequent Elements'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n1\n1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'7\n4 4 1 2 2 2 3\n2\n', E'2 4', FALSE
FROM problems p WHERE p.title = E'Top K Frequent Elements'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'7\n4 4 1 2 2 2 3\n2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n-1 -1 2 2 3\n2\n', E'-1 2', FALSE
FROM problems p WHERE p.title = E'Top K Frequent Elements'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n-1 -1 2 2 3\n2\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Longest Consecutive Sequence', E'Given an unsorted array of integers `nums`, print the length of the longest consecutive elements sequence in $O(n)$ time.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers (may be empty if `n = 0`)\n\n### Output Format\nSingle integer: length of longest consecutive sequence.', E'MEDIUM', 2000, 256, E'arrays,hash-table,union-find', E'- $0 \\le n \\le 10^5$\n- $-10^9 \\le nums[i] \\le 10^9$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Longest Consecutive Sequence');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'6\n100 4 200 1 3 2\n', E'4', TRUE
FROM problems p WHERE p.title = E'Longest Consecutive Sequence'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'6\n100 4 200 1 3 2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'10\n0 3 7 2 5 8 4 6 0 1\n', E'9', TRUE
FROM problems p WHERE p.title = E'Longest Consecutive Sequence'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'10\n0 3 7 2 5 8 4 6 0 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'0\n', E'0', FALSE
FROM problems p WHERE p.title = E'Longest Consecutive Sequence'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n1 2 0 1\n', E'3', FALSE
FROM problems p WHERE p.title = E'Longest Consecutive Sequence'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n1 2 0 1\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Rotate Array', E'Given an integer array `nums`, rotate the array to the right by `k` steps, where `k` is non-negative.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n- Third line: integer `k`\n\n### Output Format\n`n` space-separated integers after rotation.', E'MEDIUM', 2000, 256, E'arrays,two-pointers,math', E'- $1 \\le n \\le 10^5$\n- $0 \\le k \\le 10^5$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Rotate Array');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'7\n1 2 3 4 5 6 7\n3\n', E'5 6 7 1 2 3 4', TRUE
FROM problems p WHERE p.title = E'Rotate Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'7\n1 2 3 4 5 6 7\n3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n-1 -100 3 99\n2\n', E'3 99 -1 -100', TRUE
FROM problems p WHERE p.title = E'Rotate Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n-1 -100 3 99\n2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n1 2 3\n6\n', E'1 2 3', FALSE
FROM problems p WHERE p.title = E'Rotate Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n1 2 3\n6\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n42\n5\n', E'42', FALSE
FROM problems p WHERE p.title = E'Rotate Array'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n42\n5\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Sort Colors', E'Given an array `nums` with `n` objects colored red (`0`), white (`1`), or blue (`2`), sort them in-place so that objects of the same color are adjacent, in the order `0`, `1`, `2`.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` integers in `{0, 1, 2}`\n\n### Output Format\nSorted `n` integers.', E'MEDIUM', 2000, 256, E'arrays,two-pointers,sorting', E'- $1 \\le n \\le 300$\n- $nums[i] \\in \\{0, 1, 2\\}$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Sort Colors');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'6\n2 0 2 1 1 0\n', E'0 0 1 1 2 2', TRUE
FROM problems p WHERE p.title = E'Sort Colors'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'6\n2 0 2 1 1 0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n2 0 1\n', E'0 1 2', TRUE
FROM problems p WHERE p.title = E'Sort Colors'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n2 0 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n0\n', E'0', FALSE
FROM problems p WHERE p.title = E'Sort Colors'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n2 2 1 0\n', E'0 1 2 2', FALSE
FROM problems p WHERE p.title = E'Sort Colors'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n2 2 1 0\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'First Missing Positive', E'Given an unsorted integer array `nums`, print the **smallest positive integer** that is not present in `nums`, in $O(n)$ time and $O(1)$ auxiliary space.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n\n### Output Format\nSmallest missing positive integer.', E'HARD', 2000, 256, E'arrays,hash-table', E'- $1 \\le n \\le 10^5$\n- $-2^{31} \\le nums[i] \\le 2^{31} - 1$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'First Missing Positive');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n1 2 0\n', E'3', TRUE
FROM problems p WHERE p.title = E'First Missing Positive'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n1 2 0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n3 4 -1 1\n', E'2', TRUE
FROM problems p WHERE p.title = E'First Missing Positive'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n3 4 -1 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n7 8 9 11 12\n', E'1', FALSE
FROM problems p WHERE p.title = E'First Missing Positive'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n7 8 9 11 12\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n1 2 3\n', E'4', FALSE
FROM problems p WHERE p.title = E'First Missing Positive'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n1 2 3\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Group Anagrams', E'Given an array of `n` strings, group the anagrams together. Sort words inside each group alphabetically, and sort groups by `(group size, first word)`.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated lowercase strings\n\n### Output Format\nEach anagram group on its own line.', E'MEDIUM', 2000, 256, E'arrays,hash-table,strings,sorting', E'- $1 \\le n \\le 10^4$\n- $1 \\le |word| \\le 100$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        String[] strs = new String[n];\\n        for (int i = 0; i < n; i++) strs[i] = sc.next();\\n        // Group and print sorted anagram groups\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = sys.stdin.read().split()\\n    if not data:\\n        return\\n    n = int(data[0])\\n    strs = data[1:n+1]\\n    # Group and print sorted anagram groups\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Group Anagrams');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'6\neat tea tan ate nat bat\n', E'bat\nnat tan\nate eat tea', TRUE
FROM problems p WHERE p.title = E'Group Anagrams'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'6\neat tea tan ate nat bat\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\na\n', E'a', TRUE
FROM problems p WHERE p.title = E'Group Anagrams'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\na\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\nab ba cd dc\n', E'ab ba\ncd dc', FALSE
FROM problems p WHERE p.title = E'Group Anagrams'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\nab ba cd dc\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\nabc bca cab\n', E'abc bca cab', FALSE
FROM problems p WHERE p.title = E'Group Anagrams'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\nabc bca cab\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Evaluate Reverse Polish Notation', E'Evaluate the value of an arithmetic expression in **Reverse Polish Notation**. Valid operators are `+`, `-`, `*`, and `/`. Division between two integers truncates toward zero.\n\n### Input Format\n- First line: integer `n` (number of tokens)\n- Second line: `n` space-separated tokens\n\n### Output Format\nSingle integer: evaluated result.', E'MEDIUM', 2000, 256, E'stack,math,arrays', E'- $1 \\le n \\le 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        String[] tokens = new String[n];\\n        for (int i = 0; i < n; i++) tokens[i] = sc.next();\\n        // Evaluate RPN using a stack\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = sys.stdin.read().split()\\n    if not data:\\n        return\\n    n = int(data[0])\\n    tokens = data[1:n+1]\\n    # Evaluate RPN using a stack\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Evaluate Reverse Polish Notation');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n2 1 + 3 *\n', E'9', TRUE
FROM problems p WHERE p.title = E'Evaluate Reverse Polish Notation'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n2 1 + 3 *\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n4 13 5 / +\n', E'6', TRUE
FROM problems p WHERE p.title = E'Evaluate Reverse Polish Notation'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n4 13 5 / +\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'13\n10 6 9 3 + -11 * / * 17 + 5 +\n', E'22', FALSE
FROM problems p WHERE p.title = E'Evaluate Reverse Polish Notation'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'13\n10 6 9 3 + -11 * / * 17 + 5 +\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n6 -132 /\n', E'0', FALSE
FROM problems p WHERE p.title = E'Evaluate Reverse Polish Notation'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n6 -132 /\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Largest Rectangle in Histogram', E'Given an array of integers `heights` representing the histogram''s bar height where the width of each bar is `1`, print the area of the **largest rectangle** in the histogram.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated non-negative integers\n\n### Output Format\nSingle integer: maximum rectangle area.', E'HARD', 2000, 256, E'stack,monotonic-stack,arrays', E'- $1 \\le n \\le 10^5$\n- $0 \\le heights[i] \\le 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Largest Rectangle in Histogram');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'6\n2 1 5 6 2 3\n', E'10', TRUE
FROM problems p WHERE p.title = E'Largest Rectangle in Histogram'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'6\n2 1 5 6 2 3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2\n2 4\n', E'4', TRUE
FROM problems p WHERE p.title = E'Largest Rectangle in Histogram'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2\n2 4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n7\n', E'7', FALSE
FROM problems p WHERE p.title = E'Largest Rectangle in Histogram'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n7\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n6 2 5 4 5\n', E'12', FALSE
FROM problems p WHERE p.title = E'Largest Rectangle in Histogram'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n6 2 5 4 5\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Sliding Window Maximum', E'Given an integer array `nums` and a sliding window of size `k` moving from the very left to the very right, print the maximum value in each window.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n- Third line: integer `k`\n\n### Output Format\n`n - k + 1` space-separated integers.', E'HARD', 2000, 256, E'sliding-window,queue,monotonic-stack,heap', E'- $1 \\le k \\le n \\le 10^5$\n- $-10^4 \\le nums[i] \\le 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Sliding Window Maximum');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'8\n1 3 -1 -3 5 3 6 7\n3\n', E'3 3 5 5 6 7', TRUE
FROM problems p WHERE p.title = E'Sliding Window Maximum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'8\n1 3 -1 -3 5 3 6 7\n3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n1\n1\n', E'1', TRUE
FROM problems p WHERE p.title = E'Sliding Window Maximum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n1\n1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n9 8 7 6\n2\n', E'9 8 7', FALSE
FROM problems p WHERE p.title = E'Sliding Window Maximum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n9 8 7 6\n2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n1 2 3 4 5\n3\n', E'3 4 5', FALSE
FROM problems p WHERE p.title = E'Sliding Window Maximum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n1 2 3 4 5\n3\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Minimum Window Substring', E'Given two strings `s` and `t`, print the **minimum window substring** of `s` such that every character in `t` (including duplicates) is included in the window. If no such substring exists, print `NONE`.\n\n### Input Format\n- First line: string `s`\n- Second line: string `t`\n\n### Output Format\nThe minimum window substring, or `NONE`.', E'HARD', 2000, 256, E'strings,sliding-window,hash-table', E'- $1 \\le |s|, |t| \\le 10^5$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        String s = sc.next();\\n        String t = sc.next();\\n        // Write sliding window solution (print NONE if not found)\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    lines = sys.stdin.read().splitlines()\\n    if len(lines) < 2:\\n        return\\n    s, t = lines[0].strip(), lines[1].strip()\\n    # Write sliding window solution (print NONE if not found)\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Minimum Window Substring');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'ADOBECODEBANC\nABC\n', E'BANC', TRUE
FROM problems p WHERE p.title = E'Minimum Window Substring'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'ADOBECODEBANC\nABC\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'a\na\n', E'a', TRUE
FROM problems p WHERE p.title = E'Minimum Window Substring'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'a\na\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'a\naa\n', E'NONE', FALSE
FROM problems p WHERE p.title = E'Minimum Window Substring'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'a\naa\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'ab\nb\n', E'b', FALSE
FROM problems p WHERE p.title = E'Minimum Window Substring'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'ab\nb\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Longest Repeating Character Replacement', E'Given a string `s` of uppercase English letters and an integer `k`, you can replace at most `k` characters with any uppercase letter. Print the length of the longest substring containing the same letter you can get after performing at most `k` replacements.\n\n### Input Format\n- First line: string `s`\n- Second line: integer `k`\n\n### Output Format\nSingle integer: maximum length.', E'MEDIUM', 2000, 256, E'strings,sliding-window,hash-table', E'- $1 \\le |s| \\le 10^5$\n- $0 \\le k \\le |s|$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        String s = sc.next();\\n        int k = sc.nextInt();\\n        // Write sliding window solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    lines = sys.stdin.read().splitlines()\\n    s, k = lines[0].strip(), int(lines[1].strip())\\n    # Write sliding window solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Longest Repeating Character Replacement');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'ABAB\n2\n', E'4', TRUE
FROM problems p WHERE p.title = E'Longest Repeating Character Replacement'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'ABAB\n2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'AABABBA\n1\n', E'4', TRUE
FROM problems p WHERE p.title = E'Longest Repeating Character Replacement'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'AABABBA\n1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'AAAA\n0\n', E'4', FALSE
FROM problems p WHERE p.title = E'Longest Repeating Character Replacement'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'AAAA\n0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'ABCD\n0\n', E'1', FALSE
FROM problems p WHERE p.title = E'Longest Repeating Character Replacement'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'ABCD\n0\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Koko Eating Bananas', E'Koko loves to eat bananas. There are `n` piles of bananas, the `i`-th pile has `piles[i]` bananas. The guards will come back in `h` hours. Print the **minimum integer** eating speed `k` (bananas per hour) such that she can eat all the bananas within `h` hours.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated pile sizes\n- Third line: integer `h`\n\n### Output Format\nMinimum integer `k`.', E'MEDIUM', 2000, 256, E'binary-search,arrays', E'- $1 \\le n \\le 10^4$\n- $n \\le h \\le 10^9$\n- $1 \\le piles[i] \\le 10^9$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Koko Eating Bananas');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n3 6 7 11\n8\n', E'4', TRUE
FROM problems p WHERE p.title = E'Koko Eating Bananas'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n3 6 7 11\n8\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n30 11 23 4 20\n5\n', E'30', TRUE
FROM problems p WHERE p.title = E'Koko Eating Bananas'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n30 11 23 4 20\n5\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n30 11 23 4 20\n6\n', E'23', FALSE
FROM problems p WHERE p.title = E'Koko Eating Bananas'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n30 11 23 4 20\n6\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n1000000000\n2\n', E'500000000', FALSE
FROM problems p WHERE p.title = E'Koko Eating Bananas'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n1000000000\n2\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Search a 2D Matrix', E'You are given an `m x n` integer matrix where each row is sorted in non-decreasing order and the first integer of each row is greater than the last integer of the previous row. Print `true` if `target` is in the matrix, or `false` otherwise.\n\n### Input Format\n- First line: `m n`\n- Next `m` lines: `n` space-separated integers\n- Last line: `target`\n\n### Output Format\nPrint `true` or `false`.', E'MEDIUM', 2000, 256, E'binary-search,matrix', E'- $1 \\le m, n \\le 100$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int m = sc.nextInt(), n = sc.nextInt();\\n        int[][] mat = new int[m][n];\\n        for (int i = 0; i < m; i++)\\n            for (int j = 0; j < n; j++) mat[i][j] = sc.nextInt();\\n        int target = sc.nextInt();\\n        // Write O(log(m*n)) binary search\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Search a 2D Matrix');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3 4\n1 3 5 7\n10 11 16 20\n23 30 34 60\n3\n', E'true', TRUE
FROM problems p WHERE p.title = E'Search a 2D Matrix'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3 4\n1 3 5 7\n10 11 16 20\n23 30 34 60\n3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3 4\n1 3 5 7\n10 11 16 20\n23 30 34 60\n13\n', E'false', TRUE
FROM problems p WHERE p.title = E'Search a 2D Matrix'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3 4\n1 3 5 7\n10 11 16 20\n23 30 34 60\n13\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1 1\n5\n5\n', E'true', FALSE
FROM problems p WHERE p.title = E'Search a 2D Matrix'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1 1\n5\n5\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1 1\n5\n0\n', E'false', FALSE
FROM problems p WHERE p.title = E'Search a 2D Matrix'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1 1\n5\n0\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Find Peak Element', E'A peak element is an element that is strictly greater than its neighbors (assuming `nums[-1] = nums[n] = -infinity`). Given an array `nums` where `nums[i] != nums[i+1]`, find a peak element using $O(\\log n)$ binary search and print its **value**.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n\n### Output Format\nValue of a peak element.', E'MEDIUM', 2000, 256, E'binary-search,arrays', E'- $1 \\le n \\le 1000$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Find Peak Element');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n1 2 3 1\n', E'3', TRUE
FROM problems p WHERE p.title = E'Find Peak Element'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n1 2 3 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n10\n', E'10', TRUE
FROM problems p WHERE p.title = E'Find Peak Element'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n10\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n1 2 3 4 5\n', E'5', FALSE
FROM problems p WHERE p.title = E'Find Peak Element'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n1 2 3 4 5\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n5 4 3 2 1\n', E'5', FALSE
FROM problems p WHERE p.title = E'Find Peak Element'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n5 4 3 2 1\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Median of Two Sorted Arrays', E'Given two sorted arrays `nums1` and `nums2` of size `m` and `n`, print the **median** of the two sorted arrays formatted to **5 decimal places** (e.g., `2.00000`, `2.50000`), in $O(\\log(m+n))$ time.\n\n### Input Format\n- First line: `m n`\n- Second line: `m` sorted integers (omit/empty if `m = 0`)\n- Third line: `n` sorted integers\n\n### Output Format\nMedian formatted with 5 decimal places.', E'HARD', 2000, 256, E'binary-search,arrays,divide-and-conquer', E'- $0 \\le m, n \\le 1000$\n- $1 \\le m + n \\le 2000$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int m = sc.nextInt(), n = sc.nextInt();\\n        int[] a = new int[m], b = new int[n];\\n        for (int i = 0; i < m; i++) a[i] = sc.nextInt();\\n        for (int i = 0; i < n; i++) b[i] = sc.nextInt();\\n        // Print median formatted to 5 decimal places: System.out.printf(\\"%.5f%n\\", ans);\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Median of Two Sorted Arrays');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2 1\n1 3\n2\n', E'2.00000', TRUE
FROM problems p WHERE p.title = E'Median of Two Sorted Arrays'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2 1\n1 3\n2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2 2\n1 2\n3 4\n', E'2.50000', TRUE
FROM problems p WHERE p.title = E'Median of Two Sorted Arrays'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2 2\n1 2\n3 4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'0 1\n1\n', E'1.00000', FALSE
FROM problems p WHERE p.title = E'Median of Two Sorted Arrays'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'0 1\n1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2 2\n0 0\n0 0\n', E'0.00000', FALSE
FROM problems p WHERE p.title = E'Median of Two Sorted Arrays'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2 2\n0 0\n0 0\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Longest Palindromic Substring', E'Given a string `s`, print the **longest palindromic substring** in `s`. If multiple exist of the same maximum length, print the earliest one.\n\n### Input Format\n- Single line string `s`\n\n### Output Format\nLongest palindromic substring.', E'MEDIUM', 2000, 256, E'strings,dynamic-programming,two-pointers', E'- $1 \\le |s| \\le 1000$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        String s = sc.next();\\n        // Expand around center or DP\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    s = sys.stdin.read().strip()\\n    # Expand around center or DP\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Longest Palindromic Substring');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'babad\n', E'bab', TRUE
FROM problems p WHERE p.title = E'Longest Palindromic Substring'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'babad\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'cbbd\n', E'bb', TRUE
FROM problems p WHERE p.title = E'Longest Palindromic Substring'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'cbbd\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'a\n', E'a', FALSE
FROM problems p WHERE p.title = E'Longest Palindromic Substring'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'a\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'racecar\n', E'racecar', FALSE
FROM problems p WHERE p.title = E'Longest Palindromic Substring'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'racecar\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Palindromic Substrings', E'Given a string `s`, print the **number of palindromic substrings** in it.\n\n### Input Format\n- Single line string `s`\n\n### Output Format\nSingle integer: count of palindromic substrings.', E'MEDIUM', 2000, 256, E'strings,dynamic-programming', E'- $1 \\le |s| \\le 1000$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        String s = sc.next();\\n        // Count palindromic substrings\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    s = sys.stdin.read().strip()\\n    # Count palindromic substrings\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Palindromic Substrings');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'abc\n', E'3', TRUE
FROM problems p WHERE p.title = E'Palindromic Substrings'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'abc\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'aaa\n', E'6', TRUE
FROM problems p WHERE p.title = E'Palindromic Substrings'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'aaa\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'abba\n', E'6', FALSE
FROM problems p WHERE p.title = E'Palindromic Substrings'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'abba\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'a\n', E'1', FALSE
FROM problems p WHERE p.title = E'Palindromic Substrings'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'a\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'House Robber II', E'All houses at this place are arranged in a **circle** (the first house is adjacent to the last one). Given `nums` where `nums[i]` is the money in the `i`-th house, print the maximum amount you can rob without robbing two adjacent houses.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated non-negative integers\n\n### Output Format\nSingle integer: maximum money.', E'MEDIUM', 2000, 256, E'dynamic-programming', E'- $1 \\le n \\le 100$\n- $0 \\le nums[i] \\le 1000$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'House Robber II');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n2 3 2\n', E'3', TRUE
FROM problems p WHERE p.title = E'House Robber II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n2 3 2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n1 2 3 1\n', E'4', TRUE
FROM problems p WHERE p.title = E'House Robber II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n1 2 3 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n1 2 3\n', E'3', FALSE
FROM problems p WHERE p.title = E'House Robber II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n1 2 3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n9\n', E'9', FALSE
FROM problems p WHERE p.title = E'House Robber II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n9\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Decode Ways', E'A message containing letters `A-Z` can be encoded as `''1''-''26''`. Given a string `s` containing only digits, print the number of ways to decode it.\n\n### Input Format\n- Single line digit string `s`\n\n### Output Format\nSingle integer: number of decode ways.', E'MEDIUM', 2000, 256, E'dynamic-programming,strings', E'- $1 \\le |s| \\le 100$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        String s = sc.next();\\n        // Write DP solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    s = sys.stdin.read().strip()\\n    # Write DP solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Decode Ways');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'12\n', E'2', TRUE
FROM problems p WHERE p.title = E'Decode Ways'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'12\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'226\n', E'3', TRUE
FROM problems p WHERE p.title = E'Decode Ways'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'226\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'06\n', E'0', FALSE
FROM problems p WHERE p.title = E'Decode Ways'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'06\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'11106\n', E'2', FALSE
FROM problems p WHERE p.title = E'Decode Ways'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'11106\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Unique Paths', E'A robot is located at the top-left corner of an `m x n` grid. It can only move either down or right at any point in time. Print how many possible unique paths exist to reach the bottom-right corner.\n\n### Input Format\n- Single line: two integers `m n`\n\n### Output Format\nSingle integer: number of unique paths.', E'MEDIUM', 2000, 256, E'dynamic-programming,math,combinatorics', E'- $1 \\le m, n \\le 100$\n- Answer fits in a 32-bit signed integer for the test cases.', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int m = sc.nextInt(), n = sc.nextInt();\\n        // Write DP or combinatorics solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    m, n = map(int, sys.stdin.read().split())\\n    # Write DP or combinatorics solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Unique Paths');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3 7\n', E'28', TRUE
FROM problems p WHERE p.title = E'Unique Paths'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3 7\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3 2\n', E'3', TRUE
FROM problems p WHERE p.title = E'Unique Paths'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3 2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1 10\n', E'1', FALSE
FROM problems p WHERE p.title = E'Unique Paths'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1 10\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'7 3\n', E'28', FALSE
FROM problems p WHERE p.title = E'Unique Paths'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'7 3\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Word Break', E'Given a string `s` and a dictionary of `k` strings `wordDict`, print `true` if `s` can be segmented into a space-separated sequence of one or more dictionary words, otherwise `false`.\n\n### Input Format\n- First line: string `s`\n- Second line: integer `k`\n- Third line: `k` space-separated dictionary words\n\n### Output Format\nPrint `true` or `false`.', E'MEDIUM', 2000, 256, E'dynamic-programming,strings,hash-table', E'- $1 \\le |s| \\le 300$\n- $1 \\le k \\le 1000$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        String s = sc.next();\\n        int k = sc.nextInt();\\n        Set<String> dict = new HashSet<>();\\n        for (int i = 0; i < k; i++) dict.add(sc.next());\\n        // Write DP solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = sys.stdin.read().split()\\n    if not data:\\n        return\\n    s = data[0]\\n    k = int(data[1])\\n    word_dict = set(data[2:2+k])\\n    # Write DP solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Word Break');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'leetcode\n2\nleet code\n', E'true', TRUE
FROM problems p WHERE p.title = E'Word Break'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'leetcode\n2\nleet code\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'applepenapple\n2\napple pen\n', E'true', TRUE
FROM problems p WHERE p.title = E'Word Break'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'applepenapple\n2\napple pen\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'catsandog\n5\ncats dog sand and cat\n', E'false', FALSE
FROM problems p WHERE p.title = E'Word Break'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'catsandog\n5\ncats dog sand and cat\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'aaaaaaa\n2\naaaa aaa\n', E'true', FALSE
FROM problems p WHERE p.title = E'Word Break'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'aaaaaaa\n2\naaaa aaa\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Partition Equal Subset Sum', E'Given an integer array `nums`, print `true` if you can partition the array into two subsets such that the sum of the elements in both subsets is equal, or `false` otherwise.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated positive integers\n\n### Output Format\nPrint `true` or `false`.', E'MEDIUM', 2000, 256, E'dynamic-programming,arrays', E'- $1 \\le n \\le 200$\n- $1 \\le nums[i] \\le 100$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Partition Equal Subset Sum');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n1 5 11 5\n', E'true', TRUE
FROM problems p WHERE p.title = E'Partition Equal Subset Sum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n1 5 11 5\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n1 2 3 5\n', E'false', TRUE
FROM problems p WHERE p.title = E'Partition Equal Subset Sum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n1 2 3 5\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2\n1 1\n', E'true', FALSE
FROM problems p WHERE p.title = E'Partition Equal Subset Sum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2\n1 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n4\n', E'false', FALSE
FROM problems p WHERE p.title = E'Partition Equal Subset Sum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n4\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Longest Common Subsequence', E'Given two strings `text1` and `text2`, print the length of their **longest common subsequence**.\n\n### Input Format\n- First line: `text1`\n- Second line: `text2`\n\n### Output Format\nSingle integer: LCS length.', E'MEDIUM', 2000, 256, E'dynamic-programming,strings', E'- $1 \\le |text1|, |text2| \\le 1000$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        String text1 = sc.next();\\n        String text2 = sc.next();\\n        // Write LCS DP solution\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    lines = sys.stdin.read().splitlines()\\n    text1, text2 = lines[0].strip(), lines[1].strip()\\n    # Write LCS DP solution\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Longest Common Subsequence');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'abcde\nace\n', E'3', TRUE
FROM problems p WHERE p.title = E'Longest Common Subsequence'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'abcde\nace\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'abc\nabc\n', E'3', TRUE
FROM problems p WHERE p.title = E'Longest Common Subsequence'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'abc\nabc\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'abc\ndef\n', E'0', FALSE
FROM problems p WHERE p.title = E'Longest Common Subsequence'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'abc\ndef\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'bl\nyby\n', E'1', FALSE
FROM problems p WHERE p.title = E'Longest Common Subsequence'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'bl\nyby\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Maximum Product Subarray', E'Given an integer array `nums`, find a contiguous non-empty subarray within the array that has the **largest product**, and print the product.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated integers\n\n### Output Format\nSingle integer: maximum product.', E'MEDIUM', 2000, 256, E'arrays,dynamic-programming', E'- $1 \\le n \\le 2 \\times 10^4$\n- $-10 \\le nums[i] \\le 10$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Maximum Product Subarray');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n2 3 -2 4\n', E'6', TRUE
FROM problems p WHERE p.title = E'Maximum Product Subarray'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n2 3 -2 4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n-2 0 -1\n', E'0', TRUE
FROM problems p WHERE p.title = E'Maximum Product Subarray'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n-2 0 -1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n-2 3 -4\n', E'24', FALSE
FROM problems p WHERE p.title = E'Maximum Product Subarray'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n-2 3 -4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n-5\n', E'-5', FALSE
FROM problems p WHERE p.title = E'Maximum Product Subarray'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n-5\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Jump Game II', E'Given a 0-indexed array of integers `nums` of length `n`, you are initially positioned at `nums[0]`. Print the **minimum number of jumps** to reach `nums[n - 1]` (guaranteed reachable).\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated non-negative integers\n\n### Output Format\nMinimum number of jumps.', E'MEDIUM', 2000, 256, E'greedy,arrays,dynamic-programming', E'- $1 \\le n \\le 10^4$\n- $0 \\le nums[i] \\le 1000$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Jump Game II');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n2 3 1 1 4\n', E'2', TRUE
FROM problems p WHERE p.title = E'Jump Game II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n2 3 1 1 4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n2 3 0 1 4\n', E'2', TRUE
FROM problems p WHERE p.title = E'Jump Game II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n2 3 0 1 4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n0\n', E'0', FALSE
FROM problems p WHERE p.title = E'Jump Game II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n1 1 1 1\n', E'3', FALSE
FROM problems p WHERE p.title = E'Jump Game II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n1 1 1 1\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Gas Station', E'There are `n` gas stations along a circular route, where the amount of gas at the `i`-th station is `gas[i]` and it costs `cost[i]` to travel to station `(i + 1) % n`. Print the starting gas station''s index if you can travel around the circuit once clockwise, otherwise print `-1`.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` integers (`gas`)\n- Third line: `n` integers (`cost`)\n\n### Output Format\nStarting index or `-1`.', E'MEDIUM', 2000, 256, E'greedy,arrays', E'- $1 \\le n \\le 10^5$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Gas Station');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5\n1 2 3 4 5\n3 4 5 1 2\n', E'3', TRUE
FROM problems p WHERE p.title = E'Gas Station'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5\n1 2 3 4 5\n3 4 5 1 2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n2 3 4\n3 4 3\n', E'-1', TRUE
FROM problems p WHERE p.title = E'Gas Station'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n2 3 4\n3 4 3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n5\n4\n', E'0', FALSE
FROM problems p WHERE p.title = E'Gas Station'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n5\n4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n5 1 2 3\n4 4 1 5\n', E'-1', FALSE
FROM problems p WHERE p.title = E'Gas Station'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n5 1 2 3\n4 4 1 5\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Non-overlapping Intervals', E'Given an array of `n` intervals `[start_i, end_i]`, print the **minimum number of intervals** you need to remove to make the rest of the intervals non-overlapping.\n\n### Input Format\n- First line: integer `n`\n- Next `n` lines: `start_i end_i`\n\n### Output Format\nMinimum intervals to remove.', E'MEDIUM', 2000, 256, E'greedy,intervals,sorting', E'- $1 \\le n \\le 10^5$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Non-overlapping Intervals');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n1 2\n2 3\n3 4\n1 3\n', E'1', TRUE
FROM problems p WHERE p.title = E'Non-overlapping Intervals'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n1 2\n2 3\n3 4\n1 3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n1 2\n1 2\n1 2\n', E'2', TRUE
FROM problems p WHERE p.title = E'Non-overlapping Intervals'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n1 2\n1 2\n1 2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2\n1 2\n2 3\n', E'0', FALSE
FROM problems p WHERE p.title = E'Non-overlapping Intervals'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2\n1 2\n2 3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n1 100\n11 22\n1 11\n2 12\n', E'2', FALSE
FROM problems p WHERE p.title = E'Non-overlapping Intervals'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n1 100\n11 22\n1 11\n2 12\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Rotting Oranges', E'In an `m x n` grid, `0` represents an empty cell, `1` represents a fresh orange, and `2` represents a rotten orange. Every minute, any fresh orange adjacent (4-directionally) to a rotten orange becomes rotten.\n\nPrint the **minimum number of minutes** that must elapse until no cell has a fresh orange, or `-1` if impossible.\n\n### Input Format\n- First line: `m n`\n- Next `m` lines: `n` space-separated integers (`0`, `1`, or `2`)\n\n### Output Format\nMinimum minutes, or `-1`.', E'MEDIUM', 2000, 256, E'graphs,bfs,matrix', E'- $1 \\le m, n \\le 10$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Rotting Oranges');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3 3\n2 1 1\n1 1 0\n0 1 1\n', E'4', TRUE
FROM problems p WHERE p.title = E'Rotting Oranges'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3 3\n2 1 1\n1 1 0\n0 1 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3 3\n2 1 1\n0 1 1\n1 0 1\n', E'-1', TRUE
FROM problems p WHERE p.title = E'Rotting Oranges'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3 3\n2 1 1\n0 1 1\n1 0 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1 2\n0 2\n', E'0', FALSE
FROM problems p WHERE p.title = E'Rotting Oranges'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1 2\n0 2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1 2\n0 1\n', E'-1', FALSE
FROM problems p WHERE p.title = E'Rotting Oranges'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1 2\n0 1\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Network Delay Time', E'You are given a network of `n` nodes labeled `1` to `n`, and `m` directed weighted edges `(u, v, w)`. We send a signal from a given node `k`. Print the minimum time it takes for all `n` nodes to receive the signal, or `-1` if impossible.\n\n### Input Format\n- First line: `n m k`\n- Next `m` lines: `u v w`\n\n### Output Format\nMinimum time or `-1`.', E'MEDIUM', 2000, 256, E'graphs,dijkstra,heap', E'- $1 \\le k \\le n \\le 100$\n- $0 \\le w \\le 100$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Network Delay Time');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4 3 2\n2 1 1\n2 3 1\n3 4 1\n', E'2', TRUE
FROM problems p WHERE p.title = E'Network Delay Time'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4 3 2\n2 1 1\n2 3 1\n3 4 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2 1 1\n1 2 1\n', E'1', TRUE
FROM problems p WHERE p.title = E'Network Delay Time'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2 1 1\n1 2 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2 1 2\n1 2 1\n', E'-1', FALSE
FROM problems p WHERE p.title = E'Network Delay Time'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2 1 2\n1 2 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3 3 1\n1 2 4\n1 3 1\n3 2 2\n', E'3', FALSE
FROM problems p WHERE p.title = E'Network Delay Time'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3 3 1\n1 2 4\n1 3 1\n3 2 2\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Number of Connected Components', E'Given `n` nodes labeled from `0` to `n - 1` and `m` undirected edges, print the number of connected components in the graph.\n\n### Input Format\n- First line: `n m`\n- Next `m` lines: `u v`\n\n### Output Format\nNumber of connected components.', E'MEDIUM', 2000, 256, E'graphs,union-find,dfs', E'- $1 \\le n \\le 2000$\n- $0 \\le m \\le 5000$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Number of Connected Components');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5 3\n0 1\n1 2\n3 4\n', E'2', TRUE
FROM problems p WHERE p.title = E'Number of Connected Components'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5 3\n0 1\n1 2\n3 4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5 4\n0 1\n1 2\n2 3\n3 4\n', E'1', TRUE
FROM problems p WHERE p.title = E'Number of Connected Components'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5 4\n0 1\n1 2\n2 3\n3 4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4 0\n', E'4', FALSE
FROM problems p WHERE p.title = E'Number of Connected Components'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4 0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4 2\n0 1\n0 1\n', E'3', FALSE
FROM problems p WHERE p.title = E'Number of Connected Components'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4 2\n0 1\n0 1\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Subsets', E'Given an integer array `nums` of **unique** elements, print all possible subsets (the power set), sorted by subset size and then lexicographically. Print `EMPTY` for the empty subset.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` distinct integers\n\n### Output Format\n$2^n$ lines, one subset per line.', E'MEDIUM', 2000, 256, E'backtracking,bit-manipulation,arrays', E'- $1 \\le n \\le 10$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Subsets');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n1 2 3\n', E'EMPTY\n1\n2\n3\n1 2\n1 3\n2 3\n1 2 3', TRUE
FROM problems p WHERE p.title = E'Subsets'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n1 2 3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n0\n', E'EMPTY\n0', TRUE
FROM problems p WHERE p.title = E'Subsets'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2\n5 2\n', E'EMPTY\n2\n5\n2 5', FALSE
FROM problems p WHERE p.title = E'Subsets'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2\n5 2\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Combination Sum', E'Given an array of **distinct** integers `candidates` and a target integer `target`, print all unique combinations where the chosen numbers sum to `target` (each number may be used an unlimited number of times), sorted lexicographically. Print `NONE` if no combination exists.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` distinct positive integers\n- Third line: integer `target`\n\n### Output Format\nEach combination on its own line, or `NONE`.', E'MEDIUM', 2000, 256, E'backtracking,arrays', E'- $1 \\le n \\le 30$\n- $2 \\le candidates[i] \\le 40$\n- $1 \\le target \\le 40$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Combination Sum');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n2 3 6 7\n7\n', E'2 2 3\n7', TRUE
FROM problems p WHERE p.title = E'Combination Sum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n2 3 6 7\n7\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n2 3 5\n8\n', E'2 2 2 2\n2 3 3\n3 5', TRUE
FROM problems p WHERE p.title = E'Combination Sum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n2 3 5\n8\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n2\n1\n', E'NONE', FALSE
FROM problems p WHERE p.title = E'Combination Sum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n2\n1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2\n3 5\n9\n', E'3 3 3', FALSE
FROM problems p WHERE p.title = E'Combination Sum'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2\n3 5\n9\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'N-Queens II', E'The **n-queens** puzzle is the problem of placing `n` queens on an `n x n` chessboard such that no two queens attack each other.\n\nGiven an integer `n`, print the number of distinct solutions to the n-queens puzzle.\n\n### Input Format\n- Single integer `n`\n\n### Output Format\nNumber of distinct solutions.', E'HARD', 2000, 256, E'backtracking', E'- $1 \\le n \\le 10$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        // Count N-Queens solutions\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    n = int(sys.stdin.read().strip())\\n    # Count N-Queens solutions\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'N-Queens II');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4\n', E'2', TRUE
FROM problems p WHERE p.title = E'N-Queens II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n', E'1', TRUE
FROM problems p WHERE p.title = E'N-Queens II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'8\n', E'92', FALSE
FROM problems p WHERE p.title = E'N-Queens II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'8\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'9\n', E'352', FALSE
FROM problems p WHERE p.title = E'N-Queens II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'9\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Number of 1 Bits', E'Given an unsigned 32-bit integer `n`, print the number of `''1''` bits it has (its **Hamming weight**).\n\n### Input Format\n- Single non-negative integer `n`\n\n### Output Format\nNumber of set bits.', E'EASY', 2000, 256, E'bit-manipulation', E'- $0 \\le n < 2^{32}$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        long n = sc.nextLong();\\n        // Count 1 bits\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    n = int(sys.stdin.read().strip())\\n    # Count 1 bits\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Number of 1 Bits');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'11\n', E'3', TRUE
FROM problems p WHERE p.title = E'Number of 1 Bits'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'11\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'128\n', E'1', TRUE
FROM problems p WHERE p.title = E'Number of 1 Bits'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'128\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4294967293\n', E'31', FALSE
FROM problems p WHERE p.title = E'Number of 1 Bits'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4294967293\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'0\n', E'0', FALSE
FROM problems p WHERE p.title = E'Number of 1 Bits'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'0\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Modular Exponentiation', E'Implement `pow(x, n) % m` using binary exponentiation in $O(\\log n)$ time.\n\n### Input Format\n- Single line: three integers `x n m`\n\n### Output Format\nSingle integer: `(x^n) % m`.', E'MEDIUM', 2000, 256, E'math,binary-search,divide-and-conquer', E'- $0 \\le x \\le 10^9$\n- $0 \\le n \\le 10^{18}$\n- $1 \\le m \\le 10^9 + 7$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        long x = sc.nextLong(), n = sc.nextLong(), m = sc.nextLong();\\n        // Compute (x^n) % m\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    x, n, m = map(int, sys.stdin.read().split())\\n    # Compute (x^n) % m\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Modular Exponentiation');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2 10 1000\n', E'24', TRUE
FROM problems p WHERE p.title = E'Modular Exponentiation'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2 10 1000\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3 0 7\n', E'1', TRUE
FROM problems p WHERE p.title = E'Modular Exponentiation'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3 0 7\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2 1000000000 1000000007\n', E'140625001', FALSE
FROM problems p WHERE p.title = E'Modular Exponentiation'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2 1000000000 1000000007\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'5 3 1\n', E'0', FALSE
FROM problems p WHERE p.title = E'Modular Exponentiation'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'5 3 1\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Roman to Integer', E'Given a Roman numeral string `s`, convert it to an integer.\n\n### Input Format\n- Single line Roman numeral `s`\n\n### Output Format\nInteger value.', E'EASY', 2000, 256, E'strings,math,hash-table', E'- $1 \\le |s| \\le 15$\n- `s` is a valid Roman numeral in `[1, 3999]`.', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        String s = sc.next();\\n        // Convert Roman numeral to int\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    s = sys.stdin.read().strip()\\n    # Convert Roman numeral to int\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Roman to Integer');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'III\n', E'3', TRUE
FROM problems p WHERE p.title = E'Roman to Integer'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'III\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'LVIII\n', E'58', TRUE
FROM problems p WHERE p.title = E'Roman to Integer'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'LVIII\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'MCMXCIV\n', E'1994', FALSE
FROM problems p WHERE p.title = E'Roman to Integer'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'MCMXCIV\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'MMMCMXCIX\n', E'3999', FALSE
FROM problems p WHERE p.title = E'Roman to Integer'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'MMMCMXCIX\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Word Ladder', E'Given two words `beginWord` and `endWord`, and a dictionary `wordList` of `k` words, print the **number of words** in the shortest transformation sequence from `beginWord` to `endWord` (changing only one letter at a time, each intermediate word in `wordList`), or `0` if no sequence exists.\n\n### Input Format\n- Line 1: `beginWord`\n- Line 2: `endWord`\n- Line 3: integer `k`\n- Line 4: `k` space-separated words\n\n### Output Format\nShortest transformation length, or `0`.', E'HARD', 2000, 256, E'graphs,bfs,hash-table,strings', E'- $1 \\le |beginWord| \\le 10$\n- $1 \\le k \\le 5000$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        String begin = sc.next(), end = sc.next();\\n        int k = sc.nextInt();\\n        Set<String> dict = new HashSet<>();\\n        for (int i = 0; i < k; i++) dict.add(sc.next());\\n        // Write BFS shortest path\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = sys.stdin.read().split()\\n    if not data:\\n        return\\n    begin, end, k = data[0], data[1], int(data[2])\\n    word_list = set(data[3:3+k])\\n    # Write BFS shortest path\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Word Ladder');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'hit\ncog\n6\nhot dot dog lot log cog\n', E'5', TRUE
FROM problems p WHERE p.title = E'Word Ladder'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'hit\ncog\n6\nhot dot dog lot log cog\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'hit\ncog\n5\nhot dot dog lot log\n', E'0', TRUE
FROM problems p WHERE p.title = E'Word Ladder'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'hit\ncog\n5\nhot dot dog lot log\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'a\nc\n3\na b c\n', E'2', FALSE
FROM problems p WHERE p.title = E'Word Ladder'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'a\nc\n3\na b c\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'hot\ndog\n2\nhot dog\n', E'0', FALSE
FROM problems p WHERE p.title = E'Word Ladder'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'hot\ndog\n2\nhot dog\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Spiral Matrix', E'Given an `m x n` matrix, print all elements of the matrix in **spiral order**.\n\n### Input Format\n- First line: `m n`\n- Next `m` lines: `n` space-separated integers\n\n### Output Format\n`m * n` space-separated integers in spiral order.', E'MEDIUM', 2000, 256, E'matrix,arrays,simulation', E'- $1 \\le m, n \\le 10$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Spiral Matrix');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3 3\n1 2 3\n4 5 6\n7 8 9\n', E'1 2 3 6 9 8 7 4 5', TRUE
FROM problems p WHERE p.title = E'Spiral Matrix'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3 3\n1 2 3\n4 5 6\n7 8 9\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3 4\n1 2 3 4\n5 6 7 8\n9 10 11 12\n', E'1 2 3 4 8 12 11 10 9 5 6 7', TRUE
FROM problems p WHERE p.title = E'Spiral Matrix'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3 4\n1 2 3 4\n5 6 7 8\n9 10 11 12\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1 3\n7 8 9\n', E'7 8 9', FALSE
FROM problems p WHERE p.title = E'Spiral Matrix'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1 3\n7 8 9\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3 1\n7\n8\n9\n', E'7 8 9', FALSE
FROM problems p WHERE p.title = E'Spiral Matrix'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3 1\n7\n8\n9\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Set Matrix Zeroes', E'Given an `m x n` integer matrix, if an element is `0`, set its entire row and column to `0`''s.\n\n### Input Format\n- First line: `m n`\n- Next `m` lines: `n` space-separated integers\n\n### Output Format\n`m` lines of `n` space-separated integers.', E'MEDIUM', 2000, 256, E'matrix,arrays,hash-table', E'- $1 \\le m, n \\le 200$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Set Matrix Zeroes');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3 3\n1 1 1\n1 0 1\n1 1 1\n', E'1 0 1\n0 0 0\n1 0 1', TRUE
FROM problems p WHERE p.title = E'Set Matrix Zeroes'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3 3\n1 1 1\n1 0 1\n1 1 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3 4\n0 1 2 0\n3 4 5 2\n1 3 1 5\n', E'0 0 0 0\n0 4 5 0\n0 3 1 0', TRUE
FROM problems p WHERE p.title = E'Set Matrix Zeroes'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3 4\n0 1 2 0\n3 4 5 2\n1 3 1 5\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2 2\n1 2\n3 4\n', E'1 2\n3 4', FALSE
FROM problems p WHERE p.title = E'Set Matrix Zeroes'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2 2\n1 2\n3 4\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Validate Binary Search Tree', E'Given a binary tree represented in **level-order array format** (`null` for missing nodes, 0-indexed where children of `i` are `2i+1` and `2i+2`), print `true` if it is a valid Binary Search Tree (BST), otherwise `false`.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated tokens (integers or `null`)\n\n### Output Format\nPrint `true` or `false`.', E'MEDIUM', 2000, 256, E'trees,dfs,binary-search-tree', E'- $1 \\le n \\le 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        String[] nodes = new String[n];\\n        for (int i = 0; i < n; i++) nodes[i] = sc.next();\\n        // Validate BST bounds recursively\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = sys.stdin.read().split()\\n    if not data:\\n        return\\n    n = int(data[0])\\n    nodes = data[1:n+1]\\n    # Validate BST bounds recursively\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Validate Binary Search Tree');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n2 1 3\n', E'true', TRUE
FROM problems p WHERE p.title = E'Validate Binary Search Tree'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n2 1 3\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'7\n5 1 4 null null 3 6\n', E'false', TRUE
FROM problems p WHERE p.title = E'Validate Binary Search Tree'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'7\n5 1 4 null null 3 6\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'7\n5 4 6 null null 3 7\n', E'false', FALSE
FROM problems p WHERE p.title = E'Validate Binary Search Tree'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'7\n5 4 6 null null 3 7\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n2147483647\n', E'true', FALSE
FROM problems p WHERE p.title = E'Validate Binary Search Tree'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n2147483647\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Maximum Depth of Binary Tree', E'Given a binary tree in **level-order array format** (`null` for missing nodes), print its **maximum depth**.\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated tokens (integers or `null`)\n\n### Output Format\nSingle integer: maximum depth.', E'EASY', 2000, 256, E'trees,dfs,bfs', E'- $0 \\le n \\le 10^4$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        String[] nodes = new String[n];\\n        for (int i = 0; i < n; i++) nodes[i] = sc.next();\\n        // Compute max depth\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = sys.stdin.read().split()\\n    if not data:\\n        return\\n    n = int(data[0])\\n    nodes = data[1:n+1]\\n    # Compute max depth\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Maximum Depth of Binary Tree');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'7\n3 9 20 null null 15 7\n', E'3', TRUE
FROM problems p WHERE p.title = E'Maximum Depth of Binary Tree'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'7\n3 9 20 null null 15 7\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3\n1 null 2\n', E'2', TRUE
FROM problems p WHERE p.title = E'Maximum Depth of Binary Tree'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3\n1 null 2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'0\n', E'0', FALSE
FROM problems p WHERE p.title = E'Maximum Depth of Binary Tree'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n1\n', E'1', FALSE
FROM problems p WHERE p.title = E'Maximum Depth of Binary Tree'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n1\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Binary Tree Level Order Traversal', E'Given a binary tree in **level-order array format** (`null` for missing nodes), print its level-order traversal with each level on its own line (or `EMPTY` if `n = 0`).\n\n### Input Format\n- First line: integer `n`\n- Second line: `n` space-separated tokens\n\n### Output Format\nEach level on a new line.', E'MEDIUM', 2000, 256, E'trees,bfs', E'- $0 \\le n \\le 2000$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        String[] nodes = new String[n];\\n        for (int i = 0; i < n; i++) nodes[i] = sc.next();\\n        // Print each level on its own line\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = sys.stdin.read().split()\\n    if not data:\\n        return\\n    n = int(data[0])\\n    nodes = data[1:n+1]\\n    # Print each level on its own line\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Binary Tree Level Order Traversal');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'7\n3 9 20 null null 15 7\n', E'3\n9 20\n15 7', TRUE
FROM problems p WHERE p.title = E'Binary Tree Level Order Traversal'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'7\n3 9 20 null null 15 7\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'1\n1\n', E'1', TRUE
FROM problems p WHERE p.title = E'Binary Tree Level Order Traversal'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'1\n1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'0\n', E'EMPTY', FALSE
FROM problems p WHERE p.title = E'Binary Tree Level Order Traversal'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'0\n');

INSERT INTO problems (title, description, difficulty, time_limit_ms, memory_limit_mb, tags, constraints, starter_code_json)
SELECT E'Course Schedule II', E'There are `numCourses` courses labeled `0` to `numCourses - 1` and `m` prerequisite pairs `a b` (must take `b` before `a`). Print the **lexicographically smallest** valid course order, or `IMPOSSIBLE` if a cycle exists.\n\n### Input Format\n- First line: `numCourses m`\n- Next `m` lines: `a b`\n\n### Output Format\nSpace-separated course order, or `IMPOSSIBLE`.', E'MEDIUM', 2000, 256, E'graphs,topological-sort,bfs,heap', E'- $1 \\le numCourses \\le 2000$\n- $0 \\le m \\le 5000$', E'{"JAVA": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int n = sc.nextInt();\\n        int[] nums = new int[n];\\n        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();\\n        // Write your solution here\\n    }\\n}", "C": "#include <stdio.h>\\n\\nint main() {\\n    int n;\\n    if (scanf(\\"%d\\", &n) != 1) return 0;\\n    // Write your solution here\\n    return 0;\\n}", "PYTHON": "import sys\\n\\ndef solve():\\n    data = list(map(int, sys.stdin.read().split()))\\n    if not data:\\n        return\\n    n = data[0]\\n    nums = data[1:n+1]\\n    # Write your solution here\\n\\nif __name__ == \\"__main__\\":\\n    solve()"}'
WHERE NOT EXISTS (SELECT 1 FROM problems WHERE title = E'Course Schedule II');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2 1\n1 0\n', E'0 1', TRUE
FROM problems p WHERE p.title = E'Course Schedule II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2 1\n1 0\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'4 4\n1 0\n2 0\n3 1\n3 2\n', E'0 1 2 3', TRUE
FROM problems p WHERE p.title = E'Course Schedule II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'4 4\n1 0\n2 0\n3 1\n3 2\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'2 2\n1 0\n0 1\n', E'IMPOSSIBLE', FALSE
FROM problems p WHERE p.title = E'Course Schedule II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'2 2\n1 0\n0 1\n');

INSERT INTO test_cases (problem_id, input, expected_output, sample)
SELECT p.id, E'3 0\n', E'0 1 2', FALSE
FROM problems p WHERE p.title = E'Course Schedule II'
AND NOT EXISTS (SELECT 1 FROM test_cases tc WHERE tc.problem_id = p.id AND tc.input = E'3 0\n');
