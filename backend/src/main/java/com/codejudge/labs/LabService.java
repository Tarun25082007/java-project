package com.codejudge.labs;

import com.codejudge.auth.User;
import com.codejudge.common.dto.LabDtos.*;
import com.codejudge.data.exception.BadRequestException;
import com.codejudge.data.exception.ResourceNotFoundException;
import com.codejudge.data.model.Problem;
import com.codejudge.data.model.Submission;
import com.codejudge.data.repository.ProblemRepository;
import com.codejudge.data.repository.SubmissionRepository;
import com.codejudge.plagiarism.CodeNormalizer;
import com.codejudge.plagiarism.CodeNormalizer.PositionedToken;
import com.codejudge.plagiarism.IntegrityRiskCalculator;
import com.codejudge.plagiarism.PlagiarismService;
import com.codejudge.plagiarism.WinnowingDetector;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LabService {

    private static final Set<String> SUPPORTED_LANGUAGES = Set.of("JAVA", "C", "PYTHON");
    private static final ObjectMapper DEFAULT_OBJECT_MAPPER = new ObjectMapper();

    private final LabRepository labRepository;
    private final LabEnrollmentRepository enrollmentRepository;
    private final ProblemRepository problemRepository;
    private final SubmissionRepository submissionRepository;
    private final ObjectMapper objectMapper;

    public LabService(
            LabRepository labRepository,
            LabEnrollmentRepository enrollmentRepository,
            ProblemRepository problemRepository,
            SubmissionRepository submissionRepository) {
        this(labRepository, enrollmentRepository, problemRepository, submissionRepository, DEFAULT_OBJECT_MAPPER);
    }

    @Autowired
    public LabService(
            LabRepository labRepository,
            LabEnrollmentRepository enrollmentRepository,
            ProblemRepository problemRepository,
            SubmissionRepository submissionRepository,
            ObjectMapper objectMapper) {
        this.labRepository = labRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.problemRepository = problemRepository;
        this.submissionRepository = submissionRepository;
        this.objectMapper = objectMapper != null ? objectMapper : DEFAULT_OBJECT_MAPPER;
    }

    @Transactional(readOnly = true)
    public List<LabSummaryResponse> listLabs(User currentUser) {
        List<Lab> labs = labRepository.findAllByOrderByStartTimeDesc();
        Set<Long> joinedLabIds = currentUser != null
                ? enrollmentRepository.findByUserId(currentUser.getId()).stream()
                        .map(e -> e.getLab().getId())
                        .collect(Collectors.toSet())
                : Set.of();

        Map<Long, Long> enrollmentCounts = new HashMap<>();
        for (Object[] row : enrollmentRepository.countGroupedByLabId()) {
            enrollmentCounts.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
        }

        LocalDateTime now = LocalDateTime.now();
        return labs.stream()
                .map(lab -> {
                    boolean requiresCode = lab.getAccessCode() != null && !lab.getAccessCode().isBlank();
                    boolean joined = !requiresCode || joinedLabIds.contains(lab.getId())
                            || isInstructor(currentUser);
                    return new LabSummaryResponse(
                            lab.getId(),
                            lab.getTitle(),
                            lab.getCourseCode(),
                            lab.getDescription(),
                            resolveStatus(lab, now),
                            lab.getStartTime(),
                            lab.getEndTime(),
                            parseLanguages(lab.getAllowedLanguages()),
                            lab.isHideVerdictsUntilEnd(),
                            requiresCode,
                            joined,
                            lab.getProblems() != null ? lab.getProblems().size() : 0,
                            enrollmentCounts.getOrDefault(lab.getId(), 0L)
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public LabDetailResponse getLabById(Long id, User currentUser) {
        Lab lab = labRepository.findByIdWithProblems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lab not found with id: " + id));

        boolean instructor = isInstructor(currentUser);
        LocalDateTime now = LocalDateTime.now();
        boolean maskVerdicts = !instructor
                && lab.isHideVerdictsUntilEnd()
                && lab.getEndTime() != null
                && now.isBefore(lab.getEndTime());
        boolean requiresCode = lab.getAccessCode() != null && !lab.getAccessCode().isBlank();
        boolean joined = !requiresCode || instructor
                || (currentUser != null && enrollmentRepository.existsByLabIdAndUserId(id, currentUser.getId()));

        Map<Long, String> userProblemStatus = new HashMap<>();
        if (currentUser != null) {
            List<Submission> userSubmissions = submissionRepository
                    .findByLabIdAndUserIdOrderByCreatedAtDesc(id, currentUser.getId());
            for (Submission s : userSubmissions) {
                Long pid = s.getProblem().getId();
                String prev = userProblemStatus.get(pid);
                if ("ACCEPTED".equalsIgnoreCase(s.getVerdict()) && !maskVerdicts) {
                    userProblemStatus.put(pid, "SOLVED");
                } else if (prev == null) {
                    userProblemStatus.put(pid, "ATTEMPTED");
                }
            }
        }

        boolean canViewProblems = instructor || (joined && !now.isBefore(lab.getStartTime()));
        List<LabProblemItem> items = canViewProblems
                ? lab.getProblems().stream()
                        .map(lp -> new LabProblemItem(
                                lp.getProblem().getId(),
                                lp.getProblem().getTitle(),
                                lp.getProblem().getDifficulty(),
                                lp.getProblem().getProblemType() != null ? lp.getProblem().getProblemType() : "STANDARD",
                                lp.getOrderIndex(),
                                lp.getPoints(),
                                userProblemStatus.getOrDefault(lp.getProblem().getId(), "UNSOLVED")
                        ))
                        .toList()
                : List.of();

        return new LabDetailResponse(
                lab.getId(),
                lab.getTitle(),
                lab.getCourseCode(),
                lab.getDescription(),
                resolveStatus(lab, now),
                lab.getStartTime(),
                lab.getEndTime(),
                parseLanguages(lab.getAllowedLanguages()),
                lab.isHideVerdictsUntilEnd(),
                requiresCode,
                instructor ? lab.getAccessCode() : null,
                joined,
                enrollmentRepository.countByLabId(id),
                items
        );
    }

    @Transactional
    public LabDetailResponse joinLab(Long labId, JoinLabRequest request, User currentUser) {
        if (currentUser == null) {
            throw new BadRequestException("Authentication required to join a lab");
        }
        Lab lab = labRepository.findByIdWithProblems(labId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab not found with id: " + labId));

        if (lab.getAccessCode() != null && !lab.getAccessCode().isBlank() && !isInstructor(currentUser)) {
            String supplied = request != null && request.accessCode() != null ? request.accessCode().trim() : "";
            if (!MessageDigest.isEqual(
                    lab.getAccessCode().trim().getBytes(StandardCharsets.UTF_8),
                    supplied.getBytes(StandardCharsets.UTF_8))) {
                throw new BadRequestException("Invalid lab access code");
            }
        }

        if (!enrollmentRepository.existsByLabIdAndUserId(labId, currentUser.getId())) {
            try {
                enrollmentRepository.save(LabEnrollment.builder()
                        .lab(lab)
                        .user(currentUser)
                        .joinedAt(LocalDateTime.now())
                        .build());
            } catch (DataIntegrityViolationException ignored) {
                // Concurrent join request already enrolled this user.
            }
        }
        return getLabById(labId, currentUser);
    }

    @Transactional
    public LabDetailResponse createLab(CreateLabRequest request, User creator) {
        validateLabRequest(request);

        Lab lab = Lab.builder()
                .title(request.title().trim())
                .courseCode(request.courseCode() != null ? request.courseCode().trim() : null)
                .description(request.description() != null ? request.description().trim() : "")
                .accessCode(request.accessCode() != null && !request.accessCode().isBlank()
                        ? request.accessCode().trim() : null)
                .startTime(request.startTime())
                .endTime(request.endTime())
                .allowedLanguages(serializeLanguages(request.allowedLanguages()))
                .hideVerdictsUntilEnd(Boolean.TRUE.equals(request.hideVerdictsUntilEnd()))
                .createdBy(creator)
                .createdAt(LocalDateTime.now())
                .build();

        attachLabProblems(lab, request.problems());
        Lab saved = labRepository.save(lab);
        return getLabById(saved.getId(), creator);
    }

    @Transactional
    public LabDetailResponse updateLab(Long id, CreateLabRequest request, User actor) {
        validateLabRequest(request);
        Lab lab = labRepository.findByIdWithProblems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lab not found with id: " + id));

        lab.setTitle(request.title().trim());
        lab.setCourseCode(request.courseCode() != null ? request.courseCode().trim() : null);
        lab.setDescription(request.description() != null ? request.description().trim() : "");
        lab.setAccessCode(request.accessCode() != null && !request.accessCode().isBlank()
                ? request.accessCode().trim() : null);
        lab.setStartTime(request.startTime());
        lab.setEndTime(request.endTime());
        lab.setAllowedLanguages(serializeLanguages(request.allowedLanguages()));
        lab.setHideVerdictsUntilEnd(Boolean.TRUE.equals(request.hideVerdictsUntilEnd()));

        diffUpdateLabProblems(lab, request.problems());
        labRepository.save(lab);
        return getLabById(id, actor);
    }

    private void diffUpdateLabProblems(Lab lab, List<CreateLabProblemItem> items) {
        if (items == null || items.isEmpty()) {
            throw new BadRequestException("At least one problem must be assigned to the lab");
        }
        Map<Long, LabProblem> existingByProblemId = new HashMap<>();
        if (lab.getProblems() != null) {
            for (LabProblem lp : lab.getProblems()) {
                if (lp.getProblem() != null && lp.getProblem().getId() != null) {
                    existingByProblemId.put(lp.getProblem().getId(), lp);
                }
            }
        }

        Set<Long> retainedProblemIds = new HashSet<>();
        List<LabProblem> toAdd = new ArrayList<>();
        int index = 0;
        for (CreateLabProblemItem item : items) {
            if (item == null || item.problemId() == null) {
                continue;
            }
            if (!retainedProblemIds.add(item.problemId())) {
                throw new BadRequestException("Duplicate problem in lab: " + item.problemId());
            }
            if (item.points() != null && (item.points() <= 0 || item.points() > 10000)) {
                throw new BadRequestException("Problem points must be between 1 and 10000");
            }
            int pts = item.points() != null ? item.points() : 100;
            LabProblem existing = existingByProblemId.get(item.problemId());
            if (existing != null) {
                existing.setOrderIndex(index++);
                existing.setPoints(pts);
            } else {
                Problem problem = problemRepository.findById(item.problemId())
                        .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + item.problemId()));
                toAdd.add(LabProblem.builder()
                        .problem(problem)
                        .orderIndex(index++)
                        .points(pts)
                        .build());
            }
        }
        if (retainedProblemIds.isEmpty()) {
            throw new BadRequestException("At least one valid problem must be assigned to the lab");
        }
        lab.getProblems().removeIf(lp -> lp.getProblem() == null || !retainedProblemIds.contains(lp.getProblem().getId()));
        for (LabProblem added : toAdd) {
            lab.addProblem(added);
        }
    }

    @Transactional
    public void deleteLab(Long id) {
        if (!labRepository.existsById(id)) {
            throw new ResourceNotFoundException("Lab not found with id: " + id);
        }
        submissionRepository.clearLabId(id);
        enrollmentRepository.deleteByLabId(id);
        labRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public LabTriageResponse getLabTriage(Long labId) {
        Lab lab = labRepository.findByIdWithProblems(labId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab not found with id: " + labId));

        List<LabProblem> labProblems = lab.getProblems() != null ? lab.getProblems() : List.of();
        List<Submission> submissions = submissionRepository.findByLabIdWithUserOrderByCreatedAtDesc(labId);
        List<LabEnrollment> enrollments = enrollmentRepository.findByLabIdWithUser(labId);

        Map<String, StudentAccumulator> studentMap = new LinkedHashMap<>();
        for (LabEnrollment enrollment : enrollments) {
            User u = enrollment.getUser();
            if (u != null && !"INSTRUCTOR".equalsIgnoreCase(u.getRole())) {
                String key = "uid:" + u.getId();
                studentMap.putIfAbsent(key, new StudentAccumulator(u.getId(), u.getDisplayName()));
            }
        }
        for (Submission s : submissions) {
            if (s.getUser() != null && "INSTRUCTOR".equalsIgnoreCase(s.getUser().getRole())) {
                continue;
            }
            String key = PlagiarismService.resolveStudentIdentityKey(s);
            Long uid = s.getUser() != null ? s.getUser().getId() : null;
            studentMap.computeIfAbsent(key, k -> new StudentAccumulator(uid, s.getStudentName()))
                    .submissions.add(s);
        }

        // Compute per-problem pairwise similarity across lab students (latest per student & language)
        Map<String, Double> maxSimByStudentKey = new HashMap<>();
        for (LabProblem lp : labProblems) {
            Problem problem = lp.getProblem();
            Map<String, Set<Long>> boilerplateByLang = PlagiarismService.extractBoilerplateHashes(
                    problem.getStarterCodeJson(), objectMapper);
            Map<String, Submission> latestByStudentAndLang = new LinkedHashMap<>();
            for (Submission s : submissions) {
                if (s.getUser() != null && "INSTRUCTOR".equalsIgnoreCase(s.getUser().getRole())) {
                    continue;
                }
                if (!s.getProblem().getId().equals(problem.getId()) || s.getSourceCode() == null) {
                    continue;
                }
                String lang = PlagiarismService.normalizeLang(s.getLanguage());
                String key = PlagiarismService.resolveStudentIdentityKey(s) + "|" + lang;
                latestByStudentAndLang.putIfAbsent(key, s);
            }
            List<Submission> candidates = new ArrayList<>(latestByStudentAndLang.values());
            List<List<PositionedToken>> tokens = candidates.stream()
                    .map(c -> CodeNormalizer.tokenizeWithLines(c.getLanguage(), c.getSourceCode()))
                    .toList();
            List<Map<Long, Set<Integer>>> fingerprints = new ArrayList<>(candidates.size());
            for (int i = 0; i < candidates.size(); i++) {
                String lang = PlagiarismService.normalizeLang(candidates.get(i).getLanguage());
                Set<Long> ignored = boilerplateByLang.getOrDefault(lang, Set.of());
                fingerprints.add(WinnowingDetector.precomputeFingerprintMap(tokens.get(i), ignored));
            }

            for (int i = 0; i < candidates.size(); i++) {
                for (int j = i + 1; j < candidates.size(); j++) {
                    Submission a = candidates.get(i);
                    Submission b = candidates.get(j);
                    String studentKeyA = PlagiarismService.resolveStudentIdentityKey(a);
                    String studentKeyB = PlagiarismService.resolveStudentIdentityKey(b);
                    if (studentKeyA.equals(studentKeyB)) {
                        continue;
                    }
                    String langA = PlagiarismService.normalizeLang(a.getLanguage());
                    String langB = PlagiarismService.normalizeLang(b.getLanguage());
                    if (!langA.equals(langB)) {
                        continue;
                    }
                    double sim = (tokens.get(i).size() >= 5 && tokens.get(j).size() >= 5)
                            ? WinnowingDetector.comparePrecomputed(fingerprints.get(i), fingerprints.get(j)).similarityPercent()
                            : WinnowingDetector.compare(
                                    tokens.get(i), tokens.get(j), boilerplateByLang.getOrDefault(langA, Set.of())).similarityPercent();
                    maxSimByStudentKey.merge(studentKeyA, sim, Math::max);
                    maxSimByStudentKey.merge(studentKeyB, sim, Math::max);
                }
            }
        }

        int maxPoints = labProblems.stream().mapToInt(LabProblem::getPoints).sum();
        List<StudentLabTriageRow> rows = new ArrayList<>();

        for (Map.Entry<String, StudentAccumulator> entry : studentMap.entrySet()) {
            String key = entry.getKey();
            StudentAccumulator acc = entry.getValue();
            int solved = 0;
            int totalPoints = 0;
            Integer maxIntegrity = null;
            List<StudentProblemOutcome> outcomes = new ArrayList<>();

            for (LabProblem lp : labProblems) {
                Long pid = lp.getProblem().getId();
                List<Submission> attempts = acc.submissions.stream()
                        .filter(s -> s.getProblem().getId().equals(pid))
                        .toList();
                boolean hasAccepted = attempts.stream().anyMatch(s -> "ACCEPTED".equalsIgnoreCase(s.getVerdict()));
                String bestVerdict = hasAccepted
                        ? "ACCEPTED"
                        : (attempts.isEmpty() ? "NOT_ATTEMPTED" : attempts.getFirst().getVerdict());
                int earned = hasAccepted ? lp.getPoints() : 0;
                if (hasAccepted) {
                    solved++;
                    totalPoints += earned;
                }
                Integer probMaxRisk = attempts.stream()
                        .map(Submission::getIntegrityScore)
                        .filter(Objects::nonNull)
                        .max(Integer::compareTo)
                        .orElse(null);
                if (probMaxRisk != null) {
                    maxIntegrity = maxIntegrity == null ? probMaxRisk : Math.max(maxIntegrity, probMaxRisk);
                }
                outcomes.add(new StudentProblemOutcome(
                        pid,
                        lp.getProblem().getTitle(),
                        bestVerdict,
                        attempts.size(),
                        earned,
                        lp.getPoints(),
                        probMaxRisk
                ));
            }

            double maxSim = maxSimByStudentKey.getOrDefault(key, 0.0);
            String triageStatus = classifyTriageStatus(maxIntegrity, maxSim);
            rows.add(new StudentLabTriageRow(
                    acc.displayName,
                    acc.userId,
                    solved,
                    labProblems.size(),
                    totalPoints,
                    maxPoints,
                    acc.submissions.size(),
                    maxIntegrity,
                    IntegrityRiskCalculator.classifyLevel(maxIntegrity),
                    maxSim,
                    triageStatus,
                    outcomes
            ));
        }

        rows.sort(Comparator.comparingInt((StudentLabTriageRow r) -> triageSeverityOrder(r.triageStatus())).reversed()
                .thenComparing(Comparator.comparingInt(StudentLabTriageRow::totalPoints).reversed()));

        long highRisk = rows.stream().filter(r -> "HIGH_RISK".equals(r.triageStatus())).count();
        long reviewNeeded = rows.stream().filter(r -> "REVIEW_NEEDED".equals(r.triageStatus())).count();

        return new LabTriageResponse(
                lab.getId(),
                lab.getTitle(),
                lab.getCourseCode(),
                resolveStatus(lab, LocalDateTime.now()),
                rows.size(),
                highRisk,
                reviewNeeded,
                rows
        );
    }

    private void attachLabProblems(Lab lab, List<CreateLabProblemItem> items) {
        if (items == null || items.isEmpty()) {
            throw new BadRequestException("At least one problem must be assigned to the lab");
        }
        Set<Long> seenProblemIds = new HashSet<>();
        int index = 0;
        for (CreateLabProblemItem item : items) {
            if (item == null || item.problemId() == null) {
                continue;
            }
            if (!seenProblemIds.add(item.problemId())) {
                throw new BadRequestException("Duplicate problem in lab: " + item.problemId());
            }
            Problem problem = problemRepository.findById(item.problemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + item.problemId()));
            if (item.points() != null && (item.points() <= 0 || item.points() > 10000)) {
                throw new BadRequestException("Problem points must be between 1 and 10000");
            }
            int pts = item.points() != null ? item.points() : 100;
            lab.addProblem(LabProblem.builder()
                    .problem(problem)
                    .orderIndex(index++)
                    .points(pts)
                    .build());
        }
        if (lab.getProblems().isEmpty()) {
            throw new BadRequestException("At least one valid problem must be assigned to the lab");
        }
    }

    private void validateLabRequest(CreateLabRequest request) {
        if (request == null || request.title() == null || request.title().isBlank()) {
            throw new BadRequestException("Lab title is required");
        }
        if (request.startTime() == null || request.endTime() == null) {
            throw new BadRequestException("Lab startTime and endTime are required");
        }
        if (!request.endTime().isAfter(request.startTime())) {
            throw new BadRequestException("Lab endTime must be after startTime");
        }
        if (request.problems() == null || request.problems().isEmpty()) {
            throw new BadRequestException("At least one problem is required for a lab");
        }
        if (request.allowedLanguages() != null && !request.allowedLanguages().isEmpty()) {
            for (String lang : request.allowedLanguages()) {
                if (lang == null || lang.isBlank() || !SUPPORTED_LANGUAGES.contains(lang.trim().toUpperCase(Locale.ROOT))) {
                    throw new BadRequestException("Unsupported language in allowedLanguages: " + lang);
                }
            }
        }
    }

    private String resolveStatus(Lab lab, LocalDateTime now) {
        if (now.isBefore(lab.getStartTime())) {
            return "UPCOMING";
        }
        if (now.isAfter(lab.getEndTime())) {
            return "ENDED";
        }
        return "ACTIVE";
    }

    private String classifyTriageStatus(Integer maxIntegrity, double maxSimilarity) {
        if ((maxIntegrity != null && maxIntegrity >= 65) || maxSimilarity >= 80.0) {
            return "HIGH_RISK";
        }
        if ((maxIntegrity != null && maxIntegrity >= 30) || maxSimilarity >= 60.0) {
            return "REVIEW_NEEDED";
        }
        return "CLEAN";
    }

    private int triageSeverityOrder(String status) {
        return switch (status) {
            case "HIGH_RISK" -> 3;
            case "REVIEW_NEEDED" -> 2;
            default -> 1;
        };
    }

    private boolean isInstructor(User user) {
        return user != null && "INSTRUCTOR".equalsIgnoreCase(user.getRole());
    }

    private List<String> parseLanguages(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of("JAVA", "C", "PYTHON");
        }
        return Arrays.stream(csv.split(","))
                .map(s -> s.trim().toUpperCase(Locale.ROOT))
                .filter(SUPPORTED_LANGUAGES::contains)
                .distinct()
                .toList();
    }

    private String serializeLanguages(List<String> languages) {
        if (languages == null || languages.isEmpty()) {
            return "JAVA,C,PYTHON";
        }
        String joined = languages.stream()
                .filter(Objects::nonNull)
                .map(s -> s.trim().toUpperCase(Locale.ROOT))
                .filter(SUPPORTED_LANGUAGES::contains)
                .distinct()
                .collect(Collectors.joining(","));
        return joined.isEmpty() ? "JAVA,C,PYTHON" : joined;
    }

    private static final class StudentAccumulator {
        private final Long userId;
        private final String displayName;
        private final List<Submission> submissions = new ArrayList<>();

        private StudentAccumulator(Long userId, String displayName) {
            this.userId = userId;
            this.displayName = displayName;
        }
    }
}
