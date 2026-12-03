package com.codejudge.labs;

import com.codejudge.auth.JwtService;
import com.codejudge.auth.User;
import com.codejudge.auth.UserRepository;
import com.codejudge.data.model.Problem;
import com.codejudge.data.model.Submission;
import com.codejudge.data.model.TestCase;
import com.codejudge.data.repository.ProblemRepository;
import com.codejudge.data.repository.SubmissionRepository;
import com.codejudge.data.service.ProblemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LabAndSubmissionSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProblemRepository problemRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private LabRepository labRepository;

    @Autowired
    private ProblemService problemService;

    @Autowired
    private JwtService jwtService;

    @Test
    void labEndpoints_enforceRbacAndAccessCode() throws Exception {
        User student = createUser("lab_student", "lab_student@example.com", "STUDENT");
        User instructor = createUser("lab_inst", "lab_inst@example.com", "INSTRUCTOR");
        Problem problem = createSampleProblem("Lab Security Problem");

        String studentToken = jwtService.generateAccessToken(student);
        String instructorToken = jwtService.generateAccessToken(instructor);

        mockMvc.perform(get("/api/labs")).andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/labs")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk());

        String createBody = """
                {
                  "title": "Secured Exam Lab",
                  "courseCode": "CS301",
                  "accessCode": "EXAM-99",
                  "startTime": "%s",
                  "endTime": "%s",
                  "allowedLanguages": ["JAVA"],
                  "hideVerdictsUntilEnd": true,
                  "problems": [{"problemId": %d, "points": 100}]
                }
                """.formatted(
                LocalDateTime.now().minusMinutes(5),
                LocalDateTime.now().plusHours(2),
                problem.getId()
        );

        mockMvc.perform(post("/api/labs")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/labs")
                        .header("Authorization", "Bearer " + instructorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessCode").value("EXAM-99"));

        Lab savedLab = labRepository.findAllByOrderByStartTimeDesc().stream()
                .filter(l -> "Secured Exam Lab".equals(l.getTitle()))
                .findFirst()
                .orElseThrow();

        mockMvc.perform(get("/api/labs/" + savedLab.getId() + "/triage")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/labs/" + savedLab.getId() + "/triage")
                        .header("Authorization", "Bearer " + instructorToken))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/labs/" + savedLab.getId() + "/join")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accessCode\":\"EXAM-99\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.joined").value(true))
                .andExpect(jsonPath("$.accessCode").doesNotExist());
    }

    @Test
    void submissions_blockCrossStudentIdorAndMaskListing() throws Exception {
        User alice = createUser("idor_alice", "idor_alice@example.com", "STUDENT");
        User bob = createUser("idor_bob", "idor_bob@example.com", "STUDENT");
        User inst = createUser("idor_inst", "idor_inst@example.com", "INSTRUCTOR");
        Problem problem = createSampleProblem("IDOR Test Problem");

        Submission aliceSub = submissionRepository.save(Submission.builder()
                .problem(problem)
                .user(alice)
                .studentName(alice.getDisplayName())
                .language("JAVA")
                .sourceCode("class Main {}")
                .verdict("ACCEPTED")
                .passedCount(1)
                .totalCount(1)
                .createdAt(LocalDateTime.now())
                .build());

        String bobToken = jwtService.generateAccessToken(bob);
        String aliceToken = jwtService.generateAccessToken(alice);
        String instToken = jwtService.generateAccessToken(inst);

        mockMvc.perform(get("/api/submissions/" + aliceSub.getId())
                        .header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/submissions/" + aliceSub.getId())
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourceCode").value("class Main {}"));

        mockMvc.perform(get("/api/submissions/" + aliceSub.getId())
                        .header("Authorization", "Bearer " + instToken))
                .andExpect(status().isOk());

        // Student requesting mine=false still only sees their own submissions
        mockMvc.perform(get("/api/submissions")
                        .param("problemId", String.valueOf(problem.getId()))
                        .param("mine", "false")
                        .header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void deleteProblem_whenLinkedToLab_succeedsWithoutFkFailure() {
        Problem problem = createSampleProblem("Linked Lab Problem");
        Lab lab = Lab.builder()
                .title("Cascade Check Lab")
                .startTime(LocalDateTime.now().minusMinutes(5))
                .endTime(LocalDateTime.now().plusHours(1))
                .createdAt(LocalDateTime.now())
                .build();
        lab.addProblem(LabProblem.builder().problem(problem).orderIndex(0).points(100).build());
        labRepository.save(lab);

        problemService.deleteProblem(problem.getId());
        assertFalse(problemRepository.existsById(problem.getId()));
    }

    @Test
    void logout_revokesExistingJwtAccessToken() throws Exception {
        User student = createUser("logout_student", "logout_student@example.com", "STUDENT");
        String token = jwtService.generateAccessToken(student);

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void examAndAccessCodeLab_blocksDirectRunAndUnenrolledSubmit_andUpdateLabPreservesProblems() throws Exception {
        User student = createUser("gate_student", "gate_student@example.com", "STUDENT");
        User instructor = createUser("gate_inst", "gate_inst@example.com", "INSTRUCTOR");
        Problem problem = createSampleProblem("Exam Gated Problem");

        String studentToken = jwtService.generateAccessToken(student);
        String instructorToken = jwtService.generateAccessToken(instructor);

        String createBody = """
                {
                  "title": "Gated Exam Lab",
                  "courseCode": "CS401",
                  "accessCode": "SECRET-401",
                  "startTime": "%s",
                  "endTime": "%s",
                  "allowedLanguages": ["JAVA"],
                  "hideVerdictsUntilEnd": true,
                  "problems": [{"problemId": %d, "points": 100}]
                }
                """.formatted(
                LocalDateTime.now().minusMinutes(5),
                LocalDateTime.now().plusHours(2),
                problem.getId()
        );

        mockMvc.perform(post("/api/labs")
                        .header("Authorization", "Bearer " + instructorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated());

        Lab lab = labRepository.findAllByOrderByStartTimeDesc().stream()
                .filter(l -> "Gated Exam Lab".equals(l.getTitle()))
                .findFirst()
                .orElseThrow();

        // Direct submit with labId=null while unenrolled must be blocked
        mockMvc.perform(post("/api/submissions")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"problemId": %d, "language": "JAVA", "sourceCode": "class Main {}"}
                                """.formatted(problem.getId())))
                .andExpect(status().isBadRequest());

        // Direct runCode while exam lab is active must be blocked
        mockMvc.perform(post("/api/submissions/run")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"problemId": %d, "language": "JAVA", "sourceCode": "class Main {}"}
                                """.formatted(problem.getId())))
                .andExpect(status().isBadRequest());

        // Updating lab with the same problem ID must not violate unique constraint
        String updateBody = """
                {
                  "title": "Gated Exam Lab Updated",
                  "courseCode": "CS401",
                  "accessCode": "SECRET-401",
                  "startTime": "%s",
                  "endTime": "%s",
                  "allowedLanguages": ["JAVA", "PYTHON"],
                  "hideVerdictsUntilEnd": true,
                  "problems": [{"problemId": %d, "points": 150}]
                }
                """.formatted(
                LocalDateTime.now().minusMinutes(5),
                LocalDateTime.now().plusHours(3),
                problem.getId()
        );

        mockMvc.perform(put("/api/labs/" + lab.getId())
                        .header("Authorization", "Bearer " + instructorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.problems[0].points").value(150));
    }

    private User createUser(String username, String email, String role) {
        return userRepository.save(User.builder()
                .username(username)
                .email(email)
                .passwordHash("hash")
                .displayName(username)
                .role(role)
                .createdAt(LocalDateTime.now())
                .build());
    }

    private Problem createSampleProblem(String title) {
        Problem problem = Problem.builder()
                .title(title)
                .description("Test description")
                .difficulty("EASY")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .testCases(new ArrayList<>())
                .build();
        problem.addTestCase(TestCase.builder().input("1").expectedOutput("1").sample(true).build());
        return problemRepository.save(problem);
    }
}
