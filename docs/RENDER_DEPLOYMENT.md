# Render Deployment Guide

## Quick Start (5 minutes)

### Step 1: Create Render Accounts

1. Go to https://render.com
2. Sign up with GitHub account
3. Connect your GitHub repository

### Step 2: Deploy Backend

1. **Create Web Service**:
   - Name: `wealth-mgmt-backend`
   - Repository: Select your GitHub repo
   - Branch: `main`
   - Build Command: 
     ```
     cd backend && mvn clean package -DskipTests
     ```
   - Start Command: 
     ```
     java -jar backend-monolith/target/backend-monolith-1.0.0.jar
     ```
   - Environment: Select `Java 17`

2. **Set Environment Variables**:
   ```
   JWT_SECRET=your-256-bit-secret-key-minimum-32-characters
   DATABASE_URL=postgresql://user:password@host:5432/wealth_management
   FINNHUB_API_KEY=your-finnhub-api-key (optional)
   FINNHUB_ENABLED=false
   PORT=8080
   ```

3. **Database Setup**:
   - Use Render PostgreSQL or connect external database
   - Update `DATABASE_URL` with connection string
   - Schema auto-creates on first run (Hibernate ddl-auto=update)

4. **Click Deploy**
   - Wait ~2-3 minutes for build and deployment
   - Monitor logs in Render dashboard

### Step 3: Deploy Frontend

1. **Create Static Site**:
   - Name: `wealth-mgmt-frontend`
   - Repository: Same GitHub repo
   - Branch: `main`
   - Build Command:
     ```
     cd frontend && npm ci && npm run build
     ```
   - Publish Directory: `frontend/dist`

2. **Set Environment Variables**:
   ```
   VITE_API_BASE_URL=https://wealth-mgmt-backend.onrender.com
   ```

3. **Click Deploy**
   - Wait ~1-2 minutes for build
   - Site auto-publishes when ready

### Step 4: Verify Deployment

```bash
# Backend health
curl https://wealth-mgmt-backend.onrender.com/actuator/health

# Frontend
curl https://wealth-mgmt-frontend.onrender.com

# API test
curl https://wealth-mgmt-backend.onrender.com/api/clients \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## URLs After Deployment

```
Frontend:  https://wealth-mgmt-frontend.onrender.com
Backend:   https://wealth-mgmt-backend.onrender.com
API Docs:  https://wealth-mgmt-backend.onrender.com/docs/API.md
```

## Environment Variables Reference

### Backend (.env or Render environment)

| Variable | Required | Example | Description |
|----------|----------|---------|-------------|
| `JWT_SECRET` | ✅ Yes | `your-secret-key-256-bits` | JWT signing key (min 32 chars) |
| `DATABASE_URL` | ✅ Yes | `postgresql://user:pass@host:5432/db` | PostgreSQL connection string |
| `PORT` | ⚠️ Auto | 8080 | Server port (Render sets automatically) |
| `FINNHUB_API_KEY` | ❌ Optional | `your-api-key` | Finnhub market data API key |
| `FINNHUB_ENABLED` | ❌ Optional | `false` | Enable live market data (default: false) |

### Frontend (.env)

| Variable | Required | Example | Description |
|----------|----------|---------|-------------|
| `VITE_API_BASE_URL` | ✅ Yes | `https://wealth-mgmt-backend.onrender.com` | Backend API URL |
| `VITE_APP_NAME` | ❌ Optional | `Wealth Management` | App title |

## CI/CD Integration

### Automatic Deployment on Push

1. **Configure in Render**:
   - Each service has "Auto-Deploy" enabled by default
   - Triggers on every push to `main` branch
   - Rebuild and redeploy automatically

2. **GitHub Actions Workflow** (.github/workflows/deploy.yml):
   - Triggers on push to `main`
   - Runs security checks
   - Calls Render deployment hooks (optional)

3. **Manual Deployment**:
   - Clear Render cache and redeploy anytime
   - Use Render dashboard or CLI

## Database Setup

### Option 1: Render PostgreSQL (Recommended for POC)

1. Create PostgreSQL database on Render
2. Copy connection string
3. Add to environment variables as `DATABASE_URL`

### Option 2: External Database

```bash
# Example: AWS RDS PostgreSQL
DATABASE_URL=postgresql://admin:password@wealth-db-instance.c9akciq32.us-east-1.rds.amazonaws.com:5432/wealth_management
```

### Backup & Restore

```bash
# Backup database
pg_dump $DATABASE_URL > backup.sql

# Restore database
psql $DATABASE_URL < backup.sql
```

## Monitoring & Logs

### Real-time Logs

1. Go to Render Dashboard
2. Select service → "Logs" tab
3. Stream live output

### Access Metrics

- Backend health: `https://backend-url/actuator/health`
- Metrics: `https://backend-url/actuator/metrics`
- Info: `https://backend-url/actuator/info`

### Error Tracking

- Monitor error logs in Render dashboard
- Set up alerts for high error rates
- Review application logs for details

## Troubleshooting

### Build Fails

```bash
# Check Java version compatibility
# Spring Boot 3.3.4 requires Java 17+

# Check Maven settings
# Ensure pom.xml versions are correct

# Clear build cache
# Render dashboard → Settings → Clear Build Cache
```

### Service Won't Start

```bash
# Check environment variables
# Verify JWT_SECRET, DATABASE_URL are set

# Check database connectivity
# psql $DATABASE_URL -c "SELECT 1"

# Review application logs
# Look for SQLException or connection errors
```

### High Memory Usage

```bash
# Adjust JVM heap
# Add to Start Command:
java -Xmx512m -Xms256m -jar backend-monolith/target/backend-monolith-1.0.0.jar

# Check running processes
# Monitor Render metrics dashboard
```

## Performance Tuning

### Database Connection Pool

```properties
# In application.properties
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=2
spring.datasource.hikari.connection-timeout=20000
```

### API Response Time Targets

- Simple queries: <50ms
- Complex aggregations: <500ms
- External API calls: <5s

### Scaling Strategy

1. **Vertical Scaling** (Render Pro plan):
   - Increase instance size
   - More CPU/RAM

2. **Horizontal Scaling**:
   - Multiple instances with load balancer
   - Database read replicas

## Cost Optimization (Free Tier)

- ✅ 1 Web Service (backend)
- ✅ 1 Static Site (frontend)
- ✅ 1 PostgreSQL database
- ✅ 100 hours/month free
- ⚠️ Services spin down after 15 min inactivity

### Upgrade to Production

- Render Pro: Unlimited hours, better performance
- Reserved capacity: Guaranteed resources
- Database backups: Automated daily

## Security Checklist

- [x] JWT_SECRET: 256+ bits, random, not committed
- [x] DATABASE_URL: Secure password, HTTPS connection
- [x] HTTPS: All traffic encrypted (Render automatic)
- [x] CORS: Configured for frontend domain
- [x] Rate Limiting: Configured in API Gateway
- [x] SQL Injection: Parameterized queries (Hibernate)
- [x] XSS Protection: React escaping + CSP headers

## Next Steps

1. ✅ Deploy both services
2. ✅ Verify health endpoints
3. ✅ Test API endpoints
4. ✅ Configure custom domain (optional)
5. ✅ Set up monitoring alerts
6. ✅ Plan scaling strategy

## Support

- Render Docs: https://render.com/docs
- GitHub Actions: https://github.com/features/actions
- Spring Boot: https://spring.io/projects/spring-boot
- React: https://react.dev

---

**Deployment Status**: Ready for Production ✅
