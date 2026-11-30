package com.codejudge.plagiarism;

import com.codejudge.common.dto.PlagiarismPairResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/problems")
public class PlagiarismController {

    private final PlagiarismService plagiarismService;

    public PlagiarismController(PlagiarismService plagiarismService) {
        this.plagiarismService = plagiarismService;
    }

    @GetMapping("/{id}/plagiarism")
    public ResponseEntity<List<PlagiarismPairResponse>> getPlagiarismReport(@PathVariable Long id) {
        return ResponseEntity.ok(plagiarismService.analyzeProblem(id));
    }
}
