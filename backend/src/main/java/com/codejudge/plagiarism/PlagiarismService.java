package com.codejudge.plagiarism;

import com.codejudge.common.dto.PlagiarismPairResponse;
import com.codejudge.data.exception.ResourceNotFoundException;
import com.codejudge.data.model.Submission;
import com.codejudge.data.repository.ProblemRepository;
import com.codejudge.data.repository.SubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class PlagiarismService {

    private final ProblemRepository problemRepository;
    private final SubmissionRepository submissionRepository;

    public PlagiarismService(
            ProblemRepository problemRepository,
            SubmissionRepository submissionRepository) {
        this.problemRepository = problemRepository;
        this.submissionRepository = submissionRepository;
    }

    @Transactional(readOnly = true)
    public List<PlagiarismPairResponse> analyzeProblem(Long problemId) {
        if (!problemRepository.existsById(problemId)) {
            throw new ResourceNotFoundException("Problem not found with id: " + problemId);
        }

        List<Submission> ordered = submissionRepository.findByProblemIdOrderByCreatedAtDesc(problemId);
        Map<String, Submission> latestByStudent = new LinkedHashMap<>();
        for (Submission sub : ordered) {
            if (sub.getSourceCode() == null || sub.getSourceCode().isBlank() || sub.getStudentName() == null) {
                continue;
            }
            String studentKey = sub.getStudentName().trim().toLowerCase(Locale.ROOT);
            latestByStudent.putIfAbsent(studentKey, sub);
        }

        List<Submission> candidates = new ArrayList<>(latestByStudent.values());
        List<List<String>> tokenized = candidates.stream()
                .map(s -> CodeNormalizer.tokenize(s.getLanguage(), s.getSourceCode()))
                .toList();

        List<PlagiarismPairResponse> pairs = new ArrayList<>();
        for (int i = 0; i < candidates.size(); i++) {
            for (int j = i + 1; j < candidates.size(); j++) {
                Submission a = candidates.get(i);
                Submission b = candidates.get(j);
                if (a.getStudentName().trim().equalsIgnoreCase(b.getStudentName().trim())) {
                    continue;
                }
                double similarity = WinnowingDetector.computeSimilarityPercent(tokenized.get(i), tokenized.get(j));

                Submission first = a;
                Submission second = b;
                if (a.getId() != null && b.getId() != null && a.getId() > b.getId()) {
                    first = b;
                    second = a;
                }
                pairs.add(new PlagiarismPairResponse(
                        first.getId(),
                        second.getId(),
                        first.getStudentName(),
                        second.getStudentName(),
                        similarity
                ));
            }
        }

        pairs.sort(Comparator.comparingDouble(PlagiarismPairResponse::similarityPercent).reversed());
        return pairs;
    }
}
