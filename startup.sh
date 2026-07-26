#!/bin/bash
set -e

echo "════════════════════════════════════════════════════════"
echo "  🚀 WEALTH MANAGEMENT PLATFORM - STARTUP"
echo "════════════════════════════════════════════════════════"
echo ""

# Check Docker availability
echo "Step 1: Checking Docker availability..."
if ! command -v docker &> /dev/null; then
    echo "❌ Docker not found. Please install Docker first."
    exit 1
fi
echo "✅ Docker available"

# Start docker-compose
echo ""
echo "Step 2: Starting PostgreSQL database..."
if [ -f "docker-compose.yml" ]; then
    docker-compose up -d postgres
    sleep 3
    echo "✅ PostgreSQL started (localhost:5432)"
else
    echo "⚠️  docker-compose.yml not found"
fi

echo ""
echo "════════════════════════════════════════════════════════"
echo "  📌 SERVICES STATUS"
echo "════════════════════════════════════════════════════════"
echo ""
echo "🗄️  PostgreSQL: http://localhost:5432"
echo "  (wealth_user / wealth_password)"
echo ""
echo "📡 Backend API Gateway will run on: http://localhost:8080"
echo ""
echo "🌐 Frontend will run on: http://localhost:3000"
echo ""
echo "════════════════════════════════════════════════════════"
echo ""
echo "Starting backend and frontend in separate terminals..."
echo "Run these commands in separate terminal windows:"
echo ""
echo "TERMINAL 1 - Backend:"
echo "  cd backend"
echo "  ./mvnw spring-boot:run -pl backend-monolith"
echo "  (or) mvn -pl backend-monolith spring-boot:run"
echo ""
echo "TERMINAL 2 - Frontend:"
echo "  cd frontend"
echo "  npm run dev"
echo ""
echo "Then open: http://localhost:3000"
echo ""
echo "════════════════════════════════════════════════════════"
