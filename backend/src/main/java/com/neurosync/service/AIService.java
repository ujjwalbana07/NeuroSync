package com.neurosync.service;

import com.neurosync.model.ContextResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIService {
    
    private final ContextService contextService;
    private final WebClient.Builder webClientBuilder;
    
    @Value("${openai.api-key:}")
    private String openaiApiKey;
    
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";
    
    public CompletableFuture<String> generateCommitMessage() {
        return contextService.aggregateContext()
                .thenCompose(context -> {
                    if (openaiApiKey == null || openaiApiKey.isEmpty()) {
                        return CompletableFuture.completedFuture(
                                generateFallbackCommitMessage(context)
                        );
                    }
                    return callOpenAI(buildCommitMessagePrompt(context));
                })
                .exceptionally(ex -> {
                    log.error("Error generating commit message", ex);
                    return "Error generating commit message. Please check logs.";
                });
    }
    
    public CompletableFuture<String> summarizeProgress() {
        return contextService.aggregateContext()
                .thenCompose(context -> {
                    if (openaiApiKey == null || openaiApiKey.isEmpty()) {
                        return CompletableFuture.completedFuture(
                                generateFallbackSummary(context)
                        );
                    }
                    return callOpenAI(buildSummaryPrompt(context));
                })
                .exceptionally(ex -> {
                    log.error("Error summarizing progress", ex);
                    return "Error summarizing progress. Please check logs.";
                });
    }
    
    public CompletableFuture<String> suggestNextStep() {
        return contextService.aggregateContext()
                .thenCompose(context -> {
                    if (openaiApiKey == null || openaiApiKey.isEmpty()) {
                        return CompletableFuture.completedFuture(
                                generateFallbackSuggestion(context)
                        );
                    }
                    return callOpenAI(buildSuggestionPrompt(context));
                })
                .exceptionally(ex -> {
                    log.error("Error suggesting next step", ex);
                    return "Error suggesting next step. Please check logs.";
                });
    }
    
    private CompletableFuture<String> callOpenAI(String prompt) {
        WebClient client = webClientBuilder
                .baseUrl(OPENAI_API_URL)
                .defaultHeader("Authorization", "Bearer " + openaiApiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "gpt-3.5-turbo");
        requestBody.put("messages", new Object[]{
                Map.of("role", "user", "content", prompt)
        });
        requestBody.put("max_tokens", 500);
        requestBody.put("temperature", 0.7);
        
        return client.post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    var choices = (java.util.List<?>) response.get("choices");
                    if (choices != null && !choices.isEmpty()) {
                        var choice = (Map<String, Object>) choices.get(0);
                        var message = (Map<String, Object>) choice.get("message");
                        return (String) message.get("content");
                    }
                    return "No response from AI";
                })
                .toFuture();
    }
    
    private String buildCommitMessagePrompt(ContextResponse context) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Generate a concise, conventional commit message based on the following context:\n\n");
        prompt.append("Active Branch: ").append(context.getActiveBranch()).append("\n");
        prompt.append("Recent Commits:\n");
        context.getRecentCommits().stream()
                .limit(5)
                .forEach(commit -> prompt.append("- ").append(commit.getMessage()).append("\n"));
        prompt.append("\nOpen Issues:\n");
        context.getOpenIssues().stream()
                .limit(3)
                .forEach(issue -> prompt.append("- #").append(issue.getNumber())
                        .append(": ").append(issue.getTitle()).append("\n"));
        prompt.append("\nGenerate a commit message in conventional commit format (type: description).");
        return prompt.toString();
    }
    
    private String buildSummaryPrompt(ContextResponse context) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Summarize the current development progress based on:\n\n");
        prompt.append("Branch: ").append(context.getActiveBranch()).append("\n");
        prompt.append("Recent Commits (").append(context.getRecentCommits().size()).append("):\n");
        context.getRecentCommits().forEach(commit -> 
                prompt.append("- ").append(commit.getHash()).append(": ")
                        .append(commit.getMessage()).append(" by ").append(commit.getAuthor()).append("\n"));
        prompt.append("\nOpen Issues (").append(context.getOpenIssues().size()).append("):\n");
        context.getOpenIssues().forEach(issue -> 
                prompt.append("- #").append(issue.getNumber()).append(": ")
                        .append(issue.getTitle()).append("\n"));
        prompt.append("\nProvide a concise summary of what has been accomplished and what's in progress.");
        return prompt.toString();
    }
    
    private String buildSuggestionPrompt(ContextResponse context) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Based on the current development context, suggest the next logical step:\n\n");
        prompt.append("Branch: ").append(context.getActiveBranch()).append("\n");
        prompt.append("Recent Activity:\n");
        context.getRecentCommits().stream().limit(3).forEach(commit -> 
                prompt.append("- ").append(commit.getMessage()).append("\n"));
        prompt.append("\nOpen Issues:\n");
        context.getOpenIssues().stream().limit(3).forEach(issue -> 
                prompt.append("- #").append(issue.getNumber()).append(": ")
                        .append(issue.getTitle()).append("\n"));
        prompt.append("\nSuggest the next actionable step for the developer.");
        return prompt.toString();
    }
    
    private String generateFallbackCommitMessage(ContextResponse context) {
        if (context.getRecentCommits().isEmpty()) {
            return "feat: initial commit";
        }
        String lastCommit = context.getRecentCommits().get(0).getMessage();
        return "feat: continue work on " + context.getActiveBranch() + "\n\nBased on: " + lastCommit;
    }
    
    private String generateFallbackSummary(ContextResponse context) {
        StringBuilder summary = new StringBuilder();
        summary.append("Current Status:\n");
        summary.append("- Branch: ").append(context.getActiveBranch()).append("\n");
        summary.append("- Recent Commits: ").append(context.getRecentCommits().size()).append("\n");
        summary.append("- Open Issues: ").append(context.getOpenIssues().size()).append("\n\n");
        if (!context.getRecentCommits().isEmpty()) {
            summary.append("Latest: ").append(context.getRecentCommits().get(0).getMessage());
        }
        return summary.toString();
    }
    
    private String generateFallbackSuggestion(ContextResponse context) {
        if (!context.getOpenIssues().isEmpty()) {
            var issue = context.getOpenIssues().get(0);
            return "Consider working on issue #" + issue.getNumber() + ": " + issue.getTitle();
        }
        if (!context.getRecentCommits().isEmpty()) {
            return "Continue development on branch " + context.getActiveBranch() + 
                   ". Review recent commits and plan next feature.";
        }
        return "Start by creating an issue or making your first commit.";
    }
}

