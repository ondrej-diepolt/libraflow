# LibraFlow

**Event-driven microservices systém pro správu knihovny**  
Semestrální projekt NSS (B231), ČVUT FEL · 3-členný tým

Architektura, UML diagramy a kompletní analýza: viz [`docs/LibraFlow_Dokumentace.docx`](docs/LibraFlow_Dokumentace.docx).

---

## Obsah

1. [Jak projekt spustím](#1-jak-projekt-spustím)
2. [Endpointy pro ověření zadání](#2-endpointy-pro-ověření-zadání)
   - [Cache – GET endpoint (aktivní i pasivní)](#21-cache--get-endpoint-aktivní-i-pasivní)
   - [Kafka – producer a consumer](#22-kafka--producer-a-consumer)
   - [Security – kde a jak](#23-security--kde-a-jak)
   - [Elasticsearch – kde a jak](#24-elasticsearch--kde-a-jak)
   - [Interceptor – kde a jak](#25-interceptor--kde-a-jak)
3. [Implementované Use Cases](#3-implementované-use-cases)
4. [Design patterns – kde je najít](#4-design-patterns--kde-je-najít)
5. [Co není implementováno](#5-co-není-implementováno)
6. [Testování](#6-testování)

---

## 1. Jak projekt spustím

### Prerekvizity

- Java 21, Maven 3.9+, Docker + Docker Compose, (volitelně `jq`)

### Spuštění (Docker Compose)

```bash
cd docker
docker compose up --build
```

První build trvá **přes 5 minut** – stáhne závislosti, sestaví všech 6 služeb a nastartuje infrastrukturu (3× PostgreSQL, Kafka, Zookeeper, Elasticsearch). Služby naběhnou až po health-checku infrastruktury (`service_healthy` závislosti v compose).

Funkčnost ověř přes přiloženou Postman kolekci (viz [sekce 6](#6-testování)) – složka `0. PRE-CHECK` zkontroluje health všech služeb.

### Seed data po startu

| Účet | Heslo | Role |
|---|---|---|
| `admin` | `admin123` | `ROLE_ADMIN` |
| `member` | `member123` | `ROLE_MEMBER` |

Katalog: **8 knih** s autory (žánry `FICTION`, `SCIENCE_FICTION`, `FANTASY`, `EDUCATIONAL`, `DRAMA`).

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

Elasticsearch slouží jako **read side pro fulltext vyhledávání** (parciální **CQRS**).

> **Poznámka k návrhu (odklon od původní analýzy):** Původní analýza počítala s Elasticsearch jako primárním úložištěm katalogu. V implementaci jsme zvolili **PostgreSQL jako write/transakční úložiště + Elasticsearch jako read model** pro fulltext. Důvod: relační DB je praktičtější pro transakční vazby a konzistenci spojené s objednávkami (dekrementace kopií, optimistic/pessimistic locking). Jde tedy o **parciální CQRS** – oddělen je pouze read model (ES), synchronizovaný při write operacích.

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

**Jak ověřit za běhu** (po vyvolání libovolného requestu, např. z Postman kolekce):
```bash
# Audit logy jedné služby
docker compose logs -f libraflow-order-service | grep "\[AUDIT\]"

# Audit logy napříč všemi službami
docker compose logs -f | grep "\[AUDIT\]"
```

---

## 3. Implementované Use Cases

> Implementováno **5 Use Cases**. UC-02 (komentáře) vynecháno – viz [sekce 5](#5-co-není-implementováno).

| ID | Název | Třída / endpoint |
|---|---|---|
| **UC-01** | Půjčení knihy (Saga choreography) | `OrderService.createOrder()` → `POST /api/v1/orders` |
| **UC-03** | Vrácení knihy | `OrderService.returnBook()` → `PATCH /api/v1/orders/{id}/return` |
| **UC-04** | Admin CRUD katalog (knihy + autoři) | `BookService`, `AuthorService` → `POST/PUT/DELETE /api/v1/books` |
| **UC-05** | Registrace + login (JWT) | `UserService.register()` → `POST /api/v1/users/register` |
| **UC-06** | Periodická upomínka 3 dny před termínem | `DueDateReminderScheduler.sendDueDateReminders()` (cron `0 0 8 * * *`) |

---

## 4. Design patterns – kde je najít

| Pattern | Kde / jak | Třída |
|---|---|---|
| **Saga choreography** | Order ↔ Catalog přes Kafka, bez centrálního orchestrátoru | `OrderEventPublisher`, `CatalogKafkaConsumer`, `OrderKafkaConsumer` |
| **Database-per-Service** | 3 oddělené PostgreSQL DB v docker-compose | `docker/docker-compose.yml` – `postgres-users`, `postgres-catalog`, `postgres-orders` |
| **API Gateway** | Jediný vstupní bod, reverse proxy + JWT forward | `ReverseProxyController` |
| **CQRS (parciální)** | PostgreSQL = write side, Elasticsearch = read side (fulltext) | `BookService` (write) + `BookSearchRepository` (read) |
| **Cache-Aside** | Hazelcast – načti z DB, ulož do cache, evict při write | `BookService` – `@Cacheable("books")`, `@CacheEvict` |
| **Circuit Breaker** | Resilience4j – ES indexing + Auth→User volání | `BookService.indexInElasticsearch()`, `UserServiceClient` |
| **Optimistic + Pessimistic Locking** | `@Version` (optimistic) + `SELECT FOR UPDATE` (pessimistic) při dekrementaci kopií – ochrana proti oversell (NFR-07) | `Book.java` (`@Version`), `BookRepository.findByIdForUpdate()` |
| **Interceptor** | Audit log každého requestu (method, URI, status, userId, ms) – NFR-03 | `AuditInterceptor` + `AuditInterceptorConfig` (`libraflow-common`) |

---

## 5. Co není implementováno

| UC / Feature | Důvod |
|---|---|
| **UC-02 – Komentáře ke knihám** | Vynecháno z původního scope záměrně, architektura ho nepotřebuje |
| Deployment na Heroku/Railway | Není implementován (bonusové body) |
| Helm chart / Kubernetes manifesty | Není implementován (bonusové body) |
| Frontend | Mimo scope NSS |

---

## 6. Testování

Funkční ověření celého systému je v **Postman kolekci**, která slouží jako automatizovaná end-to-end test suite:

➡️ [`postman/LibraFlow – Testovacia kolekcia v2.json`](postman/LibraFlow%20%E2%80%93%20Testovacia%20kolekcia%20v2.json)

Kolekce má **18 složek (0–17), 110 requestů** a pokrývá UC-01/03/04/05/06, požadavky FR-05/09/10, security (JWT edge cases, role), Hazelcast cache, Elasticsearch indexaci/vyhledávání a Saga flow (happy path + oba rollback scénáře).

Detailní popis jednotlivých scénářů a jejich vzájemných závislostí: [`docs/POSTMAN.md`](docs/POSTMAN.md).

**Důležité pro spuštění:**

- Scénáře jsou **sekvenčně provázané** – pozdější requesty používají proměnné (tokeny, `BOOK_ID`, `ORDER_ID`, …) nastavené dřívějšími requesty. Kolekci spouštěj **celou a v pořadí** přes Postman Collection Runner, ne izolovaně. Např. složka `7. SAGA` neprojde, pokud předtím neproběhly složky `2. Autentizácia` a `4. Katalóg`.
- Vyžaduje **čistý start**: `docker compose down -v && docker compose up --build`, aby seed data a stav DB odpovídaly hodnotám očekávaným v testech.
- Některé kroky čekají ~4–5 s na **asynchronní propagaci přes Kafku** (Saga). Na pomalejším stroji nebo po cold startu může propagace trvat déle a kontrola stavu objednávky (`APPROVED` / `RETURNED`) občas selže – v takovém případě stačí daný GET request zopakovat.