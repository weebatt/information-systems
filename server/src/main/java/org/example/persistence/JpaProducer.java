package org.example.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

@ApplicationScoped
public class JpaProducer {
    private final EntityManagerFactory emf;

    public JpaProducer() {
        String host = System.getenv("DB_HOST");
        if (host != null && !host.isEmpty()) {
            String port = System.getenv().getOrDefault("DB_PORT", "5432");
            String db = System.getenv().getOrDefault("DB_NAME", "studs");
            String user = System.getenv().getOrDefault("DB_USER", "studs");
            String pass = System.getenv().getOrDefault("DB_PASS", "studs");
            java.util.Map<String, Object> props = new java.util.HashMap<>();
            props.put("jakarta.persistence.jdbc.driver", "org.postgresql.Driver");
            props.put("jakarta.persistence.jdbc.url", String.format("jdbc:postgresql://%s:%s/%s", host, port, db));
            props.put("jakarta.persistence.jdbc.user", user);
            props.put("jakarta.persistence.jdbc.password", pass);
            props.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
            props.put("hibernate.hbm2ddl.auto", "validate");
            emf = Persistence.createEntityManagerFactory("is1", props);
        } else {
            emf = Persistence.createEntityManagerFactory("is1");
        }
    }

    @Produces
    public EntityManager produceEntityManager() {
        return emf.createEntityManager();
    }

    public void close(@Disposes EntityManager em) {
        if (em.isOpen()) em.close();
    }
}
