package com.backendlab.health;

import com.backendlab.model.Task;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;
import org.jboss.logging.Logger;

@Readiness
@ApplicationScoped
public class DatabaseHealthCheck implements HealthCheck {

    private static final Logger LOG = Logger.getLogger(DatabaseHealthCheck.class);

    @Override
    public HealthCheckResponse call() {
        try {
            Task.count();
            return HealthCheckResponse.up("database");
        } catch (Exception e) {
            LOG.errorf("Database health check failed: %s", e.getMessage());
            return HealthCheckResponse.named("database")
                    .down()
                    .withData("error", e.getMessage())
                    .build();
        }
    }
}
