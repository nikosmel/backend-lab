# Backend Lab — Project Context

## Goal
I Want to create a backend project using technologies like java, quarkus, docker, oracle, keycloak, maybe something like caches and whatever is worth to learn.

## Stack
- **Runtime**: Quarkus 3.x (JVM mode, dev mode via `./mvnw quarkus:dev`)
- **Language**: Java
- **ORM**: Hibernate ORM with Panache
- **DB**: Oracle Free 23c (manual Docker container, fixed port 1521)
- **Migrations**: Flyway (manual — scripts run via DBeaver, not auto on startup)
- **API**: RESTEasy Reactive (JAX-RS)
- **Auth**: Keycloak 26 via `quarkus-oidc` (Bearer JWT, role-based access)
- **Cache**: Redis via `quarkus-redis-cache` (`@CacheResult` / `@CacheInvalidateAll`)
- **Observability**: Structured JSON logging (`quarkus-logging-json`), health checks (`quarkus-smallrye-health`), Prometheus metrics (`quarkus-micrometer-registry-prometheus`), distributed tracing (`quarkus-opentelemetry` → Jaeger)

## Running the App

### 1. Start Oracle
```bash
# First time only — creates the container
docker run -d --name oracle-lab -p 1521:1521 -e ORACLE_PASSWORD=quarkus gvenzl/oracle-free:latest

# Wait until ready
docker logs oracle-lab 2>&1 | grep "DATABASE IS READY"

# Subsequent runs — just start the existing container
docker start oracle-lab
```

### 2. Run DB migrations (first time or after schema changes)
Connect via DBeaver and run the SQL files in order:
- `src/main/resources/db/migration/V1__create_tasks.sql`
- `src/main/resources/db/migration/V2__test_data.sql`

### 3. Start Keycloak
```bash
# First time only — creates the container
docker run -d --name keycloak-lab -p 8180:8080 -e KC_BOOTSTRAP_ADMIN_USERNAME=admin -e KC_BOOTSTRAP_ADMIN_PASSWORD=admin quay.io/keycloak/keycloak:26.2.4 start-dev

# Subsequent runs — just start the existing container
docker start keycloak-lab
```
Admin console: `http://localhost:8180` — credentials: `admin / admin`

### 4. Start Redis
```bash
# First time only
docker run -d --name redis-lab -p 6379:6379 redis:latest

# Subsequent runs
docker start redis-lab
```

### 5. Start Jaeger (distributed tracing)
```bash
# First time only — OTLP gRPC on 4317, UI on 16686
docker run -d --name jaeger-lab -p 16686:16686 -p 4317:4317 jaegertracing/all-in-one:latest

# Subsequent runs
docker start jaeger-lab
```
Jaeger UI: `http://localhost:16686`

### 6. Start RedisInsight (optional — GUI to visualize cached data)
```bash
# First time only
docker run -d --name redisinsight -p 5540:5540 redis/redisinsight:latest

# Subsequent runs
docker start redisinsight
```
Open `http://localhost:5540` — connect with host `host.docker.internal`, port `6379`

### 7. Start the app
```bash
cd quarkus-lab
./mvnw quarkus:dev
```
App runs at `http://localhost:8080` — Login UI at `http://localhost:8080` — Swagger UI at `http://localhost:8080/q/swagger-ui`

---

## Database Connection (DBeaver / IntelliJ)
| Field         | Value       |
|---------------|-------------|
| Host          | localhost   |
| Port          | 1521        |
| Service name  | FREEPDB1    |
| Username      | system      |
| Password      | quarkus     |

**Schema:** `SYSTEM` — migrations live in `src/main/resources/db/migration/`, run manually in order.

## Keycloak Configuration
- **Realm:** `backend-lab`
- **Client:** `quarkus-lab` (public, direct access grants ON)
- **Roles:** `admin` (full access), `user` (read only)
- **Role claim path:** `resource_access/quarkus-lab/roles`
- **Client settings:** Valid redirect URIs `http://localhost:8080/*`, Web origins `http://localhost:8080`

Get a token via curl:
```bash
curl -s -X POST http://localhost:8180/realms/backend-lab/protocol/openid-connect/token \
  -d "grant_type=password&client_id=quarkus-lab&username=USERNAME&password=PASSWORD" \
  | jq -r '.access_token'
```

## Redis
- `GET /tasks/{id}` is cached in Redis under the `tasks` cache (key = task id)
- Any write (POST/PUT/DELETE) invalidates the entire `tasks` cache via `@CacheInvalidateAll`
- `List<Task>` is NOT cached via annotation (Redis can't deserialize generic lists without a wrapper)

Inspect cache via CLI:
```bash
docker exec -it redis-lab redis-cli
KEYS *      # list all cached keys
GET <key>   # see the cached JSON
TTL <key>   # check expiry (-1 = no expiry)
```

## Project Structure
```
quarkus-lab/src/main/java/com/backendlab/
├── model/
│   ├── Task.java          — Panache entity
│   └── TaskStatus.java    — Enum: TODO, IN_PROGRESS, DONE
├── service/
│   └── TaskService.java   — business logic, @Transactional, caching
└── resource/
    └── TaskResource.java  — REST endpoints (CRUD, secured with @RolesAllowed)

quarkus-lab/src/main/resources/META-INF/resources/
└── index.html             — login page + API interaction UI
```

## API Endpoints (current)
| Method | Path         | Role          | Description    |
|--------|--------------|---------------|----------------|
| GET    | /tasks       | admin, user   | List all tasks |
| GET    | /tasks/{id}  | admin, user   | Get task by id |
| POST   | /tasks       | admin         | Create task    |
| PUT    | /tasks/{id}  | admin         | Update task    |
| DELETE | /tasks/{id}  | admin         | Delete task    |

## Roadmap

### Phase 1 — REST API foundations (current)
- [x] Entity + Panache ORM
- [x] Flyway migrations (manual)
- [x] CRUD endpoints
- [ ] Validation (`@NotBlank`, `@Size`, `@Valid`) + structured error responses (`ExceptionMapper`)
- [ ] DTOs — decouple request/response from entity, add `TaskMapper` (MapStruct)
- [ ] Filtering (`GET /tasks?status=TODO`)
- [ ] Pagination (`GET /tasks?page=0&size=10`)

### Phase 2 — Security with Keycloak
- [x] Run Keycloak in Docker
- [x] Protect endpoints with JWT (`quarkus-oidc`)
- [x] Role-based access (admin vs user)
- [x] Login UI (`index.html`)

### Phase 3 — Caching
- [x] Redis via Docker
- [x] Cache single task by id (`@CacheResult`)
- [x] Cache invalidation on write (`@CacheInvalidateAll`)
- [x] RedisInsight for cache visualization

### Phase 4 — Observability
- [x] Structured JSON logging (`quarkus-logging-json`) with request correlation IDs
- [x] Health checks (`/q/health/live`, `/q/health/ready`) with custom DB/Redis probes
- [x] Metrics (`/q/metrics`) via `quarkus-micrometer-registry-prometheus`
- [x] Distributed tracing — OpenTelemetry + Jaeger (Docker), trace requests end-to-end
- [x] OpenAPI / Swagger UI (already installed)

### Phase 5 — Async & Event-Driven
- [ ] Apache Kafka via Docker (`quarkus-messaging-kafka`)
- [ ] Publish `TaskCreated` / `TaskUpdated` events on write operations
- [ ] Consume events to trigger side effects (notifications, audit log)
- [ ] Reactive endpoints — convert `TaskService` to `Uni<T>` / `Multi<T>` (Mutiny)

### Phase 6 — Resilience
- [ ] SmallRye Fault Tolerance — `@Retry`, `@CircuitBreaker`, `@Timeout`, `@RateLimit`
- [ ] Fallback strategy — if Redis is down, fall back to DB transparently

### Phase 7 — Additional APIs
- [ ] GraphQL (`quarkus-smallrye-graphql`) — flexible query API alongside REST
- [ ] WebSockets (`quarkus-websockets-next`) — push real-time task status updates to UI
- [ ] gRPC (`quarkus-grpc`) — implement `TaskService.proto`, contrast RPC vs REST

### Phase 8 — Storage & Search
- [ ] MinIO (Docker) — S3-compatible object storage, attach files to tasks
- [ ] Hibernate Search + OpenSearch — full-text search (`GET /tasks?q=keyword`)
- [ ] Audit log — track who changed what and when (Hibernate Envers)

### Phase 9 — Testing
- [ ] Testcontainers — spin up real Oracle/Redis/Kafka in tests (`@QuarkusTest`)
- [ ] REST-assured — integration tests for all endpoints with token injection
- [ ] WireMock — mock Keycloak in unit tests

### Extras (any phase)
- [ ] `quarkus-scheduler` — background jobs (e.g. auto-close stale tasks)
- [ ] `quarkus-mailer` — email notifications on task assignment
- [ ] API versioning — `/v1/tasks` prefix
