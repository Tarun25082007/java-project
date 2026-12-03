package com.codejudge.plagiarism;

import com.codejudge.auth.User;
import com.codejudge.common.dto.CollusionClusterResponse;
import com.codejudge.common.dto.PlagiarismCompareResponse;
import com.codejudge.common.dto.PlagiarismPairResponse;
import com.codejudge.common.dto.PlagiarismReviewResponse;
import com.codejudge.common.dto.SubmissionTimelineResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/problems")
public class PlagiarismController {

    private final PlagiarismService plagiarismService;

    public PlagiarismController(PlagiarismService plagiarismService) {
        this.plagiarismService = plagiarismService;
    }

    @GetMapping("/{id}/plagiarism")
    public ResponseEntity<List<PlagiarismPairResponse>> getPlagiarismReport(
            @PathVariable Long id,
            @RequestParam(name = "crossLanguage", defaultValue = "false") boolean crossLanguage) {
        return ResponseEntity.ok(plagiarismService.analyzeProblem(id, crossLanguage));
    }

    @GetMapping("/{id}/plagiarism/compare")
    public ResponseEntity<PlagiarismCompareResponse> comparePair(
            @PathVariable Long id,
            @RequestParam Long submissionAId,
            @RequestParam Long submissionBId) {
        return ResponseEntity.ok(plagiarismService.comparePair(id, submissionAId, submissionBId));
    }

    @GetMapping("/{id}/plagiarism/clusters")
    public ResponseEntity<List<CollusionClusterResponse>> getClusters(
            @PathVariable Long id,
            @RequestParam(name = "threshold", defaultValue = "75") double threshold,
            @RequestParam(name = "crossLanguage", defaultValue = "false") boolean crossLanguage) {
        return ResponseEntity.ok(plagiarismService.detectClusters(id, threshold, crossLanguage));
    }

    @GetMapping("/{id}/plagiarism/timelines")
    public ResponseEntity<SubmissionTimelineResponse> getPairTimelines(
            @PathVariable Long id,
            @RequestParam Long submissionAId,
            @RequestParam Long submissionBId) {
        return ResponseEntity.ok(plagiarismService.getPairTimelines(id, submissionAId, submissionBId));
    }

    @PutMapping("/{id}/plagiarism/review")
    public ResponseEntity<PlagiarismReviewResponse> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody PlagiarismReviewRequest request,
            @AuthenticationPrincipal User currentUser) {
        String reviewer = currentUser != null ? currentUser.getUsername() : "instructor";
        return ResponseEntity.ok(plagiarismService.updateReview(id, request, reviewer));
    }
}
