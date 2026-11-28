package com.codejudge.judge;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/judge")
public class JudgeHealthController {

    private final JudgeExecutionManager executionManager;
    private final JudgeMetrics judgeMetrics;

    public JudgeHealthController(JudgeExecutionManager executionManager, JudgeMetrics judgeMetrics) {
        this.executionManager = executionManager;
        this.judgeMetrics = judgeMetrics;
    }

    /**
     * Executes a single ad-hoc submission payload through the sandbox dispatcher.
     */
    @PostMapping("/dry-run")
    public CompletableFuture<JudgeResult> dryRun(@RequestBody DryRunRequest request) {
        TestCaseInput testCase = new TestCaseInput(request.input(), request.expectedOutput());
        return executionManager.submitJob(request.language(), request.sourceCode(), List.of(testCase));
    }

    /**
     * Returns a live thread-safe snapshot of judge execution metrics.
     */
    @GetMapping("/metrics")
    public JudgeMetrics.MetricsSnapshot metrics() {
        return judgeMetrics.snapshot();
    }

    /**
     * Lists all built-in demo presets.
     */
    @GetMapping("/demo-presets")
    public Map<String, DemoPresets.DemoPreset> demoPresets() {
        return DemoPresets.all();
    }

    /**
     * Executes a named demo preset through the sandbox dispatcher.
     */
    @PostMapping("/demo-presets/{presetName}")
    public CompletableFuture<JudgeResult> runDemoPreset(@PathVariable String presetName) {
        DemoPresets.DemoPreset preset = DemoPresets.find(presetName)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Unknown demo preset: " + presetName));
        return executionManager.submitJob(preset.language(), preset.sourceCode(), preset.toTestCases());
    }

    public record DryRunRequest(
            String language,
            String sourceCode,
            String input,
            String expectedOutput
    ) {
    }
}
