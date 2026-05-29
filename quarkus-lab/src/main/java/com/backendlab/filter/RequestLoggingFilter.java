package com.backendlab.filter;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;
import org.jboss.logging.MDC;

import java.util.UUID;

@Provider
public class RequestLoggingFilter implements ContainerRequestFilter {

    private static final Logger LOG = Logger.getLogger(RequestLoggingFilter.class);

    @Override
    public void filter(ContainerRequestContext ctx) {
        String correlationId = ctx.getHeaderString("X-Correlation-ID");
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
            LOG.debugf("Generated correlationId=%s for %s %s", correlationId, ctx.getMethod(), ctx.getUriInfo().getPath());
        }
        MDC.put("correlationId", correlationId);
        ctx.getHeaders().putSingle("X-Correlation-ID", correlationId);
    }
}
