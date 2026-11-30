package com.codejudge.judge;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class TempDirJanitorTest {

    @Test
    void cleanupOrphanedDirs_removesJudgeDirsAndPreservesUnrelatedFiles() throws IOException {
        Path tmpRoot = Path.of(System.getProperty("java.io.tmpdir"));
        Path orphanDir1 = Files.createTempDirectory("judge_orphan_test_1_");
        Path orphanDir2 = Files.createTempDirectory("judge_orphan_test_2_");
        Files.writeString(orphanDir1.resolve("Main.java"), "class Main {}");

        Path unrelatedDir = Files.createTempDirectory("unrelated_keep_test_");
        Path unrelatedFile = Files.createTempFile("unrelated_file_test_", ".txt");

        try {
            TempDirJanitor janitor = new TempDirJanitor();
            int cleaned = janitor.cleanupOrphanedDirs();

            assertTrue(cleaned >= 2, "Expected at least 2 orphan dirs cleaned, got " + cleaned);
            assertFalse(Files.exists(orphanDir1), "Expected orphanDir1 to be deleted");
            assertFalse(Files.exists(orphanDir2), "Expected orphanDir2 to be deleted");
            assertTrue(Files.exists(unrelatedDir), "Unrelated directory must not be touched");
            assertTrue(Files.exists(unrelatedFile), "Unrelated file must not be touched");
        } finally {
            Files.deleteIfExists(unrelatedDir);
            Files.deleteIfExists(unrelatedFile);
        }
    }

    @Test
    void cleanupOrphanedDirs_withMinAge_preservesFreshDirsAndDeletesAgedDirs() throws IOException {
        Path freshDir = Files.createTempDirectory("judge_fresh_test_");
        Path agedDir = Files.createTempDirectory("judge_aged_test_");
        Files.setLastModifiedTime(agedDir, FileTime.from(Instant.now().minus(Duration.ofMinutes(10))));

        try {
            TempDirJanitor janitor = new TempDirJanitor();
            int cleaned = janitor.cleanupOrphanedDirs(Duration.ofMinutes(5));

            assertTrue(cleaned >= 1, "Expected aged dir to be cleaned");
            assertFalse(Files.exists(agedDir), "Expected aged judge_* dir to be deleted");
            assertTrue(Files.exists(freshDir), "Expected fresh judge_* dir to be preserved");
        } finally {
            Files.deleteIfExists(freshDir);
            Files.deleteIfExists(agedDir);
        }
    }
}
