package com.backendlab.health;

import io.quarkus.redis.datasource.RedisDataSource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;
import org.jboss.logging.Logger;

@Readiness
@ApplicationScoped
public class RedisHealthCheck implements HealthCheck {

    private static final Logger LOG = Logger.getLogger(RedisHealthCheck.class);

    @Inject
    RedisDataSource redis;

    @Override
    public HealthCheckResponse call() {
        try {
            redis.value(String.class).get("__health__");
            return HealthCheckResponse.up("redis");
        } catch (Exception e) {
            LOG.errorf("Redis health check failed: %s", e.getMessage());
            return HealthCheckResponse.named("redis")
                    .down()
                    .withData("error", e.getMessage())
                    .build();
        }
    }
}
