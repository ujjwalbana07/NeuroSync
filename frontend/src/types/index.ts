export interface GitHubIssue {
  number: number;
  title: string;
  state: string;
  url: string;
  body: string | null;
}

export interface CommitInfo {
  hash: string;
  message: string;
  author: string;
  date: string;
  url: string;
}

export interface ContextResponse {
  activeBranch: string;
  openIssues: GitHubIssue[];
  recentCommits: CommitInfo[];
  todos: string[];
  metadata: Record<string, any>;
}

