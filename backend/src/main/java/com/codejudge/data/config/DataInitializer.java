package com.codejudge.data.config;

import com.codejudge.data.model.Problem;
import com.codejudge.data.model.TestCase;
import com.codejudge.data.repository.ProblemRepository;
import com.codejudge.labs.Lab;
import com.codejudge.labs.LabProblem;
import com.codejudge.labs.LabRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@Profile("dev")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final ProblemRepository problemRepository;
    private final ObjectMapper objectMapper;
    private final LabRepository labRepository;

    public DataInitializer(ProblemRepository problemRepository, ObjectMapper objectMapper) {
        this(problemRepository, objectMapper, null);
    }

    @Autowired
    public DataInitializer(
            ProblemRepository problemRepository,
            ObjectMapper objectMapper,
            LabRepository labRepository) {
        this.problemRepository = problemRepository;
        this.objectMapper = objectMapper;
        this.labRepository = labRepository;
    }

    @Override
    public void run(String... args) {
        if (problemRepository.count() == 0) {
            seedStarterProblems();
        }
        seedDsaCatalog();
        seedInteractiveLabs();
    }

    private void seedStarterProblems() {
        log.info("Initializing starter problems for CodeJudge...");

        Problem problem1 = Problem.builder()
                .title("Target Sum Indices")
                .description("Given an integer array and a target integer value, find two distinct zero-based indices whose elements sum up to the target.")
                .difficulty("EASY")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .build();

        problem1.addTestCase(TestCase.builder()
                .input("4\n2 7 11 15\n9\n")
                .expectedOutput("0 1")
                .sample(true)
                .build());

        problem1.addTestCase(TestCase.builder()
                .input("3\n3 2 4\n6\n")
                .expectedOutput("1 2")
                .sample(false)
                .build());

        problemRepository.save(problem1);

        Problem problem2 = Problem.builder()
                .title("Sum of Two Integers")
                .description("Read two integers a and b from standard input and output their sum.")
                .difficulty("EASY")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .build();

        problem2.addTestCase(TestCase.builder()
                .input("3 5\n")
                .expectedOutput("8")
                .sample(true)
                .build());

        problem2.addTestCase(TestCase.builder()
                .input("10 20\n")
                .expectedOutput("30")
                .sample(false)
                .build());

        problemRepository.save(problem2);
    }

    private void seedDsaCatalog() {
        ClassPathResource resource = new ClassPathResource("seed/dsa-problems.json");
        if (!resource.exists()) {
            log.warn("DSA seed catalog not found at classpath:seed/dsa-problems.json");
            return;
        }
        try (InputStream is = resource.getInputStream()) {
            List<SeedProblem> catalog = objectMapper.readValue(is, new TypeReference<>() {});
            int added = 0;
            for (SeedProblem sp : catalog) {
                if (problemRepository.existsByTitle(sp.title())) {
                    continue;
                }
                Problem problem = Problem.builder()
                        .title(sp.title())
                        .description(sp.description())
                        .difficulty(sp.difficulty())
                        .timeLimitMs(sp.timeLimitMs())
                        .memoryLimitMb(sp.memoryLimitMb())
                        .tags(sp.tags())
                        .constraints(sp.constraints())
                        .starterCodeJson(sp.starterCodeJson())
                        .build();
                if (sp.testCases() != null) {
                    for (SeedTestCase tc : sp.testCases()) {
                        problem.addTestCase(TestCase.builder()
                                .input(tc.input())
                                .expectedOutput(tc.expectedOutput())
                                .sample(tc.sample())
                                .build());
                    }
                }
                problemRepository.save(problem);
                added++;
            }
            if (added > 0) {
                log.info("Seeded {} new DSA problem(s) from catalog (total: {})", added, problemRepository.count());
            }
        } catch (Exception ex) {
            log.error("Failed to seed DSA problem catalog", ex);
        }
    }

    private void seedInteractiveLabs() {
        try {
            List<Problem> labProblems = new ArrayList<>();
            labProblems.add(ensureLabProblem(
                    "Debug: Off-by-One Binary Search",
                    "DEBUGGING",
                    "EASY",
                    "debugging,binary-search,arrays",
                    "The starter implementation of `binarySearch` contains an off-by-one boundary bug that fails on single-element arrays and edge targets.\n\n### Task\nFix the bug in `Solution` / `binary_search` **without writing a `main` method**—a hidden evaluation harness calls your function directly across edge cases.",
                    "- $1 \\le n \\le 10^5$\n- `nums` is sorted in ascending order",
                    Map.of(
                            "JAVA", """
                                    public class Solution {
                                        public int binarySearch(int[] nums, int target) {
                                            int left = 0, right = nums.length - 1;
                                            // BUG: loop condition misses when left == right
                                            while (left < right) {
                                                int mid = left + (right - left) / 2;
                                                if (nums[mid] == target) return mid;
                                                if (nums[mid] < target) left = mid + 1;
                                                else right = mid - 1;
                                            }
                                            return -1;
                                        }
                                    }
                                    """,
                            "PYTHON", """
                                    def binary_search(nums, target):
                                        left, right = 0, len(nums) - 1
                                        # BUG: loop condition misses when left == right
                                        while left < right:
                                            mid = (left + right) // 2
                                            if nums[mid] == target:
                                                return mid
                                            if nums[mid] < target:
                                                left = mid + 1
                                            else:
                                                right = mid - 1
                                        return -1
                                    """,
                            "C", """
                                    int binary_search(int nums[], int n, int target) {
                                        int left = 0, right = n - 1;
                                        // BUG: loop condition misses when left == right
                                        while (left < right) {
                                            int mid = left + (right - left) / 2;
                                            if (nums[mid] == target) return mid;
                                            if (nums[mid] < target) left = mid + 1;
                                            else right = mid - 1;
                                        }
                                        return -1;
                                    }
                                    """
                    ),
                    Map.of(
                            "JAVA", """
                                    import java.util.*;
                                    public class Main {
                                        public static void main(String[] args) {
                                            Scanner sc = new Scanner(System.in);
                                            if (!sc.hasNextInt()) return;
                                            int n = sc.nextInt();
                                            int[] nums = new int[n];
                                            for (int i = 0; i < n; i++) nums[i] = sc.nextInt();
                                            int target = sc.nextInt();
                                            System.out.println(new Solution().binarySearch(nums, target));
                                        }
                                    }
                                    """,
                            "PYTHON", """
                                    import sys
                                    data = list(map(int, sys.stdin.read().split()))
                                    if data:
                                        n = data[0]
                                        nums = data[1:n + 1]
                                        target = data[n + 1]
                                        print(binary_search(nums, target))
                                    """,
                            "C", """
                                    #include <stdio.h>
                                    int binary_search(int nums[], int n, int target);
                                    int main(void) {
                                        int n, target;
                                        if (scanf("%d", &n) != 1) return 0;
                                        int nums[100005];
                                        for (int i = 0; i < n; i++) scanf("%d", &nums[i]);
                                        scanf("%d", &target);
                                        printf("%d\\n", binary_search(nums, n, target));
                                        return 0;
                                    }
                                    """
                    ),
                    List.of(
                            new SeedTestCase("5\n1 3 5 7 9\n7\n", "3", true),
                            new SeedTestCase("1\n42\n42\n", "0", true),
                            new SeedTestCase("4\n2 4 6 8\n8\n", "3", false),
                            new SeedTestCase("3\n1 2 3\n5\n", "-1", false)
                    )
            ));

            labProblems.add(ensureLabProblem(
                    "Debug: Balanced Brackets Edge Cases",
                    "DEBUGGING",
                    "MEDIUM",
                    "debugging,stack,strings",
                    "The starter bracket-validator crashes or returns `true` on unclosed brackets like `\"(((\"` or stray closing brackets like `\")\"`.\n\n### Task\nRepair `isBalanced` without adding a `main` method.",
                    "- $1 \\le |s| \\le 10^4$\n- Characters are from `()[]{}`",
                    Map.of(
                            "JAVA", """
                                    import java.util.*;
                                    public class Solution {
                                        public boolean isBalanced(String s) {
                                            Deque<Character> st = new ArrayDeque<>();
                                            for (char c : s.toCharArray()) {
                                                if (c == '(' || c == '{' || c == '[') {
                                                    st.push(c);
                                                } else {
                                                    // BUG: missing empty check & unclosed bracket check at end
                                                    char top = st.pop();
                                                    if ((c == ')' && top != '(') || (c == '}' && top != '{') || (c == ']' && top != '[')) {
                                                        return false;
                                                    }
                                                }
                                            }
                                            return true;
                                        }
                                    }
                                    """,
                            "PYTHON", """
                                    def is_balanced(s):
                                        st = []
                                        pairs = {')': '(', '}': '{', ']': '['}
                                        for c in s:
                                            if c in '({[':
                                                st.append(c)
                                            else:
                                                # BUG: missing empty check & unclosed stack check at end
                                                if st.pop() != pairs.get(c):
                                                    return False
                                        return True
                                    """,
                            "C", """
                                    #include <stdbool.h>
                                    #include <string.h>
                                    bool is_balanced(const char *s) {
                                        char st[10005];
                                        int top = 0;
                                        for (int i = 0; s[i] != '\\0'; i++) {
                                            char c = s[i];
                                            if (c == '(' || c == '{' || c == '[') {
                                                st[top++] = c;
                                            } else {
                                                // BUG: missing empty check & unclosed stack check at end
                                                char open = st[--top];
                                                if ((c == ')' && open != '(') || (c == '}' && open != '{') || (c == ']' && open != '[')) {
                                                    return false;
                                                }
                                            }
                                        }
                                        return true;
                                    }
                                    """
                    ),
                    Map.of(
                            "JAVA", """
                                    import java.util.*;
                                    public class Main {
                                        public static void main(String[] args) {
                                            Scanner sc = new Scanner(System.in);
                                            String s = sc.hasNextLine() ? sc.nextLine().trim() : "";
                                            System.out.println(new Solution().isBalanced(s));
                                        }
                                    }
                                    """,
                            "PYTHON", """
                                    import sys
                                    s = sys.stdin.read().strip()
                                    print("true" if is_balanced(s) else "false")
                                    """,
                            "C", """
                                    #include <stdio.h>
                                    #include <stdbool.h>
                                    bool is_balanced(const char *s);
                                    int main(void) {
                                        char s[10005] = "";
                                        scanf("%10004s", s);
                                        printf("%s\\n", is_balanced(s) ? "true" : "false");
                                        return 0;
                                    }
                                    """
                    ),
                    List.of(
                            new SeedTestCase("([])\n", "true", true),
                            new SeedTestCase("(((\n", "false", true),
                            new SeedTestCase(")\n", "false", false),
                            new SeedTestCase("{[()]}\n", "true", false)
                    )
            ));

            labProblems.add(ensureLabProblem(
                    "Implement: Bounded Ring Buffer",
                    "PARTIAL",
                    "MEDIUM",
                    "partial-code,queues,data-structures",
                    "Complete the `RingBuffer` methods (`enqueue`, `dequeue`, `peek`) for a fixed-capacity circular queue.\n\n### Contract\n- `enqueue(x)`: returns `true` if inserted, `false` if buffer is full\n- `dequeue()`: removes and returns front element, or `-1` if empty\n- `peek()`: returns front element without removing, or `-1` if empty",
                    "- $1 \\le capacity \\le 1000$\n- $1 \\le operations \\le 10^4$",
                    Map.of(
                            "JAVA", """
                                    public class Solution {
                                        private final int[] data;
                                        private int head = 0, tail = 0, size = 0;

                                        public Solution(int capacity) {
                                            this.data = new int[capacity];
                                        }

                                        public boolean enqueue(int val) {
                                            // TODO: implement circular enqueue
                                            return false;
                                        }

                                        public int dequeue() {
                                            // TODO: implement circular dequeue
                                            return -1;
                                        }

                                        public int peek() {
                                            // TODO: implement peek
                                            return -1;
                                        }
                                    }
                                    """,
                            "PYTHON", """
                                    class RingBuffer:
                                        def __init__(self, capacity):
                                            self.data = [0] * capacity
                                            self.cap = capacity
                                            self.head = 0
                                            self.tail = 0
                                            self.size = 0

                                        def enqueue(self, val):
                                            # TODO: return True if inserted, False if full
                                            return False

                                        def dequeue(self):
                                            # TODO: return front element or -1 if empty
                                            return -1

                                        def peek(self):
                                            # TODO: return front element or -1 if empty
                                            return -1
                                    """,
                            "C", """
                                    #include <stdbool.h>
                                    typedef struct {
                                        int data[1005];
                                        int cap, head, tail, size;
                                    } RingBuffer;

                                    void rb_init(RingBuffer *rb, int cap) {
                                        rb->cap = cap; rb->head = 0; rb->tail = 0; rb->size = 0;
                                    }
                                    bool rb_enqueue(RingBuffer *rb, int val) {
                                        // TODO: return true if inserted, false if full
                                        return false;
                                    }
                                    int rb_dequeue(RingBuffer *rb) {
                                        // TODO: return front or -1 if empty
                                        return -1;
                                    }
                                    int rb_peek(RingBuffer *rb) {
                                        // TODO: return front or -1 if empty
                                        return -1;
                                    }
                                    """
                    ),
                    Map.of(
                            "JAVA", """
                                    import java.util.*;
                                    public class Main {
                                        public static void main(String[] args) {
                                            Scanner sc = new Scanner(System.in);
                                            if (!sc.hasNextInt()) return;
                                            int cap = sc.nextInt();
                                            int q = sc.nextInt();
                                            Solution rb = new Solution(cap);
                                            StringBuilder out = new StringBuilder();
                                            for (int i = 0; i < q; i++) {
                                                String op = sc.next();
                                                if ("ENQ".equals(op)) {
                                                    out.append(rb.enqueue(sc.nextInt())).append('\\n');
                                                } else if ("DEQ".equals(op)) {
                                                    out.append(rb.dequeue()).append('\\n');
                                                } else if ("PEEK".equals(op)) {
                                                    out.append(rb.peek()).append('\\n');
                                                }
                                            }
                                            System.out.print(out);
                                        }
                                    }
                                    """,
                            "PYTHON", """
                                    import sys
                                    tokens = sys.stdin.read().split()
                                    if tokens:
                                        cap = int(tokens[0]); q = int(tokens[1]); idx = 2
                                        rb = RingBuffer(cap)
                                        out = []
                                        for _ in range(q):
                                            op = tokens[idx]; idx += 1
                                            if op == "ENQ":
                                                val = int(tokens[idx]); idx += 1
                                                out.append("true" if rb.enqueue(val) else "false")
                                            elif op == "DEQ":
                                                out.append(str(rb.dequeue()))
                                            elif op == "PEEK":
                                                out.append(str(rb.peek()))
                                        print("\\n".join(out))
                                    """,
                            "C", """
                                    #include <stdio.h>
                                    #include <stdbool.h>
                                    #include <string.h>
                                    typedef struct { int data[1005]; int cap, head, tail, size; } RingBuffer;
                                    void rb_init(RingBuffer *rb, int cap);
                                    bool rb_enqueue(RingBuffer *rb, int val);
                                    int rb_dequeue(RingBuffer *rb);
                                    int rb_peek(RingBuffer *rb);
                                    int main(void) {
                                        int cap, q;
                                        if (scanf("%d %d", &cap, &q) != 2) return 0;
                                        RingBuffer rb; rb_init(&rb, cap);
                                        for (int i = 0; i < q; i++) {
                                            char op[16]; scanf("%15s", op);
                                            if (strcmp(op, "ENQ") == 0) {
                                                int val; scanf("%d", &val);
                                                printf("%s\\n", rb_enqueue(&rb, val) ? "true" : "false");
                                            } else if (strcmp(op, "DEQ") == 0) {
                                                printf("%d\\n", rb_dequeue(&rb));
                                            } else if (strcmp(op, "PEEK") == 0) {
                                                printf("%d\\n", rb_peek(&rb));
                                            }
                                        }
                                        return 0;
                                    }
                                    """
                    ),
                    List.of(
                            new SeedTestCase("2 5\nENQ 10\nENQ 20\nENQ 30\nPEEK\nDEQ\n", "true\ntrue\nfalse\n10\n10", true),
                            new SeedTestCase("2 4\nDEQ\nENQ 7\nDEQ\nDEQ\n", "-1\ntrue\n7\n-1", false)
                    )
            ));

            if (labRepository != null && !labRepository.existsByTitle("CS201 Lab: Debugging & Data Structures")) {
                LocalDateTime now = LocalDateTime.now();
                Lab sampleLab = Lab.builder()
                        .title("CS201 Lab: Debugging & Data Structures")
                        .courseCode("CS201-LAB4")
                        .description("Timed debugging and partial-implementation lab evaluated against hidden test harnesses with live behavioral integrity tracking.")
                        .startTime(now.minusHours(1))
                        .endTime(now.plusDays(7))
                        .allowedLanguages("JAVA,C,PYTHON")
                        .hideVerdictsUntilEnd(false)
                        .createdAt(now)
                        .build();
                int idx = 0;
                for (Problem p : labProblems) {
                    if (p != null) {
                        sampleLab.addProblem(LabProblem.builder()
                                .problem(p)
                                .orderIndex(idx++)
                                .points(100)
                                .build());
                    }
                }
                if (!sampleLab.getProblems().isEmpty()) {
                    labRepository.save(sampleLab);
                }
            }
        } catch (Exception ex) {
            log.error("Failed to seed interactive lab problems", ex);
        }
    }

    private Problem ensureLabProblem(
            String title,
            String problemType,
            String difficulty,
            String tags,
            String description,
            String constraints,
            Map<String, String> starterCode,
            Map<String, String> harnessCode,
            List<SeedTestCase> testCases) throws Exception {
        if (problemRepository.existsByTitle(title)) {
            return problemRepository.findAll().stream()
                    .filter(p -> title.equals(p.getTitle()))
                    .findFirst()
                    .orElse(null);
        }
        Problem problem = Problem.builder()
                .title(title)
                .problemType(problemType)
                .difficulty(difficulty)
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .tags(tags)
                .description(description)
                .constraints(constraints)
                .starterCodeJson(objectMapper.writeValueAsString(starterCode))
                .harnessCodeJson(objectMapper.writeValueAsString(harnessCode))
                .build();
        for (SeedTestCase tc : testCases) {
            problem.addTestCase(TestCase.builder()
                    .input(tc.input())
                    .expectedOutput(tc.expectedOutput())
                    .sample(tc.sample())
                    .build());
        }
        return problemRepository.save(problem);
    }

    private record SeedProblem(
            String title,
            String description,
            String difficulty,
            Integer timeLimitMs,
            Integer memoryLimitMb,
            String tags,
            String constraints,
            String starterCodeJson,
            List<SeedTestCase> testCases
    ) {}

    private record SeedTestCase(String input, String expectedOutput, boolean sample) {}
}
