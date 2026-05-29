# LibraFlow

**Event-driven microservices systém pro správu knihovny**  
Semestrální projekt NSS (B231), ČVUT FEL · 3-členný tým

---

## Obsah

1. [Jak projekt buildím a spustím](#1-jak-projekt-buildím-a-spustím)
2. [Endpointy pro ověření zadání](#2-endpointy-pro-ověření-zadání)
    - [Cache – GET endpoint (aktivní i pasivní)](#21-cache--get-endpoint-aktivní-i-pasivní)
    - [Kafka – producer a consumer](#22-kafka--producer-a-consumer)
    - [Security – kde a jak](#23-security--kde-a-jak)
    - [Elasticsearch – kde a jak](#24-elasticsearch--kde-a-jak)
    - [Interceptor – kde a jak](#25-interceptor--kde-a-jak)
3. [Implementované Use Cases (4+)](#3-implementované-use-cases)
4. [Design patterns – kde je najít](#4-design-patterns--kde-je-najít)
5. [Co není implementováno](#5-co-není-implementováno)
6. [Architektura](#6-architektura)
7. [Demo scénáře (curl – end-to-end)](#7-demo-scénáře-curl--end-to-end)
8. [Struktura repozitáře](#8-struktura-repozitáře)
9. [Tým a commity](#9-tým-a-commity)

---

## 1. Jak projekt buildím a spustím

### Prerekvizity

- Java 21, Maven 3.9+, Docker + Docker Compose, (volitelně `jq`)

### Varianta A – Docker Compose (doporučeno, vše jedním příkazem)

```bash
cd docker
docker compose up --build
```

První build ~5 minut. Ověření:

```bash
curl http://localhost:8080/actuator/health
```

### Varianta B – Lokální development (infrastruktura v Dockeru, služby nativně)

```bash
# 1) Spustit infrastrukturu
cd docker
docker compose up -d postgres-users postgres-catalog postgres-orders kafka zookeeper elasticsearch

# 2) Build celého projektu
cd ..
mvn clean install -DskipTests

# 3) Každou službu v samostatném terminálu
mvn -pl libraflow-user-service        spring-boot:run
mvn -pl libraflow-catalog-service     spring-boot:run
mvn -pl libraflow-order-service       spring-boot:run
mvn -pl libraflow-notification-service spring-boot:run
mvn -pl libraflow-auth-server         spring-boot:run
mvn -pl libraflow-api-gateway         spring-boot:run
```

### Dev profil (H2 in-memory, bez Kafky/ES – rychlá inspekce jedné služby)

```bash
mvn -pl libraflow-catalog-service spring-boot:run -Dspring-boot.run.profiles=dev
```

### Seed data po startu

| Účet | Heslo | Role |
|---|---|---|
| `admin` | `admin123` | `ROLE_ADMIN` |
| `member` | `member123` | `ROLE_MEMBER` |

Katalog: 10+ knih s autory (žánry EDUCATIONAL, FICTION, SCIENCE, …).

---

## 2. Endpointy pro ověření zadání

### 2.1 Cache – GET endpoint (aktivní i pasivní)

Implementace: **Hazelcast embedded cache** v `libraflow-catalog-service`, vzor **Cache-Aside**.

| Endpoint | Chování cache |
|---|---|
| `GET /api/v1/books/{id}` | **Pasivní (lazy)** – při prvním volání načte z PostgreSQL a uloží do Hazelcast cache. Při dalším volání vrátí přímo z cache bez DB dotazu. |
| `GET /api/v1/books/search?q=` | **Pasivní (lazy)** – výsledky ES dotazu se cachují dle klíče `search:{q}`. |
| `PUT /api/v1/books/{id}` | `@CacheEvict` – invaliduje cache pro danou knihu po update. |
| `DELETE /api/v1/books/{id}` | `@CacheEvict` – invaliduje cache po smazání. |

**Kde v kódu:**
- `libraflow-catalog-service/src/main/java/.../catalog/cache/CacheConfig.java` – konfigurace Hazelcast map
- `libraflow-catalog-service/src/main/java/.../catalog/service/BookService.java` – anotace `@Cacheable("books")`, `@CacheEvict`

**Ověření cache curl:**
```bash
# 1. volání – načte z DB, uloží do cache
curl http://localhost:8080/api/v1/books/1

# 2. volání – vrátí z cache (v logu CatalogService neuvidíš SQL SELECT)
curl http://localhost:8080/api/v1/books/1
```

---

### 2.2 Kafka – producer a consumer

Projekt používá **4 Kafka topics**. Níže jsou endpointy, které spouštějí producery, a třídy consumerů.

#### Kafka Producer – jak spustit

| Endpoint | Spuštěný event (topic) | Třída producera |
|---|---|---|
| `POST /api/v1/orders` | `BookBorrowRequested` → topic `orders` | `OrderEventPublisher.publishBookBorrowRequested()` |
| `PATCH /api/v1/orders/{id}/return` | `BookReturned` → topic `orders` | `OrderEventPublisher.publishBookReturned()` |
| `POST /api/v1/users/register` | `UserRegistered` → topic `users` | `UserEventPublisher.publishUserRegistered()` |
| Po Saga flow OrderService | `OrderApproved` / `OrderRejected` → topic `notifications` | `OrderEventPublisher` |

**Kde v kódu (producers):**
- `libraflow-order-service/src/main/java/.../order/kafka/OrderEventPublisher.java`
- `libraflow-user-service/src/main/java/.../user/kafka/UserEventPublisher.java`
- `libraflow-catalog-service/src/main/java/.../catalog/kafka/CatalogEventPublisher.java` (CopiesDecremented, BookUnavailable)

#### Kafka Consumer – kde najít

| Třída | Topic | Co zpracovává |
|---|---|---|
| `CatalogKafkaConsumer.java` | `orders` | `BookBorrowRequested` → dekrementuje kopie, publikuje `CopiesDecremented` / `BookUnavailable` |
| `CatalogKafkaConsumer.java` | `orders` | `BookReturned` → inkrementuje kopie |
| `OrderKafkaConsumer.java` | `catalog` | `CopiesDecremented` → nastaví Order.status = APPROVED |
| `OrderKafkaConsumer.java` | `catalog` | `BookUnavailable` → nastaví Order.status = REJECTED |
| `NotificationKafkaConsumer.java` | `notifications` | `OrderApproved` / `OrderRejected` → mock e-mail do logu |
| `NotificationKafkaConsumer.java` | `users` | `UserRegistered` → uvítací mock e-mail |

**Kde v kódu (consumers):**
- `libraflow-catalog-service/src/main/java/.../catalog/kafka/CatalogKafkaConsumer.java`
- `libraflow-order-service/src/main/java/.../order/kafka/OrderKafkaConsumer.java`
- `libraflow-notification-service/src/main/java/.../notification/kafka/NotificationKafkaConsumer.java`

**Ověření Kafka curl (spustí celý Saga flow):**
```bash
# Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"member","password":"member123"}' | jq -r .accessToken)

# POST /orders → spustí BookBorrowRequested event do Kafky
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"bookId": 1, "borrowDays": 14}'
```

Výstup v logu (3 různé služby):
```
# OrderService:
Publishing BookBorrowRequested event for bookId=1, orderId=1

# CatalogService:
[KAFKA] Received BookBorrowRequested bookId=1
Decremented copies for book id=1, publishing CopiesDecremented

# OrderService:
[KAFKA] Received CopiesDecremented for orderId=1 → APPROVED

# NotificationService:
[MOCK EMAIL] To: member@libraflow.cz Subject: Book Borrow Approved
```

---

### 2.3 Security – kde a jak

**Architektura bezpečnosti:**

```
Klient → API Gateway (JWT validace) → downstream služba (X-User-Id / X-User-Roles header)
```

| Co | Jak | Kde v kódu |
|---|---|---|
| Hesla | BCrypt hash | `UserService.register()` – `passwordEncoder.encode(...)` |
| Vydávání JWT | RS256, custom claims (`userId`, `username`, `roles`) | `libraflow-auth-server/.../auth/service/JwtTokenService.java` |
| JWKS endpoint | Veřejný endpoint s RS256 veřejným klíčem | `libraflow-auth-server/.../auth/rest/JwksController.java` → `GET /oauth2/jwks` |
| Validace JWT | Všechny resource servery validují přes JWK Set URI | `libraflow-*/src/main/resources/application.yml` – `spring.security.oauth2.resourceserver.jwt.jwk-set-uri` |
| Autorizace rolí | `ROLE_ADMIN` pro write ops v katalogu, `ROLE_MEMBER` pro výpůjčky | `libraflow-catalog-service/.../catalog/config/SecurityConfig.java` |
| Header propagation | API Gateway přidá `X-User-Id` a `X-User-Roles` headery | `libraflow-api-gateway/.../gateway/proxy/ReverseProxyController.java` |
| Circuit Breaker (Auth→User) | Resilience4j CB při volání UserService z AuthServeru | `libraflow-auth-server/.../auth/client/UserServiceClient.java` |

**Ověření security curl:**
```bash
# Bez tokenu → 401
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{"bookId":1,"borrowDays":7}'
# → 401 Unauthorized

# S MEMBER tokenem na admin endpoint → 403
curl -X DELETE http://localhost:8080/api/v1/books/1 \
  -H "Authorization: Bearer $TOKEN"
# → 403 Forbidden
```

---

### 2.4 Elasticsearch – kde a jak

Elasticsearch slouží jako **read side pro fulltext vyhledávání** (CQRS pattern).

| Co | Kde |
|---|---|
| ES index | `books` index, dokument `BookSearchDocument.java` |
| Synchronizace (write) | `BookService.create/update/delete()` → synchronně indexuje do ES přes `BookSearchRepository` |
| Vyhledávání (read) | `BookController.search()` → `BookSearchRepository.findByQuery(q)` |
| Circuit Breaker pro ES | `BookService.indexInElasticsearch()` obaleno Resilience4j – výpadek ES neshodí katalog |

**Kde v kódu:**
- `libraflow-catalog-service/src/main/java/.../catalog/search/BookSearchDocument.java` – ES dokument
- `libraflow-catalog-service/src/main/java/.../catalog/search/BookSearchRepository.java` – Spring Data ES repository
- `libraflow-catalog-service/src/main/java/.../catalog/service/BookService.java` – metody `indexInElasticsearch()`, `deleteFromElasticsearch()`

**Endpoint:**
```bash
# Fulltext hledání – nevyžaduje JWT, dotazuje Elasticsearch
curl "http://localhost:8080/api/v1/books/search?q=microservices"
curl "http://localhost:8080/api/v1/books/search?q=java"
curl "http://localhost:8080/api/v1/books/search?q=tolkien"
```

---

### 2.5 Interceptor – kde a jak

Implementace: `AuditInterceptor` v modulu `libraflow-common` – loguje **každý příchozí HTTP request** ve všech službách.

**Kde v kódu:**
- `libraflow-common/src/main/java/.../common/interceptor/AuditInterceptor.java` – samotný interceptor
- `libraflow-common/src/main/java/.../common/interceptor/AuditInterceptorConfig.java` – registrace přes `WebMvcConfigurer`
- Aktivován ve **všech 5 service modulech** (catalog, order, user, auth, notification)

**Co loguje (každý request):**
```
[AUDIT] POST /api/v1/orders | status=200 | userId=3 | duration=42ms | ip=172.18.0.1
[AUDIT] GET  /api/v1/books/search?q=java | status=200 | userId=anonymous | duration=18ms | ip=172.18.0.1
[AUDIT] DELETE /api/v1/books/5 | status=403 | userId=3 | duration=5ms | ip=172.18.0.1
```

Loguje: HTTP method, URI, response status, `userId` z JWT (nebo `anonymous`), doba zpracování v ms, remote IP.

---

## 3. Implementované Use Cases

> Celkem **5 UC implementováno** (3 členové × 2 UC = min. 6, UC-02 vynecháno – viz sekce 5).

| ID | Název | Kdo | Třída / endpoint |
|---|---|---|---|
| **UC-01** | Půjčení knihy (Saga choreography) | Č2 | `OrderService.createOrder()` → `POST /api/v1/orders` |
| **UC-03** | Vrácení knihy | Č2 | `OrderService.returnBook()` → `PATCH /api/v1/orders/{id}/return` |
| **UC-04** | Admin CRUD katalog (knihy + autoři) | Č1 | `BookService`, `AuthorService` → `POST/PUT/DELETE /api/v1/books` |
| **UC-05** | Registrace + login (JWT) | Č3 | `UserService.register()` → `POST /api/v1/users/register` |
| **UC-06** | Periodická upomínka 3 dny před termínem | Č2 | `DueDateReminderScheduler.sendDueDateReminders()` (cron `0 0 8 * * *`) |

### UC-01 – Tok půjčení knihy (happy path + failure path)

```
# Happy path
POST /api/v1/orders {"bookId":X,"borrowDays":14}
  → OrderService: Order{PENDING} → Kafka BookBorrowRequested
  → CatalogService: decrementCopies → Kafka CopiesDecremented
  → OrderService: Order{APPROVED} → Kafka OrderApproved
  → NotificationService: [MOCK EMAIL] Approved

# Failure path (kniha nedostupná)
  → CatalogService: availableCopies=0 → Kafka BookUnavailable
  → OrderService: Order{REJECTED} → Kafka OrderRejected
  → NotificationService: [MOCK EMAIL] Rejected

# Failure path (uživatel má 5 aktivních výpůjček)
  → OrderService: throws TooManyActiveOrdersException → 422

# Failure path (uživatel má po sobě jdoucí výpůjčku)
  → OrderService: throws OverdueOrderException → 422
```

---

## 4. Design patterns – kde je najít

> **Důležité:** patterny nejsou v balíčku `patterns`, jsou implementovány přirozeně tam, kde dávají smysl.

| Pattern | Kde v kódu | Třída |
|---|---|---|
| **Saga choreography** | Order ↔ Catalog přes Kafka, bez centrálního orchestrátoru | `OrderEventPublisher`, `CatalogKafkaConsumer`, `OrderKafkaConsumer` |
| **Database-per-Service** | 3 oddělené PostgreSQL DB v docker-compose | `docker/docker-compose.yml` – `postgres-users`, `postgres-catalog`, `postgres-orders` |
| **API Gateway** | Jediný vstupní bod, reverse proxy + JWT forward | `libraflow-api-gateway/.../gateway/proxy/ReverseProxyController.java` |
| **CQRS** | PostgreSQL = write side, Elasticsearch = read side | `BookService` (write) + `BookSearchRepository` (read) |
| **Cache-Aside** | Hazelcast – načti z DB, ulož do cache, evict při write | `BookService` – `@Cacheable("books")`, `@CacheEvict` |
| **Circuit Breaker** | Resilience4j – ES indexing + Auth→User volání | `BookService.indexInElasticsearch()`, `UserServiceClient` |
| **Pessimistic Locking** | `SELECT FOR UPDATE` při dekrementaci kopií knihy | `BookRepository.findByIdForUpdate()` (JPQL `@Lock`) |
| **Optimistic Locking** | `@Version` na Book entitě | `Book.java` – `@Version private Long version` |
| **HTTP Interceptor** | Audit log každého requestu (method, URI, status, userId, ms) | `AuditInterceptor.java` + `AuditInterceptorConfig.java` v `libraflow-common` |
| **Repository + DTO** | Oddělení persistence a prezentační vrstvy | `BookRepository`, `OrderRepository`, `BookDto`, `OrderDto` (všechny služby) |

---

## 5. Co není implementováno

| UC / Feature | Důvod |
|---|---|
| **UC-02 – Komentáře ke knihám** | Vynecháno z původního scope záměrně, architektura ho nepotřebuje |
| Deployment na Heroku/Railway | Není implementován (bonusové body) |
| Helm chart / Kubernetes manifesty | Není implementován (bonusové body) |
| Frontend | Mimo scope NSS |

---

## 6. Architektura

**Architekturní styl:** Event-driven Microservices + Saga choreography

```
┌──────────────────┐
│   API Gateway    │  :8080   ← klient posílá vše sem
│  + JWT Resource  │
└────────┬─────────┘
         │ (reverse proxy + JWT validace + X-User-Id propagace)
         ▼
┌────────────────────────────────────────────────────────────────┐
│  Auth Server  :9000    User Service :8081   Catalog :8082      │
│  (JWT issuer)          (PostgreSQL)         (PostgreSQL + ES   │
│                                              + Hazelcast)      │
│                                                                │
│  Order Service :8083   Notification :8084                      │
│  (PostgreSQL)          (mock e-mail)                           │
└────────────────────────────────────────────────────────────────┘
         │             ▲             │              ▲
         └─────────────┴─── Kafka ───┴──────────────┘
              (topics: orders, catalog, notifications, users)
```

### Moduly

| Modul | Port | Odpovědnost |
|---|---|---|
| `libraflow-common` | — | Sdílené DTOs, Kafka eventy, AuditInterceptor, exceptions |
| `libraflow-api-gateway` | 8080 | Reverse proxy, JWT validace, header forwarding |
| `libraflow-auth-server` | 9000 | JWT issuer (RS256), JWKS endpoint |
| `libraflow-user-service` | 8081 | Registrace, identity (UC-05) |
| `libraflow-catalog-service` | 8082 | CRUD katalog (UC-04), ES fulltext, Hazelcast cache |
| `libraflow-order-service` | 8083 | Výpůjčky (UC-01, UC-03), scheduler (UC-06) |
| `libraflow-notification-service` | 8084 | Mock e-mail notifikace (Kafka consumer) |

### Kafka topics

| Topic | Producer | Consumer | Eventy |
|---|---|---|---|
| `orders` | OrderService, UserService | CatalogService | `BookBorrowRequested`, `BookReturned` |
| `catalog` | CatalogService | OrderService | `CopiesDecremented`, `BookUnavailable`, `CopiesIncremented` |
| `notifications` | OrderService | NotificationService | `OrderApproved`, `OrderRejected`, `DueDateApproaching` |
| `users` | UserService | NotificationService | `UserRegistered` |

---

## 7. Demo scénáře (curl – end-to-end)

### Login a získání JWT

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"member","password":"member123"}' | jq -r .accessToken)

ADMIN_TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | jq -r .accessToken)
```

### Registrace (UC-05)

```bash
curl -X POST http://localhost:8080/api/v1/users/register \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","email":"alice@example.com","password":"alicepwd123","firstName":"Alice","lastName":"Wonderland"}'
```

### Fulltext hledání knih – Elasticsearch (UC-04)

```bash
curl "http://localhost:8080/api/v1/books/search?q=microservices"
curl "http://localhost:8080/api/v1/books/search?q=java"
```

### Detail knihy – Hazelcast cache

```bash
curl http://localhost:8080/api/v1/books/1   # 1. volání → DB + uloží do cache
curl http://localhost:8080/api/v1/books/1   # 2. volání → z cache (bez SQL v logu)
```

### Půjčení knihy – spustí Saga + Kafka (UC-01)

```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"bookId": 1, "borrowDays": 14}'
```

### Vrácení knihy (UC-03)

```bash
curl -X PATCH http://localhost:8080/api/v1/orders/1/return \
  -H "Authorization: Bearer $TOKEN"
```

### Admin – vytvoření knihy (UC-04)

```bash
curl -X POST http://localhost:8080/api/v1/books \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Effective Java","isbn":"9780134685991","totalCopies":3,"authorIds":[1],"genres":["EDUCATIONAL"]}'
```

### Výpis mých výpůjček

```bash
curl http://localhost:8080/api/v1/orders/my \
  -H "Authorization: Bearer $TOKEN"
```

---

## 8. Struktura repozitáře

```
libraflow/
├── pom.xml                              # Parent POM (packaging=pom)
├── README.md
├── docker/
│   ├── docker-compose.yml               # Celý stack: infra + služby
│   └── Dockerfile                       # Multi-stage build pro všechny služby
├── docs/
│   └── ROADMAP.md
├── libraflow-common/
│   └── src/main/java/.../common/
│       ├── dto/                         # Sdílené DTOs (BookDto, OrderDto, UserDto, …)
│       ├── events/                      # Kafka domain eventy (BookBorrowRequested, CopiesDecremented, …)
│       ├── exception/                   # LibraFlowException, BookNotFoundException, …
│       ├── interceptor/                 # ← AuditInterceptor + AuditInterceptorConfig
│       ├── kafka/                       # KafkaTopics konstanty
│       ├── model/                       # OrderStatus, Role, Genre enums
│       ├── rest/                        # GlobalExceptionHandler
│       └── security/                   # JwtClaimsUtils
├── libraflow-api-gateway/
│   └── .../gateway/
│       ├── proxy/ReverseProxyController.java   # ← Reverse proxy + JWT propagace
│       └── config/SecurityConfig.java          # ← JWT validace (JWK Set URI)
├── libraflow-auth-server/
│   └── .../auth/
│       ├── rest/AuthController.java            # POST /api/v1/auth/login
│       ├── rest/JwksController.java            # GET /oauth2/jwks
│       ├── service/JwtTokenService.java        # ← RS256 JWT issuer
│       └── client/UserServiceClient.java       # ← Circuit Breaker → UserService
├── libraflow-user-service/
│   └── .../user/
│       ├── service/UserService.java            # UC-05: register (BCrypt)
│       ├── kafka/UserEventPublisher.java        # ← Kafka producer (UserRegistered)
│       └── rest/UserController.java
├── libraflow-catalog-service/
│   └── .../catalog/
│       ├── service/BookService.java            # UC-04 + @Cacheable + ES index + Circuit Breaker
│       ├── service/AuthorService.java
│       ├── cache/CacheConfig.java              # ← Hazelcast konfigurace
│       ├── kafka/CatalogKafkaConsumer.java     # ← Kafka consumer (BookBorrowRequested → CopiesDecremented)
│       ├── kafka/CatalogEventPublisher.java    # ← Kafka producer (CopiesDecremented, BookUnavailable)
│       ├── search/BookSearchDocument.java      # ← Elasticsearch dokument
│       ├── search/BookSearchRepository.java    # ← Spring Data ES repository
│       └── rest/BookController.java            # GET /search → ES, POST/PUT/DELETE → admin only
├── libraflow-order-service/
│   └── .../order/
│       ├── service/OrderService.java           # UC-01 (createOrder), UC-03 (returnBook)
│       ├── scheduler/DueDateReminderScheduler.java  # ← UC-06 cron job
│       ├── kafka/OrderKafkaConsumer.java        # ← Kafka consumer (CopiesDecremented → APPROVED)
│       ├── kafka/OrderEventPublisher.java       # ← Kafka producer (BookBorrowRequested, OrderApproved)
│       └── rest/OrderController.java
└── libraflow-notification-service/
    └── .../notification/
        ├── kafka/NotificationKafkaConsumer.java # ← Kafka consumer (OrderApproved → mock email)
        └── service/IdempotencyTracker.java      # Idempotency pro Kafka eventy
```

---

## 9. Tým a commity

| Člen | Role | Moduly | Use Cases | Feature větve |
|---|---|---|---|---|
| Č1 | Catalog & Search Owner | `catalog-service` (BookService, ES, Hazelcast, Kafka Saga) | UC-04 | `feature/c1-*` |
| Č2 | Order & Saga Owner | `order-service`, `notification-service`, Scheduler | UC-01, UC-03, UC-06 | `feature/c2-*` |
| Č3 | Identity & Platform Owner | `user-service`, `auth-server`, `api-gateway`, Docker | UC-05 | `feature/c3-*` |

### Git workflow

- `main` – produkční větev (tagy `v1.0.0`)
- `develop` – integrační větev
- `feature/*` – krátkodobá větev per task, mergována přes MR do `develop`

**Konvence commitů:** `feat(catalog): ...`, `fix(order): ...`, `docs(readme): ...`

Scopy: `common`, `gateway`, `auth`, `user`, `catalog`, `order`, `notification`, `infra`, `docs`