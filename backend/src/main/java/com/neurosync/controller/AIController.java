package com.neurosync.controller;

import com.neurosync.service.AIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AIController {
    
    private final AIService aiService;
    
    @PostMapping("/generate-commit-message")
    public Mono<ResponseEntity<Map<String, String>>> generateCommitMessage() {
        return Mono.fromFuture(aiService.generateCommitMessage())
                .map(message -> ResponseEntity.ok(Map.of("message", message)))
                .onErrorResume(ex -> {
                    log.error("Error generating commit message", ex);
                    return Mono.just(ResponseEntity.internalServerError()
                            .body(Map.of("message", "Error generating commit message")));
                });
    }
    
    @PostMapping("/summarize-progress")
    public Mono<ResponseEntity<Map<String, String>>> summarizeProgress() {
        return Mono.fromFuture(aiService.summarizeProgress())
                .map(summary -> ResponseEntity.ok(Map.of("summary", summary)))
                .onErrorResume(ex -> {
                    log.error("Error summarizing progress", ex);
                    return Mono.just(ResponseEntity.internalServerError()
                            .body(Map.of("summary", "Error summarizing progress")));
                });
    }
    
    @PostMapping("/suggest-next-step")
    public Mono<ResponseEntity<Map<String, String>>> suggestNextStep() {
        return Mono.fromFuture(aiService.suggestNextStep())
                .map(suggestion -> ResponseEntity.ok(Map.of("suggestion", suggestion)))
                .onErrorResume(ex -> {
                    log.error("Error suggesting next step", ex);
                    return Mono.just(ResponseEntity.internalServerError()
                            .body(Map.of("suggestion", "Error suggesting next step")));
                });
    }
}

