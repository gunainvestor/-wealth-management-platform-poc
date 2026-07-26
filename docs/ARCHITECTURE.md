# Wealth Management Platform - Architecture & Design

## System Overview

The Wealth Management Platform is a modern microservices-based application designed for managing investment portfolios, client relationships, and financial advisory services. Built with Spring Boot 3.3.4, the system provides a scalable, cloud-native solution optimized for deployment on Render's free tier.

## Architecture

### Microservices Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    React Frontend                       │
│                   (Port 3000)                           │
└─────────────────────┬───────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────┐
│              API Gateway                                │
│              (Port 8080)                                │
│   ┌─────────────────────────────────────────┐          │
│   │ JWT Auth │ Logging │ Rate Limiting     │          │
│   └─────────────────────────────────────────┘          │
└─┬──────────────┬──────────────┬──────────────┬──────────┘
  │              │              │              │
┌─▼──┐      ┌────▼───┐     ┌───▼───┐      ┌──▼────┐
│C   │      │Portfolio│     │Advisor│      │Analytics
│l   │      │Service  │     │Service│      │Service
│i   │      │(8082)   │     │(8083) │      │(8084)
│e   │      └─────────┘     └───────┘      └───────┘
│n   │
│t   │
│S   │
│e   │
│r   │
│v   │
│(   │
│8   │
│0   │
│8   │
│1   │
│)   │
└────┘

          ┌─────────────────────────────┐
          │   PostgreSQL Database       │
          │   (Port 5432)               │
          │ - Clients                   │
          │ - Portfolios & Holdings     │
          │ - Advisors & BOB            │
          │ - Analytics & Snapshots     │
          └─────────────────────────────┘
```

### Deployment Modes

**Development**: Microservices run on separate ports (8081-8084)

**Production (Render Free Tier)**: All services in single JAR (Monolith mode on port 8080)

## Core Services

### 1. Client Service (Port 8081)
**Responsibility**: Client and household management

**Key Entities**:
- Client: Personal details, account status, risk profile
- Goal: Financial objectives with target timelines
- Household: Family structure and relationships

**Key Endpoints**:
- `POST /api/clients` - Create new client
- `GET /api/clients/{id}` - Retrieve client details
- `GET /api/clients/{clientId}/goals` - List client goals
- `POST /api/clients/{clientId}/goals` - Create goal
- `GET /api/households` - List households

### 2. Portfolio Service (Port 8082)
**Responsibility**: Investment portfolio management and performance tracking

**Key Entities**:
- Portfolio: Collection of holdings for a client
- Holding: Individual stock/security position
- Fee: Advisory, fund, transaction fees
- RebalanceAlert: Drift detection and alerts

**Key Endpoints**:
- `POST /api/portfolios` - Create portfolio
- `GET /api/portfolios/{id}` - Get portfolio details
- `GET /api/portfolios/{id}/performance` - Performance metrics
- `GET /api/portfolios/{id}/rebalance-alerts` - Active alerts
- `POST /api/holdings` - Add holding to portfolio
- `POST /api/fees` - Add fees to portfolio

**Key Features**:
- Real-time price updates (Finnhub API integration)
- Automatic drift detection (±5% threshold)
- Fee aggregation and reporting
- Performance calculation (gain/loss, %)

### 3. Advisor Service (Port 8083)
**Responsibility**: Advisor management and relationship tracking

**Key Entities**:
- Advisor: Advisor profile and metrics
- BookOfBusiness: Client relationship details
- NextBestAction: Personalized action recommendations

**Key Endpoints**:
- `POST /api/advisors` - Register advisor
- `GET /api/advisors/{id}` - Advisor profile
- `GET /api/advisors/{id}/aum` - Assets under management
- `POST /api/book-of-business` - Add client to advisor
- `GET /api/next-best-actions/{advisorId}` - Action recommendations

**Key Features**:
- Automatic AUM aggregation
- At-risk client detection
- Priority-based action recommendations (CRITICAL → LOW)
- Client segmentation by risk profile

### 4. Analytics Service (Port 8084)
**Responsibility**: Portfolio analytics and performance tracking

**Key Entities**:
- PortfolioSnapshot: Historical portfolio state
- PerformanceMetrics: Monthly/annual returns and volatility
- ClientSegment: Aggregated client metrics

**Key Endpoints**:
- `POST /api/analytics/portfolio` - Record snapshot
- `GET /api/analytics/portfolio/{id}/latest` - Latest snapshot
- `POST /api/analytics/performance` - Record metrics
- `GET /api/analytics/performance/{id}` - Performance history
- `GET /api/analytics/segments` - Client segments

**Key Features**:
- Historical portfolio tracking
- Return calculations (monthly, YTD, 1Y, 3Y, 5Y)
- Volatility and Sharpe ratio calculation
- Benchmark comparison

## Data Model

### Database Schema

```
Clients ────┬──── ClientGoals
            └──── Households

Advisors ─── BookOfBusiness ─┬──── Portfolios ──┬──── Holdings
                              │                  ├──── Fees
                              │                  └──── RebalanceAlerts
                              │
                              └──── NextBestActions

Portfolios ──── PortfolioSnapshots
             ── PerformanceMetrics

ClientSegments (denormalized for analytics)
```

### Key Relationships

- 1 Client : N Portfolios
- 1 Portfolio : N Holdings, N Fees, N RebalanceAlerts
- 1 Advisor : N BookOfBusiness
- 1 BookOfBusiness : 1 Advisor, 1 Client, 1 Portfolio
- 1 Portfolio : N PortfolioSnapshots, N PerformanceMetrics

## Security Architecture

### Authentication & Authorization

**JWT Implementation**:
- Token generation on client login
- Token validation on API Gateway
- Token injection: `Authorization: Bearer <token>`
- Token expiration: 24 hours
- Secret: 256-bit minimum (stored in environment)

**Flow**:
```
1. Client submits credentials to /auth/login
2. Backend generates JWT with userId, username, role
3. Client stores token in localStorage
4. Client includes token in all API requests
5. API Gateway validates token
6. Gateway injects X-User-ID header
7. Services verify X-User-ID for authorization
```

### Encryption & Storage

- Passwords: Hashed with bcrypt
- Sensitive data: Encrypted at rest (PostgreSQL pgcrypto)
- API calls: HTTPS only
- Environment variables: Secrets manager (GitHub, Render)

## Technology Stack

### Backend
- **Framework**: Spring Boot 3.3.4
- **Cloud**: Spring Cloud 2023.0.0 (Gateway, Feign)
- **Language**: Java 17
- **Build**: Maven 3.9.7
- **Database**: PostgreSQL 15
- **Caching**: Spring Cache (simple provider)
- **Security**: JWT (jjwt 0.12.3), Spring Security
- **API Documentation**: Swagger/OpenAPI

### Frontend
- **Framework**: React 18
- **Language**: TypeScript
- **Build**: Vite
- **Styling**: Tailwind CSS
- **State Management**: Zustand
- **HTTP Client**: Axios
- **Charts**: Recharts
- **Routing**: React Router v6

### DevOps
- **Containerization**: Docker
- **Orchestration**: Docker Compose (local), Render (cloud)
- **CI/CD**: GitHub Actions
- **Repositories**: GitHub

## Deployment Architecture

### Local Development

```
docker-compose up -d

Services started:
- PostgreSQL: localhost:5432
- Backend Monolith: localhost:8080
- Frontend Dev: localhost:3000 (npm run dev)
```

### Cloud Deployment (Render)

```
┌─────────────────────────────────────────┐
│         Render Free Tier                │
│                                         │
│  ┌─────────────────────────────────┐  │
│  │  Backend Monolith               │  │
│  │  (Single Spring Boot JAR)       │  │
│  │  Port 8080                      │  │
│  │  - All services included        │  │
│  │  - External PostgreSQL          │  │
│  └─────────────────────────────────┘  │
│                                         │
│  ┌─────────────────────────────────┐  │
│  │  Frontend (Node.js Express)     │  │
│  │  Port 3000                      │  │
│  │  Static site serving            │  │
│  └─────────────────────────────────┘  │
│                                         │
│  ┌─────────────────────────────────┐  │
│  │  PostgreSQL Database            │  │
│  │  (Render PostgreSQL)            │  │
│  │  External service               │  │
│  └─────────────────────────────────┘  │
└─────────────────────────────────────────┘
```

### URLs

- **Backend**: `https://wealth-mgmt-poc-backend.onrender.com`
- **Frontend**: `https://wealth-mgmt-poc-frontend.onrender.com`

## Performance Characteristics

### Database
- **Query time**: <100ms typical
- **Indexes**: On foreign keys, frequently queried fields
- **Connection pooling**: HikariCP (20 connections default)
- **Read replicas**: Optional for analytics queries

### Caching
- **Strategy**: Simple in-memory (Spring Cache)
- **Cached items**:
  - Advisor lookups (30min TTL)
  - Portfolio snapshots (1 hour TTL)
  - Performance metrics (daily)
  - Market prices (updated every 5 min)

### API Response Times
- Simple queries: <50ms
- Complex aggregations: 100-500ms
- External API calls: 1-5 seconds (Finnhub)

## Scalability Considerations

### Horizontal Scaling

1. **Backend**: Deploy multiple instances behind load balancer
2. **Database**: Read replicas for analytics
3. **Frontend**: Static assets on CDN

### Vertical Scaling

1. Increase JVM heap for batch operations
2. Adjust connection pool size
3. Optimize query indexes

## Testing Strategy

### Unit Tests
- Service layer: 47+ tests
- DTO validation: 20+ tests
- Enum coverage: 100%

### Integration Tests
- API endpoint testing with MockMvc
- Database transaction rollback
- Feign client mocking

### End-to-End Tests
- Playwright for frontend flows
- Full stack API tests
- Deployment verification

## Monitoring & Logging

### Actuator Endpoints
- `/actuator/health` - Service health status
- `/actuator/metrics` - Performance metrics
- `/actuator/info` - Application info

### Logging Levels
- `WARN`: Production events
- `INFO`: Business logic flows
- `DEBUG`: Detailed tracing (dev only)

### Metrics
- Request count & duration
- Error rates
- Database connection pool
- JVM memory usage

## Future Enhancements

1. **API Versioning**: v1, v2 endpoints
2. **Event Streaming**: Kafka for real-time updates
3. **Machine Learning**: Portfolio recommendations
4. **Mobile App**: React Native
5. **Advanced Analytics**: Elastic + Kibana
6. **Multi-currency**: Forex integration
7. **Tax Optimization**: Tax-loss harvesting engine
