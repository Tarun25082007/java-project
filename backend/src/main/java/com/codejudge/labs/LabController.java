package com.codejudge.labs;

import com.codejudge.auth.User;
import com.codejudge.common.dto.LabDtos.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/labs")
@RequiredArgsConstructor
public class LabController {

    private final LabService labService;

    @GetMapping
    public ResponseEntity<List<LabSummaryResponse>> listLabs(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(labService.listLabs(currentUser));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LabDetailResponse> getLab(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(labService.getLabById(id, currentUser));
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<LabDetailResponse> joinLab(
            @PathVariable Long id,
            @RequestBody(required = false) JoinLabRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(labService.joinLab(id, request, currentUser));
    }

    @PostMapping
    public ResponseEntity<LabDetailResponse> createLab(
            @Valid @RequestBody CreateLabRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(labService.createLab(request, currentUser));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LabDetailResponse> updateLab(
            @PathVariable Long id,
            @Valid @RequestBody CreateLabRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(labService.updateLab(id, request, currentUser));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLab(@PathVariable Long id) {
        labService.deleteLab(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/triage")
    public ResponseEntity<LabTriageResponse> getLabTriage(@PathVariable Long id) {
        return ResponseEntity.ok(labService.getLabTriage(id));
    }
}
