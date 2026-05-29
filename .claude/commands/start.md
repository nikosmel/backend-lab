Print the commands to start all backend-lab infrastructure in the correct order.

The order is:
1. Oracle (docker start oracle-lab) — wait for it to be ready
2. Keycloak (docker start keycloak-lab)
3. Redis (docker start redis-lab)
4. Jaeger (docker start jaeger-lab) — distributed tracing UI + OTLP receiver
5. RedisInsight (docker start redisinsight) — optional
6. Quarkus app (cd quarkus-lab && ./mvnw quarkus:dev)

Format as numbered steps with the exact commands to run. Mention the URLs for each service after it starts.

URLs to mention:
- Keycloak admin: http://localhost:8180 (admin/admin)
- Jaeger UI: http://localhost:16686
- RedisInsight: http://localhost:5540 (connect with host.docker.internal:6379)
- App: http://localhost:8080
- Swagger UI: http://localhost:8080/q/swagger-ui
- Health: http://localhost:8080/q/health
- Metrics: http://localhost:8080/q/metrics
