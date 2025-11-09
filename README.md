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
