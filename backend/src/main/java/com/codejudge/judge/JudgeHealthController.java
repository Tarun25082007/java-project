package com.codejudge.judge;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/judge")
public class JudgeHealthController {

    private static final Set<String> SUPPORTED_LANGUAGES = Set.of("JAVA", "C", "PYTHON");

    private final JudgeExecutionManager executionManager;
    private final JudgeMetrics judgeMetrics;
    private final boolean diagnosticsEnabled;

    public JudgeHealthController(
            JudgeExecutionManager executionManager,
            JudgeMetrics judgeMetrics,
            @Value("${judge.diagnostics.enabled:false}") boolean diagnosticsEnabled) {
        this.executionManager = executionManager;
        this.judgeMetrics = judgeMetrics;
        this.diagnosticsEnabled = diagnosticsEnabled;
    }

    /**
     * Returns a live thread-safe snapshot of judge execution metrics (INSTRUCTOR only via SecurityConfig).
     */
    @GetMapping("/metrics")
    public JudgeMetrics.MetricsSnapshot metrics() {
        return judgeMetrics.snapshot();
    }

    /**
     * Executes a single ad-hoc submission payload through the sandbox dispatcher.
     */
    @PostMapping("/dry-run")
    public CompletableFuture<JudgeResult> dryRun(@RequestBody(required = false) DryRunRequest request) {
        requireDiagnosticsEnabled();
        if (request == null || request.language() == null || request.language().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "language must not be blank");
        }
        String normalizedLanguage = request.language().trim().toUpperCase(Locale.ROOT);
        if (!SUPPORTED_LANGUAGES.contains(normalizedLanguage)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Unsupported language: " + request.language());
        }
        if (request.sourceCode() == null || request.sourceCode().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sourceCode must not be blank");
        }
        TestCaseInput testCase = new TestCaseInput(request.input(), request.expectedOutput());
        return executionManager.submitJob(request.language(), request.sourceCode(), List.of(testCase));
    }

    /**
     * Lists all built-in demo presets.
     */
    @GetMapping("/demo-presets")
    public Map<String, DemoPresets.DemoPreset> demoPresets() {
        requireDiagnosticsEnabled();
        return DemoPresets.all();
    }

    /**
     * Executes a named demo preset through the sandbox dispatcher.
     */
    @PostMapping("/demo-presets/{presetName}")
    public CompletableFuture<JudgeResult> runDemoPreset(@PathVariable String presetName) {
        requireDiagnosticsEnabled();
        DemoPresets.DemoPreset preset = DemoPresets.find(presetName)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Unknown demo preset: " + presetName));
        return executionManager.submitJob(preset.language(), preset.sourceCode(), preset.toTestCases());
    }

    private void requireDiagnosticsEnabled() {
        if (!diagnosticsEnabled) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Judge diagnostics are disabled");
        }
    }

    public record DryRunRequest(
            String language,
            String sourceCode,
            String input,
            String expectedOutput
    ) {
    }
}
