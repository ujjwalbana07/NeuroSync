<<<<<<< HEAD
# 🧠 NeuroSync-MCP — Developer Productivity AI

NeuroSync automatically understands what a developer is working on by pulling **real-time development context** from GitHub APIs, Hacker News, and local file systems via MCP (Model Context Protocol).

## 🌟 Features

- **Real-time Context Aggregation**: Pulls data from GitHub REST + GraphQL APIs
- **Developer Memory Graph**: Links tasks, issues, branches, commits, and TODOs
- **AI-Powered Actions**:
  - ✅ Generate commit messages (OpenAI or fallback)
  - ✅ Summarize branch progress
  - ✅ Suggest next steps
- **TODO Extraction**: Automatically scans codebase for TODO/FIXME comments
- **Hacker News Integration**: Displays top stories for developer insights
- **MCP Server Integration**: Exposes tools to LLMs for context-aware assistance
- **Modern Dashboard**: Beautiful React UI with real-time updates

## ⚙️ Tech Stack

### Backend
- **Java 21** + **Spring Boot 3.2** (WebFlux)
- **PostgreSQL** (context persistence)
- **Redis** (ephemeral memory)
- **Maven** (build tool)

### MCP Server
- **Node.js** + **TypeScript**
- **@modelcontextprotocol/sdk**

### Frontend
- **React 19** + **Vite**
- **TailwindCSS** + **shadcn/ui** (components)
- **TanStack Query** (state management)

### Infrastructure
- **Docker Compose** (orchestration)
- **DevContainer** compatible

## 🚀 Quick Start

### Prerequisites

- Docker & Docker Compose
- GitHub Personal Access Token ([Create one here](https://github.com/settings/tokens))
- (Optional) OpenAI API Key

### Setup

1. **Clone and navigate to the project:**
   ```bash
   cd NeuroSync
   ```

2. **Create `.env` file:**
   ```bash
   cp .env.example .env
   ```

3. **Edit `.env` and add your tokens:**
   ```env
   GITHUB_TOKEN=ghp_your_token_here
   GITHUB_REPO_OWNER=your-username
   GITHUB_REPO_NAME=your-repo
   OPENAI_API_KEY=sk-your_key_here  # Optional
   ```

4. **Start all services:**
   ```bash
   docker-compose up -d
   ```

5. **Access the dashboard:**
   - Frontend: http://localhost:3000
   - Backend API: http://localhost:8080/api

## 📁 Project Structure

```
/neurosync-mcp
 ├─ /backend (Spring Boot)
 │   ├─ /src/main/java/com/neurosync
 │   │   ├─ controller/ContextController.java
 │   │   ├─ service/{GitHubService, ContextService}.java
 │   │   ├─ model/{DeveloperContext, ContextResponse}.java
 │   │   └─ repository/DeveloperContextRepository.java
 │   └─ Dockerfile
 ├─ /mcp-server (Node.js + TypeScript)
 │   ├─ src/
 │   │   ├─ index.ts
 │   │   └─ tools/githubTools.ts
 │   └─ package.json
 ├─ /frontend (React + Vite)
 │   ├─ src/
 │   │   ├─ App.tsx
 │   │   ├─ components/Dashboard.tsx
 │   │   ├─ services/api.ts
 │   │   └─ types/index.ts
 │   └─ Dockerfile
 ├─ docker-compose.yml
 ├─ .env.example
 └─ README.md
```

## 🧩 MCP Server Tools

The MCP server exposes the following tools to LLMs:

1. **`getGitHubIssues(owner, repo)`** - Fetch open issues
2. **`getRecentCommits(owner, repo, branch)`** - Get recent commits
3. **`readActiveBranch(repoPath)`** - Read active Git branch
4. **`writeToFile(filepath, text)`** - Write content to file

## 🔌 API Endpoints

### `GET /api/context`
Aggregates structured developer context:
- Active branch
- Open issues
- Recent commits
- TODOs (from files)

**Response:**
```json
{
  "activeBranch": "feature/new-feature",
  "openIssues": [...],
  "recentCommits": [...],
  "todos": ["[src/App.tsx] Fix authentication bug", ...],
  "metadata": {...}
}
```

### `POST /api/memory`
Store a snapshot in PostgreSQL.

**Request Body:**
```json
{
  "issueNumber": 123,
  "commitHash": "abc123",
  "branch": "main",
  "summary": "Working on feature X",
  "metadata": {...}
}
```

### `GET /api/memory/{id}`
Retrieve a stored context snapshot.

### `POST /api/ai/generate-commit-message`
Generate a commit message based on current context.

**Response:**
```json
{
  "message": "feat: add user authentication\n\n- Implemented login flow\n- Added JWT token handling"
}
```

### `POST /api/ai/summarize-progress`
Get a summary of current development progress.

**Response:**
```json
{
  "summary": "Working on feature branch 'auth'. 5 commits made, 2 issues open..."
}
```

### `POST /api/ai/suggest-next-step`
Get AI suggestions for next development steps.

**Response:**
```json
{
  "suggestion": "Consider working on issue #42: Add password reset functionality"
}
```

### `GET /api/hackernews?limit=5`
Fetch top Hacker News stories (default: 5).

**Response:**
```json
[
  {
    "id": 123456,
    "title": "Article Title",
    "url": "https://...",
    "score": 150,
    "by": "username",
    "time": 1234567890
  }
]
```

## 🗄️ Database Schema

**Table:** `developer_context`

| Column | Type | Description |
|--------|------|-------------|
| `id` | UUID | Primary key |
| `timestamp` | TIMESTAMP | When context was captured |
| `issue_number` | INTEGER | Related GitHub issue |
| `commit_hash` | VARCHAR(40) | Git commit hash |
| `branch` | VARCHAR(255) | Git branch name |
| `summary` | TEXT | Human-readable summary |
| `metadata` | JSONB | Additional context data |

## 🔒 Environment Variables

See `.env.example` for all available variables. Key ones:

- `GITHUB_TOKEN` - **Required** - GitHub Personal Access Token
- `GITHUB_REPO_OWNER` - Repository owner (e.g., "octocat")
- `GITHUB_REPO_NAME` - Repository name (e.g., "Hello-World")
- `OPENAI_API_KEY` - Optional - For AI summarization (uses fallback if not provided)
- `TODO_SCAN_PATHS` - Path to scan for TODOs (default: "./")
- `POSTGRES_*` - Database configuration
- `REDIS_URL` - Redis connection string

## 🛠️ Development

### Backend (Spring Boot)

```bash
cd backend
mvn spring-boot:run
```

### MCP Server

```bash
cd mcp-server
npm install
npm run build
npm start
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

## 📝 License

MIT

## 🤝 Contributing

Contributions welcome! Please open an issue or submit a PR.

---

**Built with ❤️ for developers who want AI to understand their workflow.**

=======
# 🧠 NeuroSync

**NeuroSync** is an AI-powered developer analytics and productivity platform that unifies data from GitHub, databases, and community sources like Hacker News.  
It provides real-time insights, commit summaries, and contextual intelligence to help engineering teams understand progress, plan next steps, and stay in sync.

---

### 🚀 Key Features
- 🔗 **GitHub Integration:** Automatically fetches commits, issues, and pull requests.  
- 🧩 **Hybrid Data Architecture:** Combines PostgreSQL, Redis, and AI models for real-time performance.  
- ⚙️ **AI Summaries:** Uses LLMs to generate smart summaries and insights from developer activity.  
- 📰 **Tech Trends Feed:** Pulls top Hacker News stories to surface relevant updates.  
- 📊 **Interactive Dashboard:** Unified view for repositories, commits, and system health.  
- 🧠 **MCP Integration:** Exposes tools for direct interaction with LLMs and agent frameworks.

---

### 🧰 Tech Stack
- **Backend:** Spring Boot (WebFlux, PostgreSQL, Redis, AI APIs)  
- **Frontend:** React + TypeScript + Tailwind  
- **AI Layer:** OpenAI API / Local LLM via MCP  
- **Infra:** Docker Compose (Postgres, Redis, Backend, Frontend)

---

### ⚡ Quick Start
```bash
# Clone and run
git clone https://github.com/<your-username>/NeuroPulse.git
cd NeuroPulse
docker compose up -d --build
>>>>>>> e2ebb6119fdfd28c0f41ae39ed66f199c74108a1
