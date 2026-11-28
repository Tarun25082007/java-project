package com.codejudge.judge;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class DemoPresets {

    public static final String DEMO_INPUT = "5 7";
    public static final String DEMO_EXPECTED_OUTPUT = "12";

    private static final Map<String, DemoPreset> PRESETS;

    static {
        Map<String, DemoPreset> map = new LinkedHashMap<>();

        map.put("java_accepted", new DemoPreset(
                "java_accepted",
                "JAVA",
                """
                        import java.util.Scanner;
                        public class Main {
                            public static void main(String[] args) {
                                Scanner sc = new Scanner(System.in);
                                int a = sc.nextInt();
                                int b = sc.nextInt();
                                System.out.println(a + b);
                            }
                        }
                        """,
                DEMO_INPUT,
                DEMO_EXPECTED_OUTPUT
        ));

        map.put("java_wrong_answer", new DemoPreset(
                "java_wrong_answer",
                "JAVA",
                """
                        public class Main {
                            public static void main(String[] args) {
                                System.out.println("99");
                            }
                        }
                        """,
                DEMO_INPUT,
                DEMO_EXPECTED_OUTPUT
        ));

        map.put("java_compile_error", new DemoPreset(
                "java_compile_error",
                "JAVA",
                """
                        public class Main {
                            public static void main(String[] args) {
                                System.out.println("missing semicolon")
                            }
                        }
                        """,
                DEMO_INPUT,
                DEMO_EXPECTED_OUTPUT
        ));

        map.put("java_tle", new DemoPreset(
                "java_tle",
                "JAVA",
                """
                        public class Main {
                            public static void main(String[] args) {
                                while (true) {
                                }
                            }
                        }
                        """,
                DEMO_INPUT,
                DEMO_EXPECTED_OUTPUT
        ));

        map.put("java_stdout_bomb", new DemoPreset(
                "java_stdout_bomb",
                "JAVA",
                """
                        public class Main {
                            public static void main(String[] args) {
                                while (true) {
                                    System.out.println("spam");
                                }
                            }
                        }
                        """,
                DEMO_INPUT,
                DEMO_EXPECTED_OUTPUT
        ));

        map.put("java_security_block", new DemoPreset(
                "java_security_block",
                "JAVA",
                """
                        public class Main {
                            public static void main(String[] args) throws Exception {
                                Runtime.getRuntime().exec("ls");
                            }
                        }
                        """,
                DEMO_INPUT,
                DEMO_EXPECTED_OUTPUT
        ));

        PRESETS = Collections.unmodifiableMap(map);
    }

    private DemoPresets() {
    }

    public static Map<String, DemoPreset> all() {
        return PRESETS;
    }

    public static Optional<DemoPreset> find(String name) {
        if (name == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(PRESETS.get(name));
    }

    public record DemoPreset(
            String name,
            String language,
            String sourceCode,
            String input,
            String expectedOutput
    ) {
        public List<TestCaseInput> toTestCases() {
            return List.of(new TestCaseInput(input, expectedOutput));
        }
    }
}
