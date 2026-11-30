package com.codejudge.data;

import com.codejudge.auth.JwtService;
import com.codejudge.auth.User;
import com.codejudge.auth.UserRepository;
import com.codejudge.data.model.Problem;
import com.codejudge.data.model.TestCase;
import com.codejudge.data.repository.ProblemRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SubmissionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProblemRepository problemRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Test
    void submitAndPoll_realAsyncJudge_completesWithAcceptedAndMaskedHiddenOutput() throws Exception {
        User student = userRepository.findByEmailIgnoreCase("integration_student@example.com")
                .orElseGet(() -> userRepository.save(User.builder()
                        .username("integration_student")
                        .email("integration_student@example.com")
                        .passwordHash("hash")
                        .displayName("IntegrationStudent")
                        .role("STUDENT")
                        .createdAt(LocalDateTime.now())
                        .build()));
        String token = jwtService.generateAccessToken(student);
        Problem problem = Problem.builder()
                .title("Echo Number")
                .description("Read an integer and print it.")
                .difficulty("EASY")
                .timeLimitMs(2000)
                .memoryLimitMb(128)
                .testCases(new ArrayList<>())
                .build();
        TestCase sampleCase = TestCase.builder().input("42").expectedOutput("42").sample(true).build();
        TestCase hiddenCase = TestCase.builder().input("99").expectedOutput("99").sample(false).build();
        problem.addTestCase(sampleCase);
        problem.addTestCase(hiddenCase);
        Problem savedProblem = problemRepository.save(problem);

        String sourceCode = """
                import java.util.Scanner;
                public class Main {
                    public static void main(String[] args) {
                        Scanner sc = new Scanner(System.in);
                        if (sc.hasNextLine()) {
                            System.out.println(sc.nextLine().trim());
                        }
                    }
                }
                """;

        String payload = objectMapper.writeValueAsString(new SubmissionPayload(
                savedProblem.getId(), "IntegrationStudent", "JAVA", sourceCode));

        MvcResult createResult = mockMvc.perform(post("/api/submissions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.verdict").value("PENDING"))
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long submissionId = createdJson.get("id").asLong();

        JsonNode finalJson = null;
        long deadline = System.currentTimeMillis() + 15_000L;
        while (System.currentTimeMillis() < deadline) {
            MvcResult pollResult = mockMvc.perform(get("/api/submissions/" + submissionId)
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andReturn();
            JsonNode candidate = objectMapper.readTree(pollResult.getResponse().getContentAsString());
            if (!"PENDING".equals(candidate.get("verdict").asText())) {
                finalJson = candidate;
                break;
            }
            Thread.sleep(150);
        }

        assertNotNull(finalJson, "Submission remained PENDING past timeout");
        assertEquals("ACCEPTED", finalJson.get("verdict").asText());

        JsonNode results = finalJson.get("testCaseResults");
        assertEquals(2, results.size());
        assertEquals(savedProblem.getTestCases().get(0).getId(), results.get(0).get("testCaseId").asLong());
        assertEquals("42", results.get(0).get("actualOutput").asText());
        assertEquals(savedProblem.getTestCases().get(1).getId(), results.get(1).get("testCaseId").asLong());
        assertEquals("[hidden]", results.get(1).get("actualOutput").asText());
        assertEquals("[hidden]", results.get(1).get("expectedOutput").asText());
    }

    private record SubmissionPayload(Long problemId, String studentName, String language, String sourceCode) {
    }
}
