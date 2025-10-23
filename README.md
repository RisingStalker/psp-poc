# 🧾 Exirom – PSP POC (Payment Gateway Proof of Concept)

This repository contains the **Senior Backend Engineer Assignment** completed for **Exirom**.

It implements a simplified **Payment Service Platform (PSP)** that accepts payment requests, routes them to mock acquirers based on **BIN digit rules**, simulates approval/denial decisions, and stores transaction data **in memory**.

Developed with **Kotlin + Spring Boot WebFlux**, it demonstrates clean architecture, modular design, and non-blocking request handling.

---

## 🚀 Project Overview

The goal of this task is to design a **lightweight yet extensible PSP** demonstrating the key aspects of enterprise payment systems:

- Secure request validation (Luhn algorithm)
- Smart routing to PSPs
- Transaction lifecycle management
- Resilient architecture and clear coding practices

---

## 🧠 Architecture
Client\
│\
└─► POST /api/v1/payments/authorize\
│\
▼\
PaymentController\
│\
▼\
PaymentService\
├── RoutingService → Decides Acquirer A / B\
├── AcquirerRegistry → Manages connectors\
├── AcquirerA / AcquirerB→ Mock PSPs\
└── TxStore → In-memory data store

| Layer | Purpose |
|-------|----------|
| **Controller** | Handles REST requests and validation |
| **Service** | Coordinates routing, calling acquirers, and updating status |
| **RoutingService** | Implements BIN digit-sum rule |
| **Acquirer** | Strategy interface; new PSPs plug in easily |
| **TxStore** | Keeps transactions in memory (mock DB) |

---

## 🧩 Implementation Summary

### ✅ Requirements vs Implementation

| # | Requirement | Implementation |
|---|--------------|----------------|
| **1** | API for Payment Processing | `POST /api/v1/payments/authorize` validates input and creates pending transaction |
| **2** | Acquirer Routing | Routing by BIN (sum of digits) → even = Acquirer A, odd = Acquirer B |
| **3** | Mock Acquirer Communication | Mock services approve if card last digit is even, deny if odd |
| **4** | Mock Data Storage | `TxStore` uses `ConcurrentHashMap` to store transactionId, masked card, merchantId, amount, currency, status, and acquirer |
| **5** | Documentation & Code Quality | Modular packages, comments, this README |
| ⭐ | Bonus | Dockerfile + Gradle build ready |

---

## ⚙️ Tech Stack

| Component | Technology |
|------------|-------------|
| Language | Kotlin 1.9 |
| Framework | Spring Boot 3.3 + WebFlux |
| Concurrency | Kotlin coroutines |
| Build | Gradle (Kotlin DSL) |
| Storage | In-memory `ConcurrentHashMap` |
| Tests | JUnit 5 |
| Container | Docker (optional) |

---

## 💡 Key Design Decisions

### 1️⃣ Routing Rule
Sum the first six digits (BIN).  
If the sum is **even → Acquirer A**, **odd → Acquirer B**.

```kotlin
fun route(bin: String): String {
    val sum = bin.map { it.digitToInt() }.sum()
    return if (sum % 2 == 0) "ACQUIRER_A" else "ACQUIRER_B"
}
```

### 2️⃣ Mock Acquirers
Each mock acquirer decides approval or denial using the last digit of the card:

```kotlin
override suspend fun authorize(req: PaymentRequest): Boolean =
    Luhn.lastDigit(req.cardNumber) % 2 == 0
```
Even last digit → Approved
Odd last digit → Denied

### 3️⃣ In-Memory Data Store (Assignment Req #4)
```kotlin
data class TxRecord(
    val transactionId: String,
    val merchantId: String,
    val maskedCard: String,
    val amount: Long,
    val currency: String,
    val status: String,
    val acquirer: String?,
    val createdAt: Instant
)
```
Transactions are stored in a thread-safe ```ConcurrentHashMap```.

In production, this would move to **PostgreSQL** + **Redis**.

### 4️⃣ Extensible Architecture
New acquirers can be added by implementing the ```Acquirer``` interface:
```kotlin
interface Acquirer {
    val id: String
    suspend fun authorize(req: PaymentRequest): Boolean
}

```
### 5️⃣ Non-Blocking Precessing
The controller method is a ```suspend fun```, so each request runs asynchronously on the Reactor event loop, letting one instance handle hundreds of concurrent transactions efficiently.
```kotlin
interface Acquirer {
    val id: String
    suspend fun authorize(req: PaymentRequest): Boolean
}
```
---

## 🧪 How to Run & Test

### ▶️ Run Locally
```bash
./gradlew bootRun
```

### ▶️ Run in Docker
```bash
./gradlew build
docker build -t exirom-psp-poc:latest .
docker run -p 8080:8080 exirom-psp-poc:latest
```
---

## 🔍 Testing the API

###Endpoint
```POST /api/v1/payments/authorize```

###Request body
```json
{
  "merchantId": "m-001",
  "amount": 1299,
  "currency": "EUR",
  "cardNumber": "4111111111111111",
  "expiry": "12/28",
  "cvv": "123",
  "idempotencyKey": "k1"
}
```

###🧪 Example 1 (PowerShell)
```shell
Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/v1/payments/authorize `
  -ContentType "application/json" `
  -Body '{"merchantId":"m-001","amount":1299,"currency":"EUR","cardNumber":"4111111111111111","expiry":"12/28","cvv":"123","idempotencyKey":"k1"}'

```

###🧪 Example 2 (cURL)
```shell
curl -X POST http://localhost:8080/api/v1/payments/authorize \
 -H "Content-Type: application/json" \
 -d '{
   "merchantId": "m-001",
   "amount": 1299,
   "currency": "EUR",
   "cardNumber": "4111111111111112",
   "expiry": "12/28",
   "cvv": "123",
   "idempotencyKey": "k2"
 }'
```

###✅ Expected Responses
Card: ```4111111111111111``` → BIN sum even → Acquirer A → last digit odd → ❌ Denied
```json
{
  "transactionId": "d65e321b-2f8a-49af-91be-3e37e7683d22",
  "status": "Denied",
  "acquirer": "ACQUIRER_A",
  "message": "Processed"
}
```

Card: ```4111111111111112``` → BIN sum even → Acquirer A → last digit even → ✅ Approved
```json
{
  "transactionId": "dbb41ea1-6721-45f3-b6d0-3a9a1b65c5e8",
  "status": "Approved",
  "acquirer": "ACQUIRER_A",
  "message": "Processed"
}
```

###📦 Example Transaction Record
Example of data held in memory:

```scss
TxRecord(
    transactionId=8d3a1af6-14cc-4e8b-b763-b92ff9f3d7a2,
    merchantId=m-001,
    maskedCard=411111******1111,
    amount=1299,
    currency=EUR,
    status=Approved,
    acquirer=ACQUIRER_A,
    createdAt=2025-10-22T23:48:16.239Z
)
```

###🔐 Security Notes (Real-World Perspective)
Although the assignment doesn’t require security, I designed it with scalability and compliance in mind:
Card storage: No real PANs persisted; only masked versions kept.

- Encryption (prod): AES-256-GCM with keys managed via KMS or HSM.
- Transport: HTTPS / mTLS between services.
- Idempotency: Built-in support to prevent duplicate charges.
- Logging: Correlation IDs; no sensitive data logged.
---

##🧩 Future Enhancements
| Area                   | Description                                            |
| ---------------------- | ------------------------------------------------------ |
| **Persistence**        | Replace in-memory store with PostgreSQL + Redis        |
| **Asynchronous Flows** | Integrate Kafka for settlement, refunds, notifications |
| **Rules Engine**       | Dynamic routing logic from DB or config service        |
| **Observability**      | Add OpenTelemetry tracing                              |
| **Testing**            | Add integration tests with WebTestClient               |
---

##🧭 Key Takeaways
- Implemented after a technical discussion with Exirom’s CEO.
- Demonstrates system design thinking, not just coding.
- Showcases ability to balance simplicity and extensibility.
- All requirements fully implemented and testable locally.
---

##🧰 Useful Commands
| Action               | Command                                  |
| -------------------- | ---------------------------------------- |
| Run app              | `./gradlew bootRun`                      |
| Run tests            | `./gradlew test`                         |
| Build JAR            | `./gradlew build`                        |
| Build Docker image   | `docker build -t exirom-psp-poc .`       |
| Run Docker container | `docker run -p 8080:8080 exirom-psp-poc` |
---

##👨‍💻 Author
**Kim Aloshyn** \
Backend Engineer – Java / Kotlin / Spring Boot / Microservices \
📧 kim.aloshyn.dev@gmail.com \
📍 Kraków, Poland
---

##🏁 Summary
This project fulfills all parts of the **Exirom Senior Backend Engineer assignment**:

✅ Functional PSP flow (validation, routing, acquirer decision, storage) \
✅ Extensible, reactive, clean Kotlin code \
✅ Clear documentation and real test examples

It represents my approach to building **secure**, **scalable**, **and production-ready backend services** in a concise and maintainable way.
---