package com.neurosync.service;

import com.neurosync.model.ContextResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContextService {
    
    private final GitHubService githubService;
    private final TodoExtractionService todoExtractionService;
    
    @Value("${github.repo.owner:}")
    private String repoOwner;
    
    @Value("${github.repo.name:}")
    private String repoName;
    
    @Value("${todo.scan.paths:./}")
    private String todoScanPaths;
    
    public CompletableFuture<ContextResponse> aggregateContext() {
        String owner = repoOwner.isEmpty() ? "octocat" : repoOwner;
        String repo = repoName.isEmpty() ? "Hello-World" : repoName;
        
        CompletableFuture<String> branchFuture = githubService.getActiveBranch(owner, repo);
        CompletableFuture<List<ContextResponse.GitHubIssue>> issuesFuture = githubService.getOpenIssues(owner, repo);
        CompletableFuture<List<ContextResponse.CommitInfo>> commitsFuture = 
                branchFuture.thenCompose(branch -> 
                    githubService.getRecentCommits(owner, repo, branch));
        
        return CompletableFuture.allOf(branchFuture, issuesFuture, commitsFuture)
                .thenApply(v -> {
                    try {
                        String branch = branchFuture.join();
                        List<ContextResponse.GitHubIssue> issues = issuesFuture.join();
                        List<ContextResponse.CommitInfo> commits = commitsFuture.join();
                        
                        Map<String, Object> metadata = new HashMap<>();
                        metadata.put("repo", owner + "/" + repo);
                        metadata.put("timestamp", System.currentTimeMillis());
                        
                        // Extract TODOs from codebase
                        List<String> todos = todoExtractionService.extractTodos(todoScanPaths);
                        
                        return ContextResponse.builder()
                                .activeBranch(branch)
                                .openIssues(issues)
                                .recentCommits(commits)
                                .todos(todos)
                                .metadata(metadata)
                                .build();
                    } catch (CompletionException e) {
                        log.error("Error aggregating context", e);
                        throw new RuntimeException("Failed to aggregate context", e);
                    }
                });
    }
}

