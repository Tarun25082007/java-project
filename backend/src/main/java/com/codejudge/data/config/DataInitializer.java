package com.codejudge.data.config;

import com.codejudge.data.model.Problem;
import com.codejudge.data.model.TestCase;
import com.codejudge.data.repository.ProblemRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
@Profile("dev")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final ProblemRepository problemRepository;
    private final ObjectMapper objectMapper;

    public DataInitializer(ProblemRepository problemRepository, ObjectMapper objectMapper) {
        this.problemRepository = problemRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) {
        if (problemRepository.count() == 0) {
            seedStarterProblems();
        }
        seedDsaCatalog();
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
