package com.codejudge.data.service;

import com.codejudge.common.dto.ProblemDetailResponse;
import com.codejudge.common.dto.ProblemSummaryResponse;
import com.codejudge.common.dto.TestCaseSampleResponse;
import com.codejudge.data.dto.CreateProblemRequest;
import com.codejudge.data.exception.BadRequestException;
import com.codejudge.data.exception.ResourceNotFoundException;
import com.codejudge.data.model.Problem;
import com.codejudge.data.model.TestCase;
import com.codejudge.data.repository.ProblemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProblemService {

    private final ProblemRepository problemRepository;

    public ProblemService(ProblemRepository problemRepository) {
        this.problemRepository = problemRepository;
    }

    @Transactional(readOnly = true)
    public List<ProblemSummaryResponse> getAllProblems() {
        return problemRepository.findAll().stream()
                .map(this::toSummaryResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProblemDetailResponse getProblemById(Long id) {
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + id));
        return toDetailResponse(problem);
    }

    public ProblemDetailResponse createProblem(CreateProblemRequest request) {
        validateProblemRequest(request);

        Problem problem = Problem.builder()
                .title(request.title().trim())
                .description(request.description().trim())
                .difficulty(request.difficulty().trim().toUpperCase())
                .timeLimitMs(request.timeLimitMs() != null ? request.timeLimitMs() : 2000)
                .memoryLimitMb(request.memoryLimitMb() != null ? request.memoryLimitMb() : 256)
                .build();

        if (request.testCases() != null) {
            for (var tcReq : request.testCases()) {
                if (tcReq.input() != null && tcReq.expectedOutput() != null) {
                    TestCase tc = TestCase.builder()
                            .input(tcReq.input())
                            .expectedOutput(tcReq.expectedOutput())
                            .sample(Boolean.TRUE.equals(tcReq.sample()))
                            .build();
                    problem.addTestCase(tc);
                }
            }
        }

        Problem saved = problemRepository.save(problem);
        return toDetailResponse(saved);
    }

    public ProblemDetailResponse updateProblem(Long id, CreateProblemRequest request) {
        validateProblemRequest(request);

        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + id));

        problem.setTitle(request.title().trim());
        problem.setDescription(request.description().trim());
        problem.setDifficulty(request.difficulty().trim().toUpperCase());
        if (request.timeLimitMs() != null) {
            problem.setTimeLimitMs(request.timeLimitMs());
        }
        if (request.memoryLimitMb() != null) {
            problem.setMemoryLimitMb(request.memoryLimitMb());
        }

        if (request.testCases() != null) {
            problem.getTestCases().clear();
            for (var tcReq : request.testCases()) {
                if (tcReq.input() != null && tcReq.expectedOutput() != null) {
                    TestCase tc = TestCase.builder()
                            .input(tcReq.input())
                            .expectedOutput(tcReq.expectedOutput())
                            .sample(Boolean.TRUE.equals(tcReq.sample()))
                            .build();
                    problem.addTestCase(tc);
                }
            }
        }

        Problem updated = problemRepository.save(problem);
        return toDetailResponse(updated);
    }

    public void deleteProblem(Long id) {
        if (!problemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Problem not found with id: " + id);
        }
        problemRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Problem getProblemEntity(Long id) {
        return problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + id));
    }

    private void validateProblemRequest(CreateProblemRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body cannot be null");
        }
        if (request.title() == null || request.title().isBlank()) {
            throw new BadRequestException("Problem title is required");
        }
        if (request.description() == null || request.description().isBlank()) {
            throw new BadRequestException("Problem description is required");
        }
        if (request.difficulty() == null || request.difficulty().isBlank()) {
            throw new BadRequestException("Problem difficulty is required (EASY, MEDIUM, HARD)");
        }
    }

    public ProblemSummaryResponse toSummaryResponse(Problem problem) {
        return new ProblemSummaryResponse(
                problem.getId(),
                problem.getTitle(),
                problem.getDifficulty(),
                problem.getTimeLimitMs(),
                problem.getMemoryLimitMb()
        );
    }

    public ProblemDetailResponse toDetailResponse(Problem problem) {
        List<TestCaseSampleResponse> sampleCases = problem.getTestCases() == null ? List.of() :
                problem.getTestCases().stream()
                        .filter(TestCase::isSample)
                        .map(tc -> new TestCaseSampleResponse(tc.getId(), tc.getInput(), tc.getExpectedOutput()))
                        .toList();

        return new ProblemDetailResponse(
                problem.getId(),
                problem.getTitle(),
                problem.getDescription(),
                problem.getDifficulty(),
                problem.getTimeLimitMs(),
                problem.getMemoryLimitMb(),
                sampleCases
        );
    }
}
