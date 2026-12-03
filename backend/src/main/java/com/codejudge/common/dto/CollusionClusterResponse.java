package com.codejudge.common.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CollusionClusterResponse(
        int clusterId,
        int memberCount,
        double avgSimilarity,
        double maxSimilarity,
        double maxCombinedRisk,
        long highRiskMemberCount,
        List<ClusterMember> members,
        List<ClusterEdge> edges
) {
    public record ClusterMember(
            Long submissionId,
            String studentName,
            String language,
            String verdict,
            LocalDateTime createdAt,
            Integer integrityScore,
            String integrityLevel
    ) {
    }

    public record ClusterEdge(
            Long submissionAId,
            Long submissionBId,
            String studentA,
            String studentB,
            double similarityPercent,
            double combinedRiskScore
    ) {
    }
}
