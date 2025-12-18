package org.example.cache;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceUnit;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;

import java.util.logging.Logger;

@LogCacheStats
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class CacheStatsInterceptor {
    private static final Logger LOG = Logger.getLogger(CacheStatsInterceptor.class.getName());

    @Inject
    CacheStatsToggle toggle;

    @PersistenceUnit(unitName = "is")
    EntityManagerFactory emf;

    @AroundInvoke
    public Object around(InvocationContext ctx) throws Exception {
        if (!toggle.isEnabled() || emf == null) {
            return ctx.proceed();
        }
        SessionFactory sf = emf.unwrap(SessionFactory.class);
        Statistics s = sf.getStatistics();
        long hitsBefore = s.getSecondLevelCacheHitCount();
        long missesBefore = s.getSecondLevelCacheMissCount();
        long putsBefore = s.getSecondLevelCachePutCount();
        try {
            return ctx.proceed();
        } finally {
            long hits = s.getSecondLevelCacheHitCount() - hitsBefore;
            long misses = s.getSecondLevelCacheMissCount() - missesBefore;
            long puts = s.getSecondLevelCachePutCount() - putsBefore;
            if (hits != 0 || misses != 0 || puts != 0) {
                LOG.info("L2 cache stats: hits=" + hits + ", misses=" + misses + ", puts=" + puts + " on " + ctx.getMethod());
            }
        }
    }
}
