package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import org.example.config.Env;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.sql.DataSource;

@ApplicationScoped
public class DbInitializer {

    void onStartup(@Observes @Initialized(ApplicationScoped.class) Object init) {
        // Run only if explicitly enabled
        String run = org.example.config.Env.get("RUN_DB_INIT");
        if (run != null && run.equalsIgnoreCase("true")) {
            try { initIfNeeded(); } catch (Exception ignored) {}
        }
    }

    public void initIfNeeded() {
        Connection conn = null;
        // Use Druid pool (standalone mode)
        jakarta.enterprise.inject.spi.CDI<Object> cdi = jakarta.enterprise.inject.spi.CDI.current();
        org.example.db.DruidDataSourceProvider provider = cdi.select(org.example.db.DruidDataSourceProvider.class).get();
        int attempts = 0;
        while (attempts < 60 && conn == null) {
            try {
                conn = provider.get().getConnection();
            } catch (Exception ex) {
                attempts++;
                try { Thread.sleep(500L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }
        if (conn == null) { System.err.println("DB init failed: could not connect via Druid after retries"); return; }

        try (Connection c = conn) {
            InputStream is = getClass().getResourceAsStream("/db/init.sql");
            if (is == null) is = getClass().getResourceAsStream("/init.sql");
            if (is == null) { System.err.println("DB init: init.sql not found on classpath (tried /db/init.sql and /init.sql)"); return; }
            try (BufferedReader r = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                StringBuilder stmt = new StringBuilder();
                String line;
                boolean inFunction = false;
                while ((line = r.readLine()) != null) {
                    String l = line + "\n";
                    String trimmed = line.trim();
                    if (!inFunction && (trimmed.toUpperCase().startsWith("CREATE OR REPLACE FUNCTION")
                            || trimmed.toUpperCase().startsWith("CREATE FUNCTION"))) {
                        inFunction = true;
                    }
                    stmt.append(l);
                    if (inFunction) {
                        if (line.toUpperCase().matches(".*LANGUAGE\\s+PLPGSQL\\s*;\\s*$")) {
                            try (Statement st = c.createStatement()) { st.execute(stmt.toString()); }
                            stmt.setLength(0);
                            inFunction = false;
                        }
                    } else {
                        if (trimmed.endsWith(";")) {
                            try (Statement st = c.createStatement()) { st.execute(stmt.toString()); }
                            stmt.setLength(0);
                        }
                    }
                }
                if (!stmt.isEmpty()) {
                    try (Statement st = c.createStatement()) { st.execute(stmt.toString()); }
                }
                System.out.println("DB init: executed init.sql");
            }
        } catch (Exception ex) {
            System.err.println("DB init failed: " + ex);
        }
    }

    private Map<String, String> readPersistenceProps() {
        Map<String, String> props = new HashMap<>();
        try (InputStream in = getClass().getResourceAsStream("/META-INF/persistence.xml")) {
            if (in == null) return props;
            String xml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            props.put("url", extract(xml, "jakarta.persistence.jdbc.url"));
            props.put("user", extract(xml, "jakarta.persistence.jdbc.user"));
            props.put("password", extract(xml, "jakarta.persistence.jdbc.password"));
        } catch (IOException ignored) {}
        // Allow overriding via environment to match JpaProducer behavior
        String host = Env.get("DB_HOST");
        if (host != null && !host.isEmpty()) {
            String port = Env.getOrDefault("DB_PORT", "5432");
            String db = Env.getOrDefault("DB_NAME", "studs");
            props.put("url", String.format("jdbc:postgresql://%s:%s/%s", host, port, db));
            props.put("user", Env.getOrDefault("DB_USER", "studs"));
            props.put("password", Env.getOrDefault("DB_PASS", "studs"));
        }
        // Sensible local defaults if nothing provided
        if (props.get("url") == null || props.get("url").isBlank()) props.put("url", "jdbc:postgresql://localhost:5432/studs");
        if (props.get("user") == null || props.get("user").isBlank()) props.put("user", "studs");
        if (props.get("password") == null) props.put("password", "studs");
        return props;
    }

    private String extract(String xml, String name) {
        Pattern p = Pattern.compile("name=\"" + Pattern.quote(name) + "\"\\s+value=\"([^\"]*)\"");
        Matcher m = p.matcher(xml);
        return m.find() ? m.group(1) : null;
    }
}
