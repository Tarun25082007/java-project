package com.codejudge.judge;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Component
public class TempDirJanitor {

    private static final Logger log = LoggerFactory.getLogger(TempDirJanitor.class);
    private static final String JUDGE_DIR_PREFIX = "judge_";

    private final Path tmpRoot;

    @Autowired
    public TempDirJanitor() {
        this(Path.of(System.getProperty("java.io.tmpdir")));
    }

    public TempDirJanitor(Path tmpRoot) {
        this.tmpRoot = tmpRoot;
    }

    @PostConstruct
    void onStartup() {
        cleanupOrphanedDirs(Duration.ofMinutes(5));
    }

    @Scheduled(fixedDelay = 300_000L, initialDelay = 300_000L)
    void scheduledSweep() {
        cleanupOrphanedDirs(Duration.ofMinutes(10));
    }

    @PreDestroy
    void onShutdown() {
        cleanupOrphanedDirs(Duration.ZERO);
    }

    /**
     * Scans the configured temp root for orphaned {@code judge_*} directories and deletes them recursively.
     *
     * @return number of directories successfully removed
     */
    public int cleanupOrphanedDirs() {
        return cleanupOrphanedDirs(Duration.ZERO);
    }

    /**
     * Scans the configured temp root for orphaned {@code judge_*} directories older than {@code minAge}
     * and deletes them recursively.
     *
     * @return number of directories successfully removed
     */
    public int cleanupOrphanedDirs(Duration minAge) {
        if (tmpRoot == null || !Files.isDirectory(tmpRoot)) {
            return 0;
        }

        Duration effectiveMinAge = minAge == null ? Duration.ZERO : minAge;
        Instant cutoff = Instant.now().minus(effectiveMinAge);

        List<Path> orphanDirs;
        try (Stream<Path> entries = Files.list(tmpRoot)) {
            orphanDirs = entries
                    .filter(Files::isDirectory)
                    .filter(p -> p.getFileName().toString().startsWith(JUDGE_DIR_PREFIX))
                    .filter(p -> isOlderThanCutoff(p, effectiveMinAge, cutoff))
                    .toList();
        } catch (IOException e) {
            log.warn("Failed to scan temp directory for orphaned judge_* folders", e);
            return 0;
        }

        int cleaned = 0;
        for (Path dir : orphanDirs) {
            if (deleteRecursively(dir)) {
                cleaned++;
            }
        }

        if (cleaned > 0) {
            log.info("Cleaned up {} orphaned judge_* temp directories from {}", cleaned, tmpRoot);
        } else {
            log.debug("No orphaned judge_* temp directories found in {}", tmpRoot);
        }
        return cleaned;
    }

    private static boolean deleteRecursively(Path dir) {
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (Exception ignored) {
                        }
                    });
            return !Files.exists(dir);
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isOlderThanCutoff(Path dir, Duration minAge, Instant cutoff) {
        if (minAge.isZero() || minAge.isNegative()) {
            return true;
        }
        try {
            return Files.getLastModifiedTime(dir).toInstant().isBefore(cutoff);
        } catch (IOException e) {
            return false;
        }
    }
}
