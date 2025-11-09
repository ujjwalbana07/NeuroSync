# 🚀 Quick Start Guide

## Prerequisites

- **Docker** and **Docker Compose** installed
- **Git** (for cloning if needed)
- **GitHub Personal Access Token** ([Create one here](https://github.com/settings/tokens))
  - Required permissions: `repo` (for private repos) or `public_repo` (for public repos)

## Step-by-Step Setup

### 1. Create Environment File

```bash
cp .env.example .env
```

### 2. Edit `.env` File

Open `.env` and add your configuration:

```env
# REQUIRED: GitHub Token
GITHUB_TOKEN=ghp_your_token_here
GITHUB_REPO_OWNER=your-username
GITHUB_REPO_NAME=your-repo-name

# OPTIONAL: OpenAI API Key (for AI features)
OPENAI_API_KEY=sk-your_key_here

# Database (defaults work fine)
POSTGRES_USER=neurosync
POSTGRES_PASSWORD=neuro123
POSTGRES_DB=neurosync

# Redis (defaults work fine)
REDIS_URL=redis://redis:6379
```

### 3. Start All Services

```bash
docker-compose up -d
```

This will:
- Start PostgreSQL database
- Start Redis cache
- Build and start Spring Boot backend
- Build and start React frontend

### 4. Check Services

```bash
# Check if all containers are running
docker-compose ps

# View logs
docker-compose logs -f

# View specific service logs
docker-compose logs -f backend
docker-compose logs -f frontend
```

### 5. Access the Application

- **Frontend Dashboard**: http://localhost:3000
- **Backend API**: http://localhost:8080/api
- **API Health Check**: http://localhost:8080/api/context

## Manual Setup (Without Docker)

### Backend Setup

```bash
cd backend

# Build with Maven
mvn clean install

# Run Spring Boot
mvn spring-boot:run
```

**Requirements:**
- Java 21 installed
- PostgreSQL running on localhost:5432
- Redis running on localhost:6379

### Frontend Setup

```bash
cd frontend

# Install dependencies
npm install

# Start dev server
npm run dev
```

**Requirements:**
- Node.js 20+ installed
- Backend running on localhost:8080

### MCP Server Setup (Optional)

```bash
cd mcp-server

# Install dependencies
npm install

# Build TypeScript
npm run build

# Run server
npm start
```

## Troubleshooting

### Port Already in Use

If ports 3000, 8080, 5432, or 6379 are already in use:

1. Stop existing services, OR
2. Change ports in `docker-compose.yml`:

```yaml
services:
  backend:
    ports:
      - "8081:8080"  # Change 8080 to 8081
  frontend:
    ports:
      - "3001:80"    # Change 3000 to 3001
```

### GitHub API Errors

- Verify your `GITHUB_TOKEN` is valid
- Check token has correct permissions
- Ensure `GITHUB_REPO_OWNER` and `GITHUB_REPO_NAME` are correct

### Database Connection Issues

```bash
# Check PostgreSQL is running
docker-compose ps postgres

# View PostgreSQL logs
docker-compose logs postgres

# Restart services
docker-compose restart
```

### Frontend Not Loading

```bash
# Rebuild frontend
cd frontend
docker-compose build frontend
docker-compose up -d frontend
```

## Stopping Services

```bash
# Stop all services
docker-compose down

# Stop and remove volumes (clears database)
docker-compose down -v
```

## Development Mode

For active development with hot-reload:

### Backend
```bash
cd backend
mvn spring-boot:run
# Or use your IDE to run NeuroSyncApplication
```

### Frontend
```bash
cd frontend
npm run dev
# Runs on http://localhost:5173 (Vite default)
```

## Next Steps

1. ✅ Verify dashboard loads at http://localhost:3000
2. ✅ Check context is being fetched (should show branch, issues, commits)
3. ✅ Test AI features (works even without OpenAI key - uses fallback)
4. ✅ Verify TODOs are extracted from your codebase
5. ✅ Check Hacker News stories are loading

## Need Help?

- Check logs: `docker-compose logs -f`
- Verify environment: `cat .env`
- Test API: `curl http://localhost:8080/api/context`

