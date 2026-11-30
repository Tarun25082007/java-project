export const MOCK_PLAGIARISM_BY_PROBLEM = {
  1: [
    {
      submissionAId: 42,
      submissionBId: 45,
      studentA: 'Alice',
      studentB: 'Bob',
      similarityPercent: 92.5,
    },
    {
      submissionAId: 42,
      submissionBId: 51,
      studentA: 'Alice',
      studentB: 'Diana',
      similarityPercent: 68.0,
    },
    {
      submissionAId: 45,
      submissionBId: 51,
      studentA: 'Bob',
      studentB: 'Diana',
      similarityPercent: 64.2,
    },
    {
      submissionAId: 47,
      submissionBId: 53,
      studentA: 'Charlie',
      studentB: 'Evan',
      similarityPercent: 34.8,
    },
  ],
  2: [
    {
      submissionAId: 61,
      submissionBId: 64,
      studentA: 'Alice',
      studentB: 'Charlie',
      similarityPercent: 86.4,
    },
    {
      submissionAId: 64,
      submissionBId: 68,
      studentA: 'Charlie',
      studentB: 'Fiona',
      similarityPercent: 54.0,
    },
    {
      submissionAId: 61,
      submissionBId: 68,
      studentA: 'Alice',
      studentB: 'Fiona',
      similarityPercent: 41.5,
    },
  ],
  3: [
    {
      submissionAId: 72,
      submissionBId: 79,
      studentA: 'Bob',
      studentB: 'Evan',
      similarityPercent: 78.3,
    },
    {
      submissionAId: 72,
      submissionBId: 83,
      studentA: 'Bob',
      studentB: 'Grace',
      similarityPercent: 28.9,
    },
  ],
  4: [
    {
      submissionAId: 91,
      submissionBId: 95,
      studentA: 'Diana',
      studentB: 'Fiona',
      similarityPercent: 81.2,
    },
  ],
};

export const MOCK_CODE_COMPARISONS = {
  '42-45': {
    languageA: 'JAVA',
    languageB: 'JAVA',
    codeA: `import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int[] nums = new int[n];
        for (int i = 0; i < n; i++) {
            nums[i] = sc.nextInt();
        }
        int target = sc.nextInt();
        Map<Integer, Integer> seen = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int need = target - nums[i];
            if (seen.containsKey(need)) {
                System.out.println(seen.get(need) + " " + i);
                return;
            }
            seen.put(nums[i], i);
        }
    }
}`,
    codeB: `import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner reader = new Scanner(System.in);
        int count = reader.nextInt();
        int[] arr = new int[count];
        for (int idx = 0; idx < count; idx++) {
            arr[idx] = reader.nextInt();
        }
        int k = reader.nextInt();
        Map<Integer, Integer> lookup = new HashMap<>();
        for (int idx = 0; idx < count; idx++) {
            int rem = k - arr[idx];
            if (lookup.containsKey(rem)) {
                System.out.println(lookup.get(rem) + " " + idx);
                return;
            }
            lookup.put(arr[idx], idx);
        }
    }
}`,
    matchedLinesA: [6, 7, 8, 9, 12, 13, 14, 15, 16, 17, 19],
    matchedLinesB: [6, 7, 8, 9, 12, 13, 14, 15, 16, 17, 19],
  },
  '42-51': {
    languageA: 'JAVA',
    languageB: 'JAVA',
    codeA: `import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int[] nums = new int[n];
        for (int i = 0; i < n; i++) {
            nums[i] = sc.nextInt();
        }
        int target = sc.nextInt();
        Map<Integer, Integer> seen = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int need = target - nums[i];
            if (seen.containsKey(need)) {
                System.out.println(seen.get(need) + " " + i);
                return;
            }
            seen.put(nums[i], i);
        }
    }
}`,
    codeB: `import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int[] nums = new int[n];
        for (int i = 0; i < n; i++) nums[i] = sc.nextInt();
        int target = sc.nextInt();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (nums[i] + nums[j] == target) {
                    System.out.println(i + " " + j);
                    return;
                }
            }
        }
    }
}`,
    matchedLinesA: [5, 6, 7, 11],
    matchedLinesB: [5, 6, 7, 9],
  },
  '61-64': {
    languageA: 'C',
    languageB: 'C',
    codeA: `#include <stdio.h>

int main(void) {
    long long a, b;
    if (scanf("%lld %lld", &a, &b) == 2) {
        printf("%lld\\n", a + b);
    }
    return 0;
}`,
    codeB: `#include <stdio.h>

int main(void) {
    long long x, y;
    if (scanf("%lld %lld", &x, &y) == 2) {
        printf("%lld\\n", x + y);
    }
    return 0;
}`,
    matchedLinesA: [1, 3, 4, 5, 6, 8],
    matchedLinesB: [1, 3, 4, 5, 6, 8],
  },
  '72-79': {
    languageA: 'JAVA',
    languageB: 'JAVA',
    codeA: `import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String s = sc.nextLine();
        Deque<Character> st = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (c == '(' || c == '{' || c == '[') st.push(c);
            else if (st.isEmpty()) { System.out.println("false"); return; }
            else {
                char top = st.pop();
                if ((c == ')' && top != '(') || (c == '}' && top != '{') || (c == ']' && top != '[')) {
                    System.out.println("false");
                    return;
                }
            }
        }
        System.out.println(st.isEmpty());
    }
}`,
    codeB: `import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        String input = in.nextLine();
        Stack<Character> stack = new Stack<>();
        for (char ch : input.toCharArray()) {
            if (ch == '(' || ch == '{' || ch == '[') stack.push(ch);
            else if (stack.isEmpty()) { System.out.println("false"); return; }
            else {
                char open = stack.pop();
                if ((ch == ')' && open != '(') || (ch == '}' && open != '{') || (ch == ']' && open != '[')) {
                    System.out.println("false");
                    return;
                }
            }
        }
        System.out.println(stack.isEmpty());
    }
}`,
    matchedLinesA: [9, 10, 13, 14, 15, 19],
    matchedLinesB: [9, 10, 13, 14, 15, 19],
  },
};

export function getMockPlagiarismPairs(problemId) {
  const numericId = Number(problemId);
  return MOCK_PLAGIARISM_BY_PROBLEM[numericId] || [];
}

export function getMockCodeComparison(submissionAId, submissionBId) {
  const direct = MOCK_CODE_COMPARISONS[`${submissionAId}-${submissionBId}`];
  if (direct) return direct;

  const reversed = MOCK_CODE_COMPARISONS[`${submissionBId}-${submissionAId}`];
  if (!reversed) return null;

  return {
    languageA: reversed.languageB,
    languageB: reversed.languageA,
    codeA: reversed.codeB,
    codeB: reversed.codeA,
    matchedLinesA: reversed.matchedLinesB,
    matchedLinesB: reversed.matchedLinesA,
  };
}
