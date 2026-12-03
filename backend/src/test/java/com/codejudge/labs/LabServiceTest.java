package com.codejudge.labs;

import com.codejudge.auth.User;
import com.codejudge.common.dto.LabDtos.*;
import com.codejudge.data.exception.BadRequestException;
import com.codejudge.data.model.Problem;
import com.codejudge.data.model.Submission;
import com.codejudge.data.repository.ProblemRepository;
import com.codejudge.data.repository.SubmissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LabServiceTest {

    @Mock
    private LabRepository labRepository;
    @Mock
    private LabEnrollmentRepository enrollmentRepository;
    @Mock
    private ProblemRepository problemRepository;
    @Mock
    private SubmissionRepository submissionRepository;

    private LabService labService;

    @BeforeEach
    void setUp() {
        labService = new LabService(labRepository, enrollmentRepository, problemRepository, submissionRepository);
    }

    @Test
    void joinLab_validatesAccessCode() {
        User student = User.builder().id(10L).username("alice").displayName("Alice").role("STUDENT").build();
        Lab lab = Lab.builder()
                .id(1L).title("Lab 1").accessCode("SEC-101")
                .startTime(LocalDateTime.now().minusMinutes(10))
                .endTime(LocalDateTime.now().plusHours(1))
                .allowedLanguages("JAVA,PYTHON")
                .problems(List.of())
                .build();

        when(labRepository.findByIdWithProblems(1L)).thenReturn(Optional.of(lab));

        assertThrows(BadRequestException.class,
                () -> labService.joinLab(1L, new JoinLabRequest("WRONG"), student));

        when(enrollmentRepository.existsByLabIdAndUserId(1L, 10L)).thenReturn(false, true);
        when(enrollmentRepository.save(any(LabEnrollment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(submissionRepository.findByLabIdAndUserIdOrderByCreatedAtDesc(1L, 10L)).thenReturn(List.of());
        when(enrollmentRepository.countByLabId(1L)).thenReturn(1L);

        LabDetailResponse detail = labService.joinLab(1L, new JoinLabRequest("SEC-101"), student);
        assertTrue(detail.joined());
        assertNull(detail.accessCode(), "Students must not see the lab access code");
    }

    @Test
    void getLabTriage_aggregatesGradesAndFlagsHighRiskStudents() {
        Problem p1 = Problem.builder().id(1L).title("Binary Search Debug").difficulty("EASY").build();
        Lab lab = Lab.builder()
                .id(5L).title("Midterm Lab").courseCode("CS201")
                .startTime(LocalDateTime.now().minusHours(2))
                .endTime(LocalDateTime.now().plusHours(1))
                .allowedLanguages("JAVA")
                .build();
        lab.addProblem(LabProblem.builder().id(1L).problem(p1).orderIndex(0).points(100).build());

        User u1 = User.builder().id(10L).displayName("Alice").role("STUDENT").build();
        User u2 = User.builder().id(11L).displayName("Bob").role("STUDENT").build();

        String sharedCode = """
                public class Solution {
                    public int binarySearch(int[] nums, int target) {
                        int left = 0, right = nums.length - 1;
                        while (left <= right) {
                            int mid = left + (right - left) / 2;
                            if (nums[mid] == target) return mid;
                            if (nums[mid] < target) left = mid + 1;
                            else right = mid - 1;
                        }
                        return -1;
                    }
                }
                """;
        Submission s1 = Submission.builder().id(100L).labId(5L).problem(p1).user(u1).studentName("Alice")
                .language("JAVA").sourceCode(sharedCode).verdict("ACCEPTED").integrityScore(80).integrityLevel("HIGH")
                .createdAt(LocalDateTime.now().minusMinutes(5)).build();
        Submission s2 = Submission.builder().id(101L).labId(5L).problem(p1).user(u2).studentName("Bob")
                .language("JAVA").sourceCode(sharedCode).verdict("ACCEPTED").integrityScore(5).integrityLevel("LOW")
                .createdAt(LocalDateTime.now()).build();

        when(labRepository.findByIdWithProblems(5L)).thenReturn(Optional.of(lab));
        when(submissionRepository.findByLabIdWithUserOrderByCreatedAtDesc(5L)).thenReturn(List.of(s2, s1));
        when(enrollmentRepository.findByLabIdWithUser(5L)).thenReturn(List.of());

        LabTriageResponse triage = labService.getLabTriage(5L);
        assertEquals(2, triage.totalStudents());
        assertEquals(2L, triage.highRiskStudents());
        assertEquals(100, triage.students().getFirst().totalPoints());
        assertEquals("HIGH_RISK", triage.students().getFirst().triageStatus());
    }

    @Test
    void getLabTriage_ordersHighRiskBeforeReviewNeededBeforeClean() {
        Problem p1 = Problem.builder().id(1L).title("Task 1").difficulty("EASY").build();
        Lab lab = Lab.builder()
                .id(6L).title("Sorting Lab").courseCode("CS202")
                .startTime(LocalDateTime.now().minusHours(2))
                .endTime(LocalDateTime.now().plusHours(1))
                .allowedLanguages("JAVA")
                .build();
        lab.addProblem(LabProblem.builder().id(1L).problem(p1).orderIndex(0).points(100).build());

        User cleanUser = User.builder().id(20L).displayName("CleanStudent").role("STUDENT").build();
        User reviewUser = User.builder().id(21L).displayName("ReviewStudent").role("STUDENT").build();
        User highRiskUser = User.builder().id(22L).displayName("RiskStudent").role("STUDENT").build();

        Submission sClean = Submission.builder().id(200L).labId(6L).problem(p1).user(cleanUser)
                .studentName("CleanStudent").language("JAVA")
                .sourceCode("public class Clean { public int add(int a, int b) { return a + b; } }")
                .verdict("ACCEPTED").integrityScore(5).integrityLevel("LOW")
                .createdAt(LocalDateTime.now().minusMinutes(10)).build();
        Submission sReview = Submission.builder().id(201L).labId(6L).problem(p1).user(reviewUser)
                .studentName("ReviewStudent").language("JAVA")
                .sourceCode("public class Review { void loop(int n) { for (int i = 0; i < n; i++) { System.out.println(i); } } }")
                .verdict("WRONG_ANSWER").integrityScore(40).integrityLevel("MODERATE")
                .createdAt(LocalDateTime.now().minusMinutes(5)).build();
        Submission sHigh = Submission.builder().id(202L).labId(6L).problem(p1).user(highRiskUser)
                .studentName("RiskStudent").language("JAVA")
                .sourceCode("public class Risk { int fib(int k) { if (k <= 1) return k; return fib(k - 1) + fib(k - 2); } }")
                .verdict("WRONG_ANSWER").integrityScore(85).integrityLevel("HIGH")
                .createdAt(LocalDateTime.now()).build();

        when(labRepository.findByIdWithProblems(6L)).thenReturn(Optional.of(lab));
        when(submissionRepository.findByLabIdWithUserOrderByCreatedAtDesc(6L))
                .thenReturn(List.of(sHigh, sReview, sClean));
        when(enrollmentRepository.findByLabIdWithUser(6L)).thenReturn(List.of());

        LabTriageResponse triage = labService.getLabTriage(6L);
        assertEquals(3, triage.totalStudents());
        assertEquals("HIGH_RISK", triage.students().get(0).triageStatus());
        assertEquals("REVIEW_NEEDED", triage.students().get(1).triageStatus());
        assertEquals("CLEAN", triage.students().get(2).triageStatus());
    }

    @Test
    void deleteLab_unlinksSubmissionsAndDeletesEnrollments() {
        when(labRepository.existsById(9L)).thenReturn(true);
        labService.deleteLab(9L);
        verify(submissionRepository).clearLabId(9L);
        verify(enrollmentRepository).deleteByLabId(9L);
        verify(labRepository).deleteById(9L);
    }
}
