# Postman – testovací kolekce LibraFlow

Tento dokument popisuje obsah souboru
[`postman/LibraFlow – Testovacia kolekcia v2.json`](../postman/LibraFlow%20%E2%80%93%20Testovacia%20kolekcia%20v2.json),
který slouží jako **automatizovaná end-to-end test suite** celého systému.

Kolekce obsahuje **18 složek (0–17), 110 requestů** a u většiny z nich automatické asserce
(`pm.test`). Pokrývá use cases UC-01/03/04/05/06, funkční požadavky FR-01–FR-10,
nefunkční požadavky NFR-01/02/03/05/06/09 i bezpečnostní edge-case scénáře.

---

## Jak kolekci spustit

Kolekce **není sada nezávislých requestů** – je to průchozí scénář, kde pozdější requesty
spoléhají na stav vytvořený dřívějšími. Proto:

1. **Čistý start systému.** Stav DB a seed data musí odpovídat hodnotám očekávaným v assercích:
   ```bash
   cd docker
   docker compose down -v && docker compose up --build
   ```
   (`down -v` smaže volumes – jinak v DB zůstanou knihy/objednávky z předchozího běhu a asserce
   typu „availableCopies=5" nebo „min. 10 knih" selžou.)

2. **Spouštět celou kolekci a v pořadí** přes **Postman Collection Runner** (ne request po requestu
   ručně, ne přeházeně). Pořadí složek 0 → 17 je závazné.

3. **Vyžaduje odchozí internet.** Kroky čekající na asynchronní Saga propagaci používají prodlevu
   přes veřejnou službu `postman-echo.com` (viz [Asynchronní propagace](#asynchronní-propagace-saga)).
   Bez internetu prodleva neproběhne a testy stavu objednávky spadnou.

---

## Proč na pořadí záleží (řetězec závislostí)

Requesty si přes `pm.collectionVariables` předávají ID a tokeny. Když některý dřívější request
neproběhne, pozdější dostane prázdnou proměnnou a skončí chybou (typicky 401/404).

Příklad: složka **7. SAGA** vypůjčuje knihu `{{BOOK_ID}}` s tokenem `{{MEMBER_TOKEN}}`. Obě
proměnné nastavují až složky **2. Autentizácia** (`MEMBER_TOKEN`) a **4. Katalóg** (`BOOK_ID`).
Spuštěná izolovaně tedy 7. SAGA nikdy neprojde.

Další příklad: **5.1** asertuje „min. 10 knih". Seed obsahuje **8 knih**; chybějící 2 doplní až
složka **4** (Dune + kniha s 0 kopiemi). Proto 5.1 projde jen po proběhnutí složky 4.

### Tabulka proměnných

| Proměnná | Nastaví | Spotřebovávají |
|---|---|---|
| `ADMIN_TOKEN` | 2.1 | všechny admin operace (3.2–3.4, 4.1–4.3, 4.6/4.8/4.11, 6.9, 13.3, 15.x, 17.x) |
| `MEMBER_TOKEN` | 2.3 | většina MEMBER operací (7.x, 10.1–10.5, 11.x, 12.x, 13.1) |
| `MEMBER2_TOKEN` | 2.4 | 10.6, 12.5, 13.2 |
| `SEED_MEMBER_TOKEN` | 2.2 | 14.5 |
| `USER1_ID` | 1.1 | 17.1 |
| `USER2_ID` | 1.2 | (rezerva) |
| `AUTHOR_ID` | 3.2 | 4.1, 4.2, 4.3, 4.4, 4.6, 4.9, 4.11, 6.9, 14.5, 15.1 |
| `AUTHOR2_ID` | 3.3 | (rezerva) |
| `AUTHOR_DEL_ID` | 3.4 | 3.10–3.13 |
| `BOOK_ID` (Dune) | 4.1 | 4.3, 4.9, 4.10, 5.2, 6.9, 7.x, 8.4, 10.x, 11.1–11.3, 12.1/12.3, 16.4, 16.5 |
| `BOOK_ZERO_ID` | 4.2 | 8.1, 8.3 |
| `BOOK_DEL_ID` | 15.1 | 15.2, 15.3, 15.5 |
| `ORDER_ID` | 7.1 | 7.2, 12.2, 12.3, 12.4 |
| `ORDER_REJECTED_ID` | 8.1 | 8.2 |
| `ORDER_ROLLBACKB_ID` | 9.1 | 9.2 |
| `ORDER5_ID` | 10.4 | 12.5, 12.6, 12.7 |
| `AVAIL_BEFORE` | 12.1 | 12.3 (porovnání před/po vrácení) |
| `PG_AVAIL` | 16.5 | porovnání ES ↔ PostgreSQL |

> JWT tokeny se předávají v hlavičce `Authorization: Bearer {{…_TOKEN}}` napříč celou kolekcí –
> bez proběhnutí složky **2. Autentizácia** selže prakticky vše ostatní.

---

## Asynchronní propagace (Saga)

Výpůjčka i vrácení jsou **asynchronní Saga** přes Kafku: `OrderService` vytvoří objednávku ve stavu
`PENDING` a teprve po průchodu eventů (`BookBorrowRequested` → `CopiesDecremented` →
změna na `APPROVED`) se projeví finální stav a dekrementace kopií v katalogu.

Kolekce na tuto propagaci čeká pevně danou prodlevou v *pre-request* skriptu:

```javascript
pm.sendRequest('https://postman-echo.com/delay/4', function (err, res) {});
```

| Request | Prodleva | Ověřuje |
|---|---|---|
| 7.2 | ~4 s | `status=APPROVED` po úspěšné Saze |
| 8.2 | ~4 s | `status=REJECTED` (rollback A – kniha bez kopií) |
| 9.2 | ~4 s | `status=REJECTED` (rollback B – neexistující kniha) |
| 12.3 | ~5 s | `availableCopies` inkrementováno po vrácení |

**Známé chování (flaky):** Na pomalejším stroji nebo po cold startu (warm-up JVM, rebalance Kafka
consumer group) může propagace trvat déle než nastavená prodleva. Test stavu pak přečte ještě
`PENDING` a spadne, ačkoli systém je v pořádku. **Řešení:** daný GET request (7.2 / 8.2 / 9.2 / 12.3)
po chvíli zopakovat – při dalším čtení už bude finální stav propagovaný. Synchronní kontroly
(limit 5 výpůjček, validace, autorizace) tímto netrpí, protože neběží přes Kafku.

---

## Obsah složek

### 0. PRE-CHECK – Infraštruktúra a health
Ověří, že běží všechny komponenty: `GET /actuator/health` na Gateway (8080) a všech 4 službách
(8081–8084), JWKS endpoint Auth Serveru (`kty=RSA`) a health Elasticsearch clusteru.
Pokud zde něco selže, zbytek kolekce nemá smysl spouštět. *(NFR-03 actuator, infra)*

### 1. UC-05 – Registrácia užívateľov
Registruje `MEMBER1` a `MEMBER2` (201, heslo se nevrací v odpovědi) a ověří validace:
duplicitní username/email → **409**, prázdná pole / neplatný email / krátký username / krátké heslo
→ **400**. Nastaví `USER1_ID`, `USER2_ID`. *(UC-05, FR-15)*

### 2. Autentizácia – JWT tokeny
Přihlásí `admin`, seed `member`, `MEMBER1`, `MEMBER2` a uloží jejich JWT tokeny. Negativní:
špatné heslo / neexistující uživatel → **401**, prázdný login → **400**.
*(NFR-01 OAuth2/JWT, FR-16)*

### 3. UC-04 – Autori: CRUD + bezpečnosť
Veřejné čtení autorů (seed ≥ 7), admin vytvoří 3 autory. Autorizace: MEMBER create/delete → **403**,
anonym → **401**. Validace prázdného jména → **400**, neexistující autor → **404**. Smazání autora
bez knih → **204**, následné GET → **404**. *(UC-04, FR-02, NFR-02)*

### 4. UC-04 – Správa katalógu kníh (CRUD + validácia)
Admin vytvoří `Dune` (6 kopií, → `BOOK_ID`) a knihu s 0 kopiemi (→ `BOOK_ZERO_ID`, příprava na
rollback A), PUT update. Autorizace: MEMBER/anonym create/update/delete → **403/401**. Validace:
duplicitní ISBN → **409**, neplatný ISBN → **400**, neexistující `authorId` → **404**,
update neexistující knihy → **404**. *(UC-04, FR-01, NFR-02)*

### 5. Čítanie katalógu – verejné endpointy + seed dáta
Veřejný výpis knih (po složce 4 ≥ 10 knih), detail Dune, neexistující kniha → **404**.
*(FR-04 dostupnost)*

### 6. Elasticsearch vyhľadávanie + Hazelcast cache
Fulltext přes ES: podle titulu (`Dune`), description (`arrakis`), seed knihy (`1984`), autora
(`Orwell`); prázdný výsledek pro neznámý text; paginace (`size=2`). Cache HIT při 2. dotazu na `Dune`
a EVICT po admin PUT. *(FR-03 fulltext, Hazelcast cache, parciální CQRS read side)*

### 7. UC-01 – SAGA: Úspešná výpůjčka (Happy Path)
POST objednávky Dune (201, `PENDING`) → po Saze `APPROVED`, `availableCopies` 6 → 5.
Nastaví `ORDER_ID`. *(UC-01, FR-05, NFR-06/09 – Saga, Kafka)*

### 8. UC-01 – SAGA Rollback A: Kniha bez kópií
Objednávka knihy s 0 kopiemi → `PENDING`, po kompenzaci `REJECTED`; kopie zůstanou 0 a Dune je
netknuté (5). Demonstruje `BookUnavailable` → kompenzační rollback. *(UC-01 alternativní tok A)*

### 9. UC-01 – SAGA Rollback B: Neexistujúca kniha
Objednávka na `bookId=999999` → `PENDING`, po neúspěšném ověření v katalogu `REJECTED`.
*(UC-01 – rollback při chybějící knize)*

### 10. FR-05 – Limit 5 aktívnych výpůjček
MEMBER1 vytvoří objednávky 2–5 (poslední → `ORDER5_ID`), 6. objednávka překročí limit → **422**.
MEMBER2 limitem dotčen není → **201**. Kontrola limitu je synchronní (nad DB OrderService),
takže netrpí Saga prodlevou. *(FR-05)*

### 11. Validácia vstupov – objednávky
Bez tokenu → **401**, `borrowDays=0` / `borrowDays=31` mimo rozsah 1–30 → **400**, chybějící
`bookId` (`@NotNull`) → **400**, GET / PATCH return neexistující objednávky → **404**.
*(FR-05 rozsah výpůjčky, validace)*

### 12. UC-03 – Vrátenie knihy
Vrácení `ORDER_ID` (MEMBER1) → **200**, `status=RETURNED`, `availableCopies` inkrementováno
(po ~5 s Saga). Dvojité vrácení → **409**. Autorizace vlastnictví: MEMBER2 ani admin nesmí vrátit
cizí výpůjčku → **403**; vlastník (MEMBER1) vrátí `ORDER5_ID` → **200**. *(UC-03, FR-07, NFR-02)*

### 13. FR-09 / FR-10 – História výpůjček + izolovaný pohľad
`GET /orders/my` vrací jen vlastní výpůjčky (FR-09, MEMBER1 ≥ 5, MEMBER2 jen své). Admin `GET /orders`
vidí všechny (FR-10); MEMBER → **403**, anonym → **401**. *(FR-09, FR-10)*

### 14. Bezpečnosť – JWT edge cases
Bez tokenu / neplatný (plain text) / poškozený (truncated base64) JWT → **401**. MEMBER na admin
endpoint → **403**, seed MEMBER create knihy → **403**. *(NFR-01, NFR-02)*

### 15. UC-04 – Zmazanie knihy + Kafka BookDeleted
Admin vytvoří a smaže knihu (204, → `BOOK_DEL_ID`), GET smazané → **404**, delete neexistující
→ **404**. Ověří, že smazaná kniha **zmizela i z ES indexu** (`GET /books/_doc/{id}` → not found).
*(UC-04, propagace mazání do read modelu)*

### 16. Elasticsearch – priame overenie indexácie
Přímé dotazy na ES (mimo Gateway): existence indexu `books`, počet dokumentů > 0, seed `1984`
v indexu, dokument Dune (`availableCopies` field). 16.5 načte stejnou knihu z PostgreSQL (přes API)
pro křížové ověření synchronizace ES ↔ relační DB. *(NFR-05, CQRS read model)*

### 17. User service – endpointy
Admin `GET /users/{id}` a `GET /users/by-username/{username}` (heslo se nevrací), neexistující
uživatel podle ID i username → **404**. *(UC-05, FR-17 správa uživatelů)*

---

## Shrnutí pokrytí

| Oblast | Složky |
|---|---|
| Use cases | UC-01 (7–11), UC-03 (12), UC-04 (3, 4, 15), UC-05 (1, 17), UC-06 *(scheduler – ověřitelný v logu, ne přes API)* |
| Funkční požadavky | FR-01/02/04 (3–5), FR-03 (6, 16), FR-05 (7, 10, 11), FR-07 (12), FR-09/10 (13), FR-15/16/17 (1, 2, 17) |
| Nefunkční / bezpečnost | NFR-01/02 (2, 3, 4, 14), NFR-03 (0, audit log), NFR-05 (6, 16), NFR-06/09 (7, 8, 9 – Saga + rollback) |
| Infrastruktura | health & JWKS & ES (0) |

> **Pozn.:** UC-06 (scheduled upomínka, cron `0 0 8 * * *`) se přes REST nespouští; ověřuje se
> v logu `libraflow-order-service` / `libraflow-notification-service` (viz README, sekce 2.5).