package com.codejudge.plagiarism;

import com.codejudge.common.dto.PlagiarismCompareResponse;
import com.codejudge.common.dto.PlagiarismPairResponse;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PlagiarismService {

    private static final Set<String> VALID_REVIEW_STATUSES = Set.of("PENDING", "CONFIRMED", "DISMISSED");
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final ProblemRepository problemRepository;
    private final SubmissionRepository submissionRepository;
    private final PlagiarismReviewRepository reviewRepository;
    private final ConcurrentHashMap<String, CachedReport> reportCache = new ConcurrentHashMap<>();

    public PlagiarismService(
            ProblemRepository problemRepository,
            SubmissionRepository submissionRepository) {
        this(problemRepository, submissionRepository, null);
    }

    @Autowired
    public PlagiarismService(
            ProblemRepository problemRepository,
            SubmissionRepository submissionRepository,
            PlagiarismReviewRepository reviewRepository) {
        this.problemRepository = problemRepository;
        this.submissionRepository = submissionRepository;
        this.reviewRepository = reviewRepository;
    }

    @Transactional(readOnly = true)
    public List<PlagiarismPairResponse> analyzeProblem(Long problemId) {
        return analyzeProblem(problemId, false);
    }

    @Transactional(readOnly = true)
    public List<PlagiarismPairResponse> analyzeProblem(Long problemId, boolean crossLanguage) {
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + problemId));

        long maxSubId = submissionRepository.findMaxIdByProblemId(problemId).orElse(0L);
        String cacheKey = problemId + ":" + crossLanguage;
        CachedReport cached = reportCache.get(cacheKey);
        if (cached != null && cached.maxSubmissionId() == maxSubId) {
            return applyReviews(problemId, cached.pairs());
        }

        Map<String, Set<Long>> boilerplateByLang = extractBoilerplateHashes(problem.getStarterCodeJson());
        List<Submission> ordered = submissionRepository.findByProblemIdOrderByCreatedAtDesc(problemId);
        Map<String, Submission> latestByStudentAndLang = new LinkedHashMap<>();
        for (Submission sub : ordered) {
            if (sub.getSourceCode() == null || sub.getSourceCode().isBlank() || sub.getStudentName() == null) {
                continue;
            }
            String lang = sub.getLanguage() == null ? "UNKNOWN" : sub.getLanguage().trim().toUpperCase(Locale.ROOT);
            String studentKey = sub.getStudentName().trim().toLowerCase(Locale.ROOT)
                    + (crossLanguage ? "" : "|" + lang);
            latestByStudentAndLang.putIfAbsent(studentKey, sub);
        }

        List<Submission> candidates = new ArrayList<>(latestByStudentAndLang.values());
        List<List<PositionedToken>> tokenized = candidates.stream()
                .map(s -> CodeNormalizer.tokenizeWithLines(s.getLanguage(), s.getSourceCode()))
                .toList();

        List<PlagiarismPairResponse> rawPairs = new ArrayList<>();
        for (int i = 0; i < candidates.size(); i++) {
            for (int j = i + 1; j < candidates.size(); j++) {
                Submission a = candidates.get(i);
                Submission b = candidates.get(j);
                if (a.getStudentName().trim().equalsIgnoreCase(b.getStudentName().trim())) {
                    continue;
                }
                String langA = normalizeLang(a.getLanguage());
                String langB = normalizeLang(b.getLanguage());
                if (!crossLanguage && !langA.equals(langB)) {
                    continue;
                }

                Set<Long> ignored = langA.equals(langB) ? boilerplateByLang.getOrDefault(langA, Set.of()) : Set.of();
                ComparisonMatch match = WinnowingDetector.compare(tokenized.get(i), tokenized.get(j), ignored);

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
                String pairLanguage = langA.equals(langB) ? langA : (langA + "/" + langB);

                rawPairs.add(new PlagiarismPairResponse(
                        first.getId(),
                        second.getId(),
                        first.getStudentName(),
                        second.getStudentName(),
                        pairLanguage,
                        match.similarityPercent(),
                        "PENDING",
                        null,
                        matchedCount
                ));
            }
        }

        rawPairs.sort(Comparator.comparingDouble(PlagiarismPairResponse::similarityPercent).reversed());
        reportCache.put(cacheKey, new CachedReport(maxSubId, rawPairs));
        return applyReviews(problemId, rawPairs);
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
        Map<String, Set<Long>> boilerplateByLang = extractBoilerplateHashes(problem.getStarterCodeJson());
        Set<Long> ignored = langA.equals(langB) ? boilerplateByLang.getOrDefault(langA, Set.of()) : Set.of();

        List<PositionedToken> tokensA = CodeNormalizer.tokenizeWithLines(langA, subA.getSourceCode());
        List<PositionedToken> tokensB = CodeNormalizer.tokenizeWithLines(langB, subB.getSourceCode());
        ComparisonMatch match = WinnowingDetector.compare(tokensA, tokensB, ignored);

        long lowId = Math.min(submissionAId, submissionBId);
        long highId = Math.max(submissionAId, submissionBId);
        PlagiarismReview review = reviewRepository != null
                ? reviewRepository.findByProblemIdAndSubmissionAIdAndSubmissionBId(problemId, lowId, highId).orElse(null)
                : null;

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
                review != null ? review.getNotes() : null
        );
    }

    @Transactional
    public PlagiarismReview updateReview(Long problemId, PlagiarismReviewRequest request, String reviewer) {
        if (!problemRepository.existsById(problemId)) {
            throw new ResourceNotFoundException("Problem not found with id: " + problemId);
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
        return reviewRepository.save(review);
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
                            p.matchedLineCount()
                    );
                })
                .toList();
    }

    private Map<String, Set<Long>> extractBoilerplateHashes(String starterCodeJson) {
        if (starterCodeJson == null || starterCodeJson.isBlank()) {
            return Map.of();
        }
        try {
            Map<String, String> starterMap = OBJECT_MAPPER.readValue(starterCodeJson, new TypeReference<>() {});
            Map<String, Set<Long>> result = new HashMap<>();
            for (Map.Entry<String, String> entry : starterMap.entrySet()) {
                String lang = normalizeLang(entry.getKey());
                List<PositionedToken> tokens = CodeNormalizer.tokenizeWithLines(lang, entry.getValue());
                result.put(lang, WinnowingDetector.fingerprintPositioned(tokens));
            }
            return result;
        } catch (Exception e) {
            return Map.of();
        }
    }

    private String normalizeLang(String lang) {
        return lang == null ? "UNKNOWN" : lang.trim().toUpperCase(Locale.ROOT);
    }

    private record CachedReport(long maxSubmissionId, List<PlagiarismPairResponse> pairs) {
    }
}
