package com.codejudge.data.config;

import com.codejudge.data.model.Problem;
import com.codejudge.data.model.TestCase;
import com.codejudge.data.repository.ProblemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final ProblemRepository problemRepository;

    public DataInitializer(ProblemRepository problemRepository) {
        this.problemRepository = problemRepository;
    }

    @Override
    public void run(String... args) {
        if (problemRepository.count() > 0) {
            log.info("Database already initialized with {} problem(s)", problemRepository.count());
            return;
        }

        log.info("Initializing sample problems for CodeJudge...");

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

        log.info("Initialized default problems successfully.");
    }
}
