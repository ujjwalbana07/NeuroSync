#!/bin/bash
set -e

# ──────────────────────────────────────────────
# 🧠 NeuroSync - Dev Environment Starter
# ──────────────────────────────────────────────
echo ""
echo "──────────────────────────────────────────────"
echo "🧠  NeuroSync - Starting Development Environment"
echo "──────────────────────────────────────────────"
echo ""

# ──────────────────────────────────────────────
# 1️⃣  Ensure .env file exists
# ──────────────────────────────────────────────
if [ ! -f .env ]; then
  echo "⚠️  .env file not found. Creating one from .env.example..."
  if [ -f .env.example ]; then
    cp .env.example .env
    echo "✅  Created .env file."
  else
    echo "❌  .env.example not found! Cannot continue."
    exit 1
  fi
  echo ""
  echo "Please edit .env and fill in required environment variables:"
  echo "   GITHUB_TOKEN (required)"
  echo "   OPENAI_API_KEY (optional)"
  echo ""
  read -p "Press [Enter] once you've updated the .env file..."
  echo ""
fi

# ──────────────────────────────────────────────
# 2️⃣  Verify Docker daemon availability
# ──────────────────────────────────────────────
echo "🔍 Checking Docker status..."

if ! docker system info >/dev/null 2>&1; then
  echo "❌  Docker does not appear to be responding to CLI commands."
  echo "   ➜ Please open Docker Desktop and wait until it says 'Docker is running'."
  echo "   ➜ Then re-run this script: ./start.sh"
  echo ""
  exit 1
else
  DOCKER_CONTEXT=$(docker context show 2>/dev/null || echo "unknown")
  echo "✅  Docker is running under context: $DOCKER_CONTEXT"
fi

# ──────────────────────────────────────────────
# 3️⃣  Launch Docker Compose
# ──────────────────────────────────────────────
echo ""
echo "🐳  Starting containers..."
docker compose up -d --build

# Wait a few seconds for initialization
echo ""
echo "⏳  Waiting for services to initialize..."
sleep 5

# ──────────────────────────────────────────────
# 4️⃣  Verify running services
# ──────────────────────────────────────────────
echo ""
RUNNING=$(docker compose ps --status running | grep -c "Up" || true)
if [ "$RUNNING" -ge 1 ]; then
  echo "✅  NeuroSync services are up and running!"
  echo ""
  echo "📊  Frontend Dashboard: http://localhost:3000"
  echo "🧩  Backend API:       http://localhost:8080/api"
  echo ""
  echo "📝  View logs: docker compose logs -f"
  echo "🛑  Stop services: docker compose down"
  echo ""
else
  echo "❌  Some services may have failed to start."
  echo "    Check logs with: docker compose logs"
  exit 1
fi

# ──────────────────────────────────────────────
# 5️⃣  Optional: Auto-open browser
# ──────────────────────────────────────────────
if command -v open >/dev/null; then
  echo "🌐  Opening dashboard in browser..."
  open http://localhost:3000 >/dev/null 2>&1 &
fi

echo ""
echo "🚀  NeuroSync development environment is ready!"
echo ""
