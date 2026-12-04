package com.codejudge.data.service;

import com.codejudge.auth.User;
import com.codejudge.common.dto.AdminProblemDetailResponse;
import com.codejudge.common.dto.AdminProblemDetailResponse.AdminTestCaseResponse;
import com.codejudge.common.dto.AnalyticsOverviewResponse;
import com.codejudge.common.dto.AnalyticsOverviewResponse.ProblemStatsDto;
import com.codejudge.common.dto.ProblemDetailResponse;
import com.codejudge.common.dto.ProblemSummaryResponse;
import com.codejudge.common.dto.TestCaseSampleResponse;
import com.codejudge.data.dto.CreateProblemRequest;
import com.codejudge.data.dto.CreateTestCaseRequest;
import com.codejudge.data.exception.BadRequestException;
import com.codejudge.data.exception.ResourceNotFoundException;
import com.codejudge.data.model.Problem;
import com.codejudge.data.model.TestCase;
import com.codejudge.data.repository.ProblemRepository;
import com.codejudge.data.repository.SubmissionRepository;
import com.codejudge.judge.JudgeMetrics;
import com.codejudge.labs.Lab;
import com.codejudge.labs.LabEnrollmentRepository;
import com.codejudge.labs.LabProblem;
import com.codejudge.labs.LabProblemRepository;
import com.codejudge.labs.LabRepository;
import com.codejudge.plagiarism.PlagiarismReviewRepository;
import com.codejudge.plagiarism.PlagiarismService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProblemService {

    private static final Logger log = LoggerFactory.getLogger(ProblemService.class);
    private static final Set<String> VALID_DIFFICULTIES = Set.of("EASY", "MEDIUM", "HARD");
    private static final Set<String> VALID_PROBLEM_TYPES = Set.of("STANDARD", "DEBUGGING", "PARTIAL");
    private static final ObjectMapper DEFAULT_OBJECT_MAPPER = new ObjectMapper();

    private static final int MAX_CODE_MAP_ENTRY_BYTES = 65_536;

    private final ProblemRepository problemRepository;
    private final SubmissionRepository submissionRepository;
    private final PlagiarismReviewRepository plagiarismReviewRepository;
    private final PlagiarismService plagiarismService;
    private final LabProblemRepository labProblemRepository;
    private final LabRepository labRepository;
    private final LabEnrollmentRepository labEnrollmentRepository;
    private final ObjectMapper objectMapper;

    public ProblemService(ProblemRepository problemRepository) {
        this(problemRepository, null, null, null, null, null, null, DEFAULT_OBJECT_MAPPER);
    }

    public ProblemService(ProblemRepository problemRepository, SubmissionRepository submissionRepository) {
        this(problemRepository, submissionRepository, null, null, null, null, null, DEFAULT_OBJECT_MAPPER);
    }

    public ProblemService(
            ProblemRepository problemRepository,
            SubmissionRepository submissionRepository,
            PlagiarismReviewRepository plagiarismReviewRepository,
            PlagiarismService plagiarismService) {
        this(problemRepository, submissionRepository, plagiarismReviewRepository, plagiarismService,
                null, null, null, DEFAULT_OBJECT_MAPPER);
    }

    public ProblemService(
            ProblemRepository problemRepository,
            SubmissionRepository submissionRepository,
            PlagiarismReviewRepository plagiarismReviewRepository,
            PlagiarismService plagiarismService,
            LabProblemRepository labProblemRepository,
            ObjectMapper objectMapper) {
        this(problemRepository, submissionRepository, plagiarismReviewRepository, plagiarismService,
                labProblemRepository, null, null, objectMapper);
    }

    @Autowired
    public ProblemService(
            ProblemRepository problemRepository,
            SubmissionRepository submissionRepository,
            PlagiarismReviewRepository plagiarismReviewRepository,
            PlagiarismService plagiarismService,
            LabProblemRepository labProblemRepository,
            LabRepository labRepository,
            LabEnrollmentRepository labEnrollmentRepository,
            ObjectMapper objectMapper) {
        this.problemRepository = problemRepository;
        this.submissionRepository = submissionRepository;
        this.plagiarismReviewRepository = plagiarismReviewRepository;
        this.plagiarismService = plagiarismService;
        this.labProblemRepository = labProblemRepository;
        this.labRepository = labRepository;
        this.labEnrollmentRepository = labEnrollmentRepository;
        this.objectMapper = objectMapper != null ? objectMapper : DEFAULT_OBJECT_MAPPER;
    }

    @Transactional(readOnly = true)
    public List<ProblemSummaryResponse> getAllProblems() {
        return getAllProblems((User) null, null, null, null);
    }

    @Transactional(readOnly = true)
    public List<ProblemSummaryResponse> getAllProblems(
            Long currentUserId,
            String search,
            String difficulty,
            String tag) {
        return getAllProblemsInternal(currentUserId, false, search, difficulty, tag);
    }

    @Transactional(readOnly = true)
    public List<ProblemSummaryResponse> getAllProblems(
            User currentUser,
            String search,
            String difficulty,
            String tag) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        boolean isInstructor = currentUser != null && "INSTRUCTOR".equalsIgnoreCase(currentUser.getRole());
        return getAllProblemsInternal(userId, isInstructor, search, difficulty, tag);
    }

    private List<ProblemSummaryResponse> getAllProblemsInternal(
            Long currentUserId,
            boolean isInstructor,
            String search,
            String difficulty,
            String tag) {
        LocalDateTime now = LocalDateTime.now();
        Set<Long> lockedProblemIds = resolveLockedProblemIds(currentUserId, isInstructor, now);
        Map<Long, long[]> statsMap = loadPublicProblemStatsMap(now);
        Set<Long> solvedIds = (currentUserId != null && submissionRepository != null)
                ? Set.copyOf(submissionRepository.findSolvedProblemIdsByUserId(currentUserId, now))
                : Set.of();
        Set<Long> attemptedIds = (currentUserId != null && submissionRepository != null)
                ? Set.copyOf(submissionRepository.findAttemptedProblemIdsByUserId(currentUserId))
                : Set.of();

        String searchLower = search != null && !search.isBlank() ? search.trim().toLowerCase() : null;
        String diffUpper = difficulty != null && !difficulty.isBlank() && !"ALL".equalsIgnoreCase(difficulty)
                ? difficulty.trim().toUpperCase()
                : null;
        String tagLower = tag != null && !tag.isBlank() && !"ALL".equalsIgnoreCase(tag)
                ? tag.trim().toLowerCase()
                : null;

        return problemRepository.findAll().stream()
                .filter(p -> !lockedProblemIds.contains(p.getId()))
                .filter(p -> searchLower == null || p.getTitle().toLowerCase().contains(searchLower)
                        || (p.getTags() != null && p.getTags().toLowerCase().contains(searchLower)))
                .filter(p -> diffUpper == null || diffUpper.equalsIgnoreCase(p.getDifficulty()))
                .filter(p -> tagLower == null || parseTags(p.getTags()).stream()
                        .anyMatch(t -> t.equalsIgnoreCase(tagLower)))
                .map(p -> toSummaryResponse(p, statsMap, solvedIds, attemptedIds))
                .toList();
    }

    @Transactional(readOnly = true)
    public ProblemDetailResponse getProblemById(Long id) {
        return getProblemById(id, (User) null);
    }

    @Transactional(readOnly = true)
    public ProblemDetailResponse getProblemById(Long id, Long currentUserId) {
        return getProblemByIdInternal(id, currentUserId, false);
    }

    @Transactional(readOnly = true)
    public ProblemDetailResponse getProblemById(Long id, User currentUser) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        boolean isInstructor = currentUser != null && "INSTRUCTOR".equalsIgnoreCase(currentUser.getRole());
        return getProblemByIdInternal(id, userId, isInstructor);
    }

    private ProblemDetailResponse getProblemByIdInternal(Long id, Long currentUserId, boolean isInstructor) {
        LocalDateTime now = LocalDateTime.now();
        if (resolveLockedProblemIds(currentUserId, isInstructor, now).contains(id)) {
            throw new AccessDeniedException("This problem is currently locked to a lab");
        }
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + id));
        Map<Long, long[]> statsMap = loadPublicProblemStatsMap(id, now);
        Set<Long> solvedIds = (currentUserId != null && submissionRepository != null)
                ? Set.copyOf(submissionRepository.findSolvedProblemIdsByUserId(currentUserId, now))
                : Set.of();
        Set<Long> attemptedIds = (currentUserId != null && submissionRepository != null)
                ? Set.copyOf(submissionRepository.findAttemptedProblemIdsByUserId(currentUserId))
                : Set.of();
        return toDetailResponse(problem, statsMap, solvedIds, attemptedIds);
    }

    private Set<Long> resolveLockedProblemIds(Long currentUserId, boolean isInstructor, LocalDateTime now) {
        if (labRepository == null || isInstructor) {
            return Set.of();
        }
        List<Lab> gatedOrUpcoming = labRepository.findGatedUpcomingOrActiveLabs(now);
        if (gatedOrUpcoming == null || gatedOrUpcoming.isEmpty()) {
            return Set.of();
        }
        Set<Long> enrolledLabIds = (currentUserId != null && labEnrollmentRepository != null)
                ? labEnrollmentRepository.findByUserId(currentUserId).stream()
                        .map(e -> e.getLab().getId())
                        .collect(Collectors.toSet())
                : Set.of();
        Set<Long> locked = new HashSet<>();
        for (Lab lab : gatedOrUpcoming) {
            boolean isUpcoming = now.isBefore(lab.getStartTime());
            boolean isUnlockedForStudent = !isUpcoming && enrolledLabIds.contains(lab.getId());
            if (!isUnlockedForStudent && lab.getProblems() != null) {
                for (LabProblem lp : lab.getProblems()) {
                    if (lp.getProblem() != null && lp.getProblem().getId() != null) {
                        locked.add(lp.getProblem().getId());
                    }
                }
            }
        }
        return locked;
    }

    @Transactional(readOnly = true)
    public AdminProblemDetailResponse getAdminProblemById(Long id) {
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + id));
        List<AdminTestCaseResponse> allCases = problem.getTestCases() == null ? List.of() :
                problem.getTestCases().stream()
                        .map(tc -> new AdminTestCaseResponse(
                                tc.getId(), tc.getInput(), tc.getExpectedOutput(), tc.isSample()))
                        .toList();
        return new AdminProblemDetailResponse(
                problem.getId(),
                problem.getTitle(),
                problem.getDescription(),
                problem.getDifficulty(),
                problem.getTimeLimitMs(),
                problem.getMemoryLimitMb(),
                parseTags(problem.getTags()),
                problem.getConstraints(),
                parseStarterCode(problem.getStarterCodeJson()),
                allCases,
                normalizeProblemType(problem.getProblemType()),
                parseStarterCode(problem.getHarnessCodeJson())
        );
    }

    public ProblemDetailResponse createProblem(CreateProblemRequest request) {
        validateProblemRequest(request);

        Problem problem = Problem.builder()
                .title(request.title().trim())
                .description(request.description().trim())
                .difficulty(request.difficulty().trim().toUpperCase())
                .timeLimitMs(request.timeLimitMs() != null ? request.timeLimitMs() : 2000)
                .memoryLimitMb(request.memoryLimitMb() != null ? request.memoryLimitMb() : 256)
                .tags(serializeTags(request.tags()))
                .constraints(request.constraints())
                .starterCodeJson(serializeStarterCode(request.starterCode()))
                .problemType(normalizeProblemType(request.problemType()))
                .harnessCodeJson(serializeStarterCode(request.harnessCode()))
                .build();

        if (request.testCases() != null) {
            for (CreateTestCaseRequest tcReq : request.testCases()) {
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
        return toDetailResponse(saved, Map.of(), Set.of(), Set.of());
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
        if (request.tags() != null) {
            problem.setTags(serializeTags(request.tags()));
        }
        if (request.constraints() != null) {
            problem.setConstraints(request.constraints());
        }
        if (request.starterCode() != null) {
            problem.setStarterCodeJson(serializeStarterCode(request.starterCode()));
        }
        if (request.problemType() != null && !request.problemType().isBlank()) {
            problem.setProblemType(normalizeProblemType(request.problemType()));
        }
        if (request.harnessCode() != null) {
            problem.setHarnessCodeJson(serializeStarterCode(request.harnessCode()));
        }

        if (request.testCases() != null) {
            diffUpdateTestCases(problem, request.testCases());
        }

        Problem updated = problemRepository.save(problem);
        evictPlagiarismCacheAfterCommit(id);
        return toDetailResponse(updated, loadProblemStatsMap(), Set.of(), Set.of());
    }

    /**
     * Diff-updates TestCase children in place so existing TestCase IDs are preserved
     * and historical SubmissionTestCaseResult references remain accurate.
     */
    private void diffUpdateTestCases(Problem problem, List<CreateTestCaseRequest> incoming) {
        Map<Long, TestCase> existingById = problem.getTestCases().stream()
                .filter(tc -> tc.getId() != null)
                .collect(Collectors.toMap(TestCase::getId, Function.identity()));

        Set<Long> retainedIds = new HashSet<>();
        List<TestCase> toAdd = new ArrayList<>();

        for (CreateTestCaseRequest tcReq : incoming) {
            if (tcReq == null || tcReq.input() == null || tcReq.expectedOutput() == null) {
                continue;
            }
            if (tcReq.id() != null && existingById.containsKey(tcReq.id())) {
                TestCase existing = existingById.get(tcReq.id());
                existing.setInput(tcReq.input());
                existing.setExpectedOutput(tcReq.expectedOutput());
                existing.setSample(Boolean.TRUE.equals(tcReq.sample()));
                retainedIds.add(tcReq.id());
            } else {
                toAdd.add(TestCase.builder()
                        .input(tcReq.input())
                        .expectedOutput(tcReq.expectedOutput())
                        .sample(Boolean.TRUE.equals(tcReq.sample()))
                        .build());
            }
        }

        problem.getTestCases().removeIf(tc -> tc.getId() != null && !retainedIds.contains(tc.getId()));
        for (TestCase newCase : toAdd) {
            problem.addTestCase(newCase);
        }
    }

    public void deleteProblem(Long id) {
        if (!problemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Problem not found with id: " + id);
        }
        if (labProblemRepository != null) {
            labProblemRepository.deleteByProblemId(id);
        }
        if (plagiarismReviewRepository != null) {
            plagiarismReviewRepository.deleteByProblemId(id);
        }
        if (submissionRepository != null) {
            submissionRepository.deleteTestCaseResultsByProblemId(id);
            submissionRepository.bulkDeleteByProblemId(id);
        }
        evictPlagiarismCacheAfterCommit(id);
        problemRepository.deleteById(id);
    }

    private void evictPlagiarismCacheAfterCommit(Long problemId) {
        if (plagiarismService == null) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    plagiarismService.evictProblemCache(problemId);
                }
            });
        } else {
            plagiarismService.evictProblemCache(problemId);
        }
    }

    @Transactional(readOnly = true)
    public Problem getProblemEntity(Long id) {
        return problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public AnalyticsOverviewResponse getAnalyticsOverview(JudgeMetrics.MetricsSnapshot judgeMetrics) {
        List<Problem> problems = problemRepository.findAll();
        Map<Long, long[]> statsMap = loadProblemStatsMap();
        Map<String, Long> verdictCounts = new LinkedHashMap<>();
        long totalSubmissions = 0;
        long totalAccepted = 0;

        if (submissionRepository != null) {
            for (Object[] row : submissionRepository.aggregateVerdictCounts()) {
                String verdict = (String) row[0];
                long count = ((Number) row[1]).longValue();
                verdictCounts.put(verdict, count);
                totalSubmissions += count;
                if ("ACCEPTED".equals(verdict)) {
                    totalAccepted += count;
                }
            }
        }

        List<ProblemStatsDto> problemStats = problems.stream()
                .map(p -> {
                    long[] counts = statsMap.getOrDefault(p.getId(), new long[]{0L, 0L});
                    double rate = counts[0] > 0 ? Math.round((counts[1] * 1000.0) / counts[0]) / 10.0 : 0.0;
                    return new ProblemStatsDto(
                            p.getId(), p.getTitle(), p.getDifficulty(), counts[0], counts[1], rate);
                })
                .toList();

        double overallRate = totalSubmissions > 0
                ? Math.round((totalAccepted * 1000.0) / totalSubmissions) / 10.0
                : 0.0;

        return new AnalyticsOverviewResponse(
                problems.size(),
                totalSubmissions,
                overallRate,
                verdictCounts,
                problemStats,
                judgeMetrics
        );
    }

    private Map<Long, long[]> loadProblemStatsMap() {
        if (submissionRepository == null) {
            return Map.of();
        }
        return toStatsMap(submissionRepository.aggregateStatsByProblem());
    }

    private Map<Long, long[]> loadPublicProblemStatsMap(LocalDateTime now) {
        if (submissionRepository == null) {
            return Map.of();
        }
        return toStatsMap(submissionRepository.aggregateStatsByProblem(now));
    }

    private Map<Long, long[]> loadPublicProblemStatsMap(Long problemId, LocalDateTime now) {
        if (submissionRepository == null) {
            return Map.of();
        }
        return toStatsMap(submissionRepository.aggregateStatsByProblemId(problemId, now));
    }

    private Map<Long, long[]> toStatsMap(List<Object[]> rows) {
        if (rows == null || rows.isEmpty()) {
            return Map.of();
        }
        Map<Long, long[]> map = new HashMap<>();
        for (Object[] row : rows) {
            Long problemId = ((Number) row[0]).longValue();
            long total = row[1] != null ? ((Number) row[1]).longValue() : 0L;
            long accepted = row[2] != null ? ((Number) row[2]).longValue() : 0L;
            map.put(problemId, new long[]{total, accepted});
        }
        return map;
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
        String normalizedDifficulty = request.difficulty().trim().toUpperCase();
        if (!VALID_DIFFICULTIES.contains(normalizedDifficulty)) {
            throw new BadRequestException("Problem difficulty must be EASY, MEDIUM, or HARD");
        }
        if (request.problemType() != null && !request.problemType().isBlank()) {
            String normalizedType = request.problemType().trim().toUpperCase();
            if (!VALID_PROBLEM_TYPES.contains(normalizedType)) {
                throw new BadRequestException("Problem type must be STANDARD, DEBUGGING, or PARTIAL");
            }
        }
        if (request.timeLimitMs() != null && (request.timeLimitMs() < 100 || request.timeLimitMs() > 15000)) {
            throw new BadRequestException("Time limit must be between 100 and 15000 ms");
        }
        if (request.memoryLimitMb() != null && (request.memoryLimitMb() < 32 || request.memoryLimitMb() > 1024)) {
            throw new BadRequestException("Memory limit must be between 32 and 1024 MB");
        }
        validateCodeMapSizes("starterCode", request.starterCode());
        validateCodeMapSizes("harnessCode", request.harnessCode());
        long validTestCases = request.testCases() == null ? 0 : request.testCases().stream()
                .filter(tc -> tc != null && tc.input() != null && tc.expectedOutput() != null)
                .count();
        if (validTestCases == 0) {
            throw new BadRequestException("At least one valid test case is required");
        }
    }

    private void validateCodeMapSizes(String fieldName, Map<String, String> codeMap) {
        if (codeMap == null || codeMap.isEmpty()) {
            return;
        }
        for (Map.Entry<String, String> entry : codeMap.entrySet()) {
            String value = entry.getValue();
            if (value != null && value.getBytes(StandardCharsets.UTF_8).length > MAX_CODE_MAP_ENTRY_BYTES) {
                throw new BadRequestException(
                        fieldName + " entry for " + entry.getKey() + " exceeds maximum allowed size of "
                                + MAX_CODE_MAP_ENTRY_BYTES + " bytes");
            }
        }
    }

    public ProblemSummaryResponse toSummaryResponse(Problem problem) {
        return toSummaryResponse(problem, Map.of(), Set.of(), Set.of());
    }

    private ProblemSummaryResponse toSummaryResponse(
            Problem problem,
            Map<Long, long[]> statsMap,
            Set<Long> solvedIds,
            Set<Long> attemptedIds) {
        long[] counts = statsMap.getOrDefault(problem.getId(), new long[]{0L, 0L});
        double acceptanceRate = counts[0] > 0 ? Math.round((counts[1] * 1000.0) / counts[0]) / 10.0 : 0.0;
        String userStatus = resolveUserStatus(problem.getId(), solvedIds, attemptedIds);
        return new ProblemSummaryResponse(
                problem.getId(),
                problem.getTitle(),
                problem.getDifficulty(),
                problem.getTimeLimitMs(),
                problem.getMemoryLimitMb(),
                parseTags(problem.getTags()),
                acceptanceRate,
                counts[0],
                userStatus,
                normalizeProblemType(problem.getProblemType())
        );
    }

    public ProblemDetailResponse toDetailResponse(Problem problem) {
        return toDetailResponse(problem, Map.of(), Set.of(), Set.of());
    }

    private ProblemDetailResponse toDetailResponse(
            Problem problem,
            Map<Long, long[]> statsMap,
            Set<Long> solvedIds,
            Set<Long> attemptedIds) {
        List<TestCaseSampleResponse> sampleCases = problem.getTestCases() == null ? List.of() :
                problem.getTestCases().stream()
                        .filter(TestCase::isSample)
                        .map(tc -> new TestCaseSampleResponse(tc.getId(), tc.getInput(), tc.getExpectedOutput()))
                        .toList();

        long[] counts = statsMap.getOrDefault(problem.getId(), new long[]{0L, 0L});
        double acceptanceRate = counts[0] > 0 ? Math.round((counts[1] * 1000.0) / counts[0]) / 10.0 : 0.0;

        return new ProblemDetailResponse(
                problem.getId(),
                problem.getTitle(),
                problem.getDescription(),
                problem.getDifficulty(),
                problem.getTimeLimitMs(),
                problem.getMemoryLimitMb(),
                parseTags(problem.getTags()),
                problem.getConstraints(),
                parseStarterCode(problem.getStarterCodeJson()),
                acceptanceRate,
                resolveUserStatus(problem.getId(), solvedIds, attemptedIds),
                sampleCases,
                normalizeProblemType(problem.getProblemType())
        );
    }

    private String normalizeProblemType(String problemType) {
        if (problemType == null || problemType.isBlank()) {
            return "STANDARD";
        }
        String normalized = problemType.trim().toUpperCase();
        return VALID_PROBLEM_TYPES.contains(normalized) ? normalized : "STANDARD";
    }

    private String resolveUserStatus(Long problemId, Set<Long> solvedIds, Set<Long> attemptedIds) {
        if (solvedIds.contains(problemId)) {
            return "SOLVED";
        }
        if (attemptedIds.contains(problemId)) {
            return "ATTEMPTED";
        }
        return "UNSOLVED";
    }

    private List<String> parseTags(String tagsCsv) {
        if (tagsCsv == null || tagsCsv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(tagsCsv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private String serializeTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return "";
        }
        return tags.stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining(","));
    }

    private Map<String, String> parseStarterCode(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            log.warn("Failed to parse JSON code map: {}", e.getMessage());
            return Map.of();
        }
    }

    private String serializeStarterCode(Map<String, String> starterCode) {
        if (starterCode == null || starterCode.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(starterCode);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize JSON code map: {}", e.getMessage());
            return null;
        }
    }
}
