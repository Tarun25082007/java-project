package com.codejudge.plagiarism;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class WinnowingDetector {

    private static final int DEFAULT_K_GRAM = 5;
    private static final int DEFAULT_WINDOW = 4;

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
