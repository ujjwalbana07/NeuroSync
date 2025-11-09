package com.neurosync.service;

import com.neurosync.model.ContextResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class GitHubService {
    
    private final WebClient githubWebClient;
    
    @Value("${github.token}")
    private String githubToken;
    
    public CompletableFuture<List<ContextResponse.GitHubIssue>> getOpenIssues(String owner, String repo) {
        return githubWebClient.get()
                .uri("/repos/{owner}/{repo}/issues?state=open&per_page=10", owner, repo)
                .retrieve()
                .bodyToFlux(Map.class)
                .map(this::mapToIssue)
                .collectList()
                .toFuture()
                .exceptionally(ex -> {
                    log.error("Error fetching GitHub issues", ex);
                    return List.of();
                });
    }
    
    public CompletableFuture<List<ContextResponse.CommitInfo>> getRecentCommits(String owner, String repo, String branch) {
        return githubWebClient.get()
                .uri("/repos/{owner}/{repo}/commits?sha={branch}&per_page=10", owner, repo, branch)
                .retrieve()
                .bodyToFlux(Map.class)
                .map(this::mapToCommit)
                .collectList()
                .toFuture()
                .exceptionally(ex -> {
                    log.error("Error fetching commits", ex);
                    return List.of();
                });
    }
    
    public CompletableFuture<String> getActiveBranch(String owner, String repo) {
        return githubWebClient.get()
                .uri("/repos/{owner}/{repo}/git/refs/heads", owner, repo)
                .retrieve()
                .bodyToFlux(Map.class)
                .map(ref -> {
                    String refName = (String) ref.get("ref");
                    return refName != null ? refName.replace("refs/heads/", "") : "main";
                })
                .next()
                .defaultIfEmpty("main")
                .toFuture()
                .exceptionally(ex -> {
                    log.error("Error fetching active branch", ex);
                    return "main";
                });
    }
    
    private ContextResponse.GitHubIssue mapToIssue(Map<String, Object> data) {
        return ContextResponse.GitHubIssue.builder()
                .number((Integer) data.get("number"))
                .title((String) data.get("title"))
                .state((String) data.get("state"))
                .url((String) data.get("html_url"))
                .body((String) data.get("body"))
                .build();
    }
    
    private ContextResponse.CommitInfo mapToCommit(Map<String, Object> data) {
        Map<String, Object> commit = (Map<String, Object>) data.get("commit");
        Map<String, Object> author = commit != null ? (Map<String, Object>) commit.get("author") : null;
        
        return ContextResponse.CommitInfo.builder()
                .hash((String) data.get("sha"))
                .message(commit != null ? (String) commit.get("message") : "")
                .author(author != null ? (String) author.get("name") : "")
                .date(author != null ? (String) author.get("date") : "")
                .url((String) data.get("html_url"))
                .build();
    }
}

