package com.codejudge.plagiarism;

import com.codejudge.plagiarism.CodeNormalizer.PositionedToken;

import java.nio.charset.StandardCharsets;
import java.util.*;

public final class WinnowingDetector {

    private static final int DEFAULT_K_GRAM = 5;
    private static final int DEFAULT_WINDOW = 4;

    public record ComparisonMatch(
            double similarityPercent,
            Set<Integer> matchedLinesA,
            Set<Integer> matchedLinesB
    ) {
    }

    private WinnowingDetector() {
    }

    public static Set<Long> fingerprint(List<String> tokens, int kGramSize, int windowSize) {
        if (tokens == null || tokens.isEmpty() || kGramSize <= 0 || windowSize <= 0) {
            return Set.of();
        }
        if (tokens.size() < kGramSize) {
            return Set.of(hashTokens(tokens, 0, tokens.size()));
        }

        int numGrams = tokens.size() - kGramSize + 1;
        long[] hashes = new long[numGrams];
        for (int i = 0; i < numGrams; i++) {
            hashes[i] = hashTokens(tokens, i, i + kGramSize);
        }

        Set<Long> fingerprints = new HashSet<>();
        if (numGrams <= windowSize) {
            long minHash = Long.MAX_VALUE;
            for (long h : hashes) {
                if (h < minHash) {
                    minHash = h;
                }
            }
            fingerprints.add(minHash);
            return fingerprints;
        }

        for (int start = 0; start <= numGrams - windowSize; start++) {
            long minHash = Long.MAX_VALUE;
            for (int offset = 0; offset < windowSize; offset++) {
                long h = hashes[start + offset];
                if (h <= minHash) {
                    minHash = h;
                }
            }
            fingerprints.add(minHash);
        }
        return fingerprints;
    }

    public static Set<Long> fingerprintPositioned(List<PositionedToken> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            return Set.of();
        }
        List<String> rawTokens = tokens.stream().map(PositionedToken::token).toList();
        int k = Math.min(DEFAULT_K_GRAM, rawTokens.size());
        int w = rawTokens.size() < DEFAULT_K_GRAM ? 1 : DEFAULT_WINDOW;
        return fingerprint(rawTokens, k, w);
    }

    public static Set<Long> allKGramHashes(List<PositionedToken> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            return Set.of();
        }
        List<String> rawTokens = tokens.stream().map(PositionedToken::token).toList();
        int k = Math.min(DEFAULT_K_GRAM, rawTokens.size());
        if (rawTokens.size() < k) {
            return Set.of(hashTokens(rawTokens, 0, rawTokens.size()));
        }
        int numGrams = rawTokens.size() - k + 1;
        Set<Long> hashes = new HashSet<>(numGrams);
        for (int i = 0; i < numGrams; i++) {
            hashes.add(hashTokens(rawTokens, i, i + k));
        }
        return hashes;
    }

    public static ComparisonMatch compare(
            List<PositionedToken> a,
            List<PositionedToken> b,
            Set<Long> ignoredBoilerplateHashes) {
        if (a == null || b == null || a.isEmpty() || b.isEmpty()) {
            return new ComparisonMatch(0.0, Set.of(), Set.of());
        }
        int k = Math.min(DEFAULT_K_GRAM, Math.min(a.size(), b.size()));
        int w = (a.size() < DEFAULT_K_GRAM || b.size() < DEFAULT_K_GRAM) ? 1 : DEFAULT_WINDOW;

        Map<Long, Set<Integer>> mapA = buildFingerprintLineMap(a, k, w, ignoredBoilerplateHashes);
        Map<Long, Set<Integer>> mapB = buildFingerprintLineMap(b, k, w, ignoredBoilerplateHashes);

        return comparePrecomputed(mapA, mapB);
    }

    public static Map<Long, Set<Integer>> precomputeFingerprintMap(
            List<PositionedToken> tokens,
            Set<Long> ignoredBoilerplateHashes) {
        if (tokens == null || tokens.isEmpty()) {
            return Map.of();
        }
        int k = Math.min(DEFAULT_K_GRAM, tokens.size());
        int w = tokens.size() < DEFAULT_K_GRAM ? 1 : DEFAULT_WINDOW;
        return buildFingerprintLineMap(tokens, k, w, ignoredBoilerplateHashes);
    }

    public static ComparisonMatch comparePrecomputed(
            Map<Long, Set<Integer>> mapA,
            Map<Long, Set<Integer>> mapB) {
        if (mapA == null || mapB == null || mapA.isEmpty() || mapB.isEmpty()) {
            return new ComparisonMatch(0.0, Set.of(), Set.of());
        }

        Set<Integer> matchedLinesA = new TreeSet<>();
        Set<Integer> matchedLinesB = new TreeSet<>();
        int intersection = 0;
        for (Map.Entry<Long, Set<Integer>> entry : mapA.entrySet()) {
            Set<Integer> bLines = mapB.get(entry.getKey());
            if (bLines != null) {
                intersection++;
                matchedLinesA.addAll(entry.getValue());
                matchedLinesB.addAll(bLines);
            }
        }

        int union = mapA.size() + mapB.size() - intersection;
        if (union == 0) {
            return new ComparisonMatch(0.0, Set.of(), Set.of());
        }
        double percent = Math.round(((intersection * 100.0) / union) * 10.0) / 10.0;
        return new ComparisonMatch(percent, matchedLinesA, matchedLinesB);
    }

    private static Map<Long, Set<Integer>> buildFingerprintLineMap(
            List<PositionedToken> tokens,
            int kGramSize,
            int windowSize,
            Set<Long> ignoredBoilerplateHashes) {
        List<String> raw = tokens.stream().map(PositionedToken::token).toList();
        Map<Long, Set<Integer>> map = new HashMap<>();
        Set<Long> ignored = ignoredBoilerplateHashes != null ? ignoredBoilerplateHashes : Set.of();

        if (tokens.size() < kGramSize) {
            long h = hashTokens(raw, 0, raw.size());
            if (!ignored.contains(h)) {
                Set<Integer> lines = new HashSet<>();
                for (PositionedToken t : tokens) {
                    lines.add(t.line());
                }
                map.put(h, lines);
            }
            return map;
        }

        int numGrams = tokens.size() - kGramSize + 1;
        long[] hashes = new long[numGrams];
        for (int i = 0; i < numGrams; i++) {
            hashes[i] = hashTokens(raw, i, i + kGramSize);
        }

        if (numGrams <= windowSize) {
            int minIdx = 0;
            for (int i = 1; i < numGrams; i++) {
                if (hashes[i] <= hashes[minIdx]) {
                    minIdx = i;
                }
            }
            recordGram(map, hashes[minIdx], tokens, minIdx, kGramSize, ignored);
            return map;
        }

        for (int start = 0; start <= numGrams - windowSize; start++) {
            int minIdx = start;
            for (int offset = 1; offset < windowSize; offset++) {
                if (hashes[start + offset] <= hashes[minIdx]) {
                    minIdx = start + offset;
                }
            }
            recordGram(map, hashes[minIdx], tokens, minIdx, kGramSize, ignored);
        }
        return map;
    }

    private static void recordGram(
            Map<Long, Set<Integer>> map,
            long hash,
            List<PositionedToken> tokens,
            int gramStart,
            int kGramSize,
            Set<Long> ignored) {
        if (ignored.contains(hash)) {
            return;
        }
        Set<Integer> lines = map.computeIfAbsent(hash, k -> new HashSet<>());
        for (int i = gramStart; i < gramStart + kGramSize && i < tokens.size(); i++) {
            lines.add(tokens.get(i).line());
        }
    }

    public static double computeSimilarityPercent(List<String> tokensA, List<String> tokensB) {
        if (tokensA == null || tokensB == null || tokensA.isEmpty() || tokensB.isEmpty()) {
            return 0.0;
        }
        int k = Math.min(DEFAULT_K_GRAM, Math.min(tokensA.size(), tokensB.size()));
        int w = (tokensA.size() < DEFAULT_K_GRAM || tokensB.size() < DEFAULT_K_GRAM) ? 1 : DEFAULT_WINDOW;

        Set<Long> fpA = fingerprint(tokensA, k, w);
        Set<Long> fpB = fingerprint(tokensB, k, w);
        if (fpA.isEmpty() || fpB.isEmpty()) {
            return 0.0;
        }

        int intersection = 0;
        for (Long h : fpA) {
            if (fpB.contains(h)) {
                intersection++;
            }
        }
        int union = fpA.size() + fpB.size() - intersection;
        if (union == 0) {
            return 0.0;
        }
        double percent = (intersection * 100.0) / union;
        return Math.round(percent * 10.0) / 10.0;
    }

    private static long hashTokens(List<String> tokens, int from, int to) {
        long hash = 0xcbf29ce484222325L;
        for (int i = from; i < to; i++) {
            byte[] bytes = tokens.get(i).getBytes(StandardCharsets.UTF_8);
            for (byte b : bytes) {
                hash ^= (b & 0xffL);
                hash *= 0x100000001b3L;
            }
            hash ^= 0xffL;
            hash *= 0x100000001b3L;
        }
        return hash;
    }
}
