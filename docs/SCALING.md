# Horizontal Scaling Guide

## Overview

This guide covers scaling the Wealth Management Platform to handle increased traffic and user load through horizontal scaling (multiple instances) and database optimization.

## Architecture Overview

```
┌─────────────────────────────────────────────────┐
│        Load Balancer (Render / AWS / K8s)       │
└────────────┬────────────────────────────────────┘
             │
     ┌───────┼───────┬───────┐
     │       │       │       │
  ┌──▼──┐ ┌─▼──┐ ┌──▼──┐ ┌──▼──┐
  │ API │ │API │ │ API │ │API │  (N instances)
  │ #1  │ │ #2 │ │ #3  │ │ #N │
  └──┬──┘ └─┬──┘ └──┬──┘ └──┬──┘
     │      │      │       │
     └──────┼──────┼───────┘
            │
    ┌───────▼──────────┐
    │   Write DB (R/W) │  (Primary)
    │   PostgreSQL     │
    └────────┬─────────┘
             │
    ┌────────▼────────────────────┐
    │  Read Replicas (Read-only)  │
    │  - Replica #1               │
    │  - Replica #2               │
    │  - Replica #N               │
    └────────────────────────────┘
```

## Phase 1: Multi-Instance Backend Deployment

### Step 1: Create Multiple Backend Instances on Render

1. **Render Dashboard → Create Web Service (clone #1)**:
   - Name: `wealth-mgmt-backend-instance-1`
   - Same GitHub repo
   - Same build/start commands
   - Same environment variables

2. **Repeat for Instances #2, #3** (for 3-instance setup):
   - `wealth-mgmt-backend-instance-2`
   - `wealth-mgmt-backend-instance-3`

3. **Render Load Balancer** (Automatic):
   - Render automatically distributes traffic
   - Health checks every 30 seconds
   - Removes unhealthy instances

### Step 2: Enable Session Persistence (Optional)

For stateful sessions, configure sticky sessions:

```properties
# application.properties
spring.session.store-type=jdbc
spring.session.jdbc.initialize-schema=always
server.servlet.session.cookie.http-only=true
server.servlet.session.cookie.secure=true
server.servlet.session.cookie.same-site=strict
```

Or use JWT-based auth (recommended):

```properties
# Already configured in this project
spring.security.jwt.secret=${JWT_SECRET}
spring.security.jwt.expiration=3600000
```

## Phase 2: Database Scaling

### Step 1: Set Up Primary Database

Use Render PostgreSQL or external service:

```bash
DATABASE_URL=postgresql://admin:password@host:5432/wealth_management
```

### Step 2: Create Read Replicas

**Option A: Render PostgreSQL** (Coming Soon):
```bash
# UI coming to Render dashboard
# For now, use external provider
```

**Option B: AWS RDS with Read Replicas**:

```bash
# Primary database
DATABASE_WRITER_URL=postgresql://admin:password@wealth-db-primary.c9akciq32.us-east-1.rds.amazonaws.com:5432/wealth_management

# Read replica endpoints
DATABASE_READER_URL_1=postgresql://admin:password@wealth-db-replica1.c9akciq32.us-east-1.rds.amazonaws.com:5432/wealth_management
DATABASE_READER_URL_2=postgresql://admin:password@wealth-db-replica2.c9akciq32.us-east-1.rds.amazonaws.com:5432/wealth_management
```

### Step 3: Configure Read/Write Separation

Update `application.properties`:

```properties
# Write operations use primary
spring.datasource.url=${DATABASE_WRITER_URL}
spring.datasource.username=${DATABASE_USER}
spring.datasource.password=${DATABASE_PASSWORD}

# Read operations use replicas (configure in services)
# HikariCP connection pooling
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.idle-timeout=600000

# Replica lag tolerance
spring.jpa.properties.hibernate.jdbc.batch_size=20
spring.jpa.properties.hibernate.order_inserts=true
spring.jpa.properties.hibernate.order_updates=true
```

### Step 4: Implement Read Replica Logic

Create a custom repository interceptor:

```java
@Configuration
public class ReadWriteSplitConfig {
    
    @Bean
    public RoutingDataSource routingDataSource(
        @Value("${database.writer.url}") String writerUrl,
        @Value("${database.reader.url}") String readerUrl
    ) {
        DataSourceRouter router = new DataSourceRouter();
        router.setTargetDataSources(Map.of(
            "writer", createDataSource(writerUrl),
            "reader", createDataSource(readerUrl)
        ));
        return router;
    }
    
    private DataSource createDataSource(String url) {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(url);
        ds.setMaximumPoolSize(10);
        return ds;
    }
}

// In service classes:
@Transactional(readOnly = true)  // Routes to replica
public List<Portfolio> getAllPortfolios() {
    return portfolioRepository.findAll();
}

@Transactional(readOnly = false)  // Routes to primary
public Portfolio savePortfolio(Portfolio portfolio) {
    return portfolioRepository.save(portfolio);
}
```

## Phase 3: Caching Layer

### Step 1: Add Redis Cache

Update `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
<dependency>
    <groupId>redis.clients</groupId>
    <artifactId>jedis</artifactId>
</dependency>
```

### Step 2: Configure Redis

```properties
# application.properties
spring.redis.host=${REDIS_HOST}
spring.redis.port=${REDIS_PORT}
spring.redis.password=${REDIS_PASSWORD}
spring.cache.type=redis
spring.cache.redis.time-to-live=600000
```

### Step 3: Cache Annotations

```java
@Service
public class PortfolioService {
    
    @Cacheable(value = "portfolios", key = "#clientId")
    public Portfolio getPortfolio(Long clientId) {
        return portfolioRepository.findByClientId(clientId);
    }
    
    @CacheEvict(value = "portfolios", key = "#portfolio.clientId")
    public void updatePortfolio(Portfolio portfolio) {
        portfolioRepository.save(portfolio);
    }
}
```

## Phase 4: Load Testing

### Run Load Tests

```bash
# Using Apache JMeter
jmeter -n -t tests/load-test.jmx -l results.jtl -j logs.txt

# Using k6
k6 run tests/load-test.js
```

### Load Test Script (k6):

```javascript
import http from 'k6/http';
import { check } from 'k6';

export let options = {
    stages: [
        { duration: '30s', target: 50 },   // Ramp-up
        { duration: '2m', target: 100 },   // Stay at 100 users
        { duration: '30s', target: 0 },    // Ramp-down
    ],
};

export default function () {
    const token = 'your-jwt-token';
    
    // Test portfolio endpoint
    let res = http.get(
        'https://wealth-mgmt-backend.onrender.com/api/portfolios',
        { headers: { Authorization: `Bearer ${token}` } }
    );
    
    check(res, {
        'status is 200': (r) => r.status === 200,
        'response time < 500ms': (r) => r.timings.duration < 500,
    });
}
```

### Monitor Metrics

```bash
# During load test
# Monitor in Render Dashboard:
# - CPU Usage
# - Memory Usage
# - Request Rate
# - Error Rate
# - Database Connections
```

## Performance Targets

| Metric | Target | Current |
|--------|--------|---------|
| API Latency (p99) | <500ms | ~100ms |
| Database Query Time | <100ms | ~50ms |
| Cache Hit Rate | >80% | N/A |
| Throughput | 100+ req/s | ~50 req/s |
| Error Rate | <0.1% | <0.01% |

## Kubernetes Deployment (Optional)

### Deploy to AKS (Azure Kubernetes Service)

```bash
# Create namespace
kubectl create namespace wealth-management

# Create secrets
kubectl create secret generic wealth-secrets \
  --from-literal=jwt-secret=$JWT_SECRET \
  --from-literal=db-url=$DATABASE_URL \
  -n wealth-management

# Deploy backend
kubectl apply -f k8s/backend-deployment.yaml -n wealth-management

# Deploy frontend
kubectl apply -f k8s/frontend-deployment.yaml -n wealth-management

# Check rollout
kubectl rollout status deployment/backend -n wealth-management
```

### K8s Deployment YAML

```yaml
# k8s/backend-deployment.yaml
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
        image: wealth-mgmt-backend:latest
        ports:
        - containerPort: 8080
        env:
        - name: DATABASE_URL
          valueFrom:
            secretKeyRef:
              name: wealth-secrets
              key: db-url
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: wealth-secrets
              key: jwt-secret
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8080
          initialDelaySeconds: 10
          periodSeconds: 5
---
apiVersion: v1
kind: Service
metadata:
  name: wealth-backend
spec:
  type: LoadBalancer
  selector:
    app: wealth-backend
  ports:
  - protocol: TCP
    port: 80
    targetPort: 8080
```

## Monitoring & Alerts

### CloudWatch / Prometheus Metrics

```bash
# CPU Usage
avg(rate(container_cpu_usage_seconds_total[5m]))

# Memory Usage
container_memory_usage_bytes

# Request Rate
rate(http_requests_total[1m])

# Error Rate
rate(http_requests_total{status=~"5.."}[1m])

# Database Connection Pool
hikaricp_connections_active
```

### Alerting Rules

```yaml
# prometheus-rules.yaml
groups:
- name: wealth-alerts
  rules:
  - alert: HighErrorRate
    expr: rate(http_requests_total{status=~"5.."}[5m]) > 0.01
    for: 5m
    annotations:
      summary: "High error rate detected"
      
  - alert: HighLatency
    expr: histogram_quantile(0.99, http_request_duration_seconds) > 1
    for: 10m
    annotations:
      summary: "High latency p99 > 1s"
```

## Scaling Checklist

### Phase 1: Multi-Instance Backend
- [ ] Create 3+ backend instances on Render
- [ ] Verify load distribution
- [ ] Test auto-scaling behavior
- [ ] Monitor health checks

### Phase 2: Database Optimization
- [ ] Set up read replicas
- [ ] Configure read/write separation
- [ ] Monitor replica lag
- [ ] Set up automated backups

### Phase 3: Caching
- [ ] Add Redis cache layer
- [ ] Cache hot queries
- [ ] Monitor cache hit rates
- [ ] Tune TTL values

### Phase 4: Load Testing
- [ ] Run baseline tests (single instance)
- [ ] Run tests with multi-instance setup
- [ ] Measure improvement
- [ ] Identify bottlenecks

### Phase 5: Monitoring
- [ ] Set up Prometheus/CloudWatch
- [ ] Create alerts for key metrics
- [ ] Set up distributed tracing
- [ ] Monitor SLIs/SLOs

## Cost Analysis

| Component | Single Instance | 3 Instances | With Replicas |
|-----------|-----------------|-------------|---------------|
| Backend | $7/mo | $21/mo | $21/mo |
| Database | $15/mo | $15/mo | $45/mo |
| Cache (Redis) | $0 | $0 | $5/mo |
| **Total** | **$22/mo** | **$36/mo** | **$71/mo** |

## Support & Resources

- Render Scaling: https://render.com/docs/databases
- PostgreSQL Replication: https://www.postgresql.org/docs/current/warm-standby.html
- Kubernetes: https://kubernetes.io/docs/concepts/
- Load Testing: https://k6.io/docs/

---

**Next Steps**:
1. Start with Phase 1 (multi-instance backend)
2. Run load tests to establish baseline
3. Add database replicas (Phase 2)
4. Monitor metrics and scale as needed
