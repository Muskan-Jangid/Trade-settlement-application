# Trade Settlement Platform

A production-grade microservice built with **Java 21 · Spring Boot 3 · Docker · Kubernetes**.

---

## Architecture

```
POST /api/trades             → TradeController → SettlementService → TradeRepository
POST /api/trades/{id}/settle → TradeController → SettlementService → AccountRepository (locked)
                                                                   → TradeRepository
GET  /api/trades             → TradeController → SettlementService → TradeRepository
GET  /api/trades/{id}        → TradeController → SettlementService → TradeRepository
GET  /actuator/health        → Spring Actuator (liveness + readiness)
```

---

## Quick Start

### 1 — Run locally
```bash
./mvnw spring-boot:run
```

### 2 — Build & run with Docker
```bash
docker build -t trade-settlement:1.0.0 .
docker run -p 8080:8080 trade-settlement:1.0.0
```

### 3 — Deploy to Kubernetes
```bash
kubectl apply -f k8s/k8s-deployment.yaml
kubectl rollout status deployment/trade-settlement
```

---

## API Reference

### Create a BUY trade
```bash
curl -s -X POST http://localhost:8080/api/trades \
  -H "Content-Type: application/json" \
  -d '{
    "symbol":    "AAPL",
    "quantity":  10,
    "price":     182.50,
    "side":      "BUY",
    "accountId": "ACC-001"
  }' | jq
```

**Response (201 Created)**
```json
{
  "id": 1,
  "symbol": "AAPL",
  "quantity": 10,
  "price": 182.5000,
  "notionalValue": 1825.0000,
  "side": "BUY",
  "status": "PENDING",
  "accountId": "ACC-001"
}
```

---

### Settle a trade
```bash
curl -s -X POST http://localhost:8080/api/trades/1/settle | jq
```

**Response (200 OK — sufficient funds)**
```json
{
  "id": 1,
  "status": "SETTLED",
  ...
}
```

**Response (422 Unprocessable — insufficient funds)**
```json
{
  "error":   "INSUFFICIENT_FUNDS",
  "message": "Account ACC-001 has insufficient funds: required 999999.0000, available 100000.0000"
}
```

---

### Get all trades
```bash
curl -s http://localhost:8080/api/trades | jq
```

---

### H2 Console (dev)
```
http://localhost:8080/h2-console
JDBC URL:  jdbc:h2:mem:settlementdb
User:      sa
Password:  (empty)
```

---

## Settlement Logic

```
Trade arrives (PENDING)
    │
    ├─ Side == BUY?
    │      ├─ balance ≥ notional  → debit account  → status = SETTLED
    │      └─ balance < notional  → status = FAILED → HTTP 422
    │
    └─ Side == SELL?
           └─ credit account → status = SETTLED
```

`@Transactional` wraps the entire settle flow. If any exception is thrown the DB rolls back automatically — the trade status and account balance either both update or neither does.

The `AccountRepository.findByAccountId()` uses `@Lock(PESSIMISTIC_WRITE)` so concurrent settlement attempts on the same account are serialised at the DB level.

---

## Project Structure

```
trade-settlement/
├── src/main/java/com/fintech/settlement/
│   ├── TradeSettlementApplication.java    # Entry point
│   ├── entity/
│   │   ├── Trade.java                     # Trade + enums (TradeSide, TradeStatus)
│   │   └── Account.java                   # Account with debit/credit helpers
│   ├── repository/
│   │   ├── TradeRepository.java
│   │   └── AccountRepository.java         # Pessimistic write lock
│   ├── service/
│   │   └── SettlementService.java         # Core business logic (@Transactional)
│   ├── controller/
│   │   └── TradeController.java           # REST endpoints
│   ├── dto/
│   │   └── Dtos.java                      # Request / Response / Error POJOs
│   └── exception/
│       ├── TradeNotFoundException.java
│       ├── InsufficientFundsException.java
│       └── GlobalExceptionHandler.java
├── src/main/resources/
│   ├── application.yml                    # H2 + Actuator config
│   └── data.sql                           # Seed accounts
├── Dockerfile                             # Multi-stage build
└── k8s/
    └── k8s-deployment.yaml                # Deployment + NodePort Service
```

---

## Seed Data

Two accounts are pre-loaded:

| accountId | balance    | currency |
|-----------|------------|----------|
| ACC-001   | 100,000.00 | USD      |
| ACC-002   |  25,000.00 | GBP      |
