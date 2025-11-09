package com.neurosync.controller;

import com.neurosync.model.ContextResponse;
import com.neurosync.model.DeveloperContext;
import com.neurosync.repository.DeveloperContextRepository;
import com.neurosync.service.ContextService;
import com.neurosync.service.HackerNewsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ContextController {
    
    private final ContextService contextService;
    private final DeveloperContextRepository contextRepository;
    private final HackerNewsService hackerNewsService;
    
    @GetMapping("/context")
    public Mono<ResponseEntity<ContextResponse>> getContext() {
        return Mono.fromFuture(contextService.aggregateContext())
                .map(ResponseEntity::ok)
                .onErrorResume(ex -> {
                    log.error("Error fetching context", ex);
                    return Mono.just(ResponseEntity.internalServerError().build());
                });
    }
    
    @PostMapping("/memory")
    public Mono<ResponseEntity<Map<String, Object>>> saveMemory(@RequestBody DeveloperContext context) {
        if (context.getTimestamp() == null) {
            context.setTimestamp(LocalDateTime.now());
        }
        
        DeveloperContext saved = contextRepository.save(context);
        
        return Mono.just(ResponseEntity.ok(Map.of(
                "id", saved.getId().toString(),
                "status", "saved",
                "timestamp", saved.getTimestamp()
        )));
    }
    
    @GetMapping("/memory/{id}")
    public Mono<ResponseEntity<DeveloperContext>> getMemory(@PathVariable UUID id) {
        return Mono.fromCallable(() -> contextRepository.findById(id))
                .map(opt -> opt.map(ResponseEntity::ok)
                        .orElse(ResponseEntity.notFound().build()));
    }
    
    @GetMapping("/hackernews")
    public Mono<ResponseEntity<List<HackerNewsService.HNStory>>> getHackerNews(
            @RequestParam(defaultValue = "5") int limit) {
        return Mono.fromFuture(hackerNewsService.getTopStories(limit))
                .map(ResponseEntity::ok)
                .onErrorResume(ex -> {
                    log.error("Error fetching Hacker News", ex);
                    return Mono.just(ResponseEntity.internalServerError().build());
                });
    }
}

