package com.neurosync.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class HackerNewsService {
    
    private static final String HN_API_BASE = "https://hacker-news.firebaseio.com/v0";
    
    private final WebClient.Builder webClientBuilder;
    
    public CompletableFuture<List<HNStory>> getTopStories(int limit) {
        WebClient client = webClientBuilder.baseUrl(HN_API_BASE).build();
        
        return client.get()
                .uri("/topstories.json")
                .retrieve()
                .bodyToFlux(Integer.class)
                .take(limit)
                .flatMap(storyId -> fetchStory(client, storyId))
                .collectList()
                .toFuture()
                .exceptionally(ex -> {
                    log.error("Error fetching Hacker News stories", ex);
                    return new ArrayList<>();
                });
    }
    
    private Mono<HNStory> fetchStory(WebClient client, Integer storyId) {
        return client.get()
                .uri("/item/{id}.json", storyId)
                .retrieve()
                .bodyToMono(Map.class)
                .map(this::mapToStory)
                .onErrorReturn(new HNStory());
    }
    
    private HNStory mapToStory(Map<String, Object> data) {
        HNStory story = new HNStory();
        story.setId((Integer) data.get("id"));
        story.setTitle((String) data.get("title"));
        story.setUrl((String) data.get("url"));
        story.setScore((Integer) data.getOrDefault("score", 0));
        story.setBy((String) data.get("by"));
        story.setTime((Integer) data.getOrDefault("time", 0));
        return story;
    }
    
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class HNStory {
        private Integer id;
        private String title;
        private String url;
        private Integer score;
        private String by;
        private Integer time;
    }
}

