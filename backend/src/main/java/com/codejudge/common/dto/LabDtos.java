package com.codejudge.common.dto;

import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

public final class LabDtos {

    private LabDtos() {
    }

    public record LabSummaryResponse(
            Long id,
            String title,
            String courseCode,
            String description,
            String status, // UPCOMING, ACTIVE, ENDED
            LocalDateTime startTime,
            LocalDateTime endTime,
            List<String> allowedLanguages,
            boolean hideVerdictsUntilEnd,
            boolean requiresAccessCode,
            boolean joined,
            int problemCount,
            long enrolledCount
    ) {
    }

    public record LabProblemItem(
            Long problemId,
            String title,
            String difficulty,
            String problemType,
            int orderIndex,
            int points,
            String userStatus
    ) {
    }

    public record LabDetailResponse(
            Long id,
            String title,
            String courseCode,
            String description,
            String status,
            LocalDateTime startTime,
            LocalDateTime endTime,
            List<String> allowedLanguages,
            boolean hideVerdictsUntilEnd,
            boolean requiresAccessCode,
            String accessCode, // only populated for INSTRUCTOR
            boolean joined,
            long enrolledCount,
            List<LabProblemItem> problems
    ) {
    }

    public record CreateLabProblemItem(
            Long problemId,
            Integer points
    ) {
    }

    public record CreateLabRequest(
            @Size(max = 255) String title,
            @Size(max = 64) String courseCode,
            @Size(max = 16384) String description,
            @Size(max = 64) String accessCode,
            LocalDateTime startTime,
            LocalDateTime endTime,
            @Size(max = 10) List<String> allowedLanguages,
            Boolean hideVerdictsUntilEnd,
            @Size(max = 100) List<CreateLabProblemItem> problems
    ) {
    }

    public record JoinLabRequest(
            String accessCode
    ) {
    }

    public record StudentProblemOutcome(
            Long problemId,
            String problemTitle,
            String verdict,
            int attempts,
            int earnedPoints,
            int maxPoints,
            Integer maxIntegrityScore
    ) {
    }

    public record StudentLabTriageRow(
            String studentName,
            Long userId,
            int problemsSolved,
            int totalProblems,
            int totalPoints,
            int maxPoints,
            int totalAttempts,
            Integer maxIntegrityScore,
            String integrityLevel,
            Double maxSimilarityPercent,
            String triageStatus, // CLEAN, REVIEW_NEEDED, HIGH_RISK
            List<StudentProblemOutcome> outcomes
    ) {
    }

    public record LabTriageResponse(
            Long labId,
            String labTitle,
            String courseCode,
            String status,
            int totalStudents,
            long highRiskStudents,
            long reviewNeededStudents,
            List<StudentLabTriageRow> students
    ) {
    }
}
