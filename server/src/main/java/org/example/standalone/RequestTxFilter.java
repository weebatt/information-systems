package org.example.standalone;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

@Provider
@Priority(Priorities.USER)
@RequestScoped
public class RequestTxFilter implements ContainerRequestFilter, ContainerResponseFilter {
    @Inject
    EntityManager em;

    private EntityTransaction tx;

    @Override
    public void filter(ContainerRequestContext requestContext) {
        if (!isStandalone()) return;
        String method = requestContext.getMethod();
        // Open transaction only for non-GET requests (writes/imports)
        if (!"GET".equalsIgnoreCase(method)) {
            tx = em.getTransaction();
            if (!tx.isActive()) tx.begin();
        }
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        if (!isStandalone()) return;
        if (tx != null && tx.isActive()) {
            // Rollback on server errors; otherwise commit
            int status = responseContext.getStatus();
            if (status >= 500) tx.rollback();
            else tx.commit();
        }
    }

    private boolean isStandalone() {
        return Boolean.parseBoolean(System.getProperty("STANDALONE", "false"));
    }
}
