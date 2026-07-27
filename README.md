# Catalog Service

REST microservice that exposes the titles of the *items* whose average rating
(based on their *reviews*) is lower than a given threshold.

Built as a technical test following a three-layer architecture
(persistence → service → web) on top of Spring Boot.

---

## Stack

| Component | Choice | Rationale |
|---|---|---|
| Language | Java 17 | LTS |
| Framework | Spring Boot 3.3 | De facto standard for REST microservices in Java |
| Persistence | Spring Data JPA (Hibernate) | Object-relational mapping and queries portable across engines |
| Database | In-memory H2 | Runs the exercise with zero setup; portable to PostgreSQL by changing configuration only |
| Build | Maven (+ wrapper) | Reproducible; the wrapper removes the need for a locally installed Maven |
| Testing | JUnit 5 + AssertJ | Integration tests against the real Spring context |

---

## Architecture

```
com.example.catalog
├── model/          JPA entities: Item, Review, User
├── dao/            ItemRepository        (persistence layer)
├── service/        ItemService           (service / business logic layer)
└── controller/     ItemController        (web / REST endpoint layer)
```

Model relationships:

```
User 1 ──── N Review N ──── 1 Item
```

- An `Item` has many `Review`s.
- Each `Review` has a score (`rating`) and belongs to a `User`.
- An `Item`'s *rating* = **average** of its reviews' scores; **0 if it has no reviews**.

---

## How to run it

Requirement: JDK 17. Maven is not required (the wrapper is used).

```bash
# Run the application
./mvnw spring-boot:run          # Linux/macOS
mvnw.cmd spring-boot:run        # Windows

# The app listens on http://localhost:8080
```

```bash
# Run the tests
./mvnw test
```

---

## API

### `GET /titles`

Returns, as JSON (UTF-8), the titles of the items whose average rating is **lower** than `rating`.

| Parameter | Type | Description |
|---|---|---|
| `rating` | `Double` (query param, required) | Rating threshold (exclusive) |

**Example:**

```bash
curl "http://localhost:8080/titles?rating=3.0"
```

```json
["Mouse inalámbrico","Cable USB"]
```

With the sample data (`src/main/resources/data.sql`):

| Item | Reviews | Average | Shown for `rating=3.0`? |
|---|---|---|---|
| Teclado mecánico | 5, 4, 3 | 4.0 | No |
| Mouse inalámbrico | 2, 1 | 1.5 | Yes |
| Monitor 4K | 5, 5, 5 | 5.0 | No |
| Cable USB | (none) | 0.0 | Yes |

### Error responses

Invalid requests return **RFC 7807 Problem Details** (`application/problem+json`),
a consistent, machine-readable error contract:

```bash
curl "http://localhost:8080/titles?rating=abc"
```

```json
{
  "type": "about:blank",
  "title": "Invalid request parameter",
  "status": 400,
  "detail": "Parameter 'rating' must be a valid number",
  "instance": "/titles",
  "timestamp": "2026-07-27T15:54:10.267025Z"
}
```

| Case | Status |
|---|---|
| Missing `rating` parameter | `400 Bad Request` |
| Non-numeric `rating` | `400 Bad Request` |
| Unexpected server error | `500` (generic, no internal details leaked) |

---

## Design decisions

### 1. Average computed in the database (a single round-trip)

`ItemRepository.findItemsWithAverageRatingLowerThan` uses **a single query** with
aggregation in the database engine, avoiding the N+1 anti-pattern:

```sql
SELECT i
FROM Item i
LEFT JOIN i.reviews r
GROUP BY i
HAVING COALESCE(AVG(r.rating), 0) < :rating
```

- `LEFT JOIN` → includes items with **no** reviews (an `INNER JOIN` would drop them).
- `COALESCE(AVG(...), 0)` → maps "no reviews" to an average of **0**, per the requirement.
- `GROUP BY` + `HAVING` → the computation and the filter happen in the database, not in app memory.
- `:rating` is a *bind parameter* → no SQL injection risk.

Discarded alternative: fetch everything and average in Java (N+1, moves unnecessary data).
A cache (Redis) would solve a load problem that does not exist here and would introduce
invalidation complexity; it is deliberately omitted.

### 2. End-to-end UTF-8 encoding

The endpoint declares `produces = "application/json;charset=UTF-8"` and `data.sql` is read
with `encoding: UTF-8`, so titles containing accents or "ñ" are served correctly.

### 3. `@Transactional(readOnly = true)` in the service layer

The operation only reads: this flag disables Hibernate's *dirty checking*, allows routing
to read-only replicas, and avoids `LazyInitializationException`.

### 4. Centralized error handling (RFC 7807)

`GlobalExceptionHandler` (a `@RestControllerAdvice`) maps invalid requests to
**Problem Detail** responses (`application/problem+json`). In a microservices
setup, a single, standard error contract lets gateways, client SDKs and
observability tooling parse failures uniformly. Unexpected errors are logged and
returned as a generic 500, without leaking internal details to callers.

### 5. On SOLID and the Dependency Inversion Principle (deliberate note)

`ItemController` depends on the concrete `ItemService` class, not on an
`ItemService` interface + `ItemServiceImpl`. This is a **deliberate decision**: with a
single implementation, that indirection adds no value (testability is already achieved by
injecting the repository via the constructor). An interface would be introduced the day a
second implementation exists or a module boundary is needed. Constructor injection keeps
dependencies explicit and immutable.

---

## Notes for a production environment

This project uses in-memory H2 to be self-runnable. For production the following would
change, without touching the business code:

- **Real database** (PostgreSQL) via configuration; `ddl-auto: validate` + versioned
  migrations (Flyway/Liquibase) instead of `create-drop` + `data.sql`.
- **Observability**: Spring Boot Actuator (health/metrics), structured logging,
  request/trace correlation IDs.
- **Packaging**: a container image for deployment.
