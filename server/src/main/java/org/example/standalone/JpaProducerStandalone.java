package org.example.standalone;

import com.alibaba.druid.pool.DruidDataSource;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.example.config.Env;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@ApplicationScoped
public class JpaProducerStandalone {
    private EntityManagerFactory emf;
    private DruidDataSource ds;

    @Produces
    @ApplicationScoped
    public synchronized EntityManagerFactory entityManagerFactory() {
        if (emf == null) {
            Map<String, Object> props = new HashMap<>();
            // Supply Druid DataSource directly to Hibernate/JPA
            props.put("jakarta.persistence.nonJtaDataSource", dataSource());
            // Cache configuration: allow disabling via env if needed
            boolean disableCache = Boolean.parseBoolean(Env.getOrDefault("DISABLE_L2_CACHE", "false"));
            if (disableCache) {
                props.put("hibernate.cache.use_second_level_cache", "false");
                props.put("hibernate.cache.use_query_cache", "false");
                props.put("hibernate.cache.region.factory_class", "org.hibernate.cache.internal.NoCachingRegionFactory");
            } else {
                // Ensure Ehcache JCache config is resolved from classpath
                props.put("hibernate.javax.cache.uri", "ehcache.xml");
            }
            // Ensure Ehcache JCache settings from persistence.xml are honored
            // Match the persistence-unit name declared in META-INF/persistence.xml
            emf = Persistence.createEntityManagerFactory("is", props);
        }
        return emf;
    }

    @Produces
    @RequestScoped
    public EntityManager entityManager(EntityManagerFactory emf) {
        return emf.createEntityManager();
    }

    public synchronized DataSource dataSource() {
        if (ds == null) {
            DruidDataSource d = new DruidDataSource();
            String host = Env.getOrDefault("DB_HOST", "localhost");
            String port = Env.getOrDefault("DB_PORT", "5432");
            String name = Env.getOrDefault("DB_NAME", "studs");
            // Fail fast when DB is down to avoid gateway/client 499 timeouts
            String baseUrl = "jdbc:postgresql://" + host + ":" + port + "/" + name;
            String url = baseUrl + (baseUrl.contains("?") ? "&" : "?") +
                    "connectTimeout=" + Env.getOrDefault("DB_CONNECT_TIMEOUT", "3") +
                    "&socketTimeout=" + Env.getOrDefault("DB_SOCKET_TIMEOUT", "5") +
                    "&tcpKeepAlive=true";
            d.setUrl(url);
            d.setUsername(Env.getOrDefault("DB_USER", "studs"));
            d.setPassword(Env.getOrDefault("DB_PASS", "studs"));
            d.setDriverClassName("org.postgresql.Driver");
            d.setInitialSize(1);
            d.setMaxActive(20);
            d.setMinIdle(0);
            // Max wait for a connection from pool (ms)
            d.setMaxWait(5000);
            // Break immediately if acquire fails (do not block)
            d.setBreakAfterAcquireFailure(true);
            d.setConnectionErrorRetryAttempts(0);
            d.setTimeBetweenConnectErrorMillis(500);
            d.setValidationQuery("SELECT 1");
            d.setValidationQueryTimeout(2);
            d.setTestWhileIdle(true);
            d.setTestOnBorrow(false);
            d.setTestOnReturn(false);
            ds = d;
        }
        return ds;
    }

    public void close(@Disposes EntityManager em) {
        if (em != null && em.isOpen()) em.close();
    }

    @PreDestroy
    void shutdown() {
        if (emf != null && emf.isOpen()) emf.close();
        if (ds != null) ds.close();
    }
}
