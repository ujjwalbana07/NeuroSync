package com.neurosync.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContextResponse {
    private String activeBranch;
    private List<GitHubIssue> openIssues;
    private List<CommitInfo> recentCommits;
    private List<String> todos;
    private Map<String, Object> metadata;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GitHubIssue {
        private Integer number;
        private String title;
        private String state;
        private String url;
        private String body;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CommitInfo {
        private String hash;
        private String message;
        private String author;
        private String date;
        private String url;
    }
}

