package com.codejudge.plagiarism;

import com.codejudge.common.dto.CollusionClusterResponse;
import com.codejudge.common.dto.CollusionClusterResponse.ClusterEdge;
import com.codejudge.common.dto.CollusionClusterResponse.ClusterMember;
import com.codejudge.common.dto.PlagiarismCompareResponse;
import com.codejudge.common.dto.PlagiarismPairResponse;
import com.codejudge.common.dto.PlagiarismReviewResponse;
import com.codejudge.common.dto.SubmissionTelemetrySummary;
import com.codejudge.common.dto.SubmissionTimelineResponse;
import com.codejudge.common.dto.SubmissionTimelineResponse.AttemptNode;
import com.codejudge.data.exception.BadRequestException;
import com.codejudge.data.exception.ResourceNotFoundException;
import com.codejudge.data.model.Problem;
import com.codejudge.data.model.Submission;
import com.codejudge.data.repository.ProblemRepository;
import com.codejudge.data.repository.SubmissionRepository;
import com.codejudge.plagiarism.CodeNormalizer.PositionedToken;
import com.codejudge.plagiarism.WinnowingDetector.ComparisonMatch;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class PlagiarismService {

    private static final Logger log = LoggerFactory.getLogger(PlagiarismService.class);
    private static final int MAX_CACHE_ENTRIES = 256;
    private static final Set<String> VALID_REVIEW_STATUSES = Set.of("PENDING", "CONFIRMED", "DISMISSED");
    private static final ObjectMapper DEFAULT_OBJECT_MAPPER = new ObjectMapper();

    private final ProblemRepository problemRepository;
    private final SubmissionRepository submissionRepository;
    private final PlagiarismReviewRepository reviewRepository;
    private final TransactionTemplate transactionTemplate;
    private final ObjectMapper objectMapper;
    private final ReentrantLock cacheLock = new ReentrantLock();
    private final Map<String, CachedReport> reportCache = new LinkedHashMap<>(MAX_CACHE_ENTRIES + 1, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, CachedReport> eldest) {
            return size() > MAX_CACHE_ENTRIES;
        }
    };

    public PlagiarismService(
            ProblemRepository problemRepository,
            SubmissionRepository submissionRepository) {
        this(problemRepository, submissionRepository, null, null, DEFAULT_OBJECT_MAPPER);
    }

    public PlagiarismService(
            ProblemRepository problemRepository,
            SubmissionRepository submissionRepository,
            PlagiarismReviewRepository reviewRepository) {
        this(problemRepository, submissionRepository, reviewRepository, null, DEFAULT_OBJECT_MAPPER);
    }

    @Autowired
    public PlagiarismService(
            ProblemRepository problemRepository,
            SubmissionRepository submissionRepository,
            PlagiarismReviewRepository reviewRepository,
            TransactionTemplate transactionTemplate,
            ObjectMapper objectMapper) {
        this.problemRepository = problemRepository;
        this.submissionRepository = submissionRepository;
        this.reviewRepository = reviewRepository;
        this.transactionTemplate = transactionTemplate;
        this.objectMapper = objectMapper != null ? objectMapper : DEFAULT_OBJECT_MAPPER;
    }

    public List<PlagiarismPairResponse> analyzeProblem(Long problemId) {
        return analyzeProblem(problemId, false);
    }

    public List<PlagiarismPairResponse> analyzeProblem(Long problemId, boolean crossLanguage) {
        return analyzeProblemInternal(problemId, crossLanguage).pairs();
    }

    private AnalysisOutcome analyzeProblemInternal(Long problemId, boolean crossLanguage) {
        ProblemSnapshot snapshot = loadProblemSnapshot(problemId);
        String cacheKey = problemId + ":" + crossLanguage;
        CachedReport cached = getCachedReport(cacheKey);
        if (cached != null
                && cached.maxSubmissionId() == snapshot.maxSubId()
                && cached.submissionCount() == snapshot.subCount()
                && cached.starterCodeHash() == snapshot.starterHash()) {
            List<PlagiarismPairResponse> reviewed = applyReviewsInTx(problemId, cached.pairs());
            return new AnalysisOutcome(reviewed, null);
        }

        List<Submission> ordered = loadOrderedSubmissions(problemId);
        Map<String, Set<Long>> boilerplateByLang = extractBoilerplateHashes(snapshot.starterCodeJson(), objectMapper);
        Map<String, Submission> latestByStudentAndLang = new LinkedHashMap<>();
        Map<Long, Submission> submissionById = new HashMap<>();
        for (Submission sub : ordered) {
            if (sub.getId() != null) {
                submissionById.put(sub.getId(), sub);
            }
            if (sub.getUser() != null && "INSTRUCTOR".equalsIgnoreCase(sub.getUser().getRole())) {
                continue;
            }
            if (sub.getSourceCode() == null || sub.getSourceCode().isBlank() || sub.getStudentName() == null) {
                continue;
            }
            String lang = normalizeLang(sub.getLanguage());
            String studentKey = resolveStudentIdentityKey(sub) + (crossLanguage ? "" : "|" + lang);
            latestByStudentAndLang.putIfAbsent(studentKey, sub);
        }

        List<Submission> candidates = new ArrayList<>(latestByStudentAndLang.values());
        List<List<PositionedToken>> tokenized = candidates.stream()
                .map(s -> CodeNormalizer.tokenizeWithLines(s.getLanguage(), s.getSourceCode()))
                .toList();

        List<Map<Long, Set<Integer>>> sameLangFingerprints = new ArrayList<>(candidates.size());
        List<Map<Long, Set<Integer>>> crossLangFingerprints = crossLanguage ? new ArrayList<>(candidates.size()) : List.of();
        for (int i = 0; i < candidates.size(); i++) {
            String lang = normalizeLang(candidates.get(i).getLanguage());
            Set<Long> ignored = boilerplateByLang.getOrDefault(lang, Set.of());
            sameLangFingerprints.add(WinnowingDetector.precomputeFingerprintMap(tokenized.get(i), ignored));
            if (crossLanguage) {
                crossLangFingerprints.add(WinnowingDetector.precomputeFingerprintMap(tokenized.get(i), Set.of()));
            }
        }

        List<PlagiarismPairResponse> rawPairs = new ArrayList<>();
        for (int i = 0; i < candidates.size(); i++) {
            for (int j = i + 1; j < candidates.size(); j++) {
                Submission a = candidates.get(i);
                Submission b = candidates.get(j);
                if (resolveStudentIdentityKey(a).equals(resolveStudentIdentityKey(b))) {
                    continue;
                }
                String langA = normalizeLang(a.getLanguage());
                String langB = normalizeLang(b.getLanguage());
                if (!crossLanguage && !langA.equals(langB)) {
                    continue;
                }

                boolean sameLang = langA.equals(langB);
                ComparisonMatch match;
                if (tokenized.get(i).size() >= 5 && tokenized.get(j).size() >= 5) {
                    List<Map<Long, Set<Integer>>> fpList = sameLang ? sameLangFingerprints : crossLangFingerprints;
                    match = WinnowingDetector.comparePrecomputed(fpList.get(i), fpList.get(j));
                } else {
                    Set<Long> ignored = sameLang ? boilerplateByLang.getOrDefault(langA, Set.of()) : Set.of();
                    match = WinnowingDetector.compare(tokenized.get(i), tokenized.get(j), ignored);
                }

                Submission first = a;
                Submission second = b;
                Set<Integer> matchedLinesFirst = match.matchedLinesA();
                Set<Integer> matchedLinesSecond = match.matchedLinesB();
                if (a.getId() != null && b.getId() != null && a.getId() > b.getId()) {
                    first = b;
                    second = a;
                    matchedLinesFirst = match.matchedLinesB();
                    matchedLinesSecond = match.matchedLinesA();
                }

                int matchedCount = Math.max(matchedLinesFirst.size(), matchedLinesSecond.size());
                String pairLanguage = sameLang ? langA : (langA + "/" + langB);
                SubmissionTelemetrySummary telemetryA = IntegrityRiskCalculator.toSummary(first);
                SubmissionTelemetrySummary telemetryB = IntegrityRiskCalculator.toSummary(second);
                double combinedRisk = IntegrityRiskCalculator.computeCombinedPairRisk(
                        match.similarityPercent(),
                        first.getIntegrityScore(),
                        second.getIntegrityScore()
                );

                rawPairs.add(new PlagiarismPairResponse(
                        first.getId(),
                        second.getId(),
                        first.getStudentName(),
                        second.getStudentName(),
                        pairLanguage,
                        match.similarityPercent(),
                        "PENDING",
                        null,
                        matchedCount,
                        combinedRisk,
                        telemetryA,
                        telemetryB
                ));
            }
        }

        rawPairs.sort(Comparator.comparingDouble(PlagiarismPairResponse::combinedRiskScore)
                .thenComparingDouble(PlagiarismPairResponse::similarityPercent)
                .reversed());
        putCachedReport(cacheKey, new CachedReport(snapshot.maxSubId(), snapshot.subCount(), snapshot.starterHash(), rawPairs));
        return new AnalysisOutcome(applyReviewsInTx(problemId, rawPairs), submissionById);
    }

    @Transactional(readOnly = true)
    public PlagiarismCompareResponse comparePair(Long problemId, Long submissionAId, Long submissionBId) {
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + problemId));
        Submission subA = submissionRepository.findById(submissionAId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + submissionAId));
        Submission subB = submissionRepository.findById(submissionBId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + submissionBId));

        if (!subA.getProblem().getId().equals(problemId) || !subB.getProblem().getId().equals(problemId)) {
            throw new BadRequestException("Both submissions must belong to problem " + problemId);
        }

        String langA = normalizeLang(subA.getLanguage());
        String langB = normalizeLang(subB.getLanguage());
        Map<String, Set<Long>> boilerplateByLang = extractBoilerplateHashes(problem.getStarterCodeJson(), objectMapper);
        Set<Long> ignored = langA.equals(langB) ? boilerplateByLang.getOrDefault(langA, Set.of()) : Set.of();

        List<PositionedToken> tokensA = CodeNormalizer.tokenizeWithLines(langA, subA.getSourceCode());
        List<PositionedToken> tokensB = CodeNormalizer.tokenizeWithLines(langB, subB.getSourceCode());
        ComparisonMatch match = WinnowingDetector.compare(tokensA, tokensB, ignored);

        long lowId = Math.min(submissionAId, submissionBId);
        long highId = Math.max(submissionAId, submissionBId);
        PlagiarismReview review = reviewRepository != null
                ? reviewRepository.findByProblemIdAndSubmissionAIdAndSubmissionBId(problemId, lowId, highId).orElse(null)
                : null;
        double combinedRisk = IntegrityRiskCalculator.computeCombinedPairRisk(
                match.similarityPercent(),
                subA.getIntegrityScore(),
                subB.getIntegrityScore()
        );

        return new PlagiarismCompareResponse(
                subA.getId(),
                subB.getId(),
                subA.getStudentName(),
                subB.getStudentName(),
                langA,
                langB,
                subA.getSourceCode(),
                subB.getSourceCode(),
                new ArrayList<>(match.matchedLinesA()),
                new ArrayList<>(match.matchedLinesB()),
                match.similarityPercent(),
                review != null ? review.getStatus() : "PENDING",
                review != null ? review.getNotes() : null,
                combinedRisk,
                IntegrityRiskCalculator.toSummary(subA),
                IntegrityRiskCalculator.toSummary(subB)
        );
    }

    @Transactional
    public PlagiarismReviewResponse updateReview(Long problemId, PlagiarismReviewRequest request, String reviewer) {
        if (reviewRepository == null) {
            throw new IllegalStateException("PlagiarismReviewRepository is required for review updates");
        }
        if (!problemRepository.existsById(problemId)) {
            throw new ResourceNotFoundException("Problem not found with id: " + problemId);
        }
        if (Objects.equals(request.submissionAId(), request.submissionBId())) {
            throw new BadRequestException("Cannot review a submission against itself");
        }
        Submission subA = submissionRepository.findById(request.submissionAId())
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + request.submissionAId()));
        Submission subB = submissionRepository.findById(request.submissionBId())
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + request.submissionBId()));
        if (!subA.getProblem().getId().equals(problemId) || !subB.getProblem().getId().equals(problemId)) {
            throw new BadRequestException("Both submissions must belong to problem " + problemId);
        }

        String status = request.status().trim().toUpperCase(Locale.ROOT);
        if (!VALID_REVIEW_STATUSES.contains(status)) {
            throw new BadRequestException("Review status must be PENDING, CONFIRMED, or DISMISSED");
        }
        long lowId = Math.min(request.submissionAId(), request.submissionBId());
        long highId = Math.max(request.submissionAId(), request.submissionBId());

        PlagiarismReview review = reviewRepository
                .findByProblemIdAndSubmissionAIdAndSubmissionBId(problemId, lowId, highId)
                .orElseGet(() -> PlagiarismReview.builder()
                        .problemId(problemId)
                        .submissionAId(lowId)
                        .submissionBId(highId)
                        .build());

        review.setStatus(status);
        review.setNotes(request.notes());
        review.setReviewedBy(reviewer);
        review.setUpdatedAt(LocalDateTime.now());
        PlagiarismReview saved = reviewRepository.save(review);
        return new PlagiarismReviewResponse(
                saved.getId(),
                saved.getProblemId(),
                saved.getSubmissionAId(),
                saved.getSubmissionBId(),
                saved.getStatus(),
                saved.getNotes(),
                saved.getReviewedBy(),
                saved.getUpdatedAt()
        );
    }

    public List<CollusionClusterResponse> detectClusters(Long problemId, double threshold, boolean crossLanguage) {
        double safeThreshold = Math.max(0.0, Math.min(100.0, threshold));
        AnalysisOutcome outcome = analyzeProblemInternal(problemId, crossLanguage);
        List<PlagiarismPairResponse> pairs = outcome.pairs();
        List<PlagiarismPairResponse> qualifying = pairs.stream()
                .filter(p -> (p.similarityPercent() != null && p.similarityPercent() >= safeThreshold))
                .toList();
        if (qualifying.isEmpty()) {
            return List.of();
        }

        final Map<Long, Submission> submissionById = outcome.submissionById() != null
                ? outcome.submissionById()
                : loadSubmissionsByIds(qualifying);

        Map<Long, List<PlagiarismPairResponse>> adjacency = new LinkedHashMap<>();
        for (PlagiarismPairResponse p : qualifying) {
            adjacency.computeIfAbsent(p.submissionAId(), k -> new ArrayList<>()).add(p);
            adjacency.computeIfAbsent(p.submissionBId(), k -> new ArrayList<>()).add(p);
        }

        Set<Long> visited = new HashSet<>();
        List<CollusionClusterResponse> clusters = new ArrayList<>();

        for (Long startId : adjacency.keySet()) {
            if (!visited.add(startId)) {
                continue;
            }
            Queue<Long> queue = new ArrayDeque<>();
            queue.add(startId);
            Set<Long> componentIds = new LinkedHashSet<>();
            Set<String> seenEdges = new HashSet<>();
            List<ClusterEdge> edges = new ArrayList<>();

            while (!queue.isEmpty()) {
                Long current = queue.poll();
                componentIds.add(current);
                for (PlagiarismPairResponse pair : adjacency.getOrDefault(current, List.of())) {
                    Long other = pair.submissionAId().equals(current) ? pair.submissionBId() : pair.submissionAId();
                    long low = Math.min(pair.submissionAId(), pair.submissionBId());
                    long high = Math.max(pair.submissionAId(), pair.submissionBId());
                    if (seenEdges.add(low + ":" + high)) {
                        edges.add(new ClusterEdge(
                                pair.submissionAId(),
                                pair.submissionBId(),
                                pair.studentA(),
                                pair.studentB(),
                                pair.similarityPercent(),
                                pair.combinedRiskScore() != null ? pair.combinedRiskScore() : pair.similarityPercent()
                        ));
                    }
                    if (visited.add(other)) {
                        queue.add(other);
                    }
                }
            }

            if (componentIds.size() < 2) {
                continue;
            }

            List<ClusterMember> members = componentIds.stream()
                    .map(id -> {
                        Submission sub = submissionById.get(id);
                        if (sub == null) {
                            return new ClusterMember(id, "Submission #" + id, "UNKNOWN", "UNKNOWN", null, null, "UNKNOWN");
                        }
                        return new ClusterMember(
                                sub.getId(),
                                sub.getStudentName(),
                                normalizeLang(sub.getLanguage()),
                                sub.getVerdict(),
                                sub.getCreatedAt(),
                                sub.getIntegrityScore(),
                                sub.getIntegrityLevel() != null
                                        ? sub.getIntegrityLevel()
                                        : IntegrityRiskCalculator.classifyLevel(sub.getIntegrityScore())
                        );
                    })
                    .sorted(Comparator.comparing(ClusterMember::studentName, String.CASE_INSENSITIVE_ORDER))
                    .toList();

            double avgSim = Math.round((edges.stream().mapToDouble(ClusterEdge::similarityPercent).average().orElse(0.0)) * 10.0) / 10.0;
            double maxSim = edges.stream().mapToDouble(ClusterEdge::similarityPercent).max().orElse(0.0);
            double maxRisk = edges.stream().mapToDouble(ClusterEdge::combinedRiskScore).max().orElse(0.0);
            long highRiskCount = members.stream()
                    .filter(m -> "HIGH".equalsIgnoreCase(m.integrityLevel()))
                    .count();

            clusters.add(new CollusionClusterResponse(
                    0,
                    members.size(),
                    avgSim,
                    maxSim,
                    maxRisk,
                    highRiskCount,
                    members,
                    edges
            ));
        }

        clusters.sort(Comparator.comparingInt(CollusionClusterResponse::memberCount)
                .thenComparingDouble(CollusionClusterResponse::maxCombinedRisk)
                .reversed());

        List<CollusionClusterResponse> numbered = new ArrayList<>(clusters.size());
        for (int i = 0; i < clusters.size(); i++) {
            CollusionClusterResponse c = clusters.get(i);
            numbered.add(new CollusionClusterResponse(
                    i + 1,
                    c.memberCount(),
                    c.avgSimilarity(),
                    c.maxSimilarity(),
                    c.maxCombinedRisk(),
                    c.highRiskMemberCount(),
                    c.members(),
                    c.edges()
            ));
        }
        return numbered;
    }

    @Transactional(readOnly = true)
    public SubmissionTimelineResponse getPairTimelines(Long problemId, Long submissionAId, Long submissionBId) {
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + problemId));
        Submission subA = submissionRepository.findById(submissionAId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + submissionAId));
        Submission subB = submissionRepository.findById(submissionBId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + submissionBId));

        if (!subA.getProblem().getId().equals(problemId) || !subB.getProblem().getId().equals(problemId)) {
            throw new BadRequestException("Both submissions must belong to problem " + problemId);
        }

        Map<String, Set<Long>> boilerplateByLang = extractBoilerplateHashes(problem.getStarterCodeJson(), objectMapper);
        List<Submission> allDesc = submissionRepository.findByProblemIdWithUserOrderByCreatedAtDesc(problemId);

        String keyA = resolveStudentIdentityKey(subA);
        String keyB = resolveStudentIdentityKey(subB);

        List<AttemptNode> attemptsA = buildStudentTimeline(allDesc, keyA, boilerplateByLang);
        List<AttemptNode> attemptsB = buildStudentTimeline(allDesc, keyB, boilerplateByLang);

        return new SubmissionTimelineResponse(
                subA.getStudentName(),
                subB.getStudentName(),
                attemptsA,
                attemptsB
        );
    }

    private List<AttemptNode> buildStudentTimeline(
            List<Submission> allDesc,
            String studentIdentityKey,
            Map<String, Set<Long>> boilerplateByLang) {
        List<Submission> chronological = allDesc.stream()
                .filter(s -> studentIdentityKey.equals(resolveStudentIdentityKey(s)))
                .sorted(Comparator.comparing(Submission::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Submission::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        List<AttemptNode> nodes = new ArrayList<>(chronological.size());
        Submission prevSub = null;
        List<PositionedToken> prevTokens = null;

        for (Submission current : chronological) {
            String lang = normalizeLang(current.getLanguage());
            List<PositionedToken> currentTokens = CodeNormalizer.tokenizeWithLines(lang, current.getSourceCode());
            Double simFromPrev = null;
            boolean abruptJump = false;
            String jumpReason = null;

            if (prevSub != null) {
                String prevLang = normalizeLang(prevSub.getLanguage());
                Set<Long> ignored = lang.equals(prevLang) ? boilerplateByLang.getOrDefault(lang, Set.of()) : Set.of();
                ComparisonMatch match = WinnowingDetector.compare(prevTokens, currentTokens, ignored);
                simFromPrev = match.similarityPercent();

                boolean prevFailed = !"ACCEPTED".equalsIgnoreCase(prevSub.getVerdict());
                boolean currentAccepted = "ACCEPTED".equalsIgnoreCase(current.getVerdict());
                if (prevFailed && currentAccepted) {
                    boolean suddenRewrite = simFromPrev < 35.0;
                    boolean highBehaviorRisk = current.getIntegrityScore() != null && current.getIntegrityScore() >= 50;
                    if (suddenRewrite && highBehaviorRisk) {
                        abruptJump = true;
                        jumpReason = "Sudden rewrite (" + simFromPrev + "% from prior attempt) + elevated paste/behavior risk";
                    } else if (suddenRewrite) {
                        abruptJump = true;
                        jumpReason = "Sudden rewrite from failed attempt (" + simFromPrev + "% similarity)";
                    } else if (highBehaviorRisk) {
                        abruptJump = true;
                        jumpReason = "Failed-to-AC transition with elevated behavioral risk (" + current.getIntegrityScore() + ")";
                    }
                }
            }

            nodes.add(new AttemptNode(
                    current.getId(),
                    current.getVerdict(),
                    lang,
                    current.getPassedCount(),
                    current.getTotalCount(),
                    current.getCreatedAt(),
                    simFromPrev,
                    current.getIntegrityScore(),
                    current.getIntegrityLevel() != null
                            ? current.getIntegrityLevel()
                            : IntegrityRiskCalculator.classifyLevel(current.getIntegrityScore()),
                    IntegrityRiskCalculator.parseSignals(current.getIntegritySignals()),
                    abruptJump,
                    jumpReason
            ));

            prevSub = current;
            prevTokens = currentTokens;
        }
        return nodes;
    }

    public void evictProblemCache(Long problemId) {
        if (problemId != null) {
            cacheLock.lock();
            try {
                reportCache.remove(problemId + ":true");
                reportCache.remove(problemId + ":false");
            } finally {
                cacheLock.unlock();
            }
        }
    }

    private CachedReport getCachedReport(String cacheKey) {
        cacheLock.lock();
        try {
            return reportCache.get(cacheKey);
        } finally {
            cacheLock.unlock();
        }
    }

    private void putCachedReport(String cacheKey, CachedReport report) {
        cacheLock.lock();
        try {
            reportCache.put(cacheKey, report);
        } finally {
            cacheLock.unlock();
        }
    }

    private List<PlagiarismPairResponse> applyReviews(Long problemId, List<PlagiarismPairResponse> pairs) {
        if (reviewRepository == null || pairs.isEmpty()) {
            return pairs;
        }
        Map<String, PlagiarismReview> reviewMap = new HashMap<>();
        for (PlagiarismReview r : reviewRepository.findByProblemId(problemId)) {
            reviewMap.put(r.getSubmissionAId() + ":" + r.getSubmissionBId(), r);
        }
        if (reviewMap.isEmpty()) {
            return pairs;
        }
        return pairs.stream()
                .map(p -> {
                    long low = Math.min(p.submissionAId(), p.submissionBId());
                    long high = Math.max(p.submissionAId(), p.submissionBId());
                    PlagiarismReview r = reviewMap.get(low + ":" + high);
                    if (r == null) {
                        return p;
                    }
                    return new PlagiarismPairResponse(
                            p.submissionAId(),
                            p.submissionBId(),
                            p.studentA(),
                            p.studentB(),
                            p.language(),
                            p.similarityPercent(),
                            r.getStatus(),
                            r.getNotes(),
                            p.matchedLineCount(),
                            p.combinedRiskScore(),
                            p.telemetryA(),
                            p.telemetryB()
                    );
                })
                .toList();
    }

    public static Map<String, Set<Long>> extractBoilerplateHashes(String starterCodeJson, ObjectMapper mapper) {
        if (starterCodeJson == null || starterCodeJson.isBlank()) {
            return Map.of();
        }
        try {
            ObjectMapper effective = mapper != null ? mapper : DEFAULT_OBJECT_MAPPER;
            Map<String, String> starterMap = effective.readValue(starterCodeJson, new TypeReference<>() {});
            Map<String, Set<Long>> result = new HashMap<>();
            for (Map.Entry<String, String> entry : starterMap.entrySet()) {
                String lang = normalizeLang(entry.getKey());
                List<PositionedToken> tokens = CodeNormalizer.tokenizeWithLines(lang, entry.getValue());
                result.put(lang, WinnowingDetector.allKGramHashes(tokens));
            }
            return result;
        } catch (Exception e) {
            log.warn("Failed to parse starterCodeJson for boilerplate exclusion: {}", e.getMessage());
            return Map.of();
        }
    }

    public static String resolveStudentIdentityKey(Submission sub) {
        if (sub.getUser() != null && sub.getUser().getId() != null) {
            return "uid:" + sub.getUser().getId();
        }
        return "name:" + (sub.getStudentName() == null ? "" : sub.getStudentName().trim().toLowerCase(Locale.ROOT));
    }

    public static String normalizeLang(String lang) {
        return lang == null ? "UNKNOWN" : lang.trim().toUpperCase(Locale.ROOT);
    }

    private Map<Long, Submission> loadSubmissionsByIds(List<PlagiarismPairResponse> qualifying) {
        Set<Long> neededIds = new HashSet<>();
        for (PlagiarismPairResponse p : qualifying) {
            neededIds.add(p.submissionAId());
            neededIds.add(p.submissionBId());
        }
        Map<Long, Submission> map = new HashMap<>();
        Iterable<Submission> loaded = transactionTemplate != null
                ? transactionTemplate.execute(status -> submissionRepository.findAllById(neededIds))
                : submissionRepository.findAllById(neededIds);
        if (loaded != null) {
            for (Submission s : loaded) {
                if (s.getId() != null) {
                    map.put(s.getId(), s);
                }
            }
        }
        return map;
    }

    private ProblemSnapshot loadProblemSnapshot(Long problemId) {
        if (transactionTemplate != null) {
            return transactionTemplate.execute(status -> readProblemSnapshot(problemId));
        }
        return readProblemSnapshot(problemId);
    }

    private ProblemSnapshot readProblemSnapshot(Long problemId) {
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + problemId));
        long maxSubId = submissionRepository.findMaxIdByProblemId(problemId).orElse(0L);
        long subCount = submissionRepository.countByProblemId(problemId);
        String starterCodeJson = problem.getStarterCodeJson();
        return new ProblemSnapshot(starterCodeJson, Objects.hashCode(starterCodeJson), maxSubId, subCount);
    }

    private List<Submission> loadOrderedSubmissions(Long problemId) {
        if (transactionTemplate != null) {
            return transactionTemplate.execute(
                    status -> submissionRepository.findByProblemIdWithUserOrderByCreatedAtDesc(problemId));
        }
        return submissionRepository.findByProblemIdWithUserOrderByCreatedAtDesc(problemId);
    }

    private List<PlagiarismPairResponse> applyReviewsInTx(Long problemId, List<PlagiarismPairResponse> pairs) {
        if (transactionTemplate != null) {
            return transactionTemplate.execute(status -> applyReviews(problemId, pairs));
        }
        return applyReviews(problemId, pairs);
    }

    private record ProblemSnapshot(String starterCodeJson, int starterHash, long maxSubId, long subCount) {
    }

    private record AnalysisOutcome(List<PlagiarismPairResponse> pairs, Map<Long, Submission> submissionById) {
    }

    private record CachedReport(long maxSubmissionId, long submissionCount, int starterCodeHash, List<PlagiarismPairResponse> pairs) {
    }
}
