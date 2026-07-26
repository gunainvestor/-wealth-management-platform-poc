# Deployment Guide

## Local Development Setup

### Prerequisites

- Docker & Docker Compose
- JDK 17+
- Node.js 18+
- Maven 3.9+
- PostgreSQL client (optional, for direct DB access)

### Step 1: Clone Repository

```bash
git clone https://github.com/yourusername/wealth-mgmnt-poc.git
cd wealth-mgmnt-poc
```

### Step 2: Start Services with Docker Compose

```bash
docker-compose up -d
```

This starts:
- PostgreSQL database (localhost:5432)
- All backend services (localhost:8081-8084, 8080 gateway)

Verify:
```bash
docker-compose ps
# Should show: postgres, api-gateway, client-service, portfolio-service, advisor-service, analytics-service
```

### Step 3: Build Backend

```bash
cd backend
mvn clean package -DskipTests  # ~8 seconds
mvn test                        # Run all unit tests
```

### Step 4: Start Frontend (Development)

```bash
cd frontend
npm install
npm run dev  # Starts on localhost:3000
```

### Step 5: Access Application

- **Frontend**: http://localhost:3000
- **API Gateway**: http://localhost:8080
- **Database**: localhost:5432
  - User: `wealth_user`
  - Password: `wealth_password`
  - Database: `wealth_management`

### Verify Installation

```bash
# Check backend health
curl http://localhost:8080/actuator/health

# Check database
psql -h localhost -U wealth_user -d wealth_management -c "SELECT COUNT(*) FROM clients;"

# Check frontend
curl http://localhost:3000
```

## Database Management

### Initialize Database

Automatic on first run via Hibernate DDL (ddl-auto=update).

### Manual Schema Reset

```bash
# Connect to database
psql -h localhost -U wealth_user -d wealth_management

# Drop all tables
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;
GRANT ALL ON SCHEMA public TO wealth_user;

# Restart services to recreate schema
docker-compose restart api-gateway
```

### Backup Database

```bash
pg_dump -h localhost -U wealth_user -d wealth_management > backup.sql
```

### Restore Database

```bash
psql -h localhost -U wealth_user -d wealth_management < backup.sql
```

## Environment Variables

### Backend (.env or docker-compose)

```bash
JWT_SECRET=your-secret-key-minimum-256-bits-long
JWT_EXPIRATION=86400000
FINNHUB_API_KEY=your-finnhub-api-key
FINNHUB_ENABLED=false  # Set to true to enable live market data
```

### Frontend (.env.development)

```bash
VITE_API_BASE_URL=http://localhost:8080
VITE_APP_NAME=Wealth Management Platform
```

## Production Deployment (Render)

### Prerequisites

- Render account (https://render.com)
- GitHub repository connected to Render
- PostgreSQL instance on Render or external provider

### Backend Deployment

1. **Create Web Service on Render**:
   - Repository: Your GitHub repo
   - Build command: `cd backend && mvn clean package -DskipTests`
   - Start command: `java -jar backend-monolith/target/backend-monolith-1.0.0.jar`
   - Environment variables:
     ```
     JWT_SECRET=production-secret-minimum-256-bits
     DATABASE_URL=postgresql://user:pass@host:5432/wealth_management
     FINNHUB_ENABLED=true
     FINNHUB_API_KEY=your-api-key
     ```

2. **Configure Database**:
   - Use Render PostgreSQL or external database
   - Update DATABASE_URL environment variable
   - Ensure password is 20+ characters

### Frontend Deployment

1. **Create Static Site on Render**:
   - Repository: Your GitHub repo
   - Build command: `cd frontend && npm ci && npm run build`
   - Publish directory: `frontend/dist`
   - Environment variables:
     ```
     VITE_API_BASE_URL=https://your-backend-url.onrender.com
     ```

2. **Link Services**:
   - Backend URL in Frontend env vars
   - Frontend URL in CORS settings

### Database Setup on Render

1. Create PostgreSQL database on Render
2. Note connection string: `postgresql://user:pass@host:port/db`
3. Update backend environment variables
4. Run migrations on first deployment

### Verification After Deployment

```bash
# Check backend health
curl https://your-backend.onrender.com/actuator/health

# Check frontend
curl https://your-frontend.onrender.com

# Check API connectivity
curl https://your-backend.onrender.com/api/clients \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## Docker Deployment

### Build Images

```bash
# Backend
cd backend/backend-monolith
docker build -t wealth-mgmt-backend:1.0.0 .

# Frontend
cd frontend
docker build -t wealth-mgmt-frontend:1.0.0 .
```

### Run with Docker Compose

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15
    environment:
      POSTGRES_USER: wealth_user
      POSTGRES_PASSWORD: wealth_password
      POSTGRES_DB: wealth_management
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  backend:
    image: wealth-mgmt-backend:1.0.0
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/wealth_management
      SPRING_DATASOURCE_USERNAME: wealth_user
      SPRING_DATASOURCE_PASSWORD: wealth_password
      JWT_SECRET: your-secret-key
    depends_on:
      - postgres

  frontend:
    image: wealth-mgmt-frontend:1.0.0
    ports:
      - "3000:3000"
    environment:
      VITE_API_BASE_URL: http://backend:8080
    depends_on:
      - backend

volumes:
  postgres_data:
```

Run: `docker-compose -f docker-compose.prod.yml up -d`

## Kubernetes Deployment

### Prerequisites

- kubectl configured
- Container images pushed to registry

### Manifests Example

```yaml
# deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: wealth-backend
spec:
  replicas: 3
  selector:
    matchLabels:
      app: wealth-backend
  template:
    metadata:
      labels:
        app: wealth-backend
    spec:
      containers:
      - name: backend
        image: your-registry/wealth-mgmt-backend:1.0.0
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_DATASOURCE_URL
          value: jdbc:postgresql://postgres-service:5432/wealth_management
        resources:
          requests:
            memory: "512Mi"
            cpu: "500m"
          limits:
            memory: "1Gi"
            cpu: "1000m"

---
apiVersion: v1
kind: Service
metadata:
  name: backend-service
spec:
  selector:
    app: wealth-backend
  ports:
  - port: 8080
    targetPort: 8080
  type: LoadBalancer
```

## Troubleshooting

### Common Issues

**Connection refused to database**
```bash
# Check PostgreSQL is running
docker ps | grep postgres

# Check credentials
psql -h localhost -U wealth_user -c "SELECT 1"
```

**Port already in use**
```bash
# Find process using port 8080
lsof -i :8080

# Kill process
kill -9 <PID>
```

**Maven build fails**
```bash
# Clear Maven cache
rm -rf ~/.m2/repository
mvn clean install

# Check Java version
java -version  # Should be 17+
```

**Frontend not connecting to backend**
```bash
# Check CORS headers
curl -I http://localhost:8080/actuator/health

# Verify API proxy in vite.config.ts
cat frontend/vite.config.ts | grep proxy
```

## Scaling Considerations

### Vertical Scaling
- Increase JVM heap: `-Xmx2g -Xms1g`
- Increase database connections: `spring.datasource.hikari.maximum-pool-size=50`
- Increase Node.js memory: `--max-old-space-size=4096`

### Horizontal Scaling
- Deploy multiple backend instances behind load balancer
- Use connection pooling (HikariCP)
- Distribute static assets via CDN
- Use database read replicas for analytics

## Maintenance

### Regular Tasks

1. **Database Backups**: Daily automated backups
2. **Log Rotation**: Weekly cleanup of logs
3. **Dependency Updates**: Monthly security patches
4. **Performance Monitoring**: Weekly metrics review

### Upgrade Process

1. Test on staging environment
2. Create database backup
3. Deploy new version
4. Run smoke tests
5. Monitor error rates

## Support & Documentation

- API Docs: `/docs/API.md`
- Architecture: `/docs/ARCHITECTURE.md`
- Development: `CONTRIBUTING.md`
- Issues: GitHub Issues tracker
