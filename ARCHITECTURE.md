# 🏗️ NeuroSync - Complete Architecture & Flow Explanation

## 📐 System Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                        USER BROWSER                             │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │         React Dashboard (localhost:3000)                 │  │
│  │  - TanStack Query (data fetching)                         │  │
│  │  - Real-time UI updates                                   │  │
│  └──────────────────────────────────────────────────────────┘  │
└───────────────────────┬─────────────────────────────────────────┘
                        │ HTTP Requests
                        ▼
┌─────────────────────────────────────────────────────────────────┐
│                    NGINX (Frontend Container)                   │
│  - Serves React static files                                    │
│  - Proxies /api/* to backend                                    │
└───────────────────────┬─────────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────────┐
│              SPRING BOOT BACKEND (localhost:8080)                 │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  Controllers Layer                                        │  │
│  │  - ContextController (/api/context)                     │  │
│  │  - AIController (/api/ai/*)                               │  │
│  └───────────────┬───────────────────────────────────────────┘  │
│                  │                                              │
│  ┌───────────────▼───────────────────────────────────────────┐ │
│  │  Services Layer                                            │ │
│  │  - ContextService (orchestrates data aggregation)         │ │
│  │  - GitHubService (GitHub API calls)                       │ │
│  │  - AIService (OpenAI integration)                          │ │
│  │  - TodoExtractionService (file scanning)                  │ │
│  │  - HackerNewsService (HN API calls)                       │ │
│  └───────────────┬───────────────────────────────────────────┘ │
└──────────────────┼──────────────────────────────────────────────┘
                   │
        ┌──────────┼──────────┬──────────────┬──────────────┐
        │          │           │              │              │
        ▼          ▼           ▼              ▼              ▼
   ┌────────┐ ┌─────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐
   │GitHub  │ │OpenAI   │ │PostgreSQL│ │  Redis    │ │File      │
   │API     │ │API      │ │Database  │ │  Cache    │ │System    │
   └────────┘ └─────────┘ └──────────┘ └──────────┘ └──────────┘
```

---

## 🔄 Complete Data Flow: "Get Context" Example

### Step-by-Step Flow:

#### **1. User Opens Dashboard** 
```
Browser → http://localhost:3000
```

#### **2. React Component Mounts**
```typescript
// Dashboard.tsx
const { data: context } = useQuery({
  queryKey: ['context'],
  queryFn: fetchContext,  // ← Triggers API call
  refetchInterval: 30000   // Auto-refresh every 30s
});
```

#### **3. Frontend API Service**
```typescript
// services/api.ts
export const fetchContext = async () => {
  const response = await api.get('/context');  // GET /api/context
  return response.data;
};
```

#### **4. Request Reaches Backend Controller**
```java
// ContextController.java
@GetMapping("/context")
public Mono<ResponseEntity<ContextResponse>> getContext() {
    return Mono.fromFuture(contextService.aggregateContext())
            .map(ResponseEntity::ok);
}
```

#### **5. ContextService Orchestrates Parallel Data Fetching**
```java
// ContextService.java
public CompletableFuture<ContextResponse> aggregateContext() {
    // ⚡ PARALLEL EXECUTION (all happen simultaneously):
    
    // A) Get active branch
    CompletableFuture<String> branchFuture = 
        githubService.getActiveBranch(owner, repo);
    
    // B) Get open issues
    CompletableFuture<List<Issue>> issuesFuture = 
        githubService.getOpenIssues(owner, repo);
    
    // C) Get commits (depends on branch)
    CompletableFuture<List<Commit>> commitsFuture = 
        branchFuture.thenCompose(branch -> 
            githubService.getRecentCommits(owner, repo, branch));
    
    // D) Extract TODOs from filesystem
    List<String> todos = todoExtractionService.extractTodos(path);
    
    // Wait for all async operations, then combine
    return CompletableFuture.allOf(...)
        .thenApply(v -> buildResponse(...));
}
```

#### **6. GitHubService Makes API Calls**
```java
// GitHubService.java
public CompletableFuture<List<Issue>> getOpenIssues(...) {
    return githubWebClient.get()
        .uri("/repos/{owner}/{repo}/issues?state=open")
        .retrieve()
        .bodyToFlux(Map.class)      // Reactive stream
        .map(this::mapToIssue)     // Transform data
        .collectList()              // Collect all
        .toFuture();                // Convert to CompletableFuture
}
```

**What happens:**
- WebClient sends HTTP GET to `https://api.github.com/repos/owner/repo/issues`
- Includes `Authorization: Bearer <GITHUB_TOKEN>` header
- GitHub API returns JSON array of issues
- WebClient parses JSON → Map objects
- Each Map is transformed to `GitHubIssue` object
- All issues collected into List

#### **7. TodoExtractionService Scans Files**
```java
// TodoExtractionService.java
public List<String> extractTodos(String basePath) {
    // Walk through file system
    Files.walk(rootPath)
        .filter(Files::isRegularFile)
        .filter(this::isCodeFile)  // Only .java, .ts, .js, etc.
        .forEach(file -> {
            String content = Files.readString(file);
            // Find TODO/FIXME comments using regex
            Pattern TODO_PATTERN = Pattern.compile("TODO: (.+)");
            Matcher matcher = TODO_PATTERN.matcher(content);
            while (matcher.find()) {
                todos.add("[filepath] " + matcher.group(1));
            }
        });
    return todos;
}
```

#### **8. All Data Combined**
```java
ContextResponse response = ContextResponse.builder()
    .activeBranch("feature/auth")           // From GitHub API
    .openIssues([...])                      // From GitHub API
    .recentCommits([...])                   // From GitHub API
    .todos(["[App.tsx] Fix bug", ...])      // From file system
    .metadata({repo: "owner/repo", ...})    // Metadata
    .build();
```

#### **9. Response Sent Back**
```
Backend → JSON Response → Frontend
{
  "activeBranch": "feature/auth",
  "openIssues": [...],
  "recentCommits": [...],
  "todos": [...],
  "metadata": {...}
}
```

#### **10. Frontend Updates UI**
```typescript
// React automatically re-renders when data changes
{context?.openIssues.map(issue => (
  <IssueCard key={issue.number} issue={issue} />
))}
```

---

## 🤖 AI Features Flow: "Generate Commit Message"

### Complete Flow:

#### **1. User Clicks Button**
```typescript
<button onClick={() => 
  handleAction(generateCommitMessage, 'Generate Commit Message')
}>
```

#### **2. Frontend Calls AI Endpoint**
```typescript
// services/api.ts
export const generateCommitMessage = async () => {
  const response = await api.post('/ai/generate-commit-message');
  return response.data.message;
};
```

#### **3. Backend AI Controller**
```java
// AIController.java
@PostMapping("/ai/generate-commit-message")
public Mono<ResponseEntity<Map<String, String>>> generateCommitMessage() {
    return Mono.fromFuture(aiService.generateCommitMessage())
        .map(message -> ResponseEntity.ok(Map.of("message", message)));
}
```

#### **4. AIService Process**
```java
// AIService.java
public CompletableFuture<String> generateCommitMessage() {
    // Step 1: Get current context
    return contextService.aggregateContext()
        .thenCompose(context -> {
            // Step 2: Build prompt from context
            String prompt = buildCommitMessagePrompt(context);
            
            // Step 3: Check if OpenAI key exists
            if (openaiApiKey.isEmpty()) {
                // Use fallback (rule-based)
                return CompletableFuture.completedFuture(
                    generateFallbackCommitMessage(context)
                );
            }
            
            // Step 4: Call OpenAI API
            return callOpenAI(prompt);
        });
}
```

#### **5. OpenAI API Call**
```java
private CompletableFuture<String> callOpenAI(String prompt) {
    WebClient client = webClientBuilder
        .baseUrl("https://api.openai.com/v1/chat/completions")
        .defaultHeader("Authorization", "Bearer " + openaiApiKey)
        .build();
    
    Map<String, Object> request = Map.of(
        "model", "gpt-3.5-turbo",
        "messages", List.of(Map.of("role", "user", "content", prompt)),
        "max_tokens", 500
    );
    
    return client.post()
        .bodyValue(request)
        .retrieve()
        .bodyToMono(Map.class)
        .map(response -> extractMessage(response))
        .toFuture();
}
```

**Prompt Example:**
```
Generate a concise, conventional commit message based on:
- Active Branch: feature/auth
- Recent Commits:
  - feat: add login endpoint
  - fix: resolve token expiration
- Open Issues:
  - #42: Add password reset
```

**OpenAI Response:**
```json
{
  "choices": [{
    "message": {
      "content": "feat: implement authentication flow\n\n- Added login endpoint\n- Fixed token expiration issue\n- Related to issue #42"
    }
  }]
}
```

#### **6. Response Displayed**
```typescript
// Frontend receives and displays
setAiResponse(result);  // Shows in UI
```

---

## 💾 Memory Storage Flow

### When Developer Saves Context:

#### **1. Frontend Sends Context**
```typescript
POST /api/memory
{
  "issueNumber": 42,
  "commitHash": "abc123",
  "branch": "feature/auth",
  "summary": "Working on authentication",
  "metadata": {...}
}
```

#### **2. Backend Saves to PostgreSQL**
```java
// ContextController.java
@PostMapping("/memory")
public Mono<ResponseEntity<...>> saveMemory(@RequestBody DeveloperContext context) {
    context.setTimestamp(LocalDateTime.now());
    DeveloperContext saved = contextRepository.save(context);  // JPA saves to DB
    return Mono.just(ResponseEntity.ok(...));
}
```

#### **3. Database Schema**
```sql
-- developer_context table
INSERT INTO developer_context (
    id, timestamp, issue_number, commit_hash, branch, summary, metadata
) VALUES (
    uuid_generate_v4(),
    NOW(),
    42,
    'abc123',
    'feature/auth',
    'Working on authentication',
    '{"key": "value"}'::jsonb
);
```

---

## 🔍 Hacker News Integration Flow

### Simple Flow:

```
Frontend → GET /api/hackernews?limit=5
         ↓
HackerNewsService.getTopStories(5)
         ↓
1. GET https://hacker-news.firebaseio.com/v0/topstories.json
   → Returns: [123456, 123457, ...] (story IDs)
         ↓
2. For each ID: GET /item/{id}.json
   → Returns: {id, title, url, score, by, time}
         ↓
3. Collect all stories
         ↓
4. Return to frontend
         ↓
5. Display in UI
```

---

## 🧩 MCP Server (Separate Component)

The MCP Server is a **standalone Node.js service** that exposes tools to LLMs:

### How It Works:

```
LLM Client (Claude, GPT, etc.)
    ↓ (MCP Protocol over stdio)
MCP Server (index.ts)
    ↓
Tools (githubTools.ts)
    ↓
GitHub API / File System
```

### Example: LLM asks for issues
```
LLM: "Get open issues for octocat/Hello-World"
    ↓
MCP Server receives: CallToolRequest("getGitHubIssues", {owner: "octocat", repo: "Hello-World"})
    ↓
githubTools.getGitHubIssues("octocat", "Hello-World", token)
    ↓
GitHub API call
    ↓
Return JSON to LLM
```

---

## ⚡ Key Technologies & Patterns

### **Reactive Programming (WebFlux)**
- Uses `Mono` and `Flux` for non-blocking I/O
- All HTTP calls are asynchronous
- Better performance under load

### **Parallel Execution**
- Multiple GitHub API calls happen simultaneously
- Uses `CompletableFuture.allOf()` to wait for all
- Faster than sequential calls

### **Error Handling**
- Each service has `.exceptionally()` handlers
- Returns empty lists on errors (graceful degradation)
- Frontend shows error states

### **Caching Strategy**
- Redis can cache frequent queries (future enhancement)
- TanStack Query caches on frontend (30s for context, 5min for HN)

---

## 📊 Request Timeline Example

```
Time →
0ms    User opens dashboard
50ms   React renders, useQuery triggers
100ms  HTTP GET /api/context sent
150ms  Backend receives request
200ms  ContextService starts 3 parallel calls:
       ├─ GitHub: Get branch (200ms)
       ├─ GitHub: Get issues (200ms)
       └─ GitHub: Get commits (200ms)
250ms  TodoExtractionService scans files (50ms)
400ms  All GitHub calls complete
450ms  All data combined
500ms  Response sent to frontend
550ms  React updates UI
600ms  User sees dashboard
```

---

## 🎯 Summary

**NeuroSync is a Developer Context Aggregator:**

1. **Collects** data from multiple sources (GitHub, files, Hacker News)
2. **Aggregates** everything in parallel for speed
3. **Stores** important snapshots in PostgreSQL
4. **Enhances** with AI (commit messages, summaries, suggestions)
5. **Displays** in a beautiful, real-time dashboard
6. **Exposes** tools via MCP for LLM integration

The magic is in the **parallel execution** and **reactive programming** - everything happens asynchronously, making it fast and efficient!

