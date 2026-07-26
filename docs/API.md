# API Documentation

## Base URL

- **Development**: `http://localhost:8080/api`
- **Production**: `https://wealth-mgmt-poc.onrender.com/api`

## Authentication

All API endpoints require JWT authentication via Authorization header:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

## Client Service Endpoints

### Create Client
```http
POST /clients
Content-Type: application/json
Authorization: Bearer <token>

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "phoneNumber": "+1234567890",
  "dateOfBirth": "1985-05-15",
  "riskProfile": "MODERATE"
}

Response: 201 Created
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "createdAt": "2024-07-26T14:00:00Z"
}
```

### List Clients
```http
GET /clients
Authorization: Bearer <token>

Response: 200 OK
{
  "content": [
    {"id": 1, "firstName": "John", "lastName": "Doe", ...},
    {"id": 2, "firstName": "Jane", "lastName": "Smith", ...}
  ],
  "totalElements": 2,
  "totalPages": 1
}
```

### Get Client Details
```http
GET /clients/{clientId}
Authorization: Bearer <token>

Response: 200 OK
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "accountStatus": "ACTIVE",
  "riskProfile": "MODERATE",
  "portfolios": [1, 2],
  "goals": [1, 2, 3]
}
```

## Portfolio Service Endpoints

### Create Portfolio
```http
POST /portfolios
Content-Type: application/json
Authorization: Bearer <token>

{
  "clientId": 1,
  "name": "Balanced Growth Portfolio",
  "totalValue": 500000,
  "targetAllocation": {
    "EQUITY": 0.60,
    "FIXED_INCOME": 0.30,
    "CASH": 0.10
  }
}

Response: 201 Created
{
  "id": 1,
  "clientId": 1,
  "name": "Balanced Growth Portfolio",
  "totalValue": 500000.00
}
```

### Get Portfolio Performance
```http
GET /portfolios/{portfolioId}/performance
Authorization: Bearer <token>

Response: 200 OK
{
  "portfolioId": 1,
  "totalValue": 510225.50,
  "previousValue": 500000.00,
  "gainLoss": 10225.50,
  "gainLossPercentage": 2.0451,
  "totalCostBasis": 500000.00,
  "totalUnrealizedGain": 10225.50
}
```

### Add Holding
```http
POST /holdings
Content-Type: application/json
Authorization: Bearer <token>

{
  "portfolioId": 1,
  "symbol": "AAPL",
  "quantity": 100,
  "purchasePrice": 150.00,
  "assetClass": "EQUITY"
}

Response: 201 Created
{
  "id": 1,
  "portfolioId": 1,
  "symbol": "AAPL",
  "quantity": 100,
  "currentPrice": 182.50,
  "currentValue": 18250.00,
  "gainLoss": 3250.00,
  "gainLossPercentage": 21.67
}
```

### Get Portfolio Alerts
```http
GET /portfolios/{portfolioId}/rebalance-alerts
Authorization: Bearer <token>

Response: 200 OK
[
  {
    "id": 1,
    "portfolioId": 1,
    "assetClass": "EQUITY",
    "targetAllocationPct": 0.60,
    "currentAllocationPct": 0.68,
    "driftPct": 0.08,
    "severity": "MEDIUM",
    "status": "ACTIVE"
  }
]
```

## Advisor Service Endpoints

### Create Advisor
```http
POST /advisors
Content-Type: application/json
Authorization: Bearer <token>

{
  "email": "advisor@wealth.com",
  "firstName": "Sarah",
  "lastName": "Johnson",
  "licenseNumber": "ADV123456",
  "specialization": "Retirement Planning",
  "status": "ACTIVE"
}

Response: 201 Created
{
  "id": 1,
  "email": "advisor@wealth.com",
  "firstName": "Sarah",
  "lastName": "Johnson",
  "assetsUnderManagement": 0.00,
  "clientCount": 0
}
```

### Get Advisor Book of Business
```http
GET /advisors/{advisorId}/book-of-business
Authorization: Bearer <token>

Response: 200 OK
[
  {
    "id": 1,
    "advisorId": 1,
    "clientId": 1,
    "portfolioId": 1,
    "portfolioValue": 500000.00,
    "relationshipStatus": "ACTIVE",
    "riskProfile": "MODERATE"
  }
]
```

### Get Next Best Actions
```http
GET /next-best-actions/advisor/{advisorId}
Authorization: Bearer <token>

Response: 200 OK
[
  {
    "id": 1,
    "advisorId": 1,
    "clientId": 1,
    "portfolioId": 1,
    "actionType": "PORTFOLIO_DRIFT",
    "description": "AAPL position drifted 8% above target",
    "priority": "HIGH",
    "status": "PENDING",
    "targetDate": "2024-07-31"
  }
]
```

## Analytics Service Endpoints

### Record Portfolio Snapshot
```http
POST /analytics/portfolio
Content-Type: application/json
Authorization: Bearer <token>

{
  "portfolioId": 1,
  "clientId": 1,
  "portfolioValue": 510225.50,
  "totalCostBasis": 500000.00,
  "totalGainLoss": 10225.50,
  "gainLossPercentage": 2.0451,
  "topHoldings": "AAPL,MSFT,GOOGL",
  "assetAllocation": {"EQUITY": 0.68, "FIXED_INCOME": 0.28, "CASH": 0.04}
}

Response: 201 Created
{
  "id": 1,
  "portfolioId": 1,
  "snapshotDate": "2024-07-26"
}
```

### Get Performance Metrics
```http
GET /analytics/performance/{portfolioId}
Authorization: Bearer <token>

Response: 200 OK
{
  "portfolioId": 1,
  "clientId": 1,
  "period": "2024-07",
  "monthlyReturn": 2.15,
  "yearToDateReturn": 12.30,
  "oneYearReturn": 15.45,
  "threeYearReturn": 48.20,
  "volatility": 12.5,
  "sharpeRatio": 0.98,
  "benchmark": "S&P 500",
  "benchmarkReturn": 2.88
}
```

### Get Client Segments
```http
GET /analytics/segments
Authorization: Bearer <token>

Response: 200 OK
[
  {
    "id": 1,
    "segmentName": "High Net Worth",
    "description": "AUM > $1M",
    "minAUM": 1000000.00,
    "maxAUM": null,
    "clientCount": 25,
    "totalAUM": 45000000.00,
    "avgPortfolioValue": 1800000.00,
    "avgReturn": 4.2,
    "dominantRiskProfile": "MODERATE"
  }
]
```

## Error Responses

### 400 Bad Request
```json
{
  "error": "Bad Request",
  "message": "Invalid portfolio allocation: total must equal 1.0",
  "timestamp": "2024-07-26T14:00:00Z"
}
```

### 401 Unauthorized
```json
{
  "error": "Unauthorized",
  "message": "Invalid or expired JWT token",
  "timestamp": "2024-07-26T14:00:00Z"
}
```

### 403 Forbidden
```json
{
  "error": "Forbidden",
  "message": "You don't have permission to access this resource",
  "timestamp": "2024-07-26T14:00:00Z"
}
```

### 404 Not Found
```json
{
  "error": "Not Found",
  "message": "Portfolio with ID 999 not found",
  "timestamp": "2024-07-26T14:00:00Z"
}
```

### 500 Internal Server Error
```json
{
  "error": "Internal Server Error",
  "message": "An unexpected error occurred",
  "timestamp": "2024-07-26T14:00:00Z"
}
```

## Rate Limiting

API rate limits:
- 100 requests per minute (per user)
- 1000 requests per hour (per user)
- Bulk operations: 10 requests per minute

Rate limit headers:
```
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 95
X-RateLimit-Reset: 1627315200
```

## Pagination

List endpoints support pagination:

```http
GET /clients?page=0&size=20&sort=createdAt,desc
Authorization: Bearer <token>
```

Response includes:
```json
{
  "content": [...],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "totalElements": 150,
    "totalPages": 8
  }
}
```

## Status Codes

| Code | Description |
|------|-------------|
| 200 | OK |
| 201 | Created |
| 204 | No Content |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 409 | Conflict |
| 500 | Internal Server Error |
| 503 | Service Unavailable |

## Examples Using curl

### Login (Mock)
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password"}'
```

### List Portfolios
```bash
TOKEN="your-jwt-token"
curl http://localhost:8080/api/portfolios \
  -H "Authorization: Bearer $TOKEN"
```

### Create New Client
```bash
TOKEN="your-jwt-token"
curl -X POST http://localhost:8080/api/clients \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "firstName":"John",
    "lastName":"Doe",
    "email":"john@example.com",
    "riskProfile":"MODERATE"
  }'
```

## Webhooks

(Optional) Subscribe to portfolio alerts:

```http
POST /webhooks/subscribe
Content-Type: application/json
Authorization: Bearer <token>

{
  "event": "portfolio_drift_detected",
  "url": "https://yourapp.com/webhook/drift",
  "active": true
}
```

## SDK & Clients

Official clients available:
- **JavaScript/TypeScript**: [@wealth-mgmt/client](https://www.npmjs.com/package/@wealth-mgmt/client)
- **Python**: [wealth-mgmt-client](https://pypi.org/project/wealth-mgmt-client/)
- **Java**: [com.wealth.management:client-sdk](https://mvnrepository.com/artifact/com.wealth.management/client-sdk)

## Support

For API issues:
- Documentation: `/docs/API.md`
- GitHub Issues: https://github.com/yourrepo/issues
- Email: api-support@wealth-mgmt.com
